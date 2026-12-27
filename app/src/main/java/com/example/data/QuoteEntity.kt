package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import org.json.JSONObject

data class QuoteLineItem(
    val partId: Long,
    val name: String,
    val category: String,
    val brand: String,
    val warranty: String,
    val quantity: Int,
    val unitPriceInr: Int,
    val reasonHinglish: String,
) {
    val lineTotalInr: Int get() = unitPriceInr * quantity

    fun toJson(): JSONObject = JSONObject().apply {
        put("partId", partId)
        put("name", name)
        put("category", category)
        put("brand", brand)
        put("warranty", warranty)
        put("quantity", quantity)
        put("unitPriceInr", unitPriceInr)
        put("reasonHinglish", reasonHinglish)
    }

    companion object {
        fun fromJson(obj: JSONObject): QuoteLineItem = QuoteLineItem(
            partId = obj.optLong("partId", 0L),
            name = obj.optString("name", ""),
            category = obj.optString("category", ""),
            brand = obj.optString("brand", ""),
            warranty = obj.optString("warranty", "1 Year"),
            quantity = obj.optInt("quantity", 1).coerceAtLeast(1),
            unitPriceInr = obj.optInt("unitPriceInr", 0),
            reasonHinglish = obj.optString("reasonHinglish", ""),
        )

        fun listToJson(items: List<QuoteLineItem>): String {
            val arr = JSONArray()
            items.forEach { arr.put(it.toJson()) }
            return arr.toString()
        }

        fun listFromJson(raw: String): List<QuoteLineItem> {
            return try {
                val arr = JSONArray(raw)
                (0 until arr.length()).mapNotNull { idx ->
                    arr.optJSONObject(idx)?.let { fromJson(it) }
                }
            } catch (_: Exception) {
                emptyList()
            }
        }
    }
}

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val quoteNumber: String,
    val createdAtMillis: Long,
    val validTillMillis: Long,
    val customerName: String,
    val customerMobile: String,
    val useCase: String,
    val customUseNote: String,
    val budgetInr: Int,
    val preferredBrand: String,
    val tierLabel: String,
    val itemsJson: String,
    val compatibilityOk: Boolean,
    val compatibilitySummary: String,
    val subtotalInr: Int,
    val assemblyChargeInr: Int,
    val gstEnabled: Boolean,
    val gstPercent: Int,
    val gstAmountInr: Int,
    val grandTotalInr: Int,
    val termsSnapshot: String,
    val buildNote: String,
) {
    fun parsedItems(): List<QuoteLineItem> = QuoteLineItem.listFromJson(itemsJson)
}
