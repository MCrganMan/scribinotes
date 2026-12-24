package com.scribinotes.app.data

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.pdf.PdfDocument
import android.os.Environment
import com.scribinotes.app.model.NotePage
import com.scribinotes.app.model.Notebook
import com.scribinotes.app.model.PaperTemplate
import java.io.File
import java.io.FileOutputStream

object PdfExporter {

    private const val PAGE_WIDTH = 794   // A4-ish at 96dpi
    private const val PAGE_HEIGHT = 1123

    fun exportNotebook(context: Context, notebook: Notebook): Result<File> = runCatching {
        val document = PdfDocument()
        try {
            notebook.pages.forEachIndexed { index, page ->
                val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, index + 1).create()
                val pdfPage = document.startPage(pageInfo)
                drawPageToCanvas(pdfPage.canvas, page, PAGE_WIDTH.toFloat(), PAGE_HEIGHT.toFloat())
                document.finishPage(pdfPage)
            }

            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                ?: File(context.filesDir, "exports")
            dir.mkdirs()
            val safeName = notebook.title
                .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                .trim('_')
                .ifBlank { "scribinotes_export" }
            val outFile = File(dir, "${safeName}.pdf")
            FileOutputStream(outFile).use { stream ->
                document.writeTo(stream)
            }
            outFile
        } finally {
            document.close()
        }
    }

    private fun drawPageToCanvas(canvas: Canvas, page: NotePage, width: Float, height: Float) {
        val theme = page.paperTheme
        canvas.drawColor(theme.backgroundArgb.toInt())

        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.lineArgb.toInt()
            strokeWidth = 1.2f
            style = Paint.Style.STROKE
        }
        val marginPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = theme.marginArgb.toInt()
            strokeWidth = 1.8f
            style = Paint.Style.STROKE
        }

        val step = 36f
        when (page.template) {
            PaperTemplate.BLANK -> Unit
            PaperTemplate.RULED -> {
                var y = step * 2.5f
                while (y < height - step) {
                    canvas.drawLine(0f, y, width, y, linePaint)
                    y += step
                }
                canvas.drawLine(88f, 0f, 88f, height, marginPaint)
            }
            PaperTemplate.GRID -> {
                var x = step
                while (x < width) {
                    canvas.drawLine(x, 0f, x, height, linePaint)
                    x += step
                }
                var y = step
                while (y < height) {
                    canvas.drawLine(0f, y, width, y, linePaint)
                    y += step
                }
            }
            PaperTemplate.DOTTED -> {
                val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = theme.lineArgb.toInt()
                    style = Paint.Style.FILL
                }
                var y = step
                while (y < height) {
                    var x = step
                    while (x < width) {
                        canvas.drawCircle(x, y, 2f, dotPaint)
                        x += step
                    }
                    y += step
                }
            }
            PaperTemplate.CORNELL -> {
                val headerY = 120f
                val cueX = width * 0.28f
                val summaryY = height - 150f
                canvas.drawLine(0f, headerY, width, headerY, marginPaint)
                canvas.drawLine(cueX, headerY, cueX, summaryY, marginPaint)
                canvas.drawLine(0f, summaryY, width, summaryY, marginPaint)
                var y = headerY + step
                while (y < summaryY) {
                    canvas.drawLine(cueX, y, width, y, linePaint)
                    y += step
                }
            }
        }

        // Draw strokes
        for (stroke in page.strokes) {
            val pts = stroke.points
            if (pts.isEmpty()) continue
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = stroke.colorArgb.toInt()
                alpha = (stroke.alpha * 255f).toInt().coerceIn(0, 255)
                strokeWidth = stroke.strokeWidth
                style = Paint.Style.STROKE
                strokeCap = if (stroke.isHighlighter) Paint.Cap.SQUARE else Paint.Cap.ROUND
                strokeJoin = if (stroke.isShape) Paint.Join.MITER else Paint.Join.ROUND
            }
            if (pts.size == 1) {
                paint.style = Paint.Style.FILL
                canvas.drawCircle(pts[0].x, pts[0].y, stroke.strokeWidth * 0.5f, paint)
            } else {
                val path = Path().apply {
                    moveTo(pts[0].x, pts[0].y)
                    if (stroke.isShape) {
                        for (i in 1 until pts.size) {
                            lineTo(pts[i].x, pts[i].y)
                        }
                    } else {
                        for (i in 1 until pts.size) {
                            val prev = pts[i - 1]
                            val curr = pts[i]
                            val mx = (prev.x + curr.x) * 0.5f
                            val my = (prev.y + curr.y) * 0.5f
                            quadTo(prev.x, prev.y, mx, my)
                        }
                        lineTo(pts.last().x, pts.last().y)
                    }
                }
                canvas.drawPath(path, paint)
                if (stroke.isPencil) {
                    val softPaint = Paint(paint).apply {
                        alpha = (stroke.alpha * 0.28f * 255f).toInt().coerceIn(0, 255)
                        strokeWidth = stroke.strokeWidth * 1.35f
                    }
                    canvas.drawPath(path, softPaint)
                }
            }
        }

        // Draw text annotations
        for (annotation in page.textAnnotations) {
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = annotation.colorArgb.toInt()
                textSize = annotation.fontSizeSp * 1.15f
            }
            val lines = annotation.text.split("\n")
            var y = annotation.y + textPaint.textSize
            for (line in lines) {
                canvas.drawText(line, annotation.x, y, textPaint)
                y += textPaint.textSize * 1.35f
            }
        }
    }
}
