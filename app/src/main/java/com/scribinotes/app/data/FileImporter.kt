package com.scribinotes.app.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import com.scribinotes.app.model.NotePage
import com.scribinotes.app.model.Notebook
import com.scribinotes.app.model.PaperTemplate
import com.scribinotes.app.model.PaperTheme
import com.scribinotes.app.model.TextAnnotation
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import java.util.zip.ZipInputStream
import kotlin.math.roundToInt

object FileImporter {

    private const val MAX_PDF_PAGES = 30
    private const val MAX_RENDER_WIDTH_PX = 1200

    fun importDocumentFromUri(context: Context, uri: Uri): Result<Notebook> = runCatching {
        val displayName = resolveDisplayName(context, uri) ?: "Imported_${UUID.randomUUID().toString().take(6)}"
        val ext = displayName.substringAfterLast('.', "").lowercase()
        val mime = context.contentResolver.getType(uri)?.lowercase().orEmpty()
        val title = displayName.substringBeforeLast('.').ifBlank { displayName }

        val pages: List<NotePage> = when {
            ext == "pdf" || mime.contains("pdf") -> importPdf(context, uri)
            ext == "docx" || mime.contains("wordprocessingml") -> importDocx(context, uri)
            ext == "pptx" || mime.contains("presentationml") -> importPptx(context, uri)
            ext == "doc" || ext == "ppt" || mime.contains("msword") || mime.contains("ms-powerpoint") ->
                importLegacyOffice(context, uri, ext.ifBlank { "doc" })
            else -> error("Unsupported file type: ${ext.ifBlank { mime }} (supported: PDF, PPTX, DOCX, PPT, DOC)")
        }

        if (pages.isEmpty()) {
            error("No readable pages found in $displayName")
        }

        Notebook(
            title = title,
            folder = "",
            coverColorArgb = 0xFF3B6EA5L,
            pages = pages
        )
    }

    private fun importPdf(context: Context, uri: Uri): List<NotePage> {
        val importDir = File(context.filesDir, "scribinotes/imported").apply { mkdirs() }
        val tempPdf = File(context.cacheDir, "import_${UUID.randomUUID()}.pdf")
        try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempPdf).use { output -> input.copyTo(output) }
            } ?: error("Unable to open PDF stream")

            val pfd = ParcelFileDescriptor.open(tempPdf, ParcelFileDescriptor.MODE_READ_ONLY)
            pfd.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    val count = renderer.pageCount.coerceAtMost(MAX_PDF_PAGES)
                    val outPages = mutableListOf<NotePage>()
                    val batchId = UUID.randomUUID().toString().take(8)
                    for (i in 0 until count) {
                        renderer.openPage(i).use { pdfPage ->
                            val rawW = pdfPage.width.coerceAtLeast(1)
                            val rawH = pdfPage.height.coerceAtLeast(1)
                            val scale = (MAX_RENDER_WIDTH_PX.toFloat() / rawW).coerceIn(1f, 2.5f)
                            val bmpW = (rawW * scale).roundToInt().coerceAtLeast(1)
                            val bmpH = (rawH * scale).roundToInt().coerceAtLeast(1)
                            val bitmap = Bitmap.createBitmap(bmpW, bmpH, Bitmap.Config.ARGB_8888)
                            bitmap.eraseColor(Color.WHITE)
                            pdfPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                            val outFile = File(importDir, "pdf_${batchId}_p${i}.png")
                            FileOutputStream(outFile).use { fos ->
                                bitmap.compress(Bitmap.CompressFormat.PNG, 92, fos)
                            }
                            bitmap.recycle()

                            val pageW = 794f
                            val pageH = (pageW * (rawH.toFloat() / rawW)).coerceIn(450f, 1600f)
                            outPages.add(
                                NotePage(
                                    template = PaperTemplate.BLANK,
                                    paperTheme = PaperTheme.WHITE,
                                    pageWidth = pageW,
                                    pageHeight = pageH,
                                    backgroundImagePath = outFile.absolutePath
                                )
                            )
                        }
                    }
                    return outPages
                }
            }
        } finally {
            runCatching { tempPdf.delete() }
        }
    }

    private fun importDocx(context: Context, uri: Uri): List<NotePage> {
        var docXml = ""
        context.contentResolver.openInputStream(uri)?.use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    if (entry.name == "word/document.xml") {
                        docXml = zip.bufferedReader().readText()
                        break
                    }
                    entry = zip.nextEntry
                }
            }
        } ?: error("Unable to open DOCX stream")

        val plain = stripXmlPreservingParagraphs(docXml)
        return paginateText(plain, charsPerPage = 1600)
    }

    private fun importPptx(context: Context, uri: Uri): List<NotePage> {
        val slides = sortedMapOf<Int, String>()
        val slideRegex = Regex("""ppt/slides/slide(\d+)\.xml""")
        context.contentResolver.openInputStream(uri)?.use { input ->
            ZipInputStream(input).use { zip ->
                var entry = zip.nextEntry
                while (entry != null) {
                    val match = slideRegex.matchEntire(entry.name)
                    if (match != null) {
                        val num = match.groupValues[1].toIntOrNull() ?: 0
                        val xml = zip.bufferedReader().readText()
                        slides[num] = stripXmlPreservingParagraphs(xml)
                    }
                    entry = zip.nextEntry
                }
            }
        } ?: error("Unable to open PPTX stream")

        if (slides.isEmpty()) {
            return listOf(
                NotePage(
                    template = PaperTemplate.BLANK,
                    paperTheme = PaperTheme.WHITE,
                    textAnnotations = listOf(
                        TextAnnotation(x = 48f, y = 64f, text = "No slide text found in presentation.", fontSizeSp = 16f)
                    )
                )
            )
        }

        return slides.entries.map { (num, text) ->
            val content = if (text.isBlank()) "Slide $num" else "Slide $num\n\n$text"
            NotePage(
                template = PaperTemplate.BLANK,
                paperTheme = PaperTheme.WHITE,
                pageWidth = 960f,
                pageHeight = 540f,
                textAnnotations = listOf(
                    TextAnnotation(
                        x = 48f,
                        y = 48f,
                        text = content,
                        fontSizeSp = 15f
                    )
                )
            )
        }
    }

    private fun importLegacyOffice(context: Context, uri: Uri, ext: String): List<NotePage> {
        val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: error("Unable to read .$ext file")
        val sb = StringBuilder()
        var run = StringBuilder()
        for (b in bytes) {
            val c = (b.toInt() and 0xFF).toChar()
            if (c in ' '..'~' || c == '\n' || c == '\t') {
                run.append(c)
            } else {
                if (run.length >= 6) {
                    sb.append(run).append('\n')
                }
                run = StringBuilder()
            }
        }
        if (run.length >= 6) sb.append(run)
        val extracted = sb.toString()
            .lines()
            .map { it.trim() }
            .filter { it.length >= 4 && it.any { ch -> ch.isLetter() } }
            .distinct()
            .joinToString("\n")
            .ifBlank { "Imported .$ext document (no plain text runs extracted)." }

        return paginateText(extracted, charsPerPage = 1600)
    }

    private fun stripXmlPreservingParagraphs(xml: String): String {
        if (xml.isBlank()) return ""
        return xml
            .replace(Regex("</(w:p|a:p|p)>"), "\n")
            .replace(Regex("<[^>]+>"), " ")
            .replace("&amp;", "&")
            .replace("&lt;", "<")
            .replace("&gt;", ">")
            .replace("&quot;", "\"")
            .replace("&apos;", "'")
            .lines()
            .map { it.replace(Regex("\\s+"), " ").trim() }
            .filter { it.isNotEmpty() }
            .joinToString("\n")
    }

    private fun paginateText(text: String, charsPerPage: Int): List<NotePage> {
        val clean = text.ifBlank { "Imported document." }
        val chunks = mutableListOf<String>()
        var idx = 0
        while (idx < clean.length && chunks.size < MAX_PDF_PAGES) {
            val end = (idx + charsPerPage).coerceAtMost(clean.length)
            chunks.add(clean.substring(idx, end).trim())
            idx = end
        }
        return chunks.map { chunk ->
            NotePage(
                template = PaperTemplate.RULED,
                paperTheme = PaperTheme.WHITE,
                textAnnotations = listOf(
                    TextAnnotation(
                        x = 48f,
                        y = 56f,
                        text = chunk,
                        fontSizeSp = 15f
                    )
                )
            )
        }
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String? {
        return runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }.getOrNull() ?: uri.lastPathSegment
    }
}
