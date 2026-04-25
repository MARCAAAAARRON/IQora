package com.example.thesissense

import android.os.Bundle
import android.os.Environment
import android.view.MenuItem
import android.widget.Button
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import com.example.thesissense.util.DocumentHelper
import com.itextpdf.text.Document
import com.itextpdf.text.Paragraph
import com.itextpdf.text.pdf.PdfWriter
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStreamWriter

class PDFExportActivity : AppCompatActivity() {

    private lateinit var etPdfTitle: EditText
    private lateinit var etPdfText: EditText
    private lateinit var btnExportPdf: Button
    private lateinit var rgFormat: RadioGroup
    private lateinit var rbPdf: RadioButton
    private lateinit var rbDoc: RadioButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pdf_export)

        // Setup toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Doc Tools"

        etPdfTitle = findViewById(R.id.et_pdf_title)
        etPdfText = findViewById(R.id.et_pdf_text)
        btnExportPdf = findViewById(R.id.btn_export_pdf)
        rgFormat = findViewById(R.id.rgFormat)
        rbPdf = findViewById(R.id.rbPdf)
        rbDoc = findViewById(R.id.rbDoc)

        // Update button text when format selection changes
        rgFormat.setOnCheckedChangeListener { _, checkedId ->
            btnExportPdf.text = if (checkedId == R.id.rbPdf) "Export as PDF" else "Export as DOC"
        }

        btnExportPdf.setOnClickListener {
            if (rgFormat.checkedRadioButtonId == R.id.rbPdf) {
                exportPDF()
            } else {
                exportDOC()
            }
        }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun exportPDF() {
        val title = etPdfTitle.text.toString().trim()
        val text = etPdfText.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a document title.", Toast.LENGTH_SHORT).show()
            return
        }

        if (text.isEmpty()) {
            Toast.makeText(this, "Please enter text to export.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val document = Document()

            val baseDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

            if (baseDir == null) {
                Toast.makeText(this, "Storage unavailable.", Toast.LENGTH_SHORT).show()
                return
            }

            val pdfDir = File(baseDir, "ThesisSense")
            if (!pdfDir.exists()) pdfDir.mkdirs()

            val pdfFile = File(pdfDir, "${title.replace(" ", "_")}_${System.currentTimeMillis()}.pdf")
            PdfWriter.getInstance(document, FileOutputStream(pdfFile))

            document.open()
            document.add(Paragraph("Title: $title"))
            document.add(Paragraph("\n"))
            document.add(Paragraph(text))
            document.close()

            Toast.makeText(this, "PDF saved locally. Uploading to cloud...", Toast.LENGTH_SHORT).show()

            uploadToCloud(pdfFile, title, "pdf")

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error creating PDF: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun exportDOC() {
        val title = etPdfTitle.text.toString().trim()
        val text = etPdfText.text.toString().trim()

        if (title.isEmpty()) {
            Toast.makeText(this, "Please enter a document title.", Toast.LENGTH_SHORT).show()
            return
        }

        if (text.isEmpty()) {
            Toast.makeText(this, "Please enter text to export.", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val baseDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)

            if (baseDir == null) {
                Toast.makeText(this, "Storage unavailable.", Toast.LENGTH_SHORT).show()
                return
            }

            val docDir = File(baseDir, "ThesisSense")
            if (!docDir.exists()) docDir.mkdirs()

            val docFile = File(docDir, "${title.replace(" ", "_")}_${System.currentTimeMillis()}.doc")

            // Write as RTF format which is natively supported by Word/Google Docs
            FileOutputStream(docFile).use { fos ->
                OutputStreamWriter(fos, "UTF-8").use { writer ->
                    writer.write("{\\rtf1\\ansi\\deff0\n")
                    writer.write("{\\b Title: $title}\\par\n")
                    writer.write("\\par\n")
                    // Escape special RTF characters and preserve newlines
                    val escapedText = text
                        .replace("\\", "\\\\")
                        .replace("{", "\\{")
                        .replace("}", "\\}")
                        .replace("\n", "\\par\n")
                    writer.write("$escapedText\\par\n")
                    writer.write("}")
                }
            }

            Toast.makeText(this, "DOC saved locally. Uploading to cloud...", Toast.LENGTH_SHORT).show()

            uploadToCloud(docFile, title, "doc")

        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error creating DOC: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun uploadToCloud(file: File, title: String, fileType: String) {
        btnExportPdf.isEnabled = false
        btnExportPdf.text = "Uploading..."

        lifecycleScope.launch {
            val downloadUrl = DocumentHelper.uploadFileToCloud(
                context = this@PDFExportActivity,
                localFile = file,
                title = title,
                fileType = fileType
            )

            btnExportPdf.isEnabled = true
            btnExportPdf.text = if (rgFormat.checkedRadioButtonId == R.id.rbPdf) "Export as PDF" else "Export as DOC"

            if (downloadUrl != null) {
                etPdfText.text.clear()
                etPdfTitle.text.clear()
            } else {
                Toast.makeText(
                    this@PDFExportActivity,
                    "${fileType.uppercase()} saved locally but cloud upload failed.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }
}
