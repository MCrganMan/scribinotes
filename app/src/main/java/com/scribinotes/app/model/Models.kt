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
enum class PaperTheme(
    val label: String,
    val backgroundArgb: Long,
    val lineArgb: Long,
    val marginArgb: Long,
    val inkDefaultArgb: Long
) {
    WHITE("White", 0xFFFFFFFF, 0xFFD9E2EC, 0xFFEF9A9A, 0xFF1F2933),
    CREAM("Cream", 0xFFFBF5E6, 0xFFE2D7BE, 0xFFE09F87, 0xFF2D2A26),
    DARK("Dark", 0xFF1E222A, 0xFF343B46, 0xFF7C4D4D, 0xFFECEFF4)
}

@Serializable
enum class PaperSizeCategory(val label: String) {
    ISO("ISO A/B/C"),
    NORTH_AMERICAN("North American"),
    ANSI("ANSI"),
    REGIONAL("Regional Papers"),
    PHOTO_PRINT("Photo Print")
}

@Serializable
enum class PaperSizeSpec(
    val label: String,
    val category: PaperSizeCategory,
    val widthPx: Float,
    val heightPx: Float
) {
    // ISO A/B/C
    ISO_A4("ISO A4", PaperSizeCategory.ISO, 794f, 1123f),
    ISO_A5("ISO A5", PaperSizeCategory.ISO, 559f, 794f),
    ISO_A3("ISO A3", PaperSizeCategory.ISO, 1123f, 1587f),
    ISO_B5("ISO B5", PaperSizeCategory.ISO, 665f, 945f),
    ISO_C5("ISO C5", PaperSizeCategory.ISO, 612f, 865f),

    // North American
    US_LETTER("US Letter", PaperSizeCategory.NORTH_AMERICAN, 816f, 1056f),
    US_LEGAL("US Legal", PaperSizeCategory.NORTH_AMERICAN, 816f, 1344f),
    US_TABLOID("Tabloid", PaperSizeCategory.NORTH_AMERICAN, 1056f, 1632f),
    HALF_LETTER("Half Letter", PaperSizeCategory.NORTH_AMERICAN, 528f, 816f),

    // ANSI
    ANSI_A("ANSI A", PaperSizeCategory.ANSI, 816f, 1056f),
    ANSI_B("ANSI B", PaperSizeCategory.ANSI, 1056f, 1632f),
    ANSI_C("ANSI C", PaperSizeCategory.ANSI, 1632f, 2112f),

    // Regional Papers
    JIS_B5("JIS B5", PaperSizeCategory.REGIONAL, 688f, 971f),
    FOOLSCAP("Foolscap", PaperSizeCategory.REGIONAL, 768f, 1248f),
    EXECUTIVE("Executive", PaperSizeCategory.REGIONAL, 696f, 1008f),

    // Photo Print
    PHOTO_4X6("4×6 in", PaperSizeCategory.PHOTO_PRINT, 576f, 864f),
    PHOTO_5X7("5×7 in", PaperSizeCategory.PHOTO_PRINT, 720f, 1008f),
    PHOTO_8X10("8×10 in", PaperSizeCategory.PHOTO_PRINT, 960f, 1200f)
}

@Serializable
enum class CoverDesign(val label: String, val supportsColor: Boolean) {
    CLASSIC_SPINE("Classic Spine", true),
    MINIMAL("Minimal", true),
    GRID_LEATHER("Grid Leather", true),
    PASTEL_BAND("Pastel Band", true),
    RIBBON("Ribbon", true),
    IMPORT_PHOTO("Import Photo", false)
}

@Serializable
enum class ToolType(val label: String) {
    PEN("Pen"),
    PENCIL("Pencil"),
    HIGHLIGHTER("Highlighter"),
    ERASER("Eraser"),
    LASER("Laser"),
    LASSO("Lasso"),
    SHAPE("Shape"),
    TEXT("Text"),
    TAPE("Tape")
}

@Serializable
enum class LaserPointerMode(val label: String) {
    DOT("Dot"),
    TRAIL("Writing")
}

@Serializable
enum class CastingMode(val label: String, val description: String) {
    DEFAULT("Default", "Clean canvas with live zoom & pan"),
    PRESENTATION("Presentation", "Locked centered 100% page while phone zooms"),
    HIDE("Hide", "Solid black or white screen"),
    DUPLICATE("Duplicate", "Mirror entire phone screen")
}

@Serializable
enum class CastingBackground(val label: String, val argb: Long) {
    BLACK("Black", 0xFF000000L),
    WHITE("White", 0xFFFFFFFFL)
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

@Serializable
enum class ShapeType(val label: String) {
    AUTO("Auto"),
    LINE("Line"),
    RECTANGLE("Rectangle"),
    OVAL("Oval")
}

@Serializable
enum class LassoDrawMode(val label: String) {
    FREEHAND("Freehand"),
    SQUARE("Square")
}

@Serializable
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
    TEXT,
    STICKY_NOTE,
    ELEMENT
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
data class PageStickyNote(
    val id: String = UUID.randomUUID().toString(),
    val x: Float,
    val y: Float,
    val width: Float = 180f,
    val height: Float = 160f,
    val text: String = "",
    val colorArgb: Long = 0xFFFFF3B0L,
    val rotationDeg: Float = 0f
)

@Serializable
data class PageElement(
    val id: String = UUID.randomUUID().toString(),
    val x: Float,
    val y: Float,
    val width: Float = 150f,
    val height: Float = 90f,
    val kind: String,
    val label: String = "",
    val colorArgb: Long = 0xFF4355B9L,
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
    val photos: List<PagePhoto> = emptyList(),
    val stickyNotes: List<PageStickyNote> = emptyList(),
    val elements: List<PageElement> = emptyList(),
    val pageWidth: Float = 794f,
    val pageHeight: Float = 1123f,
    val backgroundImagePath: String? = null
)

@Serializable
data class Notebook(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val folder: String = "",
    val coverColorArgb: Long = 0xFF3B6EA5,
    val coverDesign: CoverDesign = CoverDesign.CLASSIC_SPINE,
    val coverImagePath: String? = null,
    val paperSize: PaperSizeSpec = PaperSizeSpec.ISO_A4,
    val isFavorite: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val pages: List<NotePage> = listOf(NotePage()),
    val recordings: List<AudioRecording> = emptyList()
)
