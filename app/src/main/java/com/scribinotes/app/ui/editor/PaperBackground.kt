package com.scribinotes.app.ui.editor

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.scribinotes.app.model.PaperTemplate
import com.scribinotes.app.model.PaperTheme

fun DrawScope.drawPaperTemplate(
    template: PaperTemplate,
    theme: PaperTheme,
    pageWidth: Float,
    pageHeight: Float
) {
    val bgColor = Color(theme.backgroundArgb)
    val lineColor = Color(theme.lineArgb)
    val marginColor = Color(theme.marginArgb)

    drawRect(color = bgColor, size = androidx.compose.ui.geometry.Size(pageWidth, pageHeight))

    val step = 36f
    when (template) {
        PaperTemplate.BLANK -> Unit
        PaperTemplate.RULED -> {
            var y = step * 2.5f
            while (y < pageHeight - step) {
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(pageWidth, y),
                    strokeWidth = 1.2f
                )
                y += step
            }
            drawLine(
                color = marginColor,
                start = Offset(88f, 0f),
                end = Offset(88f, pageHeight),
                strokeWidth = 1.8f
            )
        }
        PaperTemplate.GRID -> {
            var x = step
            while (x < pageWidth) {
                drawLine(
                    color = lineColor,
                    start = Offset(x, 0f),
                    end = Offset(x, pageHeight),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = step
            while (y < pageHeight) {
                drawLine(
                    color = lineColor,
                    start = Offset(0f, y),
                    end = Offset(pageWidth, y),
                    strokeWidth = 1f
                )
                y += step
            }
        }
        PaperTemplate.DOTTED -> {
            var y = step
            while (y < pageHeight) {
                var x = step
                while (x < pageWidth) {
                    drawCircle(
                        color = lineColor,
                        radius = 2f,
                        center = Offset(x, y)
                    )
                    x += step
                }
                y += step
            }
        }
        PaperTemplate.CORNELL -> {
            val headerY = 120f
            val cueX = pageWidth * 0.28f
            val summaryY = pageHeight - 150f
            drawLine(
                color = marginColor,
                start = Offset(0f, headerY),
                end = Offset(pageWidth, headerY),
                strokeWidth = 1.8f
            )
            drawLine(
                color = marginColor,
                start = Offset(cueX, headerY),
                end = Offset(cueX, summaryY),
                strokeWidth = 1.8f
            )
            drawLine(
                color = marginColor,
                start = Offset(0f, summaryY),
                end = Offset(pageWidth, summaryY),
                strokeWidth = 1.8f
            )
            var y = headerY + step
            while (y < summaryY) {
                drawLine(
                    color = lineColor,
                    start = Offset(cueX, y),
                    end = Offset(pageWidth, y),
                    strokeWidth = 1.2f
                )
                y += step
            }
        }
    }
}
