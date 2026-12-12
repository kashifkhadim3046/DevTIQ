package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.CertificateEntity
import com.example.data.CompanySettingsEntity
import com.example.data.OfferLetterEntity
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object DocumentIdGenerator {
    fun formatDocumentId(prefix: String, year: Int, sequence: Int): String {
        val padded = sequence.toString().padStart(3, '0')
        return "$prefix-$year-$padded"
    }

    fun formatInternshipCode(year: Int, sequence: Int): String {
        val padded = sequence.toString().padStart(3, '0')
        return "DTIQ-INT-$year-$padded"
    }

    fun todayFormatted(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date())
    }

    fun currentYear(): Int {
        val sdf = SimpleDateFormat("yyyy", Locale.US)
        return sdf.format(Date()).toIntOrNull() ?: 2026
    }
}

object QrCodeGenerator {
    fun generateQrBitmap(content: String, sizePx: Int = 360): Bitmap {
        val hints = mapOf(
            EncodeHintType.MARGIN to 1,
            EncodeHintType.CHARACTER_SET to "UTF-8"
        )
        val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
        val width = matrix.width
        val height = matrix.height
        val pixels = IntArray(width * height)
        for (y in 0 until height) {
            val offset = y * width
            for (x in 0 until width) {
                pixels[offset + x] = if (matrix[x, y]) Color.parseColor("#061229") else Color.WHITE
            }
        }
        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }
}

object PdfDocumentGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    fun generateOfferLetterPdf(
        context: Context,
        offer: OfferLetterEntity,
        settings: CompanySettingsEntity
    ): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        drawCorporateBackdrop(canvas, settings, "OFFICIAL INTERNSHIP OFFER LETTER", offer.offerLetterId)

        val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        var y = 175f
        canvas.drawText("Issue Date: ${offer.issueDate}", 44f, y, labelPaint)
        canvas.drawText("Offer ID: ${offer.offerLetterId}", 360f, y, valuePaint)

        y += 30f
        canvas.drawText("Dear ${offer.studentName},", 44f, y, valuePaint)
        y += 22f
        val introLines = listOf(
            "We are pleased to offer you an internship appointment with ${settings.companyName} (${settings.tagline}).",
            "Following a comprehensive review of your application and technical background, you have been",
            "selected to join ${settings.companyName} Global Internships in the capacity detailed below:"
        )
        introLines.forEach { line ->
            canvas.drawText(line, 44f, y, bodyPaint)
            y += 17f
        }

        y += 14f
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F1F5F9")
            style = Paint.Style.FILL
        }
        val cardBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D4ED8")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val rect = RectF(44f, y, PAGE_WIDTH - 44f, y + 178f)
        canvas.drawRoundRect(rect, 8f, 8f, cardPaint)
        canvas.drawRoundRect(rect, 8f, 8f, cardBorder)

        val rows = listOf(
            "Student Full Name" to offer.studentName,
            "Internship ID" to offer.internshipCode,
            "Offer Letter ID" to offer.offerLetterId,
            "Internship Position" to offer.position,
            "Department" to offer.department,
            "Internship Duration" to offer.duration,
            "Start Date" to offer.startDate,
            "End Date" to offer.endDate
        )
        var rowY = y + 24f
        rows.forEach { (k, v) ->
            canvas.drawText(k, 62f, rowY, labelPaint)
            canvas.drawText(v, 220f, rowY, valuePaint)
            rowY += 20f
        }

        y += 208f
        val closingLines = listOf(
            "Please retain this official offer letter for your academic and professional records. Authenticity",
            "may be verified anytime via the DevTIQ Public Verification Portal using the QR code below."
        )
        closingLines.forEach { line ->
            canvas.drawText(line, 44f, y, bodyPaint)
            y += 17f
        }

        drawSignatureAndQrFooter(
            canvas = canvas,
            authorizedSignature = offer.authorizedSignature,
            founderName = settings.founderName,
            verificationUrl = offer.verificationUrl,
            docId = offer.offerLetterId
        )

        doc.finishPage(page)
        val outFile = outputPdfFile(context, "${offer.offerLetterId}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    fun generateCertificatePdf(
        context: Context,
        cert: CertificateEntity,
        settings: CompanySettingsEntity
    ): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
        val page = doc.startPage(pageInfo)
        val canvas = page.canvas

        drawCorporateBackdrop(canvas, settings, "CERTIFICATE OF INTERNSHIP COMPLETION", cert.certificateId)

        val centerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            textSize = 12.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1E4A")
            textSize = 26f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val rolePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1D4ED8")
            textSize = 15f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaLabel = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 10f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val metaValue = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 11.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val cx = PAGE_WIDTH / 2f
        var y = 198f
        canvas.drawText("THIS IS TO CERTIFY THAT", cx, y, centerPaint)
        y += 42f
        canvas.drawText(cert.studentName, cx, y, namePaint)
        y += 28f
        canvas.drawText("has successfully completed the global internship program as", cx, y, centerPaint)
        y += 28f
        canvas.drawText(cert.position, cx, y, rolePaint)
        y += 22f
        canvas.drawText("Department of ${cert.department} at ${settings.companyName}", cx, y, centerPaint)

        y += 38f
        val boxPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F8FAFC")
            style = Paint.Style.FILL
        }
        val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0EA5E9")
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        val rect = RectF(52f, y, PAGE_WIDTH - 52f, y + 135f)
        canvas.drawRoundRect(rect, 10f, 10f, boxPaint)
        canvas.drawRoundRect(rect, 10f, 10f, boxStroke)

        val details = listOf(
            "Certificate ID" to cert.certificateId,
            "Duration" to cert.duration,
            "Start Date" to cert.startDate,
            "Completion Date" to cert.completionDate,
            "Issue Date" to cert.issueDate
        )
        var dy = y + 26f
        details.forEach { (k, v) ->
            canvas.drawText(k, 74f, dy, metaLabel)
            canvas.drawText(v, 240f, dy, metaValue)
            dy += 22f
        }

        drawSignatureAndQrFooter(
            canvas = canvas,
            authorizedSignature = cert.authorizedSignature,
            founderName = settings.founderName,
            verificationUrl = cert.verificationUrl,
            docId = cert.certificateId
        )

        doc.finishPage(page)
        val outFile = outputPdfFile(context, "${cert.certificateId}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        return outFile
    }

    private fun drawCorporateBackdrop(
        canvas: Canvas,
        settings: CompanySettingsEntity,
        documentTitle: String,
        docId: String
    ) {
        canvas.drawColor(Color.WHITE)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#081533")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 118f, headerPaint)

        val accentBar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0EA5E9")
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 118f, PAGE_WIDTH.toFloat(), 123f, accentBar)

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E3A8A")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        canvas.drawRect(18f, 18f, PAGE_WIDTH - 18f, PAGE_HEIGHT - 18f, borderPaint)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7DD3FC")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val docBadge = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#38BDF8")
            textSize = 11f
            textAlign = Paint.Align.RIGHT
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1E4A")
            textSize = 14.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        canvas.drawText(settings.companyName.uppercase(Locale.US), 42f, 60f, brandPaint)
        canvas.drawText(settings.tagline, 42f, 82f, tagPaint)
        canvas.drawText(docId, PAGE_WIDTH - 42f, 64f, docBadge)
        canvas.drawText(documentTitle, 44f, 150f, titlePaint)
    }

    private fun drawSignatureAndQrFooter(
        canvas: Canvas,
        authorizedSignature: String,
        founderName: String,
        verificationUrl: String,
        docId: String
    ) {
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#334155")
            strokeWidth = 1.2f
        }
        val sigNamePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1E4A")
            textSize = 14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD_ITALIC)
        }
        val captionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 9.5f
        }
        val verifyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0284C7")
            textSize = 9.5f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }

        val footerY = 670f
        canvas.drawText(founderName, 48f, footerY, sigNamePaint)
        canvas.drawLine(48f, footerY + 8f, 240f, footerY + 8f, linePaint)
        canvas.drawText(authorizedSignature, 48f, footerY + 24f, captionPaint)
        canvas.drawText("DevTIQ Authorized Signature", 48f, footerY + 38f, captionPaint)

        val qrBitmap = QrCodeGenerator.generateQrBitmap(verificationUrl, 132)
        val qrLeft = PAGE_WIDTH - 180f
        val qrTop = footerY - 58f
        canvas.drawBitmap(qrBitmap, qrLeft, qrTop, null)
        canvas.drawText("Scan to Verify Authenticity", qrLeft + 66f, qrTop + 146f, verifyPaint)
        canvas.drawText(docId, qrLeft + 66f, qrTop + 159f, captionPaint.apply { textAlign = Paint.Align.CENTER })
    }

    private fun outputPdfFile(context: Context, fileName: String): File {
        val dir = File(context.filesDir, "documents")
        if (!dir.exists()) dir.mkdirs()
        return File(dir, fileName)
    }
}
