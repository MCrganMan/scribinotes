package com.scribinotes.app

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
import org.junit.Assert.assertEquals
import org.junit.Test

class NotebookSerializationTest {

    private val json = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
    }

    @Test
    fun notebookRoundTripSerialization_preservesAllFields() {
        val original = Notebook(
            id = "nb-1",
            title = "Physics Notes",
            folder = "School",
            coverColorArgb = 0xFF2B5B84,
            isFavorite = true,
            createdAt = 1000L,
            updatedAt = 2000L,
            pages = listOf(
                NotePage(
                    id = "p-1",
                    template = PaperTemplate.CORNELL,
                    paperTheme = PaperTheme.CREAM,
                    strokes = listOf(
                        Stroke(
                            id = "s-1",
                            points = listOf(
                                StrokePoint(1f, 2f, 0.8f),
                                StrokePoint(10f, 20f, 1.0f)
                            ),
                            colorArgb = 0xFF1F2933,
                            strokeWidth = 4.5f,
                            alpha = 1f,
                            isHighlighter = false,
                            penStyle = PenStyle.FOUNTAIN
                        )
                    ),
                    textAnnotations = listOf(
                        TextAnnotation(
                            id = "t-1",
                            x = 40f,
                            y = 60f,
                            text = "F = ma",
                            colorArgb = 0xFF1F2933,
                            fontSizeSp = 18f
                        )
                    )
                )
            )
        )

        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<Notebook>(encoded)

        assertEquals(original, decoded)
    }
}
