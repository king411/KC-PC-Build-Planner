package com.example.domain

import android.util.Log
import com.example.data.PartCategories
import com.example.data.PartEntity
import com.example.data.QuoteLineItem
import com.example.data.ShopSettings
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import kotlin.math.roundToInt

private const val TAG = "GeminiBuildPlanner"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class CustomerBuildRequest(
    val customerName: String,
    val customerMobile: String,
    val useCase: String,
    val customUseNote: String,
    val budgetInr: Int,
    val preferredBrand: String, // "Any", "Intel", "AMD"
    val needMonitor: Boolean,
    val needKeyboardMouse: Boolean,
    val needUps: Boolean,
    val needWifi: Boolean,
    val needWindows: Boolean,
)

data class PlannedBuildOption(
    val tier: String, // "Value", "Recommended", "Performance"
    val summaryHinglish: String,
    val items: List<QuoteLineItem>,
    val unmatchedItems: List<String>,
    val compatibility: CompatibilityReport,
    val subtotalInr: Int,
    val assemblyChargeInr: Int,
    val gstEnabled: Boolean,
    val gstPercent: Int,
    val gstAmountInr: Int,
    val grandTotalInr: Int,
)

class GeminiBuildPlanner {

    private val buildResponseSchema = Schema.obj(
        properties = mapOf(
            "options" to Schema.array(
                description = "Exactly 3 PC build tiers: Value, Recommended, Performance",
                items = Schema.obj(
                    properties = mapOf(
                        "tier" to Schema.enumeration(
                            values = listOf("Value", "Recommended", "Performance"),
                            description = "Build tier name"
                        ),
                        "summary" to Schema.string(
                            description = "Short 1-line Hinglish explanation of why this tier is great for the customer"
                        ),
                        "items" to Schema.array(
                            description = "List of parts chosen EXACTLY by name from the shop rate list",
                            items = Schema.obj(
                                properties = mapOf(
                                    "item" to Schema.string(description = "Exact part name from the provided rate list"),
                                    "category" to Schema.string(description = "Category from the provided rate list"),
                                    "reason" to Schema.string(description = "One-line simple Hinglish reason for picking this part"),
                                    "quantity" to Schema.integer(description = "Quantity (usually 1, or 2 for dual monitors in Trading)")
                                )
                            )
                        )
                    )
                )
            )
        )
    )

    private fun buildGenerationConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = buildResponseSchema
        maxOutputTokens = 8192
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val systemPrompt = content {
        text(
            "You are an expert PC builder for King Computer & Services, Delhi. " +
                "STRICT RULES:\n" +
                "1. Pick items ONLY by their EXACT name from the SHOP RATE LIST provided in the user prompt. NEVER invent or substitute parts not in the list.\n" +
                "2. Always produce EXACTLY 3 tiers: Value (budget-saving, ~80-90% of target budget), Recommended (best balance, right around target budget), Performance (maximum speed/graphics, up to ~108% of target budget).\n" +
                "3. Always include CPU, Motherboard, RAM, SSD, PSU, Cabinet, and Cooler (use 'Stock / Basic Air Cooler' when a stock cooler is sufficient). Include HDD if useful for storage-heavy use or higher budgets. Include GPU if needed for Gaming, Video Editing, or when the chosen CPU has 'no-iGPU'.\n" +
                "4. STRICT COMPATIBILITY:\n" +
                "   - CPU socket MUST equal Motherboard socket (LGA1700=LGA1700, AM4=AM4, AM5=AM5).\n" +
                "   - RAM type MUST equal Motherboard RAM type (DDR4=DDR4, DDR5=DDR5).\n" +
                "   - PSU wattage MUST be >= GPU recPSU wattage.\n" +
                "   - GPU len(mm) MUST be <= Cabinet maxGPU(mm).\n" +
                "   - ATX Motherboard requires ATX Cabinet (never mATX cabinet).\n" +
                "   - If CPU is marked no-iGPU, you MUST include a GPU.\n" +
                "5. Keep each item's 'reason' to one crisp, helpful line in simple Hinglish (Roman script).\n" +
                "6. Respect the customer's preferred brand (Intel / AMD) if specified and compatible stock exists, and include requested extras (Monitor, Keyboard & Mouse, UPS, Wi-Fi, Windows Licence) when requested.\n" +
                "7. For Trading (multi-monitor), include 2 monitors if monitor is requested, or note dual-display GPU support."
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildGenerationConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt,
        )
    }

    private val fallbackModel: GenerativeModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildGenerationConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt,
        )
    }

    private fun isTransientFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun runWithFallback(prompt: String): String {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { streamFromModel(primaryModel, prompt) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; trying fallback", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; trying fallback", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { streamFromModel(fallbackModel, prompt) }
    }

    private suspend fun streamFromModel(model: GenerativeModel, prompt: String): String {
        val buffer = StringBuilder()
        model.generateContentStream(prompt).collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                buffer.append(delta)
            }
        }
        return buffer.toString()
    }

    suspend fun generatePlans(
        request: CustomerBuildRequest,
        inStockParts: List<PartEntity>,
        settings: ShopSettings,
    ): List<PlannedBuildOption> {
        require(inStockParts.isNotEmpty()) {
            "No in-stock parts found in shop rate list. Please add stock in Admin."
        }

        val prompt = buildUserPrompt(request, inStockParts, settings)
        val rawJson = runWithFallback(prompt)
        if (rawJson.isBlank()) {
            throw IllegalStateException("AI returned an empty response. Please try again.")
        }

        return parseAndPriceOptions(rawJson, inStockParts, settings)
    }

    private fun buildUserPrompt(
        request: CustomerBuildRequest,
        inStockParts: List<PartEntity>,
        settings: ShopSettings,
    ): String {
        val extras = buildList {
            if (request.needMonitor) add("Monitor")
            if (request.needKeyboardMouse) add("Keyboard & Mouse")
            if (request.needUps) add("UPS")
            if (request.needWifi) add("Wi-Fi")
            if (request.needWindows) add("Windows Licence")
        }
        val gstNote = if (settings.gstEnabled) {
            "Note: Shop adds Rs.${settings.assemblyChargeInr} assembly + ${settings.gstPercent}% GST on top of parts subtotal."
        } else {
            "Note: Shop adds Rs.${settings.assemblyChargeInr} assembly charge (GST is currently OFF)."
        }

        val catalogText = inStockParts.joinToString("\n") { it.toPromptLine() }

        return buildString {
            appendLine("CUSTOMER REQUIREMENT:")
            appendLine("- Use Case: ${request.useCase}${if (request.customUseNote.isNotBlank()) " (${request.customUseNote})" else ""}")
            appendLine("- Target Grand Total Budget: Rs. ${request.budgetInr}")
            appendLine("- Preferred CPU Brand: ${request.preferredBrand}")
            appendLine("- Extras Requested: ${if (extras.isEmpty()) "None (Tower only)" else extras.joinToString(", ")}")
            appendLine("- $gstNote")
            appendLine()
            appendLine("SHOP RATE LIST (USE EXACT ITEM NAMES ONLY):")
            appendLine(catalogText)
        }
    }

    private fun parseAndPriceOptions(
        rawJson: String,
        inStockParts: List<PartEntity>,
        settings: ShopSettings,
    ): List<PlannedBuildOption> {
        val root = JSONObject(rawJson)
        val optionsArr = root.getJSONArray("options")

        val byId = inStockParts.associateBy { it.id }
        val byExactLower = inStockParts.associateBy { it.name.trim().lowercase() }
        val byNormalized = inStockParts.associateBy { normalizeName(it.name) }

        val parsed = mutableListOf<PlannedBuildOption>()
        for (i in 0 until optionsArr.length()) {
            val optObj = optionsArr.optJSONObject(i) ?: continue
            val tier = optObj.optString("tier", "Recommended")
            val summary = optObj.optString("summary", "")
            val itemsArr = optObj.optJSONArray("items") ?: continue

            val matchedItems = mutableListOf<QuoteLineItem>()
            val unmatched = mutableListOf<String>()

            for (j in 0 until itemsArr.length()) {
                val itemObj = itemsArr.optJSONObject(j) ?: continue
                val rawName = itemObj.optString("item", "").trim()
                val rawCat = PartCategories.normalize(itemObj.optString("category", ""))
                val reason = itemObj.optString("reason", "").trim()
                val qty = itemObj.optInt("quantity", 1).coerceIn(1, 4)

                // Strictly ground every line item to an in-stock shop rate list record
                val match = byExactLower[rawName.lowercase()]
                    ?: byNormalized[normalizeName(rawName)]
                    ?: inStockParts.firstOrNull { p ->
                        p.category.equals(rawCat, ignoreCase = true) &&
                            (p.name.contains(rawName, ignoreCase = true) ||
                                rawName.contains(p.name, ignoreCase = true))
                    }

                if (match != null) {
                    matchedItems.add(
                        QuoteLineItem(
                            partId = match.id,
                            name = match.name,
                            category = match.category,
                            brand = match.brand,
                            warranty = match.warranty,
                            quantity = qty,
                            unitPriceInr = match.priceInr, // Always shop price!
                            reasonHinglish = reason.ifBlank { "Shop rate list ka best option" },
                        )
                    )
                } else if (rawName.isNotBlank()) {
                    unmatched.add(rawName)
                }
            }

            if (matchedItems.isEmpty()) continue

            // Sort items in natural PC build order
            val orderIndex = PartCategories.ALL.withIndex().associate { it.value to it.index }
            val sortedItems = matchedItems.sortedBy { orderIndex[it.category] ?: 99 }

            val compatibility = CompatibilityChecker.check(sortedItems, byId)
            val subtotal = sortedItems.sumOf { it.lineTotalInr }
            val assembly = settings.assemblyChargeInr.coerceAtLeast(0)
            val taxable = subtotal + assembly
            val gstAmount = if (settings.gstEnabled) {
                (taxable * settings.gstPercent / 100.0).roundToInt()
            } else {
                0
            }
            val grandTotal = taxable + gstAmount

            parsed.add(
                PlannedBuildOption(
                    tier = tier,
                    summaryHinglish = summary,
                    items = sortedItems,
                    unmatchedItems = unmatched,
                    compatibility = compatibility,
                    subtotalInr = subtotal,
                    assemblyChargeInr = assembly,
                    gstEnabled = settings.gstEnabled,
                    gstPercent = settings.gstPercent,
                    gstAmountInr = gstAmount,
                    grandTotalInr = grandTotal,
                )
            )
        }

        if (parsed.isEmpty()) {
            throw IllegalStateException("AI could not match parts from your shop rate list. Please retry.")
        }

        val tierOrder = mapOf("Value" to 0, "Recommended" to 1, "Performance" to 2)
        return parsed.sortedBy { tierOrder[it.tier] ?: 9 }
    }

    private fun normalizeName(input: String): String {
        return input.lowercase().replace(Regex("[^a-z0-9]"), "")
    }
}
