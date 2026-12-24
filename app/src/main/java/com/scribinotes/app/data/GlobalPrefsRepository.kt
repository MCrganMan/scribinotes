package com.scribinotes.app.data

import android.content.Context
import com.scribinotes.app.model.CastingBackground
import com.scribinotes.app.model.CastingMode
import com.scribinotes.app.model.EraserMode
import com.scribinotes.app.model.LaserPointerMode
import com.scribinotes.app.model.LassoDrawMode
import com.scribinotes.app.model.LassoSelectionOutline
import com.scribinotes.app.model.PageLayoutMode
import com.scribinotes.app.model.PenStyle
import com.scribinotes.app.model.ScrollDirection
import com.scribinotes.app.model.ShapeType
import com.scribinotes.app.model.ToolType
import com.scribinotes.app.model.ToolbarPosition
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

@Serializable
data class GlobalToolConfig(
    val toolColors: Map<ToolType, Long> = mapOf(
        ToolType.PEN to 0xFF1F2933L,
        ToolType.PENCIL to 0xFF3E4C59L,
        ToolType.HIGHLIGHTER to 0xFFFFE066L,
        ToolType.SHAPE to 0xFF1F2933L,
        ToolType.TEXT to 0xFF1F2933L,
        ToolType.TAPE to 0xFFF2C94CL,
        ToolType.LASER to 0xFFE53935L
    ),
    val toolWidths: Map<ToolType, Float> = mapOf(
        ToolType.PEN to 4f,
        ToolType.PENCIL to 3.5f,
        ToolType.HIGHLIGHTER to 24f,
        ToolType.SHAPE to 4f
    ),
    val customColors: List<Long> = emptyList(),
    val penStyle: PenStyle = PenStyle.BALLPOINT,
    val shapeType: ShapeType = ShapeType.AUTO,
    val eraserMode: EraserMode = EraserMode.STROKE,
    val eraserSize: Float = 22f,
    val laserPointerMode: LaserPointerMode = LaserPointerMode.DOT,
    val laserColorArgb: Long = 0xFFE53935L,
    val holdForShapeEnabled: Map<ToolType, Boolean> = mapOf(
        ToolType.PEN to true,
        ToolType.PENCIL to true,
        ToolType.HIGHLIGHTER to true
    ),
    val scribbleToEraseEnabled: Map<ToolType, Boolean> = mapOf(
        ToolType.PEN to true,
        ToolType.PENCIL to true,
        ToolType.HIGHLIGHTER to false
    ),
    val lassoDrawMode: LassoDrawMode = LassoDrawMode.FREEHAND,
    val lassoSelectionOutline: LassoSelectionOutline = LassoSelectionOutline.SQUARE,
    val scrollDirection: ScrollDirection = ScrollDirection.HORIZONTAL,
    val pageLayoutMode: PageLayoutMode = PageLayoutMode.SINGLE,
    val seamlessPageContinuation: Boolean = true,
    val toolbarPosition: ToolbarPosition = ToolbarPosition.TOP_CENTER,
    val stylusOnlyMode: Boolean = false,
    val hasSeenStylusPrompt: Boolean = false,
    val castingEnabled: Boolean = true,
    val castingMode: CastingMode = CastingMode.DEFAULT,
    val castingBackground: CastingBackground = CastingBackground.BLACK,
    val customFolders: List<String> = emptyList()
)

class GlobalPrefsRepository(context: Context) {

    private val dir = File(context.filesDir, "scribinotes").apply { mkdirs() }
    private val file = File(dir, "global_config.json")

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = false
    }

    fun load(): GlobalToolConfig {
        return runCatching {
            if (!file.exists()) return GlobalToolConfig()
            val text = file.readText()
            if (text.isBlank()) GlobalToolConfig() else json.decodeFromString<GlobalToolConfig>(text)
        }.getOrElse { GlobalToolConfig() }
    }

    fun save(config: GlobalToolConfig) {
        runCatching {
            val tmp = File(dir, "global_config.json.tmp")
            tmp.writeText(json.encodeToString(config))
            if (!tmp.renameTo(file)) {
                file.writeText(json.encodeToString(config))
                tmp.delete()
            }
        }
    }
}
