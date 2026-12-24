package com.scribinotes.app.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class PaperTemplate(val label: String) {
    BLANK("Blank"),
    RULED("Ruled"),
    GRID("Grid"),
    DOTTED("Dotted"),
    CORNELL("Cornell")
}

@Serializable
enum class PaperTheme(val label: String, val backgroundArgb: Long, val lineArgb: Long, val marginArgb: Long, val inkDefaultArgb: Long) {
    WHITE("White", 0xFFFFFFFF, 0xFFD9E2EC, 0xFFEF9A9A, 0xFF1F2933),
    CREAM("Cream", 0xFFFBF5E6, 0xFFE2D7BE, 0xFFE09F87, 0xFF2D2A26),
    DARK("Dark", 0xFF1E222A, 0xFF343B46, 0xFF7C4D4D, 0xFFECEFF4)
}

enum class ToolType(val label: String) {
    PEN("Pen"),
    PENCIL("Pencil"),
    HIGHLIGHTER("Highlighter"),
    ERASER("Eraser"),
    LASSO("Lasso"),
    SHAPE("Shape"),
    TEXT("Text"),
    TAPE("Tape")
}

enum class MathToolType(val label: String) {
    RULER("Ruler"),
    PROTRACTOR("Semi-Circle"),
    COMPASS("Circler"),
    TRIANGLE("Triangle")
}

enum class UtilityCategory(val label: String) {
    LASSO("Lasso"),
    PENS("Pens"),
    TOOLS("Tools"),
    RECORDINGS("Recordings")
}

@Serializable
enum class PenStyle(val label: String) {
    BALLPOINT("Ballpoint"),
    FOUNTAIN("Fountain"),
    BRUSH("Brush")
}

enum class ShapeType(val label: String) {
    AUTO("Auto"),
    LINE("Line"),
    RECTANGLE("Rectangle"),
    OVAL("Oval")
}

enum class LassoDrawMode(val label: String) {
    FREEHAND("Freehand"),
    SQUARE("Square")
}

enum class LassoSelectionOutline(val label: String) {
    FREEHAND("Freehand"),
    SQUARE("Square")
}

@Serializable
enum class ScrollDirection(val label: String) {
    HORIZONTAL("Horizontal"),
    VERTICAL("Vertical")
}

@Serializable
enum class PageLayoutMode(val label: String) {
    SINGLE("Single Page"),
    CONTINUOUS("Continuous")
}

@Serializable
enum class ToolbarPosition(val label: String) {
    TOP_LEFT("Top Left"),
    TOP_CENTER("Top Center"),
    TOP_RIGHT("Top Right"),
    CENTER_LEFT("Center Left"),
    CENTER_RIGHT("Center Right"),
    BOTTOM_LEFT("Bottom Left"),
    BOTTOM_CENTER("Bottom Center"),
    BOTTOM_RIGHT("Bottom Right")
}

@Serializable
data class StrokePoint(
    val x: Float,
    val y: Float,
    val pressure: Float = 1f
)

@Serializable
data class Stroke(
    val id: String = UUID.randomUUID().toString(),
    val points: List<StrokePoint>,
    val colorArgb: Long,
    val strokeWidth: Float,
    val alpha: Float = 1f,
    val isHighlighter: Boolean = false,
    val penStyle: PenStyle = PenStyle.BALLPOINT,
    val isShape: Boolean = false,
    val isPencil: Boolean = false
)

@Serializable
data class TapeStrip(
    val id: String = UUID.randomUUID().toString(),
    val startX: Float,
    val startY: Float,
    val endX: Float,
    val endY: Float,
    val thickness: Float = 26f,
    val colorArgb: Long = 0xFFF2C94C,
    val isRevealed: Boolean = false
)

@Serializable
enum class EraserMode(val label: String) {
    STROKE("Stroke"),
    STANDARD("Standard"),
    PRECISION("Precision")
}

enum class SelectedObjectType {
    PHOTO,
    STICKER,
    TEXT
}

data class SelectedObjectRef(
    val type: SelectedObjectType,
    val id: String
)

@Serializable
data class TextAnnotation(
    val id: String = UUID.randomUUID().toString(),
    val x: Float,
    val y: Float,
    val text: String,
    val colorArgb: Long = 0xFF1F2933,
    val fontSizeSp: Float = 16f,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val backgroundArgb: Long? = null,
    val rotationDeg: Float = 0f
)

@Serializable
data class PageSticker(
    val id: String = UUID.randomUUID().toString(),
    val x: Float,
    val y: Float,
    val symbol: String,
    val sizeSp: Float = 44f,
    val rotationDeg: Float = 0f
)

@Serializable
data class PagePhoto(
    val id: String = UUID.randomUUID().toString(),
    val x: Float,
    val y: Float,
    val width: Float = 260f,
    val height: Float = 200f,
    val filePath: String,
    val rotationDeg: Float = 0f
)

@Serializable
data class AudioRecording(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val filePath: String,
    val durationMs: Long,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
data class NotePage(
    val id: String = UUID.randomUUID().toString(),
    val template: PaperTemplate = PaperTemplate.RULED,
    val paperTheme: PaperTheme = PaperTheme.WHITE,
    val strokes: List<Stroke> = emptyList(),
    val textAnnotations: List<TextAnnotation> = emptyList(),
    val tapeStrips: List<TapeStrip> = emptyList(),
    val stickers: List<PageSticker> = emptyList(),
    val photos: List<PagePhoto> = emptyList()
)

@Serializable
data class Notebook(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val folder: String = "General",
    val coverColorArgb: Long = 0xFF3B6EA5,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val pages: List<NotePage> = listOf(NotePage()),
    val recordings: List<AudioRecording> = emptyList()
)
