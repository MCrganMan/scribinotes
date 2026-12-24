package com.scribinotes.app.ui.editor

import android.graphics.BitmapFactory
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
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
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.scribinotes.app.data.StrokeGeometry
import com.scribinotes.app.model.EraserMode
import com.scribinotes.app.model.LaserPointerMode
import com.scribinotes.app.model.LassoDrawMode
import com.scribinotes.app.model.LassoSelectionOutline
import com.scribinotes.app.model.MathToolType
import com.scribinotes.app.model.NotePage
import com.scribinotes.app.model.PageElement
import com.scribinotes.app.model.PagePhoto
import com.scribinotes.app.model.PageSticker
import com.scribinotes.app.model.PageStickyNote
import com.scribinotes.app.model.PenStyle
import com.scribinotes.app.model.ScrollDirection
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
import kotlin.math.hypot
import kotlin.math.roundToInt

const val PAGE_WIDTH = 794f
const val PAGE_HEIGHT = 1123f
const val PAGE_GAP = 40f

private const val ZOOM_ENGAGE_DEADZONE = 0.12f
private const val SWIPE_ENGAGE_PX = 18f
private const val SWIPE_COMMIT_PX = 72f
private const val SWIPE_FLICK_VELOCITY_PX = 650f
private const val SWIPE_FLICK_MIN_PX = 28f
private const val HOLD_ADD_THRESHOLD_PX = 100f
private const val HOLD_ADD_DURATION_MS = 2500L
private const val HOLD_ADD_TICK_MS = 50L
private const val HOLD_SNAP_DELAY_MS = 550L
private const val LASER_FADE_DELAY_MS = 500L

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

val STICKY_NOTE_COLORS = listOf(
    0xFFFFF3B0L, // Yellow
    0xFFFFD6E0L, // Pink
    0xFFCDEAC0L, // Mint
    0xFFD6E6F2L, // Sky
    0xFFEDE9FEL  // Lavender
)

@Composable
fun NoteCanvas(
    page: NotePage,
    prevPage: NotePage? = null,
    nextPage: NotePage? = null,
    scrollDirection: ScrollDirection = ScrollDirection.HORIZONTAL,
    showAdjacentPages: Boolean = false,
    onCrossToPrevPage: (Offset) -> Unit = {},
    onCrossToNextPage: (Offset) -> Unit = {},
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
    laserPointerMode: LaserPointerMode = LaserPointerMode.DOT,
    laserColorArgb: Long = 0xFFE53935L,
    zoomWindowEnabled: Boolean = false,
    onDismissZoomWindow: () -> Unit = {},
    onStylusDetected: () -> Unit = {},
    onLiveCastingChange: (liveStroke: Stroke?, laserPts: List<Offset>, laserAlpha: Float) -> Unit = { _, _, _ -> },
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
    selectedStickyNoteIds: Set<String> = emptySet(),
    selectedElementIds: Set<String> = emptySet(),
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
    onUpdateStickyNote: (PageStickyNote) -> Unit = {},
    onMoveStickyNote: (String, Float, Float) -> Unit = { _, _, _ -> },
    onResizeStickyNote: (String, Float, Float) -> Unit = { _, _, _ -> },
    onRotateStickyNote: (String, Float) -> Unit = { _, _ -> },
    onDeleteStickyNote: (String) -> Unit = {},
    onMoveElement: (String, Float, Float) -> Unit = { _, _, _ -> },
    onResizeElement: (String, Float, Float) -> Unit = { _, _, _ -> },
    onRotateElement: (String, Float) -> Unit = { _, _ -> },
    onDeleteElement: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val pageW = page.pageWidth
    val pageH = page.pageHeight

    var activePoints by remember(page.id) { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var activeSnappedShape by remember(page.id) { mutableStateOf(false) }
    var shapeStart by remember(page.id) { mutableStateOf<StrokePoint?>(null) }
    var shapeEnd by remember(page.id) { mutableStateOf<StrokePoint?>(null) }
    var tapeStart by remember(page.id) { mutableStateOf<Offset?>(null) }
    var tapeEnd by remember(page.id) { mutableStateOf<Offset?>(null) }
    var eraserCursorPagePos by remember(page.id) { mutableStateOf<Offset?>(null) }

    // Laser pointer state (0.5s fade-out on release/inactivity)
    var laserPoints by remember(page.id) { mutableStateOf<List<Offset>>(emptyList()) }
    var laserVisible by remember(page.id) { mutableStateOf(false) }
    var laserFadeJob by remember { mutableStateOf<Job?>(null) }
    val laserAlpha by animateFloatAsState(
        targetValue = if (laserVisible) 1f else 0f,
        animationSpec = tween(durationMillis = if (laserVisible) 60 else 220),
        label = "laserAlpha"
    )

    // Adjacent page visibility animation for Goodnotes-style Seamless Page Continuation
    val adjacentAlpha by animateFloatAsState(
        targetValue = if (showAdjacentPages) 1f else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "adjacentAlpha"
    )

    // Zoom window target box in page coordinates
    var zoomWinX by remember(page.id) { mutableFloatStateOf(48f) }
    var zoomWinY by remember(page.id) { mutableFloatStateOf(180f) }
    val zoomWinW = (pageW * 0.48f).coerceIn(260f, 420f)
    val zoomWinH = 140f

    var editingText by remember(page.id) { mutableStateOf<TextAnnotation?>(null) }
    var editingStickyNote by remember(page.id) { mutableStateOf<PageStickyNote?>(null) }

    LaunchedEffect(editSelectedTextTick) {
        if (editSelectedTextTick > 0 && selectedObject != null) {
            when (selectedObject.type) {
                SelectedObjectType.TEXT -> editingText = page.textAnnotations.find { it.id == selectedObject.id }
                SelectedObjectType.STICKY_NOTE -> editingStickyNote = page.stickyNotes.find { it.id == selectedObject.id }
                else -> Unit
            }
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
    val currentLaserMode by rememberUpdatedState(laserPointerMode)
    val currentHoldForShape by rememberUpdatedState(holdForShapeEnabled)
    val currentScribbleToErase by rememberUpdatedState(scribbleToEraseEnabled)
    val currentLassoDrawMode by rememberUpdatedState(lassoDrawMode)
    val currentSelectedLassoOutline by rememberUpdatedState(selectedLassoOutline)
    val currentStylusOnly by rememberUpdatedState(stylusOnlyMode)
    val currentSelectedIds by rememberUpdatedState(selectedStrokeIds)
    val currentSelectedTextIds by rememberUpdatedState(selectedTextIds)
    val currentSelectedStickerIds by rememberUpdatedState(selectedStickerIds)
    val currentSelectedPhotoIds by rememberUpdatedState(selectedPhotoIds)
    val currentSelectedStickyIds by rememberUpdatedState(selectedStickyNoteIds)
    val currentSelectedElementIds by rememberUpdatedState(selectedElementIds)
    val currentSelectedObject by rememberUpdatedState(selectedObject)
    val currentPage by rememberUpdatedState(page)
    val currentPrevPage by rememberUpdatedState(prevPage)
    val currentNextPage by rememberUpdatedState(nextPage)
    val currentShowAdjacent by rememberUpdatedState(showAdjacentPages)
    val currentScrollDir by rememberUpdatedState(scrollDirection)
    val currentScale by rememberUpdatedState(scale)
    val currentPan by rememberUpdatedState(panOffset)
    val currentIsSinglePage by rememberUpdatedState(isSinglePageMode)
    val currentIsFirstPage by rememberUpdatedState(isFirstPage)
    val currentIsLastPage by rememberUpdatedState(isLastPage)
    val currentOnPanChange by rememberUpdatedState(onPanChange)
    val currentOnScaleChange by rememberUpdatedState(onScaleChange)
    val currentOnSwipeOffsetChange by rememberUpdatedState(onSwipeOffsetChange)
    val currentOnSwipePrevPage by rememberUpdatedState(onSwipePrevPage)
    val currentOnSwipeNextPage by rememberUpdatedState(onSwipeNextPage)
    val currentOnCrossToPrevPage by rememberUpdatedState(onCrossToPrevPage)
    val currentOnCrossToNextPage by rememberUpdatedState(onCrossToNextPage)
    val currentOnHoldAddPageProgress by rememberUpdatedState(onHoldAddPageProgress)
    val currentOnHoldAddPageTriggered by rememberUpdatedState(onHoldAddPageTriggered)
    val currentOnScrollInteracted by rememberUpdatedState(onScrollInteracted)
    val currentOnZoomInteracted by rememberUpdatedState(onZoomInteracted)

    val density = LocalDensity.current
    val gestureScope = rememberCoroutineScope()

    val liveStrokeForCasting: Stroke? = if (activePoints.isNotEmpty()) {
        val isHl = activeTool == ToolType.HIGHLIGHTER
        val isPcl = activeTool == ToolType.PENCIL
        Stroke(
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
    } else null

    LaunchedEffect(liveStrokeForCasting, laserPoints, laserAlpha) {
        onLiveCastingChange(liveStrokeForCasting, laserPoints, laserAlpha)
    }

    fun screenToPage(pos: Offset): Offset = Offset(
        x = (pos.x - currentPan.x) / currentScale,
        y = (pos.y - currentPan.y) / currentScale
    )

    fun isInsidePage(pos: Offset): Boolean =
        pos.x in 0f..pageW && pos.y in 0f..pageH

    fun clampToPage(pos: Offset): Offset = Offset(
        x = pos.x.coerceIn(0f, pageW),
        y = pos.y.coerceIn(0f, pageH)
    )

    fun scheduleLaserFade() {
        laserFadeJob?.cancel()
        laserFadeJob = gestureScope.launch {
            delay(LASER_FADE_DELAY_MS)
            laserVisible = false
            delay(240L)
            if (!laserVisible) {
                laserPoints = emptyList()
            }
        }
    }

    // Check if free panning crossed smoothly into prevPage/nextPage during Seamless Continuation.
    // Returns the shifted pan offset on crossing so the active gesture can update its synchronous localPan.
    fun checkAdjacentPageCrossing(viewportW: Float, viewportH: Float, candidatePan: Offset): Offset? {
        if (!currentShowAdjacent) return null
        val s = currentScale
        val pw = currentPage.pageWidth
        val ph = currentPage.pageHeight
        if (currentScrollDir == ScrollDirection.HORIZONTAL) {
            val stride = (pw + PAGE_GAP) * s
            val centerInPageX = (viewportW * 0.5f - candidatePan.x) / s
            if (centerInPageX < -PAGE_GAP * 0.5f && currentPrevPage != null) {
                val prevStride = ((currentPrevPage?.pageWidth ?: pw) + PAGE_GAP) * s
                val shifted = Offset(candidatePan.x - prevStride, candidatePan.y)
                currentOnCrossToPrevPage(shifted)
                return shifted
            } else if (centerInPageX > pw + PAGE_GAP * 0.5f && currentNextPage != null) {
                val shifted = Offset(candidatePan.x + stride, candidatePan.y)
                currentOnCrossToNextPage(shifted)
                return shifted
            }
        } else {
            val stride = (ph + PAGE_GAP) * s
            val centerInPageY = (viewportH * 0.5f - candidatePan.y) / s
            if (centerInPageY < -PAGE_GAP * 0.5f && currentPrevPage != null) {
                val prevStride = ((currentPrevPage?.pageHeight ?: ph) + PAGE_GAP) * s
                val shifted = Offset(candidatePan.x, candidatePan.y - prevStride)
                currentOnCrossToPrevPage(shifted)
                return shifted
            } else if (centerInPageY > ph + PAGE_GAP * 0.5f && currentNextPage != null) {
                val shifted = Offset(candidatePan.x, candidatePan.y + stride)
                currentOnCrossToNextPage(shifted)
                return shifted
            }
        }
        return null
    }

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFE0DDD5))
            .onSizeChanged { viewportSize = it }
            .pointerInput(allowSingleFingerPanWhenStylusOnly, isSinglePageMode) {
                awaitEachGesture {
                    // requireUnconsumed = true prevents page wiggle when dragging math tools or object handles!
                    val firstDown = awaitFirstDown(requireUnconsumed = true)
                    onPageFocused()
                    val isStylus = firstDown.type == PointerType.Stylus ||
                        firstDown.type == PointerType.Eraser
                    val isHardwareEraser = firstDown.type == PointerType.Eraser
                    if (isStylus) {
                        onStylusDetected()
                    }
                    var localPan = currentPan
                    val startPagePos = Offset(
                        x = (firstDown.position.x - localPan.x) / currentScale,
                        y = (firstDown.position.y - localPan.y) / currentScale
                    )

                    var holdAddJob: Job? = null
                    var holdAddTriggered = false
                    var holdSnapJob: Job? = null
                    var snappedToShape = false
                    val velocityTracker = VelocityTracker()

                    fun cancelHoldAdd() {
                        holdAddJob?.cancel()
                        holdAddJob = null
                        currentOnHoldAddPageProgress(0f)
                    }

                    fun cancelHoldSnap() {
                        holdSnapJob?.cancel()
                        holdSnapJob = null
                    }

                    fun updateHoldAdd(axisDelta: Float) {
                        if (currentIsSinglePage && !currentShowAdjacent && currentIsLastPage && axisDelta < -HOLD_ADD_THRESHOLD_PX) {
                            if (holdAddJob == null && !holdAddTriggered) {
                                holdAddJob = gestureScope.launch {
                                    var elapsed = 0L
                                    while (elapsed < HOLD_ADD_DURATION_MS) {
                                        currentOnHoldAddPageProgress((elapsed.toFloat() / HOLD_ADD_DURATION_MS).coerceIn(0f, 1f))
                                        delay(HOLD_ADD_TICK_MS)
                                        elapsed += HOLD_ADD_TICK_MS
                                    }
                                    holdAddTriggered = true
                                    currentOnHoldAddPageProgress(0f)
                                    currentOnSwipeOffsetChange(0f)
                                    currentOnHoldAddPageTriggered()
                                }
                            }
                        } else {
                            cancelHoldAdd()
                        }
                    }

                    fun applyPageSwipe(axisDelta: Float, eventTimeMs: Long = 0L, eventPos: Offset = Offset.Zero) {
                        if (eventTimeMs > 0L) {
                            velocityTracker.addPosition(eventTimeMs, eventPos)
                        }
                        val damped = when {
                            axisDelta < 0f && currentIsLastPage -> axisDelta * 0.35f
                            axisDelta > 0f && currentIsFirstPage -> axisDelta * 0.35f
                            else -> axisDelta
                        }
                        currentOnSwipeOffsetChange(damped)
                        currentOnScrollInteracted()
                        updateHoldAdd(axisDelta)
                    }

                    fun finishPageSwipe(axisDelta: Float) {
                        val wasTriggered = holdAddTriggered
                        val velocity = velocityTracker.calculateVelocity()
                        velocityTracker.resetTracking()
                        val axisVelocity = if (currentScrollDir == ScrollDirection.HORIZONTAL) velocity.x else velocity.y
                        cancelHoldAdd()
                        currentOnSwipeOffsetChange(0f)
                        if (!wasTriggered) {
                            val commitNext = (axisDelta < -SWIPE_COMMIT_PX) ||
                                (axisVelocity <= -SWIPE_FLICK_VELOCITY_PX && axisDelta <= -SWIPE_FLICK_MIN_PX)
                            val commitPrev = (axisDelta > SWIPE_COMMIT_PX) ||
                                (axisVelocity >= SWIPE_FLICK_VELOCITY_PX && axisDelta >= SWIPE_FLICK_MIN_PX)
                            when {
                                commitNext && !currentIsLastPage -> currentOnSwipeNextPage()
                                commitPrev && !currentIsFirstPage -> currentOnSwipePrevPage()
                            }
                        }
                    }

                    // Finger pan/zoom mode (when stylus-only mode is active & user touches with finger)
                    if (currentStylusOnly && !isStylus && allowSingleFingerPanWhenStylusOnly) {
                        var lastPos = firstDown.position
                        var swipeAxis = 0f
                        var swipeCross = 0f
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
                                            currentOnSwipeOffsetChange(0f)
                                            swipingPage = false
                                        }
                                    }
                                    if (zoomEngaged) {
                                        val centroid = event.calculateCentroid(useCurrent = false)
                                        val oldScale = currentScale
                                        val newScale = (oldScale * zoomChange).coerceIn(0.5f, 4f)
                                        val factor = newScale / oldScale
                                        val newPan = if (centroid != Offset.Unspecified) {
                                            (localPan - centroid) * factor + centroid + panChange
                                        } else {
                                            localPan + panChange
                                        }
                                        localPan = newPan
                                        currentOnScaleChange(newScale)
                                        currentOnPanChange(newPan)
                                        currentOnZoomInteracted()
                                    } else if (panChange != Offset.Zero) {
                                        if (currentIsSinglePage && currentShowAdjacent) {
                                            localPan += panChange
                                            val crossedPan = checkAdjacentPageCrossing(size.width.toFloat(), size.height.toFloat(), localPan)
                                            if (crossedPan != null) {
                                                localPan = crossedPan
                                            } else {
                                                currentOnPanChange(localPan)
                                            }
                                            currentOnScrollInteracted()
                                        } else if (currentIsSinglePage && !currentShowAdjacent) {
                                            val primary = if (currentScrollDir == ScrollDirection.HORIZONTAL) panChange.x else panChange.y
                                            val cross = if (currentScrollDir == ScrollDirection.HORIZONTAL) panChange.y else panChange.x
                                            swipeAxis += primary
                                            swipeCross += cross
                                            if (swipingPage || (abs(swipeAxis) > SWIPE_ENGAGE_PX && abs(swipeAxis) > abs(swipeCross) * 0.8f)) {
                                                swipingPage = true
                                                val p = pressed.first()
                                                applyPageSwipe(swipeAxis, p.uptimeMillis, p.position)
                                            } else {
                                                localPan += panChange
                                                currentOnPanChange(localPan)
                                                currentOnScrollInteracted()
                                            }
                                        } else {
                                            localPan += panChange
                                            currentOnPanChange(localPan)
                                            currentOnScrollInteracted()
                                        }
                                    }
                                    pressed.forEach { it.consume() }
                                } else if (!hadMultiTouch) {
                                    val delta = pressed.first().position - lastPos
                                    lastPos = pressed.first().position
                                    if (currentIsSinglePage && currentShowAdjacent) {
                                        if (delta != Offset.Zero) {
                                            localPan += delta
                                            val crossedPan = checkAdjacentPageCrossing(size.width.toFloat(), size.height.toFloat(), localPan)
                                            if (crossedPan != null) {
                                                localPan = crossedPan
                                            } else {
                                                currentOnPanChange(localPan)
                                            }
                                            currentOnScrollInteracted()
                                        }
                                    } else if (currentIsSinglePage && !currentShowAdjacent) {
                                        val primary = if (currentScrollDir == ScrollDirection.HORIZONTAL) delta.x else delta.y
                                        val cross = if (currentScrollDir == ScrollDirection.HORIZONTAL) delta.y else delta.x
                                        swipeAxis += primary
                                        swipeCross += cross
                                        if (swipingPage || (abs(swipeAxis) > SWIPE_ENGAGE_PX && abs(swipeAxis) > abs(swipeCross) * 0.8f)) {
                                            swipingPage = true
                                            val p = pressed.first()
                                            applyPageSwipe(swipeAxis, p.uptimeMillis, p.position)
                                        } else if (delta != Offset.Zero) {
                                            localPan += delta
                                            currentOnPanChange(localPan)
                                            currentOnScrollInteracted()
                                        }
                                    } else if (delta != Offset.Zero) {
                                        localPan += delta
                                        currentOnPanChange(localPan)
                                        currentOnScrollInteracted()
                                    }
                                    pressed.first().consume()
                                }
                            }
                        } finally {
                            if (swipingPage) finishPageSwipe(swipeAxis) else cancelHoldAdd()
                        }
                        return@awaitEachGesture
                    }

                    if (currentStylusOnly && !isStylus && !allowSingleFingerPanWhenStylusOnly) {
                        return@awaitEachGesture
                    }

                    val tool = if (isHardwareEraser) ToolType.ERASER else currentTool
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
                                x = snapped.first.x.coerceIn(0f, pageW),
                                y = snapped.first.y.coerceIn(0f, pageH),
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
                        ToolType.LASER -> {
                            laserFadeJob?.cancel()
                            laserVisible = true
                            laserPoints = listOf(startPagePos)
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
                            val selectedStickyNotes = currentPage.stickyNotes.filter { it.id in currentSelectedStickyIds }
                            val selectedElements = currentPage.elements.filter { it.id in currentSelectedElementIds }
                            val hasAnySelected = selected.isNotEmpty() || selectedTexts.isNotEmpty() ||
                                selectedStickers.isNotEmpty() || selectedPhotos.isNotEmpty() ||
                                selectedStickyNotes.isNotEmpty() || selectedElements.isNotEmpty()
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
                            val insideSticky = selectedStickyNotes.any {
                                startPagePos.x in (it.x - 12f)..(it.x + it.width + 12f) &&
                                    startPagePos.y in (it.y - 12f)..(it.y + it.height + 12f)
                            }
                            val insideElement = selectedElements.any {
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
                            if (hasAnySelected && (insidePolygon || insideBox || insidePhoto || insideSticky || insideElement || insideSticker || insideText)) {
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
                    var swipeAxis = 0f
                    var swipeCross = 0f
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
                                        currentOnSwipeOffsetChange(0f)
                                        swipingPage = false
                                    }
                                }
                                if (zoomEngaged) {
                                    val centroid = event.calculateCentroid(useCurrent = false)
                                    val oldScale = currentScale
                                    val newScale = (oldScale * zoomChange).coerceIn(0.5f, 4f)
                                    val factor = newScale / oldScale
                                    val newPan = if (centroid != Offset.Unspecified) {
                                        (localPan - centroid) * factor + centroid + panChange
                                    } else {
                                        localPan + panChange
                                    }
                                    localPan = newPan
                                    currentOnScaleChange(newScale)
                                    currentOnPanChange(newPan)
                                    currentOnZoomInteracted()
                                } else if (panChange != Offset.Zero) {
                                    if (currentIsSinglePage && currentShowAdjacent) {
                                        // Free 2D scrolling with seamless crossing
                                        localPan += panChange
                                        val crossedPan = checkAdjacentPageCrossing(size.width.toFloat(), size.height.toFloat(), localPan)
                                        if (crossedPan != null) {
                                            localPan = crossedPan
                                        } else {
                                            currentOnPanChange(localPan)
                                        }
                                        currentOnScrollInteracted()
                                    } else if (currentIsSinglePage && !currentShowAdjacent) {
                                        val primary = if (currentScrollDir == ScrollDirection.HORIZONTAL) panChange.x else panChange.y
                                        val cross = if (currentScrollDir == ScrollDirection.HORIZONTAL) panChange.y else panChange.x
                                        swipeAxis += primary
                                        swipeCross += cross
                                        if (swipingPage || (abs(swipeAxis) > SWIPE_ENGAGE_PX && abs(swipeAxis) > abs(swipeCross) * 0.8f)) {
                                            swipingPage = true
                                            val p = pressed.first()
                                            applyPageSwipe(swipeAxis, p.uptimeMillis, p.position)
                                        } else {
                                            localPan += panChange
                                            currentOnPanChange(localPan)
                                            currentOnScrollInteracted()
                                        }
                                    } else {
                                        localPan += panChange
                                        currentOnPanChange(localPan)
                                        currentOnScrollInteracted()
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
                                ToolType.LASER -> {
                                    laserFadeJob?.cancel()
                                    laserVisible = true
                                    laserPoints = if (currentLaserMode == LaserPointerMode.DOT) {
                                        listOf(pagePos)
                                    } else {
                                        (laserPoints + pagePos).takeLast(160)
                                    }
                                    scheduleLaserFade()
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
                                ToolType.TAPE -> tapeEnd = clampedPos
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
                                    val delta = change.position - textLastPos
                                    textLastPos = change.position
                                    textDragDist += hypot(delta.x, delta.y)
                                    if (textDragDist >= 10f) {
                                        if (currentIsSinglePage && currentShowAdjacent) {
                                            if (delta != Offset.Zero) {
                                                localPan += delta
                                                val crossedPan = checkAdjacentPageCrossing(size.width.toFloat(), size.height.toFloat(), localPan)
                                                if (crossedPan != null) {
                                                    localPan = crossedPan
                                                } else {
                                                    currentOnPanChange(localPan)
                                                }
                                                currentOnScrollInteracted()
                                            }
                                        } else if (currentIsSinglePage && !currentShowAdjacent) {
                                            val primary = if (currentScrollDir == ScrollDirection.HORIZONTAL) delta.x else delta.y
                                            val cross = if (currentScrollDir == ScrollDirection.HORIZONTAL) delta.y else delta.x
                                            swipeAxis += primary
                                            swipeCross += cross
                                            if (swipingPage || (abs(swipeAxis) > SWIPE_ENGAGE_PX && abs(swipeAxis) > abs(swipeCross) * 0.8f)) {
                                                swipingPage = true
                                                applyPageSwipe(swipeAxis, change.uptimeMillis, change.position)
                                            } else if (delta != Offset.Zero) {
                                                localPan += delta
                                                currentOnPanChange(localPan)
                                                currentOnScrollInteracted()
                                            }
                                        } else if (delta != Offset.Zero) {
                                            localPan += delta
                                            currentOnPanChange(localPan)
                                            currentOnScrollInteracted()
                                        }
                                    }
                                }
                            }
                            change.consume()
                        }
                    } finally {
                        eraserCursorPagePos = null
                        cancelHoldSnap()
                        if (tool == ToolType.LASER) {
                            scheduleLaserFade()
                        }
                        if (swipingPage) {
                            finishPageSwipe(swipeAxis)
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
                                    } else false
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
                                    } else false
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
                                    if (hypot(te.x - ts.x, te.y - ts.y) < 14f) {
                                        val hit = currentPage.tapeStrips.lastOrNull {
                                            StrokeGeometry.isTapeHit(it, ts.x, ts.y, extraRadius = 10f)
                                        }
                                        if (hit != null) onToggleTapeReveal(hit.id)
                                    } else {
                                        onAddTapeStrip(
                                            TapeStrip(
                                                startX = ts.x, startY = ts.y, endX = te.x, endY = te.y,
                                                thickness = 26f, colorArgb = currentTapeColor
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
                                            ?: listOf(localPoints.first().copy(pressure = 1f), localPoints.last().copy(pressure = 1f))
                                        onAddStroke(
                                            Stroke(
                                                points = snapped, colorArgb = currentColor,
                                                strokeWidth = currentWidth, alpha = 1f, isShape = true
                                            )
                                        )
                                    }
                                    activePoints = emptyList()
                                    activeSnappedShape = false
                                } else {
                                    val start = shapeStart
                                    val end = shapeEnd
                                    if (start != null && end != null) {
                                        onAddStroke(
                                            Stroke(
                                                points = StrokeGeometry.generateShapePoints(currentShapeType, start, end),
                                                colorArgb = currentColor, strokeWidth = currentWidth,
                                                alpha = 1f, isShape = true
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
                                        x = startPagePos.x.coerceIn(16f, pageW - 120f),
                                        y = startPagePos.y.coerceIn(16f, pageH - 60f),
                                        text = "",
                                        colorArgb = currentColor,
                                        fontSizeSp = 16f
                                    )
                                }
                            }
                            ToolType.ERASER, ToolType.LASER -> Unit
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
                // Goodnotes-style adjacent pages rendered seamlessly on the same canvas when zoomed >100% (>120% tablet)
                if (adjacentAlpha > 0.01f) {
                    val prevOrigin = if (scrollDirection == ScrollDirection.HORIZONTAL) {
                        Offset(-( (prevPage?.pageWidth ?: pageW) + PAGE_GAP), 0f)
                    } else {
                        Offset(0f, -((prevPage?.pageHeight ?: pageH) + PAGE_GAP))
                    }
                    val nextOrigin = if (scrollDirection == ScrollDirection.HORIZONTAL) {
                        Offset(pageW + PAGE_GAP, 0f)
                    } else {
                        Offset(0f, pageH + PAGE_GAP)
                    }
                    prevPage?.let { p ->
                        drawAdjacentPageStatic(p, prevOrigin, adjacentAlpha)
                    }
                    nextPage?.let { n ->
                        drawAdjacentPageStatic(n, nextOrigin, adjacentAlpha)
                    }
                }

                // Current page shadow
                drawRect(
                    color = Color.Black.copy(alpha = 0.14f),
                    topLeft = Offset(6f, 8f),
                    size = Size(pageW, pageH)
                )

                clipRect(left = 0f, top = 0f, right = pageW, bottom = pageH) {
                    drawPaperTemplate(
                        template = page.template,
                        theme = page.paperTheme,
                        pageWidth = pageW,
                        pageHeight = pageH
                    )

                    for (stroke in page.strokes) {
                        drawInkStroke(stroke)
                    }

                    liveStrokeForCasting?.let { drawInkStroke(it) }

                    val s = shapeStart
                    val e = shapeEnd
                    if (s != null && e != null) {
                        drawInkStroke(
                            Stroke(
                                points = StrokeGeometry.generateShapePoints(shapeType, s, e),
                                colorArgb = selectedColor,
                                strokeWidth = strokeWidth,
                                alpha = 0.85f,
                                isShape = true
                            )
                        )
                    }

                    for (strip in page.tapeStrips) {
                        drawTapeStrip(strip)
                    }

                    val ts = tapeStart
                    val te = tapeEnd
                    if (ts != null && te != null && hypot(te.x - ts.x, te.y - ts.y) >= 14f) {
                        drawTapeStrip(
                            TapeStrip(
                                startX = ts.x, startY = ts.y, endX = te.x, endY = te.y,
                                thickness = 26f, colorArgb = tapeColor, isRevealed = false
                            ),
                            isPreview = true
                        )
                    }

                    // Active lasso drawing preview
                    if (lassoPolygon.size >= 2) {
                        val path = Path().apply {
                            moveTo(lassoPolygon[0].x, lassoPolygon[0].y)
                            for (i in 1 until lassoPolygon.size) lineTo(lassoPolygon[i].x, lassoPolygon[i].y)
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

                    // Finalized lasso selection outline
                    if (selectedStrokeIds.isNotEmpty()) {
                        val useFreehandOutline = lassoDrawMode == LassoDrawMode.FREEHAND &&
                            lassoSelectionOutline == LassoSelectionOutline.FREEHAND &&
                            selectedLassoOutline.size >= 3
                        if (useFreehandOutline) {
                            val outlinePath = Path().apply {
                                moveTo(selectedLassoOutline[0].x, selectedLassoOutline[0].y)
                                for (i in 1 until selectedLassoOutline.size) lineTo(selectedLassoOutline[i].x, selectedLassoOutline[i].y)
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
                                    size = Size((bbox[2] - bbox[0]) + pad * 2f, (bbox[3] - bbox[1]) + pad * 2f),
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
                        drawCircle(Color(0xFFE53935).copy(alpha = 0.14f), r, erPos)
                        drawCircle(
                            color = Color(0xFFE53935).copy(alpha = 0.8f),
                            radius = r,
                            center = erPos,
                            style = ComposeStroke(width = 1.8f / scale)
                        )
                    }

                    // Laser pointer glow (disappears 0.5s after lifting/stopping)
                    if (laserPoints.isNotEmpty() && laserAlpha > 0.01f) {
                        val lc = Color(laserColorArgb)
                        if (laserPointerMode == LaserPointerMode.DOT) {
                            val pt = laserPoints.last()
                            drawCircle(lc.copy(alpha = 0.28f * laserAlpha), 22f / scale.coerceAtLeast(0.8f), pt)
                            drawCircle(lc.copy(alpha = 0.88f * laserAlpha), 9.5f / scale.coerceAtLeast(0.8f), pt)
                            drawCircle(Color.White.copy(alpha = 0.96f * laserAlpha), 4.5f / scale.coerceAtLeast(0.8f), pt)
                        } else {
                            val path = Path().apply {
                                moveTo(laserPoints[0].x, laserPoints[0].y)
                                for (i in 1 until laserPoints.size) lineTo(laserPoints[i].x, laserPoints[i].y)
                            }
                            drawPath(
                                path,
                                lc.copy(alpha = 0.28f * laserAlpha),
                                style = ComposeStroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path,
                                lc.copy(alpha = 0.92f * laserAlpha),
                                style = ComposeStroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path,
                                Color.White.copy(alpha = 0.85f * laserAlpha),
                                style = ComposeStroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }

                    // Zoom Window target frame on page
                    if (zoomWindowEnabled) {
                        drawRoundRect(
                            color = SELECTION_BLUE.copy(alpha = 0.10f),
                            topLeft = Offset(zoomWinX, zoomWinY),
                            size = Size(zoomWinW, zoomWinH),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                        drawRoundRect(
                            color = SELECTION_BLUE,
                            topLeft = Offset(zoomWinX, zoomWinY),
                            size = Size(zoomWinW, zoomWinH),
                            cornerRadius = CornerRadius(10f, 10f),
                            style = ComposeStroke(
                                width = 2.5f / scale,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f))
                            )
                        )
                    }
                }
            }
        }

        // Page-space overlay for PDF background, Photos, Sticky Notes, Elements, Stickers & Text
        val pageWidthDp = with(density) { pageW.toDp() }
        val pageHeightDp = with(density) { pageH.toDp() }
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
            // Imported PDF page background image
            page.backgroundImagePath?.let { bgPath ->
                val bgBmp = remember(bgPath) {
                    runCatching { BitmapFactory.decodeFile(bgPath)?.asImageBitmap() }.getOrNull()
                }
                if (bgBmp != null) {
                    Image(
                        bitmap = bgBmp,
                        contentDescription = "Imported page",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // Photos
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

            // Sticky Notes
            page.stickyNotes.forEach { note ->
                val isSingleSelected = selectedObject?.type == SelectedObjectType.STICKY_NOTE && selectedObject.id == note.id
                val isLassoSelected = note.id in selectedStickyNoteIds
                val wDp = with(density) { note.width.toDp() }
                val hDp = with(density) { note.height.toDp() }

                SelectableObjectContainer(
                    objectKey = note.id,
                    x = note.x,
                    y = note.y,
                    rotationDeg = note.rotationDeg,
                    scale = scale,
                    isSingleSelected = isSingleSelected,
                    isLassoSelected = isLassoSelected,
                    onTap = {
                        onPageFocused()
                        if (isSingleSelected) {
                            editingStickyNote = note
                        } else {
                            onSelectObject(SelectedObjectRef(SelectedObjectType.STICKY_NOTE, note.id))
                        }
                    },
                    onMoveCommit = { nx, ny -> onMoveStickyNote(note.id, nx, ny) },
                    onRotateCommit = { deg -> onRotateStickyNote(note.id, deg) },
                    onResizeCommit = { factor ->
                        onResizeStickyNote(
                            note.id,
                            (note.width * factor).coerceIn(100f, 520f),
                            (note.height * factor).coerceIn(80f, 520f)
                        )
                    }
                ) { liveScale ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        shadowElevation = 4.dp,
                        color = Color(note.colorArgb),
                        modifier = Modifier.size(width = wDp * liveScale, height = hDp * liveScale)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp)
                        ) {
                            Text(
                                text = note.text.ifBlank { "Tap to edit..." },
                                color = if (note.text.isBlank()) Color(0xFF52606D) else Color(0xFF1F2933),
                                fontSize = 14.sp,
                                fontFamily = GoogleSansFontFamily
                            )
                        }
                    }
                }
            }

            // Elements (Callouts, Banners, Arrows, Study Badges)
            page.elements.forEach { el ->
                val isSingleSelected = selectedObject?.type == SelectedObjectType.ELEMENT && selectedObject.id == el.id
                val isLassoSelected = el.id in selectedElementIds
                val wDp = with(density) { el.width.toDp() }
                val hDp = with(density) { el.height.toDp() }
                val tint = Color(el.colorArgb)

                SelectableObjectContainer(
                    objectKey = el.id,
                    x = el.x,
                    y = el.y,
                    rotationDeg = el.rotationDeg,
                    scale = scale,
                    isSingleSelected = isSingleSelected,
                    isLassoSelected = isLassoSelected,
                    onTap = {
                        onPageFocused()
                        onSelectObject(SelectedObjectRef(SelectedObjectType.ELEMENT, el.id))
                    },
                    onMoveCommit = { nx, ny -> onMoveElement(el.id, nx, ny) },
                    onRotateCommit = { deg -> onRotateElement(el.id, deg) },
                    onResizeCommit = { factor ->
                        onResizeElement(
                            el.id,
                            (el.width * factor).coerceIn(72f, 640f),
                            (el.height * factor).coerceIn(48f, 480f)
                        )
                    }
                ) { liveScale ->
                    val shape = when (el.kind) {
                        "PILL", "BADGE" -> RoundedCornerShape(50)
                        "CALLOUT" -> RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 4.dp)
                        else -> RoundedCornerShape(14.dp)
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(width = wDp * liveScale, height = hDp * liveScale)
                            .clip(shape)
                            .background(tint.copy(alpha = 0.16f))
                            .border(2.2.dp, tint, shape)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = el.label,
                            color = tint,
                            fontWeight = FontWeight.Bold,
                            fontSize = (14f * liveScale).coerceIn(10f, 28f).sp,
                            fontFamily = GoogleSansFontFamily
                        )
                    }
                }
            }

            // Stickers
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

            // Rich Text Annotations
            page.textAnnotations.forEach { annotation ->
                val isSingleSelected = selectedObject?.type == SelectedObjectType.TEXT && selectedObject.id == annotation.id
                val isLassoSelected = annotation.id in selectedTextIds
                val maxTextWidthDp = with(density) {
                    (pageW - annotation.x - 16f).coerceAtLeast(80f).toDp()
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
                            .padding(horizontal = if (annotation.backgroundArgb != null) 6.dp else 2.dp, vertical = 2.dp)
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

        // Magnified Zoom Window panel docked at bottom
        if (zoomWindowEnabled) {
            ZoomWindowPanel(
                page = page,
                winX = zoomWinX,
                winY = zoomWinY,
                winW = zoomWinW,
                winH = zoomWinH,
                selectedColor = selectedColor,
                strokeWidth = strokeWidth,
                penStyle = penStyle,
                isHighlighter = activeTool == ToolType.HIGHLIGHTER,
                isPencil = activeTool == ToolType.PENCIL,
                onAddStroke = onAddStroke,
                onAdvanceLeft = { zoomWinX = (zoomWinX - zoomWinW * 0.45f).coerceIn(0f, (pageW - zoomWinW).coerceAtLeast(0f)) },
                onAdvanceRight = { zoomWinX = (zoomWinX + zoomWinW * 0.45f).coerceIn(0f, (pageW - zoomWinW).coerceAtLeast(0f)) },
                onNewLine = {
                    zoomWinX = 48f
                    zoomWinY = (zoomWinY + zoomWinH * 0.65f).coerceIn(0f, (pageH - zoomWinH).coerceAtLeast(0f))
                },
                onClose = onDismissZoomWindow,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(12.dp)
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

    editingStickyNote?.let { target ->
        StickyNoteEditDialog(
            note = target,
            onDismiss = { editingStickyNote = null },
            onSave = { updated ->
                onUpdateStickyNote(updated)
                editingStickyNote = null
            },
            onDelete = {
                onDeleteStickyNote(target.id)
                editingStickyNote = null
            }
        )
    }
}

private fun DrawScope.drawAdjacentPageStatic(
    page: NotePage,
    origin: Offset,
    alpha: Float
) {
    withTransform({ translate(origin.x, origin.y) }) {
        drawRect(
            color = Color.Black.copy(alpha = 0.10f * alpha),
            topLeft = Offset(5f, 7f),
            size = Size(page.pageWidth, page.pageHeight)
        )
        clipRect(0f, 0f, page.pageWidth, page.pageHeight) {
            drawPaperTemplate(page.template, page.paperTheme, page.pageWidth, page.pageHeight)
            for (stroke in page.strokes) {
                drawInkStroke(stroke.copy(alpha = stroke.alpha * alpha))
            }
            for (strip in page.tapeStrips) {
                drawTapeStrip(strip)
            }
        }
    }
}

@Composable
private fun ZoomWindowPanel(
    page: NotePage,
    winX: Float,
    winY: Float,
    winW: Float,
    winH: Float,
    selectedColor: Long,
    strokeWidth: Float,
    penStyle: PenStyle,
    isHighlighter: Boolean,
    isPencil: Boolean,
    onAddStroke: (Stroke) -> Unit,
    onAdvanceLeft: () -> Unit,
    onAdvanceRight: () -> Unit,
    onNewLine: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var localStrokePts by remember { mutableStateOf<List<StrokePoint>>(emptyList()) }
    var panelSize by remember { mutableStateOf(IntSize.Zero) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        shadowElevation = 10.dp,
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Controls row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    "Zoom Window",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onAdvanceLeft, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Move left", modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onAdvanceRight, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Move right", modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onNewLine, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardReturn, contentDescription = "New line", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Default.Close, contentDescription = "Close Zoom Window", modifier = Modifier.size(18.dp))
                    }
                }
            }

            // Magnified writing area
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .onSizeChanged { panelSize = it }
                    .pointerInput(winX, winY, winW, winH) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            val sx = if (panelSize.width > 0) winW / panelSize.width else 1f
                            val sy = if (panelSize.height > 0) winH / panelSize.height else 1f
                            val pts = mutableListOf(
                                StrokePoint(winX + down.position.x * sx, winY + down.position.y * sy, down.pressure.takeIf { it > 0f } ?: 1f)
                            )
                            localStrokePts = pts.toList()
                            while (true) {
                                val event = awaitPointerEvent()
                                val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!ch.pressed) break
                                pts.add(
                                    StrokePoint(winX + ch.position.x * sx, winY + ch.position.y * sy, ch.pressure.takeIf { it > 0f } ?: 1f)
                                )
                                localStrokePts = pts.toList()
                                ch.consume()
                            }
                            if (pts.isNotEmpty()) {
                                onAddStroke(
                                    Stroke(
                                        points = pts.toList(),
                                        colorArgb = selectedColor,
                                        strokeWidth = if (isHighlighter) strokeWidth.coerceAtLeast(12f) else strokeWidth,
                                        alpha = if (isHighlighter) 0.38f else if (isPencil) 0.78f else 1f,
                                        isHighlighter = isHighlighter,
                                        penStyle = penStyle,
                                        isPencil = isPencil
                                    )
                                )
                            }
                            localStrokePts = emptyList()
                        }
                    }
            ) {
                if (size.width <= 0f || size.height <= 0f) return@Canvas
                val scaleX = size.width / winW
                val scaleY = size.height / winH
                clipRect(0f, 0f, size.width, size.height) {
                    withTransform({
                        scale(scaleX, scaleY, pivot = Offset.Zero)
                        translate(-winX, -winY)
                    }) {
                        drawPaperTemplate(page.template, page.paperTheme, page.pageWidth, page.pageHeight)
                        for (stroke in page.strokes) {
                            drawInkStroke(stroke)
                        }
                        if (localStrokePts.isNotEmpty()) {
                            drawInkStroke(
                                Stroke(
                                    points = localStrokePts,
                                    colorArgb = selectedColor,
                                    strokeWidth = if (isHighlighter) strokeWidth.coerceAtLeast(12f) else strokeWidth,
                                    alpha = if (isHighlighter) 0.38f else if (isPencil) 0.78f else 1f,
                                    isHighlighter = isHighlighter,
                                    penStyle = penStyle,
                                    isPencil = isPencil
                                )
                            )
                        }
                    }
                }
            }
        }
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
            .offset { IntOffset((x + dragOffset.x).roundToInt(), (y + dragOffset.y).roundToInt()) }
            .zIndex(if (isSingleSelected) 20f else if (isLassoSelected) 10f else 1f)
            .graphicsLayer { rotationZ = liveRotation }
    ) {
        // Object body: consume pointer down immediately so dragging NEVER wiggles the page!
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
                    } else Modifier
                )
                .padding(6.dp)
                .pointerInput(objectKey, x, y) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        down.consume()
                        var totalDist = 0f
                        var lastPos = down.position
                        var moved = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                            if (!ch.pressed) break
                            val delta = ch.position - lastPos
                            lastPos = ch.position
                            totalDist += hypot(delta.x, delta.y)
                            if (totalDist > 6f) {
                                moved = true
                                dragOffset += delta
                            }
                            ch.consume()
                        }
                        if (moved) {
                            onMoveCommit(x + dragOffset.x, y + dragOffset.y)
                            dragOffset = Offset.Zero
                        } else {
                            onTap()
                        }
                    }
                }
        ) {
            content(liveScale)
        }

        if (isSingleSelected) {
            // Top-center rotation handle (consumes down immediately)
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-34).dp)
                    .pointerInput(objectKey, rotationDeg) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            var lastPos = down.position
                            while (true) {
                                val event = awaitPointerEvent()
                                val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!ch.pressed) break
                                val delta = ch.position - lastPos
                                lastPos = ch.position
                                liveRotation = (liveRotation + delta.x * 0.55f) % 360f
                                ch.consume()
                            }
                            onRotateCommit(liveRotation)
                        }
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

            // Bottom-right resize handle (consumes down immediately — zero page wiggle!)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 8.dp, y = 8.dp)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(2.dp, SELECTION_BLUE, CircleShape)
                    .pointerInput(objectKey) {
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()
                            var lastPos = down.position
                            while (true) {
                                val event = awaitPointerEvent()
                                val ch = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (!ch.pressed) break
                                val delta = ch.position - lastPos
                                lastPos = ch.position
                                val factorDelta = (delta.x + delta.y) * 0.0045f
                                liveScale = (liveScale + factorDelta).coerceIn(0.35f, 3.0f)
                                ch.consume()
                            }
                            if (abs(liveScale - 1f) > 0.02f) {
                                onResizeCommit(liveScale)
                            }
                            liveScale = 1f
                        }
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
            start = start, end = end, strokeWidth = strip.thickness,
            cap = StrokeCap.Butt, pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
        )
    } else {
        drawLine(
            color = baseColor.copy(alpha = if (isPreview) 0.72f else 0.96f),
            start = start, end = end, strokeWidth = strip.thickness, cap = StrokeCap.Butt
        )
        drawLine(
            color = Color.White.copy(alpha = 0.42f),
            start = start, end = end, strokeWidth = 2f,
            cap = StrokeCap.Butt, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f))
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
        drawCircle(color = color, radius = effectiveWidth * 0.5f, center = Offset(pts[0].x, pts[0].y))
        return
    }
    val path = Path().apply {
        moveTo(pts[0].x, pts[0].y)
        if (stroke.isShape) {
            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
        } else {
            for (i in 1 until pts.size) {
                val prev = pts[i - 1]
                val curr = pts[i]
                quadraticTo(prev.x, prev.y, (prev.x + curr.x) * 0.5f, (prev.y + curr.y) * 0.5f)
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
private fun StickyNoteEditDialog(
    note: PageStickyNote,
    onDismiss: () -> Unit,
    onSave: (PageStickyNote) -> Unit,
    onDelete: () -> Unit
) {
    var text by remember(note.id) { mutableStateOf(note.text) }
    var colorArgb by remember(note.id) { mutableStateOf(note.colorArgb) }
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(24.dp),
        title = { Text("Sticky Note") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    placeholder = { Text("Write a reminder...") },
                    minLines = 3,
                    maxLines = 6,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    STICKY_NOTE_COLORS.forEach { c ->
                        val selected = c == colorArgb
                        Box(
                            modifier = Modifier
                                .size(30.dp)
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
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(note.copy(text = text, colorArgb = colorArgb)) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
        }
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
                Slider(value = fontSizeSp, onValueChange = { fontSizeSp = it }, valueRange = 12f..36f)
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
                                    if (selected) 2.5.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.2f),
                                    CircleShape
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
                                    if (selected) 2.5.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else Color.Black.copy(alpha = 0.25f),
                                    CircleShape
                                )
                                .clickable { bgArgb = c }
                        ) {
                            if (c == null) {
                                Icon(Icons.Default.Close, contentDescription = "No highlight", tint = Color.Gray, modifier = Modifier.size(14.dp))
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
                            text = text, fontSizeSp = fontSizeSp, isBold = isBold,
                            isItalic = isItalic, colorArgb = colorArgb, backgroundArgb = bgArgb
                        )
                    )
                }
            ) { Text("Save") }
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
