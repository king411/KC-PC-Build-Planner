package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object PartCategories {
    const val CPU = "CPU"
    const val MOTHERBOARD = "Motherboard"
    const val RAM = "RAM"
    const val SSD = "SSD"
    const val HDD = "HDD"
    const val GPU = "GPU"
    const val PSU = "PSU"
    const val CABINET = "Cabinet"
    const val COOLER = "Cooler"
    const val MONITOR = "Monitor"
    const val KEYBOARD_MOUSE = "Keyboard & Mouse"
    const val UPS = "UPS"
    const val WIFI = "Wi-Fi"
    const val WINDOWS = "Windows Licence"

    val ALL = listOf(
        CPU, MOTHERBOARD, RAM, SSD, HDD, GPU, PSU, CABINET, COOLER,
        MONITOR, KEYBOARD_MOUSE, UPS, WIFI, WINDOWS
    )

    fun normalize(raw: String): String {
        val trimmed = raw.trim()
        ALL.firstOrNull { it.equals(trimmed, ignoreCase = true) }?.let { return it }
        val lower = trimmed.lowercase()
        return when {
            lower.contains("processor") || lower == "cpu" -> CPU
            lower.contains("mobo") || lower.contains("mother") -> MOTHERBOARD
            lower.contains("ram") || lower.contains("memory") -> RAM
            lower.contains("ssd") || lower.contains("nvme") -> SSD
            lower.contains("hdd") || lower.contains("hard") -> HDD
            lower.contains("gpu") || lower.contains("graphic") || lower.contains("vga") -> GPU
            lower.contains("psu") || lower.contains("power") || lower.contains("smps") -> PSU
            lower.contains("cabinet") || lower.contains("case") || lower.contains("chassis") -> CABINET
            lower.contains("cool") || lower.contains("aio") -> COOLER
            lower.contains("monitor") || lower.contains("display") -> MONITOR
            lower.contains("key") || lower.contains("mouse") -> KEYBOARD_MOUSE
            lower.contains("ups") -> UPS
            lower.contains("wi-fi") || lower.contains("wifi") || lower.contains("wireless") -> WIFI
            lower.contains("win") || lower.contains("os") || lower.contains("licence") || lower.contains("license") -> WINDOWS
            else -> trimmed.ifBlank { CPU }
        }
    }
}

@Entity(tableName = "parts")
data class PartEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val brand: String,
    val priceInr: Int,
    val warranty: String,
    val inStock: Boolean = true,
    // Optional hardware compatibility specs (auto-inferred when blank during CSV import or quick add)
    val socket: String? = null,
    val ramType: String? = null,
    val wattage: Int? = null,
    val hasIntegratedGraphics: Boolean = true,
    val formFactor: String? = null,
    val gpuLengthMm: Int? = null,
    val maxGpuLengthMm: Int? = null,
) {
    /** Compact descriptor sent to Gemini so prompts stay fast and token-efficient. */
    fun toPromptLine(): String {
        val specs = mutableListOf<String>()
        if (!socket.isNullOrBlank()) specs.add("socket=$socket")
        if (!ramType.isNullOrBlank()) specs.add("ram=$ramType")
        if (wattage != null && wattage > 0) {
            if (category == PartCategories.PSU) specs.add("psu=${wattage}W")
            else if (category == PartCategories.GPU) specs.add("recPSU=${wattage}W")
        }
        if (category == PartCategories.CPU && !hasIntegratedGraphics) specs.add("no-iGPU")
        if (!formFactor.isNullOrBlank()) specs.add(formFactor)
        if (gpuLengthMm != null && gpuLengthMm > 0) specs.add("len=${gpuLengthMm}mm")
        if (maxGpuLengthMm != null && maxGpuLengthMm > 0) specs.add("maxGPU=${maxGpuLengthMm}mm")
        val specStr = if (specs.isNotEmpty()) " [${specs.joinToString(",")}]" else ""
        return "$category | $name | $brand | Rs.$priceInr$specStr"
    }
}
