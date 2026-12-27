package com.example.domain

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.R
import com.example.core.InrFormatter
import com.example.core.ShopBranding
import com.example.data.QuoteEntity
import java.io.File
import java.io.FileOutputStream

object QuotePdfGenerator {
    private const val PAGE_WIDTH = 595 // A4 width in pt (72 dpi)
    private const val PAGE_HEIGHT = 842 // A4 height in pt (72 dpi)
    private const val MARGIN = 32f

    private val NAVY = Color.parseColor("#0A1E3F")
    private val BRIGHT_BLUE = Color.parseColor("#1D74F5")
    private val ROW_ALT = Color.parseColor("#F2F6FC")
    private val BOX_BG = Color.parseColor("#F6F9FE")
    private val BORDER = Color.parseColor("#CBD6E6")
    private val TEXT_DARK = Color.parseColor("#0E1E36")
    private val TEXT_MUTED = Color.parseColor("#4F627E")
    private val GREEN_OK = Color.parseColor("#128A4E")
    private val AMBER_WARN = Color.parseColor("#B86B00")

    fun generateAndSave(context: Context, quote: QuoteEntity): Pair<File, Boolean> {
        val cacheDir = File(context.cacheDir, "quotes").apply { mkdirs() }
        val fileName = "${quote.quoteNumber}.pdf"
        val cacheFile = File(cacheDir, fileName)

        val pdf = PdfDocument()
        val logoBitmap = loadLogoBitmap(context)
        val items = quote.parsedItems()

        try {
            var pageNumber = 1
            var itemIndex = 0
            var isFirstPage = true

            while (isFirstPage || itemIndex < items.size) {
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                val page = pdf.startPage(pageInfo)
                val canvas = page.canvas

                var y = if (isFirstPage) {
                    drawFullHeader(canvas, logoBitmap, quote)
                } else {
                    drawCompactHeader(canvas, quote, pageNumber)
                }

                // Draw table header
                y = drawTableHeader(canvas, y)

                val footerReserve = 200f
                val bottomLimit = PAGE_HEIGHT - MARGIN - footerReserve
                var drawTotalsOnThisPage = false

                while (itemIndex < items.size) {
                    val item = items[itemIndex]
                    val nameLines = wrapText(item.name, 200f, textPaint(9f, TEXT_DARK, false))
                    val rowHeight = maxOf(22f, nameLines.size * 11f + 9f)

                    if (y + rowHeight > bottomLimit) {
                        break
                    }

                    drawTableRow(
                        canvas = canvas,
                        y = y,
                        rowHeight = rowHeight,
                        sNo = itemIndex + 1,
                        nameLines = nameLines,
                        warranty = item.warranty,
                        qty = item.quantity,
                        rate = item.unitPriceInr,
                        amount = item.lineTotalInr,
                        alternate = itemIndex % 2 == 1,
                    )
                    y += rowHeight
                    itemIndex++
                }

                if (itemIndex >= items.size) {
                    if (y + 135f > PAGE_HEIGHT - MARGIN - 65f) {
                        // Totals wouldn't fit comfortably; push to next page cleanly
                        drawPageFooter(canvas, pageNumber, isFinal = false)
                        pdf.finishPage(page)
                        pageNumber++
                        isFirstPage = false
                        val totalsPageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
                        val totalsPage = pdf.startPage(totalsPageInfo)
                        val ty = drawCompactHeader(totalsPage.canvas, quote, pageNumber)
                        drawTotalsAndTerms(totalsPage.canvas, ty + 8f, quote)
                        drawPageFooter(totalsPage.canvas, pageNumber, isFinal = true)
                        pdf.finishPage(totalsPage)
                        break
                    } else {
                        drawTotalsOnThisPage = true
                    }
                }

                if (drawTotalsOnThisPage) {
                    drawTotalsAndTerms(canvas, y + 10f, quote)
                }

                drawPageFooter(canvas, pageNumber, isFinal = drawTotalsOnThisPage)
                pdf.finishPage(page)

                if (drawTotalsOnThisPage) break
                pageNumber++
                isFirstPage = false
            }

            FileOutputStream(cacheFile).use { out ->
                pdf.writeTo(out)
            }
        } finally {
            pdf.close()
            logoBitmap?.recycle()
        }

        val savedToDownloads = copyToDownloads(context, cacheFile, fileName)
        return cacheFile to savedToDownloads
    }

    private fun loadLogoBitmap(context: Context): Bitmap? {
        return try {
            val raw = BitmapFactory.decodeResource(context.resources, R.drawable.img_king_logo)
            raw?.let { Bitmap.createScaledBitmap(it, 128, 128, true) }
        } catch (_: Exception) {
            null
        }
    }

    private fun drawFullHeader(canvas: Canvas, logo: Bitmap?, quote: QuoteEntity): Float {
        // Deep Navy header banner
        val bannerRect = RectF(0f, 0f, PAGE_WIDTH.toFloat(), 112f)
        canvas.drawRect(bannerRect, Paint().apply { color = NAVY })

        // Bright Blue accent strip
        canvas.drawRect(0f, 112f, PAGE_WIDTH.toFloat(), 116f, Paint().apply { color = BRIGHT_BLUE })

        // Logo
        var textStartX = MARGIN
        if (logo != null) {
            val dest = Rect(MARGIN.toInt(), 20, (MARGIN + 72).toInt(), 92)
            canvas.drawBitmap(logo, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
            textStartX = MARGIN + 84f
        }

        // Business branding
        canvas.drawText(
            ShopBranding.BUSINESS_NAME,
            textStartX,
            39f,
            textPaint(16.5f, Color.WHITE, true)
        )
        canvas.drawText(
            "${ShopBranding.APP_TITLE}  •  ${ShopBranding.SINCE}",
            textStartX,
            55f,
            textPaint(9.5f, Color.parseColor("#8BC2FF"), true)
        )
        canvas.drawText(
            ShopBranding.ADDRESS,
            textStartX,
            71f,
            textPaint(8.8f, Color.parseColor("#DCE7F7"), false)
        )
        canvas.drawText(
            "Ph / WhatsApp: ${ShopBranding.PHONE_DISPLAY}  |  ${ShopBranding.WEBSITE}",
            textStartX,
            84f,
            textPaint(8.8f, Color.parseColor("#DCE7F7"), false)
        )
        canvas.drawText(
            "GSTIN: ${ShopBranding.GSTIN}",
            textStartX,
            97f,
            textPaint(8.8f, Color.WHITE, true)
        )

        // Right badge: QUOTATION
        val rightX = PAGE_WIDTH - MARGIN
        val badgePaint = textPaint(11f, Color.WHITE, true).apply { textAlign = Paint.Align.RIGHT }
        canvas.drawText("QUOTATION", rightX, 39f, badgePaint)
        canvas.drawText(
            quote.quoteNumber,
            rightX,
            57f,
            textPaint(13f, Color.parseColor("#6BB4FF"), true).apply { textAlign = Paint.Align.RIGHT }
        )

        // Customer & Quote metadata box
        val boxTop = 130f
        val boxBottom = 210f
        val boxRect = RectF(MARGIN, boxTop, PAGE_WIDTH - MARGIN, boxBottom)
        canvas.drawRoundRect(boxRect, 6f, 6f, Paint().apply { color = BOX_BG })
        canvas.drawRoundRect(
            boxRect, 6f, 6f,
            Paint().apply {
                color = BORDER
                style = Paint.Style.STROKE
                strokeWidth = 0.8f
            }
        )

        val col1 = MARGIN + 12f
        val col2 = PAGE_WIDTH / 2f + 10f

        canvas.drawText("CUSTOMER DETAILS", col1, boxTop + 16f, textPaint(7.8f, BRIGHT_BLUE, true))
        canvas.drawText("Name: ${quote.customerName}", col1, boxTop + 31f, textPaint(9.5f, TEXT_DARK, true))
        canvas.drawText("Mobile: ${quote.customerMobile.ifBlank { "-" }}", col1, boxTop + 45f, textPaint(9f, TEXT_DARK, false))
        val useText = if (quote.customUseNote.isNotBlank()) "${quote.useCase} (${quote.customUseNote})" else quote.useCase
        canvas.drawText("Use: ${useText.take(44)}", col1, boxTop + 59f, textPaint(8.8f, TEXT_MUTED, false))
        canvas.drawText(
            "Target Budget: Rs. ${InrFormatter.format(quote.budgetInr)}  |  Option: ${quote.tierLabel}",
            col1,
            boxTop + 72f,
            textPaint(8.8f, TEXT_MUTED, false)
        )

        canvas.drawText("QUOTE INFO", col2, boxTop + 16f, textPaint(7.8f, BRIGHT_BLUE, true))
        canvas.drawText("Quote No: ${quote.quoteNumber}", col2, boxTop + 31f, textPaint(9.5f, TEXT_DARK, true))
        canvas.drawText("Date: ${InrFormatter.formatDate(quote.createdAtMillis)}", col2, boxTop + 45f, textPaint(9f, TEXT_DARK, false))
        canvas.drawText("Valid Till: ${InrFormatter.formatDate(quote.validTillMillis)}", col2, boxTop + 59f, textPaint(9f, TEXT_DARK, false))
        val statusColor = if (quote.compatibilityOk) GREEN_OK else AMBER_WARN
        val statusText = if (quote.compatibilityOk) "Compatibility: VERIFIED OK" else "Compatibility: CHECK NOTES"
        canvas.drawText(statusText, col2, boxTop + 72f, textPaint(8.8f, statusColor, true))

        return boxBottom + 14f
    }

    private fun drawCompactHeader(canvas: Canvas, quote: QuoteEntity, pageNum: Int): Float {
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 44f, Paint().apply { color = NAVY })
        canvas.drawText(
            "${ShopBranding.BUSINESS_NAME}  —  Quote ${quote.quoteNumber}",
            MARGIN,
            27f,
            textPaint(10.5f, Color.WHITE, true)
        )
        canvas.drawText(
            "Page $pageNum",
            PAGE_WIDTH - MARGIN,
            27f,
            textPaint(9.5f, Color.parseColor("#8BC2FF"), false).apply { textAlign = Paint.Align.RIGHT }
        )
        return 58f
    }

    private fun drawTableHeader(canvas: Canvas, y: Float): Float {
        val height = 24f
        val rect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + height)
        canvas.drawRect(rect, Paint().apply { color = NAVY })

        val pLeft = textPaint(8.8f, Color.WHITE, true)
        val pRight = textPaint(8.8f, Color.WHITE, true).apply { textAlign = Paint.Align.RIGHT }
        val textY = y + 15.5f

        canvas.drawText("S.No", MARGIN + 6f, textY, pLeft)
        canvas.drawText("Item", MARGIN + 38f, textY, pLeft)
        canvas.drawText("Warranty", MARGIN + 272f, textY, pLeft)
        canvas.drawText("Qty", MARGIN + 365f, textY, pRight)
        canvas.drawText("Rate (Rs.)", MARGIN + 445f, textY, pRight)
        canvas.drawText("Amount (Rs.)", PAGE_WIDTH - MARGIN - 8f, textY, pRight)

        return y + height
    }

    private fun drawTableRow(
        canvas: Canvas,
        y: Float,
        rowHeight: Float,
        sNo: Int,
        nameLines: List<String>,
        warranty: String,
        qty: Int,
        rate: Int,
        amount: Int,
        alternate: Boolean,
    ) {
        if (alternate) {
            canvas.drawRect(
                MARGIN,
                y,
                PAGE_WIDTH - MARGIN,
                y + rowHeight,
                Paint().apply { color = ROW_ALT }
            )
        }
        canvas.drawLine(
            MARGIN,
            y + rowHeight,
            PAGE_WIDTH - MARGIN,
            y + rowHeight,
            Paint().apply {
                color = BORDER
                strokeWidth = 0.5f
            }
        )

        val pLeft = textPaint(8.8f, TEXT_DARK, false)
        val pRight = textPaint(8.8f, TEXT_DARK, false).apply { textAlign = Paint.Align.RIGHT }
        val pAmt = textPaint(8.8f, TEXT_DARK, true).apply { textAlign = Paint.Align.RIGHT }

        val firstLineY = y + 14f
        canvas.drawText(sNo.toString(), MARGIN + 8f, firstLineY, pLeft)
        nameLines.forEachIndexed { idx, line ->
            canvas.drawText(line, MARGIN + 38f, firstLineY + idx * 11f, pLeft)
        }
        canvas.drawText(warranty.take(14), MARGIN + 272f, firstLineY, textPaint(8.3f, TEXT_MUTED, false))
        canvas.drawText(qty.toString(), MARGIN + 365f, firstLineY, pRight)
        canvas.drawText(InrFormatter.format(rate), MARGIN + 445f, firstLineY, pRight)
        canvas.drawText(InrFormatter.format(amount), PAGE_WIDTH - MARGIN - 8f, firstLineY, pAmt)
    }

    private fun drawTotalsAndTerms(canvas: Canvas, startY: Float, quote: QuoteEntity) {
        val leftX = MARGIN
        val rightEdge = PAGE_WIDTH - MARGIN
        val totalsBoxLeft = PAGE_WIDTH - MARGIN - 220f
        var y = startY

        // Amount in words box on the left
        val wordsWidth = totalsBoxLeft - leftX - 14f
        val wordsLines = wrapText(
            InrFormatter.toWords(quote.grandTotalInr),
            wordsWidth - 16f,
            textPaint(8.6f, TEXT_DARK, true)
        )
        val wordsBoxHeight = maxOf(54f, wordsLines.size * 12f + 26f)
        val wordsRect = RectF(leftX, y, leftX + wordsWidth, y + wordsBoxHeight)
        canvas.drawRoundRect(wordsRect, 5f, 5f, Paint().apply { color = BOX_BG })
        canvas.drawRoundRect(
            wordsRect, 5f, 5f,
            Paint().apply {
                color = BORDER
                style = Paint.Style.STROKE
                strokeWidth = 0.7f
            }
        )
        canvas.drawText("AMOUNT IN WORDS", leftX + 8f, y + 14f, textPaint(7.4f, BRIGHT_BLUE, true))
        wordsLines.forEachIndexed { idx, line ->
            canvas.drawText(line, leftX + 8f, y + 29f + idx * 12f, textPaint(8.6f, TEXT_DARK, true))
        }

        // Totals breakdown on the right
        fun drawTotalLine(label: String, value: String, rowY: Float, bold: Boolean = false, color: Int = TEXT_DARK) {
            canvas.drawText(label, totalsBoxLeft + 6f, rowY, textPaint(9.2f, if (bold) color else TEXT_MUTED, bold))
            canvas.drawText(
                value,
                rightEdge - 8f,
                rowY,
                textPaint(9.2f, color, bold).apply { textAlign = Paint.Align.RIGHT }
            )
        }

        drawTotalLine("Subtotal", "Rs. ${InrFormatter.format(quote.subtotalInr)}", y + 14f)
        drawTotalLine("Assembly Charge", "Rs. ${InrFormatter.format(quote.assemblyChargeInr)}", y + 30f)
        if (quote.gstEnabled) {
            drawTotalLine("GST (${quote.gstPercent}%)", "Rs. ${InrFormatter.format(quote.gstAmountInr)}", y + 46f)
        } else {
            drawTotalLine("GST", "Off / Not Applied", y + 46f)
        }

        val grandRect = RectF(totalsBoxLeft, y + 56f, rightEdge, y + 82f)
        canvas.drawRoundRect(grandRect, 4f, 4f, Paint().apply { color = NAVY })
        canvas.drawText("GRAND TOTAL", totalsBoxLeft + 8f, y + 73f, textPaint(9.8f, Color.WHITE, true))
        canvas.drawText(
            "Rs. ${InrFormatter.format(quote.grandTotalInr)}",
            rightEdge - 8f,
            y + 73f,
            textPaint(11f, Color.WHITE, true).apply { textAlign = Paint.Align.RIGHT }
        )

        y += maxOf(wordsBoxHeight, 88f) + 14f

        // Compatibility note if any warning
        if (!quote.compatibilityOk && quote.compatibilitySummary.isNotBlank()) {
            val warnLines = wrapText("Note: ${quote.compatibilitySummary}", PAGE_WIDTH - MARGIN * 2 - 16f, textPaint(8f, AMBER_WARN, true))
            val warnH = warnLines.size * 11f + 12f
            canvas.drawRoundRect(
                RectF(MARGIN, y, rightEdge, y + warnH),
                4f, 4f,
                Paint().apply { color = Color.parseColor("#FFF4DF") }
            )
            warnLines.forEachIndexed { idx, line ->
                canvas.drawText(line, MARGIN + 8f, y + 13f + idx * 11f, textPaint(8f, AMBER_WARN, true))
            }
            y += warnH + 10f
        }

        // Terms & Conditions
        canvas.drawText("TERMS & CONDITIONS", MARGIN, y + 10f, textPaint(8f, NAVY, true))
        val termPaint = textPaint(7.8f, TEXT_MUTED, false)
        var termY = y + 23f
        quote.termsSnapshot.lines().filter { it.isNotBlank() }.take(6).forEach { rawLine ->
            val wrapped = wrapText(rawLine.trim(), PAGE_WIDTH - MARGIN * 2, termPaint)
            wrapped.forEach { wLine ->
                if (termY < PAGE_HEIGHT - 62f) {
                    canvas.drawText(wLine, MARGIN, termY, termPaint)
                    termY += 10.5f
                }
            }
        }
    }

    private fun drawPageFooter(canvas: Canvas, pageNum: Int, isFinal: Boolean) {
        val footerTop = PAGE_HEIGHT - 50f
        canvas.drawLine(MARGIN, footerTop, PAGE_WIDTH - MARGIN, footerTop, Paint().apply { color = BRIGHT_BLUE; strokeWidth = 1.2f })
        if (isFinal) {
            canvas.drawText(
                ShopBranding.FOOTER_THANKS,
                PAGE_WIDTH / 2f,
                footerTop + 16f,
                textPaint(9.5f, NAVY, true).apply { textAlign = Paint.Align.CENTER }
            )
            canvas.drawText(
                "Phone / WhatsApp: ${ShopBranding.PHONE_DISPLAY}  •  ${ShopBranding.WEBSITE}  •  GSTIN: ${ShopBranding.GSTIN}",
                PAGE_WIDTH / 2f,
                footerTop + 30f,
                textPaint(8f, TEXT_MUTED, false).apply { textAlign = Paint.Align.CENTER }
            )
        } else {
            canvas.drawText(
                "Continued on page ${pageNum + 1}...",
                PAGE_WIDTH / 2f,
                footerTop + 20f,
                textPaint(8.5f, TEXT_MUTED, false).apply { textAlign = Paint.Align.CENTER }
            )
        }
    }

    private fun copyToDownloads(context: Context, sourceFile: File, displayName: String): Boolean {
        return try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val values = ContentValues().apply {
                    put(MediaStore.MediaColumns.DISPLAY_NAME, displayName)
                    put(MediaStore.MediaColumns.MIME_TYPE, "application/pdf")
                    put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + "/KingComputerQuotes")
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: return false
                resolver.openOutputStream(uri)?.use { output ->
                    sourceFile.inputStream().use { input -> input.copyTo(output) }
                }
                values.clear()
                values.put(MediaStore.MediaColumns.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                true
            } else {
                // On Android 7–9, FileProvider share/open handles saving without requesting broad storage permissions
                false
            }
        } catch (_: Exception) {
            false
        }
    }

    private fun textPaint(size: Float, color: Int, bold: Boolean): Paint {
        return Paint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = size
            this.color = color
            typeface = if (bold) Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            else Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
    }

    private fun wrapText(text: String, maxWidth: Float, paint: Paint): List<String> {
        val words = text.split(" ")
        val lines = mutableListOf<String>()
        var current = ""
        for (word in words) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = candidate
            } else {
                if (current.isNotEmpty()) lines.add(current)
                current = word
            }
        }
        if (current.isNotEmpty()) lines.add(current)
        return if (lines.isEmpty()) listOf("") else lines
    }
}
