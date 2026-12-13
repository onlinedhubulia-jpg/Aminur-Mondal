package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.CompanyProfile
import com.example.model.QuoteInquiryRecord
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed interface QuoteDownloadResult {
    data class SavedToDownloads(
        val fileName: String,
        val shareUri: Uri?
    ) : QuoteDownloadResult

    data class NeedsPickerSave(
        val suggestedFileName: String
    ) : QuoteDownloadResult

    data class Error(val message: String) : QuoteDownloadResult
}

object QuotePdfGenerator {

    fun suggestedFileName(record: QuoteInquiryRecord): String {
        return "AryaElectric_Quote_${record.id}.pdf"
    }

    fun downloadQuotePdf(
        context: Context,
        company: CompanyProfile,
        record: QuoteInquiryRecord
    ): QuoteDownloadResult {
        val fileName = suggestedFileName(record)
        val cacheUri = writeToCacheForShare(context, company, record, fileName)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return try {
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val resolver = context.contentResolver
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: return QuoteDownloadResult.Error("Unable to create file in Downloads.")

                resolver.openOutputStream(uri)?.use { out ->
                    renderPdfToStream(company, record, out)
                } ?: return QuoteDownloadResult.Error("Unable to write quote PDF.")

                values.clear()
                values.put(MediaStore.Downloads.IS_PENDING, 0)
                resolver.update(uri, values, null, null)

                QuoteDownloadResult.SavedToDownloads(
                    fileName = fileName,
                    shareUri = cacheUri
                )
            } catch (e: Exception) {
                QuoteDownloadResult.Error(e.message ?: "Failed to save PDF.")
            }
        }

        return QuoteDownloadResult.NeedsPickerSave(suggestedFileName = fileName)
    }

    fun writeQuotePdfToUri(
        context: Context,
        uri: Uri,
        company: CompanyProfile,
        record: QuoteInquiryRecord
    ): Result<Unit> {
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { out ->
                renderPdfToStream(company, record, out)
            } ?: error("Could not open destination output stream")
        }
    }

    fun createSharePdfUri(
        context: Context,
        company: CompanyProfile,
        record: QuoteInquiryRecord
    ): Uri? {
        return writeToCacheForShare(context, company, record, suggestedFileName(record))
    }

    fun sharePdf(context: Context, uri: Uri, quoteId: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Arya Electric Estimate Request $quoteId")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching {
            context.startActivity(Intent.createChooser(intent, "Share or Open Quote PDF"))
        }
    }

    private fun writeToCacheForShare(
        context: Context,
        company: CompanyProfile,
        record: QuoteInquiryRecord,
        fileName: String
    ): Uri? {
        return runCatching {
            val dir = File(context.cacheDir, "quotes").apply { mkdirs() }
            val file = File(dir, fileName)
            FileOutputStream(file).use { out ->
                renderPdfToStream(company, record, out)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }.getOrNull()
    }

    private fun renderPdfToStream(
        company: CompanyProfile,
        record: QuoteInquiryRecord,
        outputStream: OutputStream
    ) {
        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 portrait
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val headerBgPaint = Paint().apply {
            color = Color.rgb(15, 23, 42) // Slate Navy
            style = Paint.Style.FILL
        }
        val accentBarPaint = Paint().apply {
            color = Color.rgb(245, 158, 11) // Amber Gold
            style = Paint.Style.FILL
        }
        val cardBgPaint = Paint().apply {
            color = Color.rgb(241, 245, 249)
            style = Paint.Style.FILL
        }
        val dividerPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            strokeWidth = 1f
        }
        val titleWhitePaint = Paint().apply {
            color = Color.WHITE
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitleLightPaint = Paint().apply {
            color = Color.rgb(203, 213, 225)
            textSize = 11f
            isAntiAlias = true
        }
        val sectionTitlePaint = Paint().apply {
            color = Color.rgb(15, 23, 42)
            textSize = 14f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val labelPaint = Paint().apply {
            color = Color.rgb(100, 116, 139)
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val bodyPaint = Paint().apply {
            color = Color.rgb(30, 41, 59)
            textSize = 12f
            isAntiAlias = true
        }
        val accentTextPaint = Paint().apply {
            color = Color.rgb(180, 83, 9)
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }

        // Top Brand Header
        canvas.drawRect(0f, 0f, 595f, 112f, headerBgPaint)
        canvas.drawRect(0f, 112f, 595f, 118f, accentBarPaint)

        canvas.drawText("ARYA ELECTRIC", 36f, 46f, titleWhitePaint)
        canvas.drawText(company.tagline, 36f, 66f, subtitleLightPaint)
        canvas.drawText("${company.licenseNumber}  |  ${company.phoneDisplay}  |  ${company.email}", 36f, 88f, subtitleLightPaint)

        val dateStr = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.getDefault()).format(Date())

        // Quote Metadata Box
        canvas.drawRoundRect(36f, 138f, 559f, 206f, 10f, 10f, cardBgPaint)
        canvas.drawText("ESTIMATE REQUEST SUMMARY", 52f, 160f, sectionTitlePaint)
        canvas.drawText("Reference: ${record.id}", 52f, 180f, accentTextPaint)
        canvas.drawText("Generated: $dateStr", 320f, 180f, bodyPaint)
        canvas.drawText("Estimated Range: ${record.estimatedRangeLabel}", 52f, 198f, bodyPaint)

        var y = 236f

        // Customer Details
        canvas.drawText("CUSTOMER & SITE INFORMATION", 36f, y, sectionTitlePaint)
        y += 10f
        canvas.drawLine(36f, y, 559f, y, dividerPaint)
        y += 20f

        canvas.drawText("Customer Name:", 36f, y, labelPaint)
        canvas.drawText(record.customerName, 175f, y, bodyPaint)
        y += 20f

        canvas.drawText("Contact:", 36f, y, labelPaint)
        canvas.drawText(record.contactInfo, 175f, y, bodyPaint)
        y += 20f

        canvas.drawText("Service Address:", 36f, y, labelPaint)
        canvas.drawText(record.serviceAddress.ifBlank { "To be confirmed" }, 175f, y, bodyPaint)
        y += 20f

        canvas.drawText("Property & Panel:", 36f, y, labelPaint)
        canvas.drawText("${record.propertyType}  •  Existing Panel: ${record.panelRating}", 175f, y, bodyPaint)
        y += 20f

        canvas.drawText("Desired Timeframe:", 36f, y, labelPaint)
        canvas.drawText(record.timeframe, 175f, y, bodyPaint)
        y += 32f

        // Selected Services
        canvas.drawText("SELECTED SERVICE TYPES", 36f, y, sectionTitlePaint)
        y += 10f
        canvas.drawLine(36f, y, 559f, y, dividerPaint)
        y += 22f

        val servicesList = record.selectedServiceTitles.ifEmpty { listOf(record.serviceTopic) }
        servicesList.forEach { title ->
            canvas.drawText("•  $title", 44f, y, bodyPaint)
            y += 20f
        }
        y += 14f

        // Project Details
        canvas.drawText("PROJECT DETAILS & NOTES", 36f, y, sectionTitlePaint)
        y += 10f
        canvas.drawLine(36f, y, 559f, y, dividerPaint)
        y += 22f

        val wrappedNotes = wrapText(record.notes, bodyPaint, 515f)
        wrappedNotes.take(12).forEach { line ->
            canvas.drawText(line, 36f, y, bodyPaint)
            y += 18f
        }

        // Footer Guarantee Box
        val footerY = 740f
        canvas.drawLine(36f, footerY, 559f, footerY, dividerPaint)
        canvas.drawText("Arya Electric Customer Promise:", 36f, footerY + 20f, sectionTitlePaint)
        canvas.drawText("• Upfront flat-rate final proposal before work begins  • 5-year workmanship warranty", 36f, footerY + 38f, bodyPaint)
        canvas.drawText("• City permits & utility coordination handled in-house  • Call ${company.phoneDisplay} (24/7)", 36f, footerY + 56f, bodyPaint)

        document.finishPage(page)
        document.writeTo(outputStream)
        document.close()
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = mutableListOf<String>()
        text.split("\n").forEach { paragraph ->
            val words = paragraph.split(" ")
            var currentLine = StringBuilder()
            for (word in words) {
                val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    currentLine = StringBuilder(candidate)
                } else {
                    if (currentLine.isNotEmpty()) lines.add(currentLine.toString())
                    currentLine = StringBuilder(word)
                }
            }
            if (currentLine.isNotEmpty()) lines.add(currentLine.toString())
        }
        return if (lines.isEmpty()) listOf("No additional project notes provided.") else lines
    }
}
