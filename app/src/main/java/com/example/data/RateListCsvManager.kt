package com.example.data

object RateListCsvManager {
    private const val HEADER =
        "name,category,brand,priceInr,warranty,inStock,socket,ramType,wattage,hasIntegratedGraphics,formFactor,gpuLengthMm,maxGpuLengthMm"

    fun exportToCsv(parts: List<PartEntity>): String {
        val sb = StringBuilder()
        sb.appendLine(HEADER)
        parts.forEach { p ->
            sb.appendLine(
                listOf(
                    escape(p.name),
                    escape(p.category),
                    escape(p.brand),
                    p.priceInr.toString(),
                    escape(p.warranty),
                    if (p.inStock) "yes" else "no",
                    escape(p.socket.orEmpty()),
                    escape(p.ramType.orEmpty()),
                    p.wattage?.toString().orEmpty(),
                    if (p.hasIntegratedGraphics) "yes" else "no",
                    escape(p.formFactor.orEmpty()),
                    p.gpuLengthMm?.toString().orEmpty(),
                    p.maxGpuLengthMm?.toString().orEmpty(),
                ).joinToString(",")
            )
        }
        return sb.toString()
    }

    data class ImportResult(
        val parts: List<PartEntity>,
        val skippedRows: Int,
    )

    fun importFromCsv(csvText: String): ImportResult {
        val lines = csvText
            .removePrefix("\uFEFF")
            .lineSequence()
            .map { it.trimEnd('\r') }
            .filter { it.isNotBlank() }
            .toList()

        if (lines.isEmpty()) return ImportResult(emptyList(), 0)

        val firstCols = parseCsvLine(lines.first()).map { it.trim().lowercase() }
        val hasHeader = firstCols.contains("name") || firstCols.contains("price") || firstCols.contains("priceinr")
        val dataLines = if (hasHeader) lines.drop(1) else lines

        // Support both our full export format and simple 6-column CSV (name,category,brand,price,warranty,inStock)
        val colIndex = if (hasHeader) {
            firstCols.withIndex().associate { it.value to it.index }
        } else {
            emptyMap()
        }

        fun col(cols: List<String>, keys: List<String>, fallbackIdx: Int): String {
            val idx = if (colIndex.isNotEmpty()) {
                keys.firstNotNullOfOrNull { colIndex[it] } ?: -1
            } else {
                fallbackIdx
            }
            return if (idx in cols.indices) cols[idx].trim() else ""
        }

        val parsed = mutableListOf<PartEntity>()
        var skipped = 0
        for (line in dataLines) {
            val cols = parseCsvLine(line)
            val name = col(cols, listOf("name", "item", "part"), 0)
            val categoryRaw = col(cols, listOf("category", "type"), 1)
            val brand = col(cols, listOf("brand", "make"), 2)
            val priceStr = col(cols, listOf("priceinr", "price", "rate"), 3)
                .replace(",", "")
                .replace("₹", "")
                .replace("Rs.", "", ignoreCase = true)
                .replace("Rs", "", ignoreCase = true)
                .trim()
            val price = priceStr.toDoubleOrNull()?.toInt()
            if (name.isBlank() || price == null || price < 0) {
                skipped++
                continue
            }
            val warranty = col(cols, listOf("warranty"), 4).ifBlank { "1 Year" }
            val stockRaw = col(cols, listOf("instock", "in_stock", "stock"), 5).lowercase()
            val inStock = stockRaw.isBlank() || stockRaw in listOf("yes", "true", "1", "y", "in stock", "available")

            val category = PartCategories.normalize(categoryRaw)
            val socket = col(cols, listOf("socket"), 6).ifBlank { inferSocket(name) }
            val ramType = col(cols, listOf("ramtype", "ram_type", "ram"), 7).ifBlank { inferRamType(name, category) }
            val wattage = col(cols, listOf("wattage", "watts", "psu"), 8).toIntOrNull() ?: inferWattage(name, category)
            val igpuRaw = col(cols, listOf("hasintegratedgraphics", "igpu"), 9).lowercase()
            val hasIgpu = if (igpuRaw.isBlank()) {
                inferIntegratedGraphics(name, category)
            } else {
                igpuRaw in listOf("yes", "true", "1", "y")
            }
            val formFactor = col(cols, listOf("formfactor", "form_factor"), 10).ifBlank { inferFormFactor(name, category) }
            val gpuLen = col(cols, listOf("gpulengthmm", "gpu_length_mm"), 11).toIntOrNull()
            val maxGpuLen = col(cols, listOf("maxgpulengthmm", "max_gpu_length_mm"), 12).toIntOrNull()

            parsed.add(
                PartEntity(
                    name = name,
                    category = category,
                    brand = brand.ifBlank { "Generic" },
                    priceInr = price,
                    warranty = warranty,
                    inStock = inStock,
                    socket = socket,
                    ramType = ramType,
                    wattage = wattage,
                    hasIntegratedGraphics = hasIgpu,
                    formFactor = formFactor,
                    gpuLengthMm = gpuLen,
                    maxGpuLengthMm = maxGpuLen,
                )
            )
        }
        return ImportResult(parsed, skipped)
    }

    private fun escape(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n')
        return if (needsQuotes) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            when {
                c == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                c == '"' -> inQuotes = !inQuotes
                c == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(c)
            }
            i++
        }
        result.add(current.toString())
        return result
    }

    fun inferSocket(name: String): String? {
        val u = name.uppercase()
        return when {
            "AM5" in u || "A620" in u || "B650" in u || "X670" in u || "7600" in u || "7700" in u || "7800X3D" in u || "8600G" in u -> "AM5"
            "AM4" in u || "A520" in u || "B450" in u || "B550" in u || "3200G" in u || "4600G" in u || "5600" in u || "5700" in u -> "AM4"
            "LGA1700" in u || "H610" in u || "B760" in u || "Z790" in u || "12100" in u || "12400" in u || "13400" in u || "14400" in u || "14600" in u || "14700" in u -> "LGA1700"
            "LGA1200" in u || "H510" in u || "B560" in u || "10100" in u || "10400" in u || "11400" in u -> "LGA1200"
            else -> null
        }
    }

    fun inferRamType(name: String, category: String): String? {
        if (category != PartCategories.RAM && category != PartCategories.MOTHERBOARD) return null
        val u = name.uppercase()
        return when {
            "DDR5" in u || "A620" in u || "B650" in u || "X670" in u -> "DDR5"
            "DDR4" in u || "A520" in u || "B450" in u || "B550" in u || "H610" in u -> "DDR4"
            else -> null
        }
    }

    fun inferWattage(name: String, category: String): Int? {
        if (category != PartCategories.PSU) return null
        val match = Regex("(\\d{3,4})\\s*W", RegexOption.IGNORE_CASE).find(name)
        return match?.groupValues?.get(1)?.toIntOrNull()
    }

    fun inferFormFactor(name: String, category: String): String? {
        if (category != PartCategories.MOTHERBOARD && category != PartCategories.CABINET) return null
        val u = name.uppercase()
        return when {
            "MATX" in u || "MICRO-ATX" in u || "MINI" in u -> "mATX"
            "ITX" in u -> "ITX"
            "ATX" in u -> "ATX"
            else -> null
        }
    }

    fun inferIntegratedGraphics(name: String, category: String): Boolean {
        if (category != PartCategories.CPU) return true
        val u = name.uppercase()
        if ("NO-IGPU" in u || "NO IGPU" in u) return false
        if (Regex("I[3579]-\\d{4,5}F\\b").containsMatchIn(u)) return false
        if ("RYZEN" in u && !("G" in u.substringAfterLast(" ") || "7600" in u || "7700" in u || "7800X3D" in u || "7900" in u || "7950" in u)) {
            return false
        }
        return true
    }
}
