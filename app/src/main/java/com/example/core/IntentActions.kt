package com.example.core

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.QuoteEntity
import java.io.File
import java.net.URLEncoder

object IntentActions {

    fun callShop(context: Context) {
        val intent = Intent(Intent.ACTION_DIAL).apply {
            data = Uri.parse("tel:${ShopBranding.PHONE_TEL}")
        }
        startSafely(context, intent, "No dialer app found. Call ${ShopBranding.PHONE_DISPLAY}")
    }

    fun openWhatsAppShop(context: Context, customMessage: String? = null) {
        val message = customMessage
            ?: "Namaste King Computer & Services, mujhe custom PC build quotation ke baare mein jaankari chahiye."
        val encoded = URLEncoder.encode(message, "UTF-8")
        val url = "https://wa.me/${ShopBranding.WHATSAPP_DIGITS}?text=$encoded"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startSafely(context, intent, "Could not open WhatsApp. Contact ${ShopBranding.PHONE_DISPLAY}")
    }

    fun shareQuoteOnWhatsApp(context: Context, quote: QuoteEntity) {
        val message = buildString {
            append("*${ShopBranding.BUSINESS_NAME}*\n")
            append("Quote: ${quote.quoteNumber}\n")
            append("Customer: ${quote.customerName}\n")
            append("Use: ${quote.useCase} | Option: ${quote.tierLabel}\n")
            append("Valid till: ${InrFormatter.formatDate(quote.validTillMillis)}\n")
            append("*Grand Total: Rs. ${InrFormatter.format(quote.grandTotalInr)}*")
            if (quote.gstEnabled) append(" (incl. ${quote.gstPercent}% GST)")
            append("\n\n${ShopBranding.FOOTER_THANKS}\n")
            append("Ph: ${ShopBranding.PHONE_DISPLAY} | ${ShopBranding.WEBSITE}")
        }
        val encoded = URLEncoder.encode(message, "UTF-8")
        val cleanMobile = InrFormatter.sanitizeIndianMobile(quote.customerMobile)
        val targetDigits = if (cleanMobile.length == 10) "91$cleanMobile" else ""
        val url = if (targetDigits.isNotEmpty()) {
            "https://wa.me/$targetDigits?text=$encoded"
        } else {
            "https://wa.me/?text=$encoded"
        }
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        startSafely(context, intent, "Could not open WhatsApp for sharing.")
    }

    fun sharePdf(context: Context, pdfFile: File, quoteNumber: String) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "PC Build Quote $quoteNumber - ${ShopBranding.SHORT_NAME}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(shareIntent, "Share Quote PDF $quoteNumber")
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(context, "Unable to share PDF: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun openPdf(context: Context, pdfFile: File) {
        try {
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                pdfFile
            )
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(viewIntent)
        } catch (e: ActivityNotFoundException) {
            sharePdf(context, pdfFile, pdfFile.nameWithoutExtension)
        } catch (e: Exception) {
            Toast.makeText(context, "PDF saved to Downloads.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startSafely(context: Context, intent: Intent, fallbackMsg: String) {
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(context, fallbackMsg, Toast.LENGTH_LONG).show()
        }
    }
}
