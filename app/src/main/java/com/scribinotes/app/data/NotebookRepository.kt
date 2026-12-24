package com.scribinotes.app.data

import android.content.Context
import com.scribinotes.app.model.NotePage
import com.scribinotes.app.model.Notebook
import com.scribinotes.app.model.PaperTemplate
import com.scribinotes.app.model.PaperTheme
import com.scribinotes.app.model.PenStyle
import com.scribinotes.app.model.Stroke
import com.scribinotes.app.model.StrokePoint
import com.scribinotes.app.model.TextAnnotation
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class NotebookRepository(context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    private val storageFile: File by lazy {
        val dir = File(context.filesDir, "scribinotes").apply { mkdirs() }
        File(dir, "notebooks.json")
    }

    fun loadAll(): List<Notebook> {
        if (!storageFile.exists()) {
            val starter = createStarterNotebooks()
            saveAll(starter)
            return starter
        }
        return runCatching {
            val content = storageFile.readText()
            if (content.isBlank()) createStarterNotebooks()
            else json.decodeFromString<List<Notebook>>(content)
        }.getOrElse {
            createStarterNotebooks()
        }
    }

    fun saveAll(notebooks: List<Notebook>) {
        runCatching {
            storageFile.parentFile?.mkdirs()
            val encoded = json.encodeToString(notebooks)
            storageFile.writeText(encoded)
        }
    }

    fun upsert(notebooks: List<Notebook>, notebook: Notebook): List<Notebook> {
        val idx = notebooks.indexOfFirst { it.id == notebook.id }
        val updated = if (idx >= 0) {
            notebooks.toMutableList().apply { set(idx, notebook) }
        } else {
            listOf(notebook) + notebooks
        }
        saveAll(updated)
        return updated
    }

    fun delete(notebooks: List<Notebook>, id: String): List<Notebook> {
        val updated = notebooks.filterNot { it.id == id }
        saveAll(updated)
        return updated
    }

    companion object {
        fun createStarterNotebooks(): List<Notebook> {
            val welcomeStroke = Stroke(
                points = listOf(
                    StrokePoint(80f, 160f, 0.7f),
                    StrokePoint(140f, 130f, 0.9f),
                    StrokePoint(220f, 155f, 1.0f),
                    StrokePoint(310f, 128f, 0.85f),
                    StrokePoint(390f, 152f, 0.75f)
                ),
                colorArgb = 0xFF3B6EA5,
                strokeWidth = 5f,
                penStyle = PenStyle.FOUNTAIN
            )
            val highlightStroke = Stroke(
                points = listOf(
                    StrokePoint(70f, 225f, 1f),
                    StrokePoint(440f, 225f, 1f)
                ),
                colorArgb = 0xFFFFE066,
                strokeWidth = 22f,
                alpha = 0.42f,
                isHighlighter = true
            )
            val page1 = NotePage(
                template = PaperTemplate.RULED,
                paperTheme = PaperTheme.CREAM,
                strokes = listOf(highlightStroke, welcomeStroke),
                textAnnotations = listOf(
                    TextAnnotation(
                        x = 76f,
                        y = 70f,
                        text = "Welcome to ScribiNotes!",
                        colorArgb = 0xFF1F2933,
                        fontSizeSp = 22f
                    ),
                    TextAnnotation(
                        x = 76f,
                        y = 205f,
                        text = "Use the toolbar below to sketch, highlight, erase, lasso-move, draw shapes, or add text.",
                        colorArgb = 0xFF334E68,
                        fontSizeSp = 15f
                    ),
                    TextAnnotation(
                        x = 76f,
                        y = 290f,
                        text = "Tip: Toggle Stylus-only mode in the top bar for palm rejection while writing.",
                        colorArgb = 0xFF52606D,
                        fontSizeSp = 14f
                    )
                )
            )
            val page2 = NotePage(
                template = PaperTemplate.GRID,
                paperTheme = PaperTheme.WHITE,
                textAnnotations = listOf(
                    TextAnnotation(
                        x = 76f,
                        y = 70f,
                        text = "Grid Scratchpad",
                        colorArgb = 0xFF1F2933,
                        fontSizeSp = 20f
                    ),
                    TextAnnotation(
                        x = 76f,
                        y = 120f,
                        text = "Try the Shape tool to draw crisp lines, rectangles, and ovals.",
                        colorArgb = 0xFF52606D,
                        fontSizeSp = 14f
                    )
                )
            )
            return listOf(
                Notebook(
                    title = "Welcome to ScribiNotes",
                    folder = "Getting Started",
                    coverColorArgb = 0xFF2B5B84,
                    isFavorite = true,
                    pages = listOf(page1, page2)
                )
            )
        }
    }
}
