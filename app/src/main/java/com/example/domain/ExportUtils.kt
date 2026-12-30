package com.example.domain

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.local.*
import java.io.File
import java.io.FileOutputStream
import java.net.URLEncoder
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formatters {
    private val inrFormatter = DecimalFormat("#,##,##0.00")
    private val inrShortFormatter = DecimalFormat("#,##,##0")
    private val wtFormatter = DecimalFormat("0.000")
    private val dateFmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    private val dateTimeFmt = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    private val fileDateFmt = SimpleDateFormat("yyyyMMdd_HHmm", Locale.getDefault())

    fun inr(amount: Double): String = "₹${inrFormatter.format(amount)}"
    fun inrShort(amount: Double): String = "₹${inrShortFormatter.format(amount)}"
    fun grams(wt: Double): String = "${wtFormatter.format(wt)} g"
    fun date(ts: Long): String = dateFmt.format(Date(ts))
    fun dateTime(ts: Long): String = dateTimeFmt.format(Date(ts))
    fun fileTimestamp(): String = fileDateFmt.format(Date())
}

object ExportUtils {
    private fun exportsDir(context: Context): File =
        File(context.cacheDir, "exports").apply { mkdirs() }

    private fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String, targetPackage: String? = null, caption: String? = null) {
        val uri: Uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            if (!caption.isNullOrBlank()) putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            if (targetPackage != null) setPackage(targetPackage)
        }
        try {
            if (targetPackage != null) {
                context.startActivity(intent)
            } else {
                context.startActivity(Intent.createChooser(intent, chooserTitle))
            }
        } catch (_: Exception) {
            if (targetPackage != null) {
                intent.setPackage(null)
                context.startActivity(Intent.createChooser(intent, chooserTitle))
            } else {
                Toast.makeText(context, "No compatible app found to share file", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun openWhatsAppReminder(context: Context, phone: String, message: String) {
        val cleanDigits = phone.filter { it.isDigit() }
        val normalized = if (cleanDigits.length == 10) "91$cleanDigits" else cleanDigits
        val encoded = URLEncoder.encode(message, "UTF-8")
        val uri = if (normalized.isNotBlank()) {
            Uri.parse("https://wa.me/$normalized?text=$encoded")
        } else {
            Uri.parse("https://wa.me/?text=$encoded")
        }
        val intent = Intent(Intent.ACTION_VIEW, uri)
        try {
            context.startActivity(intent)
        } catch (_: Exception) {
            val fallback = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, message)
            }
            context.startActivity(Intent.createChooser(fallback, "Send Payment Reminder"))
        }
    }

    fun generateAndShareInvoicePdf(
        context: Context,
        settings: ShopSettings,
        invoice: InvoiceEntity,
        lines: List<InvoiceLineEntity>,
        shareViaWhatsApp: Boolean
    ): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 portrait
        val page = doc.startPage(pageInfo)
        val c = page.canvas

        val bgHeader = Paint().apply { color = Color.parseColor("#0B0B0D") }
        val goldPaint = Paint().apply { color = Color.parseColor("#D4AF37"); isAntiAlias = true }
        val goldLinePaint = Paint().apply { color = Color.parseColor("#D4AF37"); strokeWidth = 1.5f; isAntiAlias = true }
        val lightLinePaint = Paint().apply { color = Color.parseColor("#E3DCC8"); strokeWidth = 1f }
        val ivoryTitle = Paint().apply {
            color = Color.parseColor("#F5D77A"); textSize = 22f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); isAntiAlias = true
        }
        val ivorySub = Paint().apply {
            color = Color.parseColor("#E5DEC9"); textSize = 9.5f; isAntiAlias = true
        }
        val darkBold = Paint().apply {
            color = Color.parseColor("#1A1712"); textSize = 10.5f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); isAntiAlias = true
        }
        val darkBody = Paint().apply {
            color = Color.parseColor("#3B362E"); textSize = 9.5f; isAntiAlias = true
        }
        val goldLabel = Paint().apply {
            color = Color.parseColor("#8C6B14"); textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); isAntiAlias = true
        }
        val rightBold = Paint(darkBold).apply { textAlign = Paint.Align.RIGHT }
        val rightBody = Paint(darkBody).apply { textAlign = Paint.Align.RIGHT }

        // Luxury Obsidian Header Band
        c.drawRect(0f, 0f, 595f, 118f, bgHeader)
        c.drawRect(0f, 118f, 595f, 122f, goldPaint)
        c.drawText(settings.shopName.uppercase(), 32f, 48f, ivoryTitle)
        c.drawText("FINE GOLD • SILVER • DIAMOND JEWELLERY", 32f, 66f, ivorySub)
        if (settings.shopAddress.isNotBlank()) c.drawText(settings.shopAddress, 32f, 84f, ivorySub)
        val contactLine = buildString {
            if (settings.shopPhone.isNotBlank()) append("Ph: ${settings.shopPhone}")
            if (settings.gstin.isNotBlank()) {
                if (isNotEmpty()) append("   |   ")
                append("GSTIN: ${settings.gstin}")
            }
        }
        if (contactLine.isNotBlank()) c.drawText(contactLine, 32f, 100f, ivorySub)

        val taxBadge = Paint().apply {
            color = Color.parseColor("#D4AF37"); textSize = 12f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); textAlign = Paint.Align.RIGHT; isAntiAlias = true
        }
        c.drawText("TAX INVOICE", 563f, 48f, taxBadge)
        val invNumPaint = Paint(ivorySub).apply { textAlign = Paint.Align.RIGHT; textSize = 10.5f }
        c.drawText(invoice.invoiceNumber, 563f, 68f, invNumPaint)
        c.drawText("Date: ${Formatters.date(invoice.createdAt)}", 563f, 84f, invNumPaint)

        // Bill To Box
        var y = 148f
        val billBoxPaint = Paint().apply { color = Color.parseColor("#FAF7EF") }
        c.drawRoundRect(RectF(32f, y - 14f, 563f, y + 42f), 6f, 6f, billBoxPaint)
        c.drawText("BILLED TO", 46f, y + 2f, goldLabel)
        c.drawText(invoice.customerName, 46f, y + 18f, darkBold)
        c.drawText("Phone: ${invoice.customerPhone.ifBlank { "-" }}", 46f, y + 32f, darkBody)
        c.drawText("PAYMENT MODE: ${invoice.paymentMode}", 400f, y + 18f, darkBold)
        c.drawText("STATUS: ${if (invoice.balanceDue <= 0.0) "PAID" else "PARTIAL / DUE"}", 400f, y + 32f, goldLabel)

        // Table Header
        y = 216f
        c.drawRect(32f, y - 16f, 563f, y + 8f, bgHeader)
        val th = Paint().apply {
            color = Color.parseColor("#F5D77A"); textSize = 9f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD); isAntiAlias = true
        }
        val thRight = Paint(th).apply { textAlign = Paint.Align.RIGHT }
        c.drawText("ITEM DESCRIPTION", 42f, y, th)
        c.drawText("PURITY", 225f, y, th)
        c.drawText("WT (g)", 305f, y, thRight)
        c.drawText("RATE", 385f, y, thRight)
        c.drawText("MAKING", 468f, y, thRight)
        c.drawText("AMOUNT", 554f, y, thRight)

        y += 26f
        for (line in lines) {
            c.drawText("${line.itemName} (${line.metalType}) x${line.quantity}", 42f, y, darkBody)
            c.drawText(line.purity, 225f, y, darkBody)
            c.drawText(String.format(Locale.US, "%.3f", line.weightGrams), 305f, y, rightBody)
            c.drawText(Formatters.inrShort(line.ratePerGram), 385f, y, rightBody)
            c.drawText(Formatters.inrShort(line.makingChargeAmount), 468f, y, rightBody)
            c.drawText(Formatters.inr(line.lineTotal), 554f, y, rightBold)
            y += 10f
            c.drawLine(32f, y, 563f, y, lightLinePaint)
            y += 18f
            if (y > 600f) break
        }

        // Totals Summary Box
        y = maxOf(y + 12f, 430f)
        fun totalRow(label: String, value: String, bold: Boolean = false, accentColor: Int? = null) {
            val lp = if (bold) darkBold else darkBody
            val vp = Paint(if (bold) rightBold else rightBody)
            if (accentColor != null) vp.color = accentColor
            c.drawText(label, 330f, y, lp)
            c.drawText(value, 554f, y, vp)
            y += 18f
        }

        totalRow("Metal & Stone Subtotal", Formatters.inr(invoice.subtotal))
        totalRow("Making Charges", Formatters.inr(invoice.makingChargesTotal))
        if (invoice.discountAmount > 0.0) {
            totalRow("Discount (-)", "-${Formatters.inr(invoice.discountAmount)}", accentColor = Color.parseColor("#2E7D5B"))
        }
        totalRow("Taxable Value", Formatters.inr(invoice.taxableAmount), bold = true)
        val halfGst = invoice.gstPercent / 2.0
        val cgst = BillingCalculator.round2(invoice.gstAmount / 2.0)
        val sgst = BillingCalculator.round2(invoice.gstAmount - cgst)
        totalRow("CGST (${String.format(Locale.US, "%.2f", halfGst)}%)", Formatters.inr(cgst))
        totalRow("SGST (${String.format(Locale.US, "%.2f", halfGst)}%)", Formatters.inr(sgst))
        if (invoice.oldGoldDeduction > 0.0) {
            totalRow("Old Gold Exchange (-)", "-${Formatters.inr(invoice.oldGoldDeduction)}", accentColor = Color.parseColor("#8C6B14"))
        }
        c.drawLine(325f, y - 8f, 563f, y - 8f, goldLinePaint)
        y += 6f
        totalRow("GRAND TOTAL", Formatters.inr(invoice.grandTotal), bold = true, accentColor = Color.parseColor("#0B0B0D"))
        totalRow("Amount Paid", Formatters.inr(invoice.amountPaid), accentColor = Color.parseColor("#2E7D5B"))
        totalRow(
            "Balance Due",
            Formatters.inr(invoice.balanceDue),
            bold = true,
            accentColor = if (invoice.balanceDue > 0.0) Color.parseColor("#B83B3B") else Color.parseColor("#2E7D5B")
        )

        // Footer Terms & Signatory
        val fy = 710f
        c.drawLine(32f, fy, 563f, fy, goldLinePaint)
        c.drawText("TERMS & CONDITIONS", 32f, fy + 18f, goldLabel)
        c.drawText(settings.termsText.take(95), 32f, fy + 34f, darkBody)
        c.drawText("For ${settings.shopName}", 563f, fy + 64f, rightBold)
        c.drawText("Authorised Signatory", 563f, fy + 80f, rightBody)
        c.drawRect(0f, 822f, 595f, 842f, bgHeader)

        doc.finishPage(page)
        val outFile = File(exportsDir(context), "Invoice_${invoice.invoiceNumber.replace('/', '_')}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()

        val caption = "Invoice ${invoice.invoiceNumber} from ${settings.shopName}\nTotal: ${Formatters.inr(invoice.grandTotal)} | Paid: ${Formatters.inr(invoice.amountPaid)} | Due: ${Formatters.inr(invoice.balanceDue)}\nThank you for your business!"
        val pkg = if (shareViaWhatsApp) "com.whatsapp" else null
        shareFile(context, outFile, "application/pdf", "Share Invoice PDF", pkg, caption)
        return outFile
    }

    fun generateAndShareReceiptPdf(context: Context, settings: ShopSettings, payment: PaymentEntity): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 420, 1).create()
        val page = doc.startPage(pageInfo)
        val c = page.canvas

        val bg = Paint().apply { color = Color.parseColor("#0B0B0D") }
        val gold = Paint().apply { color = Color.parseColor("#D4AF37") }
        val title = Paint().apply {
            color = Color.parseColor("#F5D77A"); textSize = 20f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); isAntiAlias = true
        }
        val sub = Paint().apply { color = Color.parseColor("#E5DEC9"); textSize = 10f; isAntiAlias = true }
        val body = Paint().apply { color = Color.parseColor("#2A261E"); textSize = 11.5f; isAntiAlias = true }
        val bold = Paint(body).apply { typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD) }

        c.drawRect(0f, 0f, 595f, 92f, bg)
        c.drawRect(0f, 92f, 595f, 96f, gold)
        c.drawText(settings.shopName.uppercase(), 32f, 44f, title)
        c.drawText("PAYMENT RECEIPT #REC-${payment.id}", 32f, 66f, sub)

        var y = 140f
        c.drawText("Date: ${Formatters.dateTime(payment.createdAt)}", 32f, y, body); y += 28f
        c.drawText("Received From: ${payment.customerName}", 32f, y, bold); y += 28f
        c.drawText("Amount Received: ${Formatters.inr(payment.amount)}", 32f, y, bold); y += 28f
        c.drawText("Payment Mode: ${payment.mode}", 32f, y, body); y += 28f
        if (payment.invoiceNumber.isNotBlank()) {
            c.drawText("Against Invoice: ${payment.invoiceNumber}", 32f, y, body); y += 28f
        }
        if (payment.referenceNote.isNotBlank()) {
            c.drawText("Note: ${payment.referenceNote}", 32f, y, body); y += 28f
        }
        c.drawText("Thank you! — ${settings.shopName}", 32f, 360f, bold)

        doc.finishPage(page)
        val outFile = File(exportsDir(context), "Receipt_${payment.id}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        shareFile(context, outFile, "application/pdf", "Share Payment Receipt")
        return outFile
    }

    fun generateAndShareReportPdf(
        context: Context,
        settings: ShopSettings,
        reportTitle: String,
        rows: List<Pair<String, String>>
    ): File {
        val doc = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = doc.startPage(pageInfo)
        val c = page.canvas

        val bg = Paint().apply { color = Color.parseColor("#0B0B0D") }
        val gold = Paint().apply { color = Color.parseColor("#D4AF37") }
        val title = Paint().apply {
            color = Color.parseColor("#F5D77A"); textSize = 18f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD); isAntiAlias = true
        }
        val sub = Paint().apply { color = Color.parseColor("#E5DEC9"); textSize = 10f; isAntiAlias = true }
        val labelPaint = Paint().apply { color = Color.parseColor("#2A261E"); textSize = 11f; isAntiAlias = true }
        val valuePaint = Paint(labelPaint).apply {
            textAlign = Paint.Align.RIGHT; typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val linePaint = Paint().apply { color = Color.parseColor("#E3DCC8"); strokeWidth = 1f }

        c.drawRect(0f, 0f, 595f, 96f, bg)
        c.drawRect(0f, 96f, 595f, 100f, gold)
        c.drawText(settings.shopName.uppercase(), 32f, 40f, title)
        c.drawText(reportTitle, 32f, 62f, sub)
        c.drawText("Generated: ${Formatters.dateTime(System.currentTimeMillis())}", 32f, 80f, sub)

        var y = 138f
        for ((k, v) in rows) {
            c.drawText(k, 36f, y, labelPaint)
            c.drawText(v, 559f, y, valuePaint)
            y += 10f
            c.drawLine(32f, y, 563f, y, linePaint)
            y += 22f
            if (y > 800f) break
        }
        doc.finishPage(page)
        val outFile = File(exportsDir(context), "Ganpati_Report_${Formatters.fileTimestamp()}.pdf")
        FileOutputStream(outFile).use { doc.writeTo(it) }
        doc.close()
        shareFile(context, outFile, "application/pdf", "Share Report PDF")
        return outFile
    }

    fun exportAndShareCsv(context: Context, fileNamePrefix: String, headers: List<String>, rows: List<List<String>>) {
        val sb = StringBuilder()
        // UTF-8 BOM so Excel opens ₹ and Hindi text properly
        sb.append('\uFEFF')
        sb.appendLine(headers.joinToString(",") { csvEscape(it) })
        rows.forEach { r ->
            sb.appendLine(r.joinToString(",") { csvEscape(it) })
        }
        val file = File(exportsDir(context), "${fileNamePrefix}_${Formatters.fileTimestamp()}.csv")
        file.writeText(sb.toString(), Charsets.UTF_8)
        shareFile(context, file, "text/csv", "Export Excel (CSV)")
    }

    fun shareBackupJsonFile(context: Context, jsonContent: String) {
        val file = File(exportsDir(context), "Ganpati_Backup_${Formatters.fileTimestamp()}.json")
        file.writeText(jsonContent, Charsets.UTF_8)
        shareFile(context, file, "application/json", "Save / Share Backup File")
    }

    private fun csvEscape(value: String): String {
        val clean = value.replace("\"", "\"\"")
        return "\"$clean\""
    }
}
