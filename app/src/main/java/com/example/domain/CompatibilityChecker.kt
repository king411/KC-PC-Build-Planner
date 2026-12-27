package com.example.domain

import com.example.data.PartCategories
import com.example.data.PartEntity
import com.example.data.QuoteLineItem
import com.example.data.RateListCsvManager

data class CompatibilityCheck(
    val title: String,
    val passed: Boolean,
    val detail: String,
)

data class CompatibilityReport(
    val isCompatible: Boolean,
    val checks: List<CompatibilityCheck>,
    val warnings: List<String>,
) {
    val summaryText: String
        get() = if (isCompatible) {
            "All checked parts are compatible"
        } else {
            warnings.joinToString(" • ")
        }
}

object CompatibilityChecker {
    fun check(items: List<QuoteLineItem>, catalogById: Map<Long, PartEntity>): CompatibilityReport {
        val checks = mutableListOf<CompatibilityCheck>()
        val warnings = mutableListOf<String>()

        fun findPart(category: String): PartEntity? {
            val line = items.firstOrNull { it.category.equals(category, ignoreCase = true) } ?: return null
            return catalogById[line.partId]
        }

        val cpu = findPart(PartCategories.CPU)
        val mobo = findPart(PartCategories.MOTHERBOARD)
        val ram = findPart(PartCategories.RAM)
        val gpu = findPart(PartCategories.GPU)
        val psu = findPart(PartCategories.PSU)
        val cabinet = findPart(PartCategories.CABINET)

        // 1. CPU Socket vs Motherboard Socket
        val cpuSocket = cpu?.socket ?: cpu?.name?.let { RateListCsvManager.inferSocket(it) }
        val moboSocket = mobo?.socket ?: mobo?.name?.let { RateListCsvManager.inferSocket(it) }
        if (cpu != null && mobo != null) {
            if (!cpuSocket.isNullOrBlank() && !moboSocket.isNullOrBlank()) {
                val ok = cpuSocket.equals(moboSocket, ignoreCase = true)
                val detail = if (ok) {
                    "CPU ($cpuSocket) matches Motherboard ($moboSocket)"
                } else {
                    "Socket mismatch: CPU is $cpuSocket but Motherboard is $moboSocket"
                }
                checks.add(CompatibilityCheck("CPU Socket", ok, detail))
                if (!ok) warnings.add(detail)
            } else {
                checks.add(CompatibilityCheck("CPU Socket", true, "Verify socket manually before assembly"))
            }
        }

        // 2. RAM Type vs Motherboard RAM Type
        val moboRamType = mobo?.ramType ?: mobo?.name?.let { RateListCsvManager.inferRamType(it, PartCategories.MOTHERBOARD) }
        val ramType = ram?.ramType ?: ram?.name?.let { RateListCsvManager.inferRamType(it, PartCategories.RAM) }
        if (mobo != null && ram != null) {
            if (!moboRamType.isNullOrBlank() && !ramType.isNullOrBlank()) {
                val ok = moboRamType.equals(ramType, ignoreCase = true)
                val detail = if (ok) {
                    "RAM ($ramType) matches Motherboard ($moboRamType)"
                } else {
                    "RAM mismatch: Motherboard supports $moboRamType but RAM is $ramType"
                }
                checks.add(CompatibilityCheck("RAM Type", ok, detail))
                if (!ok) warnings.add(detail)
            }
        }

        // 3. PSU Wattage vs GPU recommended wattage
        val psuWatts = psu?.wattage ?: psu?.name?.let { RateListCsvManager.inferWattage(it, PartCategories.PSU) }
        val requiredWatts = gpu?.wattage ?: 300
        if (psu != null) {
            if (psuWatts != null && psuWatts > 0) {
                val ok = psuWatts >= requiredWatts
                val detail = if (ok) {
                    "${psuWatts}W PSU is sufficient (${requiredWatts}W recommended)"
                } else {
                    "Low PSU wattage: ${psuWatts}W selected, but GPU needs ${requiredWatts}W+"
                }
                checks.add(CompatibilityCheck("PSU Wattage", ok, detail))
                if (!ok) warnings.add(detail)
            }
        }

        // 4. GPU length vs Cabinet max GPU length
        if (gpu != null && cabinet != null) {
            val gpuLen = gpu.gpuLengthMm
            val maxLen = cabinet.maxGpuLengthMm
            if (gpuLen != null && maxLen != null && gpuLen > 0 && maxLen > 0) {
                val ok = gpuLen <= maxLen
                val detail = if (ok) {
                    "GPU (${gpuLen}mm) fits Cabinet (max ${maxLen}mm)"
                } else {
                    "GPU too long: ${gpuLen}mm exceeds Cabinet limit (${maxLen}mm)"
                }
                checks.add(CompatibilityCheck("GPU Clearance", ok, detail))
                if (!ok) warnings.add(detail)
            }
        }

        // 5. Motherboard form factor vs Cabinet size
        val moboForm = mobo?.formFactor ?: mobo?.name?.let { RateListCsvManager.inferFormFactor(it, PartCategories.MOTHERBOARD) }
        val cabForm = cabinet?.formFactor ?: cabinet?.name?.let { RateListCsvManager.inferFormFactor(it, PartCategories.CABINET) }
        if (mobo != null && cabinet != null && !moboForm.isNullOrBlank() && !cabForm.isNullOrBlank()) {
            val ok = !(moboForm.equals("ATX", ignoreCase = true) &&
                (cabForm.equals("mATX", ignoreCase = true) || cabForm.equals("ITX", ignoreCase = true)))
            val detail = if (ok) {
                "$moboForm motherboard fits $cabForm cabinet"
            } else {
                "Cabinet too small: ATX motherboard won't fit $cabForm cabinet"
            }
            checks.add(CompatibilityCheck("Cabinet Fit", ok, detail))
            if (!ok) warnings.add(detail)
        }

        // 6. Display output check (CPU without integrated graphics needs a GPU)
        if (cpu != null && gpu == null) {
            val hasIgpu = cpu.hasIntegratedGraphics
            val detail = if (hasIgpu) {
                "CPU includes integrated graphics for display"
            } else {
                "No display output: ${cpu.name} has no iGPU, add a graphics card"
            }
            checks.add(CompatibilityCheck("Display Output", hasIgpu, detail))
            if (!hasIgpu) warnings.add(detail)
        }

        return CompatibilityReport(
            isCompatible = warnings.isEmpty(),
            checks = checks,
            warnings = warnings,
        )
    }
}
