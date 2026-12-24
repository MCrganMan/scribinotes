package com.scribinotes.app.ui.editor

import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke as ComposeStroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.scribinotes.app.data.StrokeGeometry
import com.scribinotes.app.model.EraserMode
import com.scribinotes.app.model.LassoDrawMode
import com.scribinotes.app.model.LassoSelectionOutline
import com.scribinotes.app.model.MathToolType
import com.scribinotes.app.model.NotePage
import com.scribinotes.app.model.PagePhoto
import com.scribinotes.app.model.PageSticker
import com.scribinotes.app.model.PenStyle
import com.scribinotes.app.model.SelectedObjectRef
import com.scribinotes.app.model.SelectedObjectType
import com.scribinotes.app.model.ShapeType
import com.scribinotes.app.model.Stroke
import com.scribinotes.app.model.StrokePoint
import com.scribinotes.app.model.TapeStrip
import com.scribinotes.app.model.TextAnnotation
import com.scribinotes.app.model.ToolType
import com.scribinotes.app.ui.theme.GoogleSansFontFamily
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

const val PAGE_WIDTH = 794f
const val PAGE_HEIGHT = 1123f

private const val ZOOM_ENGAGE_DEADZONE = 0.12f
private const val SWIPE_ENGAGE_PX = 24f
private const val SWIPE_COMMIT_PX = 120f
private const val HOLD_ADD_THRESHOLD_PX = 100f
private const val HOLD_ADD_DURATION_MS = 2500L
private const val HOLD_ADD_TICK_MS = 50L
private const val HOLD_SNAP_DELAY_MS = 550L

private val TEXT_COLORS = listOf(
    0xFF1F2933L,
    0xFF1D4ED8L,
    0xFFB91C1CL,
    0xFF047857L,
    0xFF7C3AEDL,
    0xFFB45309L
)

private val TEXT_HIGHLIGHT_COLORS = listOf<Long?>(
    null,
    0xFFFFF3B0L,
    0xFFCDEAC0L,
    0xFFD6E6F2L,
    0xFFFFD6E0L,
    0xFFEDE9FEL
)

@Composable
fun NoteCanvas(
    page: NotePage,
    scale: Float,
    panOffset: Offset,
    onScaleChange: (Float) -> Unit,
    onPanChange: (Offset) -> Unit,
    onScrollInteracted: () -> Unit,
    onZoomInteracted: () -> Unit,
    onPageFocused: () -> Unit = {},
    allowSingleFingerPanWhenStylusOnly: Boolean = true,
    isSinglePageMode: Boolean = false,
    isFirstPage: Boolean = false,
    isLastPage: Boolean = false,
    onSwipeOffsetChange: (Float) -> Unit = {},
    onSwipePrevPage: () -> Unit = {},
    onSwipeNextPage: () -> Unit = {},
    onHoldAddPageProgress: (Float) -> Unit = {},
    onHoldAddPageTriggered: () -> Unit = {},
    activeTool: ToolType,
    activeMathTool: MathToolType? = null,
    onDismissMathTool: () -> Unit = {},
    penStyle: PenStyle,
    shapeType: ShapeType,
    selectedColor: Long,
    tapeColor: Long = 0xFFF2C94CL,
    strokeWidth: Float,
    eraserMode: EraserMode = EraserMode.STROKE,
    eraserSize: Float = 22f,
    holdForShapeEnabled: Boolean = true,
    scribbleToEraseEnabled: Boolean = true,
    lassoDrawMode: LassoDrawMode = LassoDrawMode.FREEHAND,
    lassoSelectionOutline: LassoSelectionOutline = LassoSelectionOutline.SQUARE,
    selectedLassoOutline: List<StrokePoint> = emptyList(),
    stylusOnlyMode: Boolean,
    selectedStrokeIds: Set<String>,
    selectedTextIds: Set<String> = emptySet(),
    selectedStickerIds: Set<String> = emptySet(),
    selectedPhotoIds: Set<String> = emptySet(),
    selectedObject: SelectedObjectRef? = null,
    editSelectedTextTick: Int = 0,
    onSelectObject: (SelectedObjectRef?) -> Unit = {},
    lassoPolygon: List<StrokePoint>,
    onAddStroke: (Stroke) -> Unit,
    onAddTapeStrip: (TapeStrip) -> Unit = {},
    onToggleTapeReveal: (String) -> Unit = {},
    onEraseAt: (Float, Float) -> Boolean,
    onScribbleErase: (FloatArray) -> Boolean = { false },
    onLassoPolygonChange: (List<StrokePoint>) -> Unit,
    onFinalizeLasso: () -> Unit,
    onSnapshotBeforeLassoMove: () -> Unit,
    onMoveSelectedStrokes: (Float, Float) -> Unit,
    onClearLasso: () -> Unit,
    onSaveTextAnnotation: (TextAnnotation) -> Unit,
    onDeleteTextAnnotation: (String) -> Unit,
    onMoveTextAnnotation: (String, Float, Float) -> Unit = { _, _, _ -> },
    onRotateTextAnnotation: (String, Float) -> Unit = { _, _ -> },
    onResizeTextAnnotation: (String, Float) -> Unit = { _, _ -> },
    onMoveSticker: (String, Float, Float) -> Unit = { _, _, _ -> },
    onResizeSticker: (String, Float) -> Unit = { _, _ -> },
    onRotateSticker: (String, Float) -> Unit = { _, _ -> },
    onDeleteSticker: (String) -> Unit = {},
    onMovePhoto: (String, Float, Float) -> Unit = { _, _, _ -> },
    onResizePhoto: (String, Float, Float) -> Unit = { _, _, _ -> },
    onRotatePhoto: (String, Float) -> Unit = { _, _ -> },
    onDeletePhoto: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var activePoints by remember(page.id) { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var activeSnappedShape by remember(page.id) { mutableStateOf(false) }
    var shapeStart by remember(page.id) { mutableStateOf<StrokePoint?>(null) }
    var shapeEnd by remember(page.id) { mutableStateOf<StrokePoint?>(null) }
    var tapeStart by remember(page.id) { mutableStateOf<Offset?>(null) }
    var tapeEnd by remember(page.id) { mutableStateOf<Offset?>(null) }
    var eraserCursorPagePos by remember(page.id) { mutableStateOf<Offset?>(null) }

    var editingText by remember(page.id) { mutableStateOf<TextAnnotation?>(null) }

    LaunchedEffect(editSelectedTextTick) {
        if (editSelectedTextTick > 0 && selectedObject?.type == SelectedObjectType.TEXT) {
            editingText = page.textAnnotations.find { it.id == selectedObject.id }
        }
    }

    var mathToolTransform by remember(activeMathTool) {
        mutableStateOf(
            if (activeMathTool != null) defaultMathToolTransform(activeMathTool)
            else MathToolTransform()
        )
    }

    val currentTool by rememberUpdatedState(activeTool)
    val currentMathTool by rememberUpdatedState(activeMathTool)
    val currentMathTransform by rememberUpdatedState(mathToolTransform)
    val currentPenStyle by rememberUpdatedState(penStyle)
    val currentShapeType by rememberUpdatedState(shapeType)
    val currentColor by rememberUpdatedState(selectedColor)
    val currentTapeColor by rememberUpdatedState(tapeColor)
    val currentWidth by rememberUpdatedState(strokeWidth)
    val currentEraserMode by rememberUpdatedState(eraserMode)
    val currentEraserSize by rememberUpdatedState(eraserSize)
    val currentHoldForShape by rememberUpdatedState(holdForShapeEnabled)
    val currentScribbleToErase by rememberUpdatedState(scribbleToEraseEnabled)
    val currentLassoDrawMode by rememberUpdatedState(lassoDrawMode)
    val currentSelectedLassoOutline by rememberUpdatedState(selectedLassoOutline)
    val currentStylusOnly by rememberUpdatedState(stylusOnlyMode)
    val currentSelectedIds by rememberUpdatedState(selectedStrokeIds)
    val currentSelectedTextIds by rememberUpdatedState(selectedTextIds)
    val currentSelectedStickerIds by rememberUpdatedState(selectedStickerIds)
    val currentSelectedPhotoIds by rememberUpdatedState(selectedPhotoIds)
    val currentSelectedObject by rememberUpdatedState(selectedObject)
    val currentPage by rememberUpdatedState(page)
    val currentScale by rememberUpdatedState(scale)
    val currentPan by rememberUpdatedState(panOffset)
    val currentIsSinglePage by rememberUpdatedState(isSinglePageMode)
    val currentIsFirstPage by rememberUpdatedState(isFirstPage)
    val currentIsLastPage by rememberUpdatedState(isLastPage)

    val density = LocalDensity.current
    val gestureScope = rememberCoroutineScope()

    fun screenToPage(pos: Offset): Offset = Offset(
        x = (pos.x - currentPan.x) / currentScale,
        y = (pos.y - currentPan.y) / currentScale
    )

    fun isInsidePage(pos: Offset): Boolean =
        pos.x in 0f..PAGE_WIDTH && pos.y in 0f..PAGE_HEIGHT

    fun clampToPage(pos: Offset): Offset = Offset(
        x = pos.x.coerceIn(0f, PAGE_WIDTH),
        y = pos.y.coerceIn(0f, PAGE_HEIGHT)
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE0DDD5))
            .pointerInput(page.id, allowSingleFingerPanWhenStylusOnly, isSinglePageMode) {
                awaitEachGesture {
                    val firstDown = awaitFirstDown(requireUnconsumed = false)
                    onPageFocused()
                    val isStylus = firstDown.type == PointerType.Stylus ||
                        firstDown.type == PointerType.Eraser
                    val startPagePos = screenToPage(firstDown.position)

                    var holdAddJob: Job? = null
                    var holdAddTriggered = false
                    var holdSnapJob: Job? = null
                    var snappedToShape = false

                    fun cancelHoldAdd() {
                        holdAddJob?.cancel()
                        holdAddJob = null
                        onHoldAddPageProgress(0f)
                    }

                    fun cancelHoldSnap() {
                        holdSnapJob?.cancel()
                        holdSnapJob = null
                    }

                    fun updateHoldAdd(totalDx: Float) {
                        if (currentIsSinglePage && currentIsLastPage && totalDx < -HOLD_ADD_THRESHOLD_PX) {
                            if (holdAddJob == null && !holdAddTriggered) {
                                holdAddJob = gestureScope.launch {
                                    var elapsed = 0L
                                    while (elapsed < HOLD_ADD_DURATION_MS) {
                                        onHoldAddPageProgress((elapsed.toFloat() / HOLD_ADD_DURATION_MS).coerceIn(0f, 1f))
                                        delay(HOLD_ADD_TICK_MS)
                                        elapsed += HOLD_ADD_TICK_MS
                                    }
                                    holdAddTriggered = true
                                    onHoldAddPageProgress(0f)
                                    onSwipeOffsetChange(0f)
                                    onHoldAddPageTriggered()
                                }
                            }
                        } else {
                            cancelHoldAdd()
                        }
                    }

                    fun applyPageSwipe(totalDx: Float) {
                        val damped = when {
                            totalDx < 0f && currentIsLastPage -> totalDx * 0.35f
                            totalDx > 0f && currentIsFirstPage -> totalDx * 0.35f
                            else -> totalDx
                        }
                        onSwipeOffsetChange(damped)
                        onScrollInteracted()
                        updateHoldAdd(totalDx)
                    }

                    fun finishPageSwipe(totalDx: Float) {
                        val wasTriggered = holdAddTriggered
                        cancelHoldAdd()
                        onSwipeOffsetChange(0f)
                        if (!wasTriggered) {
                            when {
                                totalDx < -SWIPE_COMMIT_PX && !currentIsLastPage -> onSwipeNextPage()
                                totalDx > SWIPE_COMMIT_PX && !currentIsFirstPage -> onSwipePrevPage()
                            }
                        }
                    }

                    if (currentStylusOnly && !isStylus && allowSingleFingerPanWhenStylusOnly) {
                        var lastPos = firstDown.position
                        var totalDx = 0f
                        var totalDy = 0f
                        var swipingPage = false
                        var zoomEngaged = false
                        var cumulativeZoom = 1f
                        var hadMultiTouch = false

                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val pressed = event.changes.filter { it.pressed }
                                if (pressed.isEmpty()) break
                                if (holdAddTriggered) {
                                    pressed.forEach { it.consume() }
                                    continue
                                }

                                if (pressed.size >= 2) {
                                    hadMultiTouch = true
                                    val zoomChange = event.calculateZoom()
                                    val panChange = event.calculatePan()
                                    cumulativeZoom *= zoomChange
                                    if (!zoomEngaged && abs(cumulativeZoom - 1f) > ZOOM_ENGAGE_DEADZONE) {
                                        zoomEngaged = true
                                        if (swipingPage) {
                                            cancelHoldAdd()
                                            onSwipeOffsetChange(0f)
                                            swipingPage = false
                                        }
                                    }

                                    if (zoomEngaged) {
                                        val centroid = event.calculateCentroid(useCurrent = false)
                                        val oldScale = currentScale
                                        val newScale = (oldScale * zoomChange).coerceIn(0.5f, 4f)
                                        val factor = newScale / oldScale
                                        val newPan = if (centroid != Offset.Unspecified) {
                                            (currentPan - centroid) * factor + centroid + panChange
                                        } else {
                                            currentPan + panChange
                                        }
                                        onScaleChange(newScale)
                                        onPanChange(newPan)
                                        onZoomInteracted()
                                    } else {
                                        val viewportW = size.width.toFloat()
                                        val scaledPageW = PAGE_WIDTH * currentScale
                                        if (currentIsSinglePage && scaledPageW <= viewportW + 4f) {
                                            totalDx += panChange.x
                                            totalDy += panChange.y
                                            if (swipingPage || (abs(totalDx) > abs(totalDy) && abs(totalDx) > SWIPE_ENGAGE_PX)) {
                                                swipingPage = true
                                                applyPageSwipe(totalDx)
                                            } else if (panChange != Offset.Zero) {
                                                onPanChange(currentPan + panChange)
                                                onScrollInteracted()
                                            }
                                        } else if (currentIsSinglePage) {
                                            val maxPanX = 0f
                                            val minPanX = viewportW - scaledPageW
                                            if (swipingPage) {
                                                totalDx += panChange.x
                                                if ((totalDx < 0f && currentPan.x >= maxPanX - 1f && totalDx > -4f) ||
                                                    (totalDx > 0f && currentPan.x <= minPanX + 1f && totalDx < 4f)
                                                ) {
                                                    swipingPage = false
                                                    cancelHoldAdd()
                                                    onSwipeOffsetChange(0f)
                                                    totalDx = 0f
                                                } else {
                                                    applyPageSwipe(totalDx)
                                                }
                                            } else {
                                                val nextPanX = currentPan.x + panChange.x
                                                if (nextPanX < minPanX && abs(panChange.x) >= abs(panChange.y)) {
                                                    onPanChange(Offset(minPanX, currentPan.y + panChange.y))
                                                    totalDx += (nextPanX - minPanX)
                                                    swipingPage = true
                                                    applyPageSwipe(totalDx)
                                                } else if (nextPanX > maxPanX && abs(panChange.x) >= abs(panChange.y)) {
                                                    onPanChange(Offset(maxPanX, currentPan.y + panChange.y))
                                                    totalDx += (nextPanX - maxPanX)
                                                    swipingPage = true
                                                    applyPageSwipe(totalDx)
                                                } else if (panChange != Offset.Zero) {
                                                    onPanChange(Offset(nextPanX.coerceIn(minPanX, maxPanX), currentPan.y + panChange.y))
                                                    onScrollInteracted()
                                                }
                                            }
                                        } else if (panChange != Offset.Zero) {
                                            onPanChange(currentPan + panChange)
                                            onScrollInteracted()
                                        }
                                    }
                                    pressed.forEach { it.consume() }
                                } else if (!hadMultiTouch) {
                                    val delta = pressed.first().position - lastPos
                                    lastPos = pressed.first().position
                                    val viewportW = size.width.toFloat()
                                    val scaledPageW = PAGE_WIDTH * currentScale

                                    if (currentIsSinglePage && scaledPageW <= viewportW + 4f) {
                                        totalDx += delta.x
                                        totalDy += delta.y
                                        if (swipingPage || (abs(totalDx) > abs(totalDy) && abs(totalDx) > SWIPE_ENGAGE_PX)) {
                                            swipingPage = true
                                            applyPageSwipe(totalDx)
                                        } else if (delta != Offset.Zero) {
                                            onPanChange(currentPan + delta)
                                            onScrollInteracted()
                                        }
                                    } else if (currentIsSinglePage) {
                                        val maxPanX = 0f
                                        val minPanX = viewportW - scaledPageW
                                        if (swipingPage) {
                                            totalDx += delta.x
                                            if ((totalDx < 0f && currentPan.x >= maxPanX - 1f && totalDx > -4f) ||
                                                (totalDx > 0f && currentPan.x <= minPanX + 1f && totalDx < 4f)
                                            ) {
                                                swipingPage = false
                                                cancelHoldAdd()
                                                onSwipeOffsetChange(0f)
                                                totalDx = 0f
                                            } else {
                                                applyPageSwipe(totalDx)
                                            }
                                        } else {
                                            val nextPanX = currentPan.x + delta.x
                                            if (nextPanX < minPanX && abs(delta.x) >= abs(delta.y)) {
                                                onPanChange(Offset(minPanX, currentPan.y + delta.y))
                                                totalDx += (nextPanX - minPanX)
                                                swipingPage = true
                                                applyPageSwipe(totalDx)
                                            } else if (nextPanX > maxPanX && abs(delta.x) >= abs(delta.y)) {
                                                onPanChange(Offset(maxPanX, currentPan.y + delta.y))
                                                totalDx += (nextPanX - maxPanX)
                                                swipingPage = true
                                                applyPageSwipe(totalDx)
                                            } else if (delta != Offset.Zero) {
                                                onPanChange(Offset(nextPanX.coerceIn(minPanX, maxPanX), currentPan.y + delta.y))
                                                onScrollInteracted()
                                            }
                                        }
                                    } else if (delta != Offset.Zero) {
                                        onPanChange(currentPan + delta)
                                        onScrollInteracted()
                                    }
                                    pressed.first().consume()
                                }
                            }
                        } finally {
                            if (swipingPage) {
                                finishPageSwipe(totalDx)
                            } else {
                                cancelHoldAdd()
                            }
                        }
                        return@awaitEachGesture
                    }

                    if (currentStylusOnly && !isStylus && !allowSingleFingerPanWhenStylusOnly) {
                        return@awaitEachGesture
                    }

                    val tool = currentTool
                    val isAutoShapeTool = tool == ToolType.SHAPE && currentShapeType == ShapeType.AUTO

                    if ((tool == ToolType.PEN || tool == ToolType.PENCIL || tool == ToolType.HIGHLIGHTER ||
                            tool == ToolType.SHAPE || tool == ToolType.TAPE) &&
                        !isInsidePage(startPagePos)
                    ) {
                        return@awaitEachGesture
                    }

                    val initialPressure = firstDown.pressure.takeIf { it > 0f } ?: 1f
                    var movingLasso = false
                    var lastLassoPagePos = startPagePos
                    val lassoStartPoint = StrokePoint(clampToPage(startPagePos).x, clampToPage(startPagePos).y)
                    val localLasso = mutableListOf<StrokePoint>()
                    val localPoints = mutableListOf<StrokePoint>()
                    activeSnappedShape = false

                    // Math tool direct edge-snap state
                    var lockedMathEdge = -1
                    var snappingToMath = false
                    fun maybeSnapToMathTool(pt: Offset, pressure: Float): StrokePoint {
                        val mTool = currentMathTool ?: return StrokePoint(pt.x, pt.y, pressure)
                        val mT = currentMathTransform
                        val aRad = (mT.angleDeg * PI / 180.0).toFloat()
                        val snapped = StrokeGeometry.snapPointToMathTool(
                            tool = mTool,
                            cx = mT.centerX,
                            cy = mT.centerY,
                            angleRad = aRad,
                            sizeParam = mT.sizeParam,
                            px = pt.x,
                            py = pt.y,
                            snapEdgeIndex = lockedMathEdge
                        )
                        return if (snapped != null) {
                            lockedMathEdge = snapped.second
                            snappingToMath = true
                            snapped.first.copy(
                                x = snapped.first.x.coerceIn(0f, PAGE_WIDTH),
                                y = snapped.first.y.coerceIn(0f, PAGE_HEIGHT),
                                pressure = pressure
                            )
                        } else {
                            StrokePoint(pt.x, pt.y, pressure)
                        }
                    }

                    fun scheduleHoldSnap() {
                        if (snappedToShape || snappingToMath || !currentHoldForShape) return
                        cancelHoldSnap()
                        holdSnapJob = gestureScope.launch {
                            delay(HOLD_SNAP_DELAY_MS)
                            val recognized = StrokeGeometry.recognizeAndSnapShape(localPoints)
                            if (recognized != null) {
                                localPoints.clear()
                                localPoints.addAll(recognized)
                                activePoints = recognized
                                activeSnappedShape = true
                                snappedToShape = true
                            }
                        }
                    }

                    if (currentSelectedObject != null && tool != ToolType.TEXT) {
                        onSelectObject(null)
                    }

                    when (tool) {
                        ToolType.PEN, ToolType.PENCIL, ToolType.HIGHLIGHTER -> {
                            val firstPt = maybeSnapToMathTool(startPagePos, initialPressure)
                            localPoints.add(firstPt)
                            activePoints = localPoints.toList()
                        }
                        ToolType.SHAPE -> {
                            if (isAutoShapeTool) {
                                localPoints.add(StrokePoint(startPagePos.x, startPagePos.y, 1f))
                                activePoints = localPoints.toList()
                            } else {
                                val sp = StrokePoint(startPagePos.x, startPagePos.y, 1f)
                                shapeStart = sp
                                shapeEnd = sp
                            }
                        }
                        ToolType.TAPE -> {
                            tapeStart = startPagePos
                            tapeEnd = startPagePos
                        }
                        ToolType.ERASER -> {
                            eraserCursorPagePos = startPagePos
                            onEraseAt(startPagePos.x, startPagePos.y)
                        }
                        ToolType.LASSO -> {
                            val selected = currentPage.strokes.filter { it.id in currentSelectedIds }
                            val selectedTexts = currentPage.textAnnotations.filter { it.id in currentSelectedTextIds }
                            val selectedStickers = currentPage.stickers.filter { it.id in currentSelectedStickerIds }
                            val selectedPhotos = currentPage.photos.filter { it.id in currentSelectedPhotoIds }
                            val hasAnySelected = selected.isNotEmpty() || selectedTexts.isNotEmpty() ||
                                selectedStickers.isNotEmpty() || selectedPhotos.isNotEmpty()
                            val bbox = StrokeGeometry.boundingBox(selected)
                            val insidePolygon = currentSelectedLassoOutline.size >= 3 &&
                                StrokeGeometry.isPointInPolygon(startPagePos.x, startPagePos.y, currentSelectedLassoOutline)
                            val insideBox = bbox != null &&
                                startPagePos.x in (bbox[0] - 18f)..(bbox[2] + 18f) &&
                                startPagePos.y in (bbox[1] - 18f)..(bbox[3] + 18f)
                            val insidePhoto = selectedPhotos.any {
                                startPagePos.x in (it.x - 12f)..(it.x + it.width + 12f) &&
                                    startPagePos.y in (it.y - 12f)..(it.y + it.height + 12f)
                            }
                            val insideSticker = selectedStickers.any {
                                startPagePos.x in (it.x - 16f)..(it.x + it.sizeSp * 1.6f + 16f) &&
                                    startPagePos.y in (it.y - 16f)..(it.y + it.sizeSp * 1.6f + 16f)
                            }
                            val insideText = selectedTexts.any {
                                startPagePos.x in (it.x - 16f)..(it.x + 180f) &&
                                    startPagePos.y in (it.y - 16f)..(it.y + 64f)
                            }
                            if (hasAnySelected && (insidePolygon || insideBox || insidePhoto || insideSticker || insideText)) {
                                movingLasso = true
                                lastLassoPagePos = startPagePos
                                onSnapshotBeforeLassoMove()
                            } else {
                                onClearLasso()
                                localLasso.add(lassoStartPoint)
                                onLassoPolygonChange(localLasso.toList())
                            }
                        }
                        ToolType.TEXT -> Unit
                    }

                    var multiTouch = false
                    var zoomEngaged = false
                    var cumulativeZoom = 1f
                    var swipeDx = 0f
                    var swipeDy = 0f
                    var swipingPage = false
                    var textLastPos = firstDown.position
                    var textDragDist = 0f

                    try {
                        while (true) {
                            val event = awaitPointerEvent()
                            val pressed = event.changes.filter { it.pressed }
                            if (pressed.isEmpty()) break
                            if (holdAddTriggered) {
                                pressed.forEach { it.consume() }
                                continue
                            }

                            if (pressed.size >= 2) {
                                multiTouch = true
                                cancelHoldSnap()
                                activePoints = emptyList()
                                activeSnappedShape = false
                                shapeStart = null
                                shapeEnd = null
                                tapeStart = null
                                tapeEnd = null
                                eraserCursorPagePos = null
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()
                                cumulativeZoom *= zoomChange
                                if (!zoomEngaged && abs(cumulativeZoom - 1f) > ZOOM_ENGAGE_DEADZONE) {
                                    zoomEngaged = true
                                    if (swipingPage) {
                                        cancelHoldAdd()
                                        onSwipeOffsetChange(0f)
                                        swipingPage = false
                                    }
                                }

                                if (zoomEngaged) {
                                    val centroid = event.calculateCentroid(useCurrent = false)
                                    val oldScale = currentScale
                                    val newScale = (oldScale * zoomChange).coerceIn(0.5f, 4f)
                                    val factor = newScale / oldScale
                                    val newPan = if (centroid != Offset.Unspecified) {
                                        (currentPan - centroid) * factor + centroid + panChange
                                    } else {
                                        currentPan + panChange
                                    }
                                    onScaleChange(newScale)
                                    onPanChange(newPan)
                                    onZoomInteracted()
                                } else {
                                    val viewportW = size.width.toFloat()
                                    val scaledPageW = PAGE_WIDTH * currentScale
                                    if (currentIsSinglePage && scaledPageW <= viewportW + 4f) {
                                        swipeDx += panChange.x
                                        swipeDy += panChange.y
                                        if (swipingPage || (abs(swipeDx) > abs(swipeDy) && abs(swipeDx) > SWIPE_ENGAGE_PX)) {
                                            swipingPage = true
                                            applyPageSwipe(swipeDx)
                                        } else if (panChange != Offset.Zero) {
                                            onPanChange(currentPan + panChange)
                                            onScrollInteracted()
                                        }
                                    } else if (currentIsSinglePage) {
                                        val maxPanX = 0f
                                        val minPanX = viewportW - scaledPageW
                                        if (swipingPage) {
                                            swipeDx += panChange.x
                                            if ((swipeDx < 0f && currentPan.x >= maxPanX - 1f && swipeDx > -4f) ||
                                                (swipeDx > 0f && currentPan.x <= minPanX + 1f && swipeDx < 4f)
                                            ) {
                                                swipingPage = false
                                                cancelHoldAdd()
                                                onSwipeOffsetChange(0f)
                                                swipeDx = 0f
                                            } else {
                                                applyPageSwipe(swipeDx)
                                            }
                                        } else {
                                            val nextPanX = currentPan.x + panChange.x
                                            if (nextPanX < minPanX && abs(panChange.x) >= abs(panChange.y)) {
                                                onPanChange(Offset(minPanX, currentPan.y + panChange.y))
                                                swipeDx += (nextPanX - minPanX)
                                                swipingPage = true
                                                applyPageSwipe(swipeDx)
                                            } else if (nextPanX > maxPanX && abs(panChange.x) >= abs(panChange.y)) {
                                                onPanChange(Offset(maxPanX, currentPan.y + panChange.y))
                                                swipeDx += (nextPanX - maxPanX)
                                                swipingPage = true
                                                applyPageSwipe(swipeDx)
                                            } else if (panChange != Offset.Zero) {
                                                onPanChange(Offset(nextPanX.coerceIn(minPanX, maxPanX), currentPan.y + panChange.y))
                                                onScrollInteracted()
                                            }
                                        }
                                    } else if (panChange != Offset.Zero) {
                                        onPanChange(currentPan + panChange)
                                        onScrollInteracted()
                                    }
                                }
                                pressed.forEach { it.consume() }
                                continue
                            }

                            if (multiTouch) continue

                            val change = pressed.first()
                            val pagePos = screenToPage(change.position)
                            val clampedPos = clampToPage(pagePos)
                            val pressure = change.pressure.takeIf { it > 0f } ?: 1f

                            when (tool) {
                                ToolType.PEN, ToolType.PENCIL, ToolType.HIGHLIGHTER -> {
                                    val candidate = if (snappingToMath) {
                                        maybeSnapToMathTool(pagePos, pressure)
                                    } else {
                                        StrokePoint(clampedPos.x, clampedPos.y, pressure)
                                    }
                                    val last = localPoints.lastOrNull()
                                    val dist = if (last != null) hypot(candidate.x - last.x, candidate.y - last.y) else 999f
                                    if (!snappedToShape && dist >= 1.5f) {
                                        localPoints.add(candidate)
                                        activePoints = localPoints.toList()
                                        if (!snappingToMath && dist >= 6f) {
                                            scheduleHoldSnap()
                                        }
                                    }
                                }
                                ToolType.SHAPE -> {
                                    if (isAutoShapeTool) {
                                        val last = localPoints.lastOrNull()
                                        val dist = if (last != null) hypot(clampedPos.x - last.x, clampedPos.y - last.y) else 999f
                                        if (dist >= 1.5f) {
                                            localPoints.add(StrokePoint(clampedPos.x, clampedPos.y, 1f))
                                            activePoints = localPoints.toList()
                                        }
                                    } else {
                                        shapeEnd = StrokePoint(clampedPos.x, clampedPos.y, 1f)
                                    }
                                }
                                ToolType.TAPE -> {
                                    tapeEnd = clampedPos
                                }
                                ToolType.ERASER -> {
                                    eraserCursorPagePos = pagePos
                                    onEraseAt(pagePos.x, pagePos.y)
                                }
                                ToolType.LASSO -> {
                                    if (movingLasso) {
                                        val dx = clampedPos.x - lastLassoPagePos.x
                                        val dy = clampedPos.y - lastLassoPagePos.y
                                        lastLassoPagePos = clampedPos
                                        onMoveSelectedStrokes(dx, dy)
                                    } else if (currentLassoDrawMode == LassoDrawMode.SQUARE) {
                                        val rectPts = StrokeGeometry.generateShapePoints(
                                            ShapeType.RECTANGLE,
                                            lassoStartPoint,
                                            StrokePoint(clampedPos.x, clampedPos.y)
                                        )
                                        localLasso.clear()
                                        localLasso.addAll(rectPts)
                                        onLassoPolygonChange(rectPts)
                                    } else {
                                        localLasso.add(StrokePoint(clampedPos.x, clampedPos.y))
                                        onLassoPolygonChange(localLasso.toList())
                                    }
                                }
                                ToolType.TEXT -> {
                                    // Single-finger drag pans (or swipes pages in single-page mode)
                                    val delta = change.position - textLastPos
                                    textLastPos = change.position
                                    textDragDist += hypot(delta.x, delta.y)
                                    if (textDragDist >= 10f) {
                                        val viewportW = size.width.toFloat()
                                        val scaledPageW = PAGE_WIDTH * currentScale
                                        if (currentIsSinglePage && scaledPageW <= viewportW + 4f) {
                                            swipeDx += delta.x
                                            swipeDy += delta.y
                                            if (swipingPage || (abs(swipeDx) > abs(swipeDy) && abs(swipeDx) > SWIPE_ENGAGE_PX)) {
                                                swipingPage = true
                                                applyPageSwipe(swipeDx)
                                            } else if (delta != Offset.Zero) {
                                                onPanChange(currentPan + delta)
                                                onScrollInteracted()
                                            }
                                        } else if (currentIsSinglePage) {
                                            val maxPanX = 0f
                                            val minPanX = viewportW - scaledPageW
                                            if (swipingPage) {
                                                swipeDx += delta.x
                                                applyPageSwipe(swipeDx)
                                            } else {
                                                val nextPanX = currentPan.x + delta.x
                                                if (nextPanX < minPanX && abs(delta.x) >= abs(delta.y)) {
                                                    onPanChange(Offset(minPanX, currentPan.y + delta.y))
                                                    swipeDx += (nextPanX - minPanX)
                                                    swipingPage = true
                                                    applyPageSwipe(swipeDx)
                                                } else if (nextPanX > maxPanX && abs(delta.x) >= abs(delta.y)) {
                                                    onPanChange(Offset(maxPanX, currentPan.y + delta.y))
                                                    swipeDx += (nextPanX - maxPanX)
                                                    swipingPage = true
                                                    applyPageSwipe(swipeDx)
                                                } else if (delta != Offset.Zero) {
                                                    onPanChange(Offset(nextPanX.coerceIn(minPanX, maxPanX), currentPan.y + delta.y))
                                                    onScrollInteracted()
                                                }
                                            }
                                        } else if (delta != Offset.Zero) {
                                            onPanChange(currentPan + delta)
                                            onScrollInteracted()
                                        }
                                    }
                                }
                            }
                            change.consume()
                        }
                    } finally {
                        eraserCursorPagePos = null
                        cancelHoldSnap()
                        if (swipingPage) {
                            finishPageSwipe(swipeDx)
                        } else {
                            cancelHoldAdd()
                        }
                    }

                    if (!multiTouch) {
                        when (tool) {
                            ToolType.PEN, ToolType.PENCIL -> {
                                if (localPoints.isNotEmpty()) {
                                    val didErase = if (!snappedToShape && !snappingToMath && currentScribbleToErase &&
                                        StrokeGeometry.isScribbleGesture(localPoints)
                                    ) {
                                        val bounds = StrokeGeometry.pointsBounds(localPoints)
                                        if (bounds != null) onScribbleErase(bounds) else false
                                    } else {
                                        false
                                    }
                                    if (!didErase) {
                                        val isPencilTool = tool == ToolType.PENCIL
                                        onAddStroke(
                                            Stroke(
                                                points = localPoints.toList(),
                                                colorArgb = currentColor,
                                                strokeWidth = if (isPencilTool) (currentWidth * 0.85f).coerceAtLeast(1.8f) else currentWidth,
                                                alpha = if (isPencilTool) 0.78f else 1f,
                                                isHighlighter = false,
                                                penStyle = currentPenStyle,
                                                isShape = snappedToShape || snappingToMath,
                                                isPencil = isPencilTool
                                            )
                                        )
                                    }
                                }
                                activePoints = emptyList()
                                activeSnappedShape = false
                            }
                            ToolType.HIGHLIGHTER -> {
                                if (localPoints.isNotEmpty()) {
                                    val didErase = if (!snappedToShape && !snappingToMath && currentScribbleToErase &&
                                        StrokeGeometry.isScribbleGesture(localPoints)
                                    ) {
                                        val bounds = StrokeGeometry.pointsBounds(localPoints)
                                        if (bounds != null) onScribbleErase(bounds) else false
                                    } else {
                                        false
                                    }
                                    if (!didErase) {
                                        onAddStroke(
                                            Stroke(
                                                points = localPoints.toList(),
                                                colorArgb = currentColor,
                                                strokeWidth = currentWidth.coerceAtLeast(12f),
                                                alpha = 0.38f,
                                                isHighlighter = true,
                                                penStyle = PenStyle.BALLPOINT,
                                                isShape = snappedToShape || snappingToMath
                                            )
                                        )
                                    }
                                }
                                activePoints = emptyList()
                                activeSnappedShape = false
                            }
                            ToolType.TAPE -> {
                                val ts = tapeStart
                                val te = tapeEnd
                                if (ts != null && te != null) {
                                    val dragDist = hypot(te.x - ts.x, te.y - ts.y)
                                    if (dragDist < 14f) {
                                        val hit = currentPage.tapeStrips.lastOrNull {
                                            StrokeGeometry.isTapeHit(it, ts.x, ts.y, extraRadius = 10f)
                                        }
                                        if (hit != null) {
                                            onToggleTapeReveal(hit.id)
                                        }
                                    } else {
                                        onAddTapeStrip(
                                            TapeStrip(
                                                startX = ts.x,
                                                startY = ts.y,
                                                endX = te.x,
                                                endY = te.y,
                                                thickness = 26f,
                                                colorArgb = currentTapeColor
                                            )
                                        )
                                    }
                                }
                                tapeStart = null
                                tapeEnd = null
                            }
                            ToolType.SHAPE -> {
                                if (isAutoShapeTool) {
                                    if (localPoints.size >= 2) {
                                        val snapped = StrokeGeometry.recognizeAndSnapShape(localPoints)
                                            ?: listOf(
                                                localPoints.first().copy(pressure = 1f),
                                                localPoints.last().copy(pressure = 1f)
                                            )
                                        onAddStroke(
                                            Stroke(
                                                points = snapped,
                                                colorArgb = currentColor,
                                                strokeWidth = currentWidth,
                                                alpha = 1f,
                                                isHighlighter = false,
                                                penStyle = PenStyle.BALLPOINT,
                                                isShape = true
                                            )
                                        )
                                    }
                                    activePoints = emptyList()
                                    activeSnappedShape = false
                                } else {
                                    val start = shapeStart
                                    val end = shapeEnd
                                    if (start != null && end != null) {
                                        val pts = StrokeGeometry.generateShapePoints(currentShapeType, start, end)
                                        onAddStroke(
                                            Stroke(
                                                points = pts,
                                                colorArgb = currentColor,
                                                strokeWidth = currentWidth,
                                                alpha = 1f,
                                                isHighlighter = false,
                                                penStyle = PenStyle.BALLPOINT,
                                                isShape = true
                                            )
                                        )
                                    }
                                    shapeStart = null
                                    shapeEnd = null
                                }
                            }
                            ToolType.LASSO -> {
                                if (!movingLasso && localLasso.size >= 3) {
                                    onFinalizeLasso()
                                } else if (!movingLasso) {
                                    onLassoPolygonChange(emptyList())
                                }
                            }
                            ToolType.TEXT -> {
                                if (!swipingPage && textDragDist < 14f && isInsidePage(startPagePos)) {
                                    editingText = TextAnnotation(
                                        x = startPagePos.x.coerceIn(16f, PAGE_WIDTH - 120f),
                                        y = startPagePos.y.coerceIn(16f, PAGE_HEIGHT - 60f),
                                        text = "",
                                        colorArgb = currentColor,
                                        fontSizeSp = 16f
                                    )
                                }
                            }
                            ToolType.ERASER -> Unit
                        }
                    }
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            withTransform({
                translate(left = panOffset.x, top = panOffset.y)
                scale(scaleX = scale, scaleY = scale, pivot = Offset.Zero)
            }) {
                drawRect(
                    color = Color.Black.copy(alpha = 0.14f),
                    topLeft = Offset(6f, 8f),
                    size = Size(PAGE_WIDTH, PAGE_HEIGHT)
                )

                clipRect(
                    left = 0f,
                    top = 0f,
                    right = PAGE_WIDTH,
                    bottom = PAGE_HEIGHT
                ) {
                    drawPaperTemplate(
                        template = page.template,
                        theme = page.paperTheme,
                        pageWidth = PAGE_WIDTH,
                        pageHeight = PAGE_HEIGHT
                    )

                    for (stroke in page.strokes) {
                        drawInkStroke(stroke)
                    }

                    if (activePoints.isNotEmpty()) {
                        val isHl = activeTool == ToolType.HIGHLIGHTER
                        val isPcl = activeTool == ToolType.PENCIL
                        val preview = Stroke(
                            points = activePoints,
                            colorArgb = selectedColor,
                            strokeWidth = when {
                                isHl -> strokeWidth.coerceAtLeast(12f)
                                isPcl -> (strokeWidth * 0.85f).coerceAtLeast(1.8f)
                                else -> strokeWidth
                            },
                            alpha = when {
                                isHl -> 0.38f
                                isPcl -> 0.78f
                                else -> 1f
                            },
                            isHighlighter = isHl,
                            penStyle = penStyle,
                            isShape = activeSnappedShape,
                            isPencil = isPcl
                        )
                        drawInkStroke(preview)
                    }

                    val s = shapeStart
                    val e = shapeEnd
                    if (s != null && e != null) {
                        val preview = Stroke(
                            points = StrokeGeometry.generateShapePoints(shapeType, s, e),
                            colorArgb = selectedColor,
                            strokeWidth = strokeWidth,
                            alpha = 0.85f,
                            isShape = true
                        )
                        drawInkStroke(preview)
                    }

                    for (strip in page.tapeStrips) {
                        drawTapeStrip(strip)
                    }

                    val ts = tapeStart
                    val te = tapeEnd
                    if (ts != null && te != null && hypot(te.x - ts.x, te.y - ts.y) >= 14f) {
                        drawTapeStrip(
                            TapeStrip(
                                startX = ts.x,
                                startY = ts.y,
                                endX = te.x,
                                endY = te.y,
                                thickness = 26f,
                                colorArgb = tapeColor,
                                isRevealed = false
                            ),
                            isPreview = true
                        )
                    }

                    // Active lasso drawing preview
                    if (lassoPolygon.size >= 2) {
                        val path = Path().apply {
                            moveTo(lassoPolygon[0].x, lassoPolygon[0].y)
                            for (i in 1 until lassoPolygon.size) {
                                lineTo(lassoPolygon[i].x, lassoPolygon[i].y)
                            }
                        }
                        drawPath(
                            path = path,
                            color = Color(0xFF2B5B84),
                            style = ComposeStroke(
                                width = 2.5f / scale,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                            )
                        )
                    }

                    // Finalized selection outline (Freehand polygon OR Square bounding box)
                    if (selectedStrokeIds.isNotEmpty()) {
                        val useFreehandOutline = lassoDrawMode == LassoDrawMode.FREEHAND &&
                            lassoSelectionOutline == LassoSelectionOutline.FREEHAND &&
                            selectedLassoOutline.size >= 3
                        if (useFreehandOutline) {
                            val outlinePath = Path().apply {
                                moveTo(selectedLassoOutline[0].x, selectedLassoOutline[0].y)
                                for (i in 1 until selectedLassoOutline.size) {
                                    lineTo(selectedLassoOutline[i].x, selectedLassoOutline[i].y)
                                }
                                close()
                            }
                            drawPath(
                                path = outlinePath,
                                color = Color(0xFF2B5B84),
                                style = ComposeStroke(
                                    width = 2f / scale,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                                )
                            )
                        } else {
                            val selectedStrokes = page.strokes.filter { it.id in selectedStrokeIds }
                            StrokeGeometry.boundingBox(selectedStrokes)?.let { bbox ->
                                val pad = 12f
                                drawRect(
                                    color = Color(0xFF2B5B84),
                                    topLeft = Offset(bbox[0] - pad, bbox[1] - pad),
                                    size = Size(
                                        (bbox[2] - bbox[0]) + pad * 2f,
                                        (bbox[3] - bbox[1]) + pad * 2f
                                    ),
                                    style = ComposeStroke(
                                        width = 2f / scale,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                                    )
                                )
                            }
                        }
                    }

                    // Live eraser range circle
                    val erPos = eraserCursorPagePos
                    if (erPos != null && activeTool == ToolType.ERASER) {
                        val r = when (eraserMode) {
                            EraserMode.PRECISION -> (eraserSize * 0.45f).coerceAtLeast(4f)
                            EraserMode.STROKE, EraserMode.STANDARD -> eraserSize
                        }
                        drawCircle(
                            color = Color(0xFFE53935).copy(alpha = 0.14f),
                            radius = r,
                            center = erPos
                        )
                        drawCircle(
                            color = Color(0xFFE53935).copy(alpha = 0.8f),
                            radius = r,
                            center = erPos,
                            style = ComposeStroke(width = 1.8f / scale)
                        )
                    }
                }
            }
        }

        val pageWidthDp = with(density) { PAGE_WIDTH.toDp() }
        val pageHeightDp = with(density) { PAGE_HEIGHT.toDp() }
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                .requiredSize(width = pageWidthDp, height = pageHeightDp)
                .graphicsLayer {
                    translationX = panOffset.x
                    translationY = panOffset.y
                    scaleX = scale
                    scaleY = scale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                .clipToBounds()
        ) {
            // Photos layer
            page.photos.forEach { photo ->
                val bmp = remember(photo.filePath) {
                    runCatching { BitmapFactory.decodeFile(photo.filePath)?.asImageBitmap() }.getOrNull()
                }
                if (bmp != null) {
                    val isSingleSelected = selectedObject?.type == SelectedObjectType.PHOTO && selectedObject.id == photo.id
                    val isLassoSelected = photo.id in selectedPhotoIds
                    val aspect = (photo.height / photo.width.coerceAtLeast(1f)).coerceIn(0.25f, 4f)
                    val baseWidthDp = with(density) { photo.width.toDp() }
                    val baseHeightDp = with(density) { photo.height.toDp() }

                    SelectableObjectContainer(
                        objectKey = photo.id,
                        x = photo.x,
                        y = photo.y,
                        rotationDeg = photo.rotationDeg,
                        scale = scale,
                        isSingleSelected = isSingleSelected,
                        isLassoSelected = isLassoSelected,
                        onTap = {
                            onPageFocused()
                            onSelectObject(SelectedObjectRef(SelectedObjectType.PHOTO, photo.id))
                        },
                        onMoveCommit = { nx, ny -> onMovePhoto(photo.id, nx, ny) },
                        onRotateCommit = { deg -> onRotatePhoto(photo.id, deg) },
                        onResizeCommit = { factor ->
                            val newW = (photo.width * factor).coerceIn(80f, 740f)
                            onResizePhoto(photo.id, newW, (newW * aspect).coerceIn(60f, 960f))
                        }
                    ) { liveScale ->
                        Image(
                            bitmap = bmp,
                            contentDescription = "Page photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(width = baseWidthDp * liveScale, height = baseHeightDp * liveScale)
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, Color.Black.copy(alpha = 0.12f), RoundedCornerShape(8.dp))
                        )
                    }
                }
            }

            // Stickers layer
            page.stickers.forEach { sticker ->
                val isSingleSelected = selectedObject?.type == SelectedObjectType.STICKER && selectedObject.id == sticker.id
                val isLassoSelected = sticker.id in selectedStickerIds

                SelectableObjectContainer(
                    objectKey = sticker.id,
                    x = sticker.x,
                    y = sticker.y,
                    rotationDeg = sticker.rotationDeg,
                    scale = scale,
                    isSingleSelected = isSingleSelected,
                    isLassoSelected = isLassoSelected,
                    onTap = {
                        onPageFocused()
                        onSelectObject(SelectedObjectRef(SelectedObjectType.STICKER, sticker.id))
                    },
                    onMoveCommit = { nx, ny -> onMoveSticker(sticker.id, nx, ny) },
                    onRotateCommit = { deg -> onRotateSticker(sticker.id, deg) },
                    onResizeCommit = { factor ->
                        onResizeSticker(sticker.id, (sticker.sizeSp * factor).coerceIn(24f, 160f))
                    }
                ) { liveScale ->
                    Text(
                        text = sticker.symbol,
                        fontSize = (sticker.sizeSp * liveScale).coerceIn(20f, 180f).sp,
                        modifier = Modifier.padding(2.dp)
                    )
                }
            }

            // Rich text annotations layer (selectable, draggable, rotatable, resizable + bold/italic/highlight)
            page.textAnnotations.forEach { annotation ->
                val isSingleSelected = selectedObject?.type == SelectedObjectType.TEXT && selectedObject.id == annotation.id
                val isLassoSelected = annotation.id in selectedTextIds
                val maxTextWidthDp = with(density) {
                    (PAGE_WIDTH - annotation.x - 16f).coerceAtLeast(80f).toDp()
                }
                val bgColor = annotation.backgroundArgb?.let { Color(it) } ?: Color.Transparent

                SelectableObjectContainer(
                    objectKey = annotation.id,
                    x = annotation.x,
                    y = annotation.y,
                    rotationDeg = annotation.rotationDeg,
                    scale = scale,
                    isSingleSelected = isSingleSelected,
                    isLassoSelected = isLassoSelected,
                    onTap = {
                        onPageFocused()
                        if (isSingleSelected) {
                            editingText = annotation
                        } else {
                            onSelectObject(SelectedObjectRef(SelectedObjectType.TEXT, annotation.id))
                        }
                    },
                    onMoveCommit = { nx, ny -> onMoveTextAnnotation(annotation.id, nx, ny) },
                    onRotateCommit = { deg -> onRotateTextAnnotation(annotation.id, deg) },
                    onResizeCommit = { factor ->
                        onResizeTextAnnotation(annotation.id, (annotation.fontSizeSp * factor).coerceIn(10f, 72f))
                    }
                ) { liveScale ->
                    Text(
                        text = annotation.text,
                        color = Color(annotation.colorArgb),
                        fontSize = (annotation.fontSizeSp * liveScale).coerceIn(10f, 72f).sp,
                        fontWeight = if (annotation.isBold) FontWeight.Bold else FontWeight.Normal,
                        fontStyle = if (annotation.isItalic) FontStyle.Italic else FontStyle.Normal,
                        fontFamily = GoogleSansFontFamily,
                        modifier = Modifier
                            .widthIn(max = maxTextWidthDp)
                            .background(bgColor, RoundedCornerShape(6.dp))
                            .padding(
                                horizontal = if (annotation.backgroundArgb != null) 6.dp else 2.dp,
                                vertical = 2.dp
                            )
                    )
                }
            }
        }

        if (activeMathTool != null) {
            MathToolOverlay(
                mathTool = activeMathTool,
                transform = mathToolTransform,
                onTransformChange = { mathToolTransform = it },
                scale = scale,
                panOffset = panOffset,
                onDismiss = onDismissMathTool
            )
        }
    }

    editingText?.let { target ->
        TextAnnotationDialog(
            initialAnnotation = target,
            isExisting = page.textAnnotations.any { it.id == target.id },
            onDismiss = { editingText = null },
            onSave = { updated ->
                onSaveTextAnnotation(updated)
                editingText = null
            },
            onDelete = {
                onDeleteTextAnnotation(target.id)
                editingText = null
            }
        )
    }
}

private val SELECTION_BLUE = Color(0xFF3B66B8)

@Composable
private fun SelectableObjectContainer(
    objectKey: String,
    x: Float,
    y: Float,
    rotationDeg: Float,
    scale: Float,
    isSingleSelected: Boolean,
    isLassoSelected: Boolean,
    onTap: () -> Unit,
    onMoveCommit: (Float, Float) -> Unit,
    onRotateCommit: (Float) -> Unit,
    onResizeCommit: (Float) -> Unit,
    content: @Composable (liveScale: Float) -> Unit
) {
    var dragOffset by remember(objectKey, x, y) { mutableStateOf(Offset.Zero) }
    var liveRotation by remember(objectKey, rotationDeg) { mutableFloatStateOf(rotationDeg) }
    var liveScale by remember(objectKey) { mutableFloatStateOf(1f) }
    val showBorder = isSingleSelected || isLassoSelected
    val borderStrokePx = (2.2f / scale).coerceIn(1.2f, 4f)
    val dashOn = (10f / scale).coerceIn(5f, 16f)
    val dashOff = (6f / scale).coerceIn(3f, 10f)
    val cornerRadiusPx = (8f / scale).coerceIn(4f, 14f)

    Box(
        modifier = Modifier
            .offset {
                IntOffset(
                    (x + dragOffset.x).roundToInt(),
                    (y + dragOffset.y).roundToInt()
                )
            }
            .zIndex(if (isSingleSelected) 20f else if (isLassoSelected) 10f else 1f)
            .graphicsLayer {
                rotationZ = liveRotation
            }
    ) {
        // Dashed selection frame + content
        Box(
            modifier = Modifier
                .then(
                    if (showBorder) {
                        Modifier.drawBehind {
                            drawRoundRect(
                                color = SELECTION_BLUE,
                                cornerRadius = CornerRadius(cornerRadiusPx, cornerRadiusPx),
                                style = ComposeStroke(
                                    width = borderStrokePx,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashOn, dashOff))
                                )
                            )
                        }
                    } else {
                        Modifier
                    }
                )
                .padding(6.dp)
                .pointerInput(objectKey, x, y) {
                    detectDragGestures(
                        onDragEnd = {
                            onMoveCommit(x + dragOffset.x, y + dragOffset.y)
                            dragOffset = Offset.Zero
                        },
                        onDragCancel = { dragOffset = Offset.Zero },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            dragOffset += dragAmount
                        }
                    )
                }
                .clickable(onClick = onTap)
        ) {
            content(liveScale)
        }

        if (isSingleSelected) {
            // Top-center rotation handle (vertical blue stem + white circle with blue border)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-34).dp)
                    .pointerInput(objectKey, rotationDeg) {
                        detectDragGestures(
                            onDragEnd = { onRotateCommit(liveRotation) },
                            onDragCancel = { liveRotation = rotationDeg },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                // Horizontal drag rotates naturally clockwise/counter-clockwise
                                liveRotation = (liveRotation + dragAmount.x * 0.55f) % 360f
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(2.dp, SELECTION_BLUE, CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(width = 2.dp, height = 18.dp)
                        .background(SELECTION_BLUE)
                )
            }

            // Bottom-right resize handle (white circle with blue border)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 8.dp)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, SELECTION_BLUE, CircleShape)
                    .pointerInput(objectKey) {
                        detectDragGestures(
                            onDragEnd = {
                                if (abs(liveScale - 1f) > 0.02f) {
                                    onResizeCommit(liveScale)
                                }
                                liveScale = 1f
                            },
                            onDragCancel = { liveScale = 1f },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val delta = (dragAmount.x + dragAmount.y) * 0.0045f
                                liveScale = (liveScale + delta).coerceIn(0.35f, 3.0f)
                            }
                        )
                    }
            )
        }
    }
}

private fun DrawScope.drawTapeStrip(strip: TapeStrip, isPreview: Boolean = false) {
    val start = Offset(strip.startX, strip.startY)
    val end = Offset(strip.endX, strip.endY)
    val baseColor = Color(strip.colorArgb)
    if (strip.isRevealed) {
        drawLine(
            color = baseColor.copy(alpha = 0.25f),
            start = start,
            end = end,
            strokeWidth = strip.thickness,
            cap = StrokeCap.Butt,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
        )
    } else {
        drawLine(
            color = baseColor.copy(alpha = if (isPreview) 0.72f else 0.96f),
            start = start,
            end = end,
            strokeWidth = strip.thickness,
            cap = StrokeCap.Butt
        )
        drawLine(
            color = Color.White.copy(alpha = 0.42f),
            start = start,
            end = end,
            strokeWidth = 2f,
            cap = StrokeCap.Butt,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
        )
    }
}

private fun DrawScope.drawInkStroke(stroke: Stroke) {
    val pts = stroke.points
    if (pts.isEmpty()) return

    val color = Color(stroke.colorArgb).copy(alpha = stroke.alpha.coerceIn(0f, 1f))
    val avgPressure = pts.map { it.pressure }.average().toFloat().coerceIn(0.4f, 1.4f)
    val effectiveWidth = when {
        stroke.isHighlighter -> stroke.strokeWidth
        stroke.isPencil -> stroke.strokeWidth * (0.65f + 0.5f * avgPressure)
        stroke.penStyle == PenStyle.FOUNTAIN -> stroke.strokeWidth * (0.7f + 0.5f * avgPressure)
        stroke.penStyle == PenStyle.BRUSH -> stroke.strokeWidth * (0.6f + 0.9f * avgPressure)
        else -> stroke.strokeWidth
    }

    if (pts.size == 1) {
        drawCircle(
            color = color,
            radius = effectiveWidth * 0.5f,
            center = Offset(pts[0].x, pts[0].y)
        )
        return
    }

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
                quadraticTo(prev.x, prev.y, mx, my)
            }
            lineTo(pts.last().x, pts.last().y)
        }
    }

    if (stroke.isPencil) {
        drawPath(
            path = path,
            color = Color(stroke.colorArgb).copy(alpha = (stroke.alpha * 0.28f).coerceIn(0f, 1f)),
            style = ComposeStroke(
                width = effectiveWidth * 1.35f,
                cap = StrokeCap.Round,
                join = if (stroke.isShape) StrokeJoin.Miter else StrokeJoin.Round
            )
        )
    }

    drawPath(
        path = path,
        color = color,
        style = ComposeStroke(
            width = effectiveWidth,
            cap = if (stroke.isHighlighter) StrokeCap.Square else StrokeCap.Round,
            join = if (stroke.isShape) StrokeJoin.Miter else StrokeJoin.Round
        )
    )
}

@Composable
private fun TextAnnotationDialog(
    initialAnnotation: TextAnnotation,
    isExisting: Boolean,
    onDismiss: () -> Unit,
    onSave: (TextAnnotation) -> Unit,
    onDelete: () -> Unit
) {
    var text by remember(initialAnnotation.id) { mutableStateOf(initialAnnotation.text) }
    var fontSizeSp by remember(initialAnnotation.id) { mutableStateOf(initialAnnotation.fontSizeSp) }
    var isBold by remember(initialAnnotation.id) { mutableStateOf(initialAnnotation.isBold) }
    var isItalic by remember(initialAnnotation.id) { mutableStateOf(initialAnnotation.isItalic) }
    var colorArgb by remember(initialAnnotation.id) { mutableStateOf(initialAnnotation.colorArgb) }
    var bgArgb by remember(initialAnnotation.id) { mutableStateOf(initialAnnotation.backgroundArgb) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text(if (isExisting) "Edit Text" else "Add Text") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Type note...") },
                    minLines = 2,
                    maxLines = 5,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = isBold,
                        onClick = { isBold = !isBold },
                        label = { Text("B", fontWeight = FontWeight.Bold) }
                    )
                    FilterChip(
                        selected = isItalic,
                        onClick = { isItalic = !isItalic },
                        label = { Text("I", fontStyle = FontStyle.Italic) }
                    )
                    Spacer(Modifier.weight(1f))
                    Text("${fontSizeSp.roundToInt()}sp", style = MaterialTheme.typography.labelMedium)
                }

                Slider(
                    value = fontSizeSp,
                    onValueChange = { fontSizeSp = it },
                    valueRange = 12f..36f
                )

                Text("Text Color", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TEXT_COLORS.forEach { c ->
                        val selected = c == colorArgb
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(Color(c))
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.2f),
                                    shape = CircleShape
                                )
                                .clickable { colorArgb = c }
                        )
                    }
                }

                Text("Highlight", style = MaterialTheme.typography.labelSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TEXT_HIGHLIGHT_COLORS.forEach { c ->
                        val selected = c == bgArgb
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(if (c != null) Color(c) else Color.White)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.25f),
                                    shape = CircleShape
                                )
                                .clickable { bgArgb = c }
                        ) {
                            if (c == null) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = "No highlight",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onSave(
                        initialAnnotation.copy(
                            text = text,
                            fontSizeSp = fontSizeSp,
                            isBold = isBold,
                            isItalic = isItalic,
                            colorArgb = colorArgb,
                            backgroundArgb = bgArgb
                        )
                    )
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            if (isExisting) {
                TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            } else {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        }
    )
}
