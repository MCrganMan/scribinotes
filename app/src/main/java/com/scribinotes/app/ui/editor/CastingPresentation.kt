package com.scribinotes.app.ui.editor

import android.app.Presentation
import android.content.Context
import android.content.ContextWrapper
import android.graphics.BitmapFactory
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke as ComposeStroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.scribinotes.app.model.CastingBackground
import com.scribinotes.app.model.CastingMode
import com.scribinotes.app.model.LaserPointerMode
import com.scribinotes.app.model.NotePage
import com.scribinotes.app.model.PenStyle
import com.scribinotes.app.model.Stroke
import com.scribinotes.app.model.StrokePoint
import com.scribinotes.app.ui.theme.GoogleSansFontFamily
import kotlin.math.min
import kotlin.math.roundToInt

data class CastingSnapshot(
    val page: NotePage,
    val castingMode: CastingMode,
    val castingBackground: CastingBackground,
    val phoneScale: Float,
    val phonePanOffset: Offset,
    val liveStroke: Stroke?,
    val laserPoints: List<Offset>,
    val laserMode: LaserPointerMode,
    val laserColorArgb: Long,
    val laserAlpha: Float
)

@Composable
fun CastingDisplayHost(
    enabled: Boolean,
    snapshot: CastingSnapshot
) {
    val context = LocalContext.current
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    val activity = remember(context) { context.findActivity() }
    val displayManager = remember(context) {
        context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
    }

    var isResumed by remember {
        mutableStateOf(lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
    }
    var externalDisplay by remember {
        mutableStateOf(
            runCatching {
                displayManager?.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)?.firstOrNull()
            }.getOrNull()
        )
    }
    val snapshotState = remember { mutableStateOf(snapshot) }
    snapshotState.value = snapshot

    DisposableEffect(displayManager) {
        val dm = displayManager ?: return@DisposableEffect onDispose {}
        val listener = object : DisplayManager.DisplayListener {
            override fun onDisplayAdded(displayId: Int) {
                externalDisplay = runCatching {
                    dm.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION).firstOrNull()
                }.getOrNull()
            }
            override fun onDisplayRemoved(displayId: Int) {
                externalDisplay = runCatching {
                    dm.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION).firstOrNull()
                }.getOrNull()
            }
            override fun onDisplayChanged(displayId: Int) {
                externalDisplay = runCatching {
                    dm.getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION).firstOrNull()
                }.getOrNull()
            }
        }
        runCatching { dm.registerDisplayListener(listener, null) }
        onDispose { runCatching { dm.unregisterDisplayListener(listener) } }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            isResumed = when (event) {
                Lifecycle.Event.ON_RESUME -> true
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP, Lifecycle.Event.ON_DESTROY -> false
                else -> isResumed
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val shouldShow = enabled &&
        snapshot.castingMode != CastingMode.DUPLICATE &&
        isResumed &&
        externalDisplay != null &&
        activity != null

    val presentationHolder = remember { mutableStateOf<ScribiCastingPresentation?>(null) }

    LaunchedEffect(shouldShow, externalDisplay?.displayId) {
        val current = presentationHolder.value
        if (!shouldShow) {
            runCatching { current?.dismiss() }
            presentationHolder.value = null
            return@LaunchedEffect
        }
        val targetDisplay = externalDisplay ?: return@LaunchedEffect
        if (current != null && current.display.displayId == targetDisplay.displayId && current.isShowing) {
            return@LaunchedEffect
        }
        runCatching { current?.dismiss() }
        val hostActivity = activity ?: return@LaunchedEffect
        val created = runCatching {
            ScribiCastingPresentation(hostActivity, targetDisplay, snapshotState).also {
                it.show()
            }
        }.getOrNull()
        presentationHolder.value = created
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching { presentationHolder.value?.dismiss() }
            presentationHolder.value = null
        }
    }
}

private class ScribiCastingPresentation(
    private val hostActivity: ComponentActivity,
    display: Display,
    private val snapshotState: androidx.compose.runtime.State<CastingSnapshot>
) : Presentation(hostActivity, display) {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val composeView = ComposeView(context).apply {
            setViewTreeLifecycleOwner(hostActivity)
            setViewTreeViewModelStoreOwner(hostActivity)
            setViewTreeSavedStateRegistryOwner(hostActivity)
            setContent {
                val snap = snapshotState.value
                CastingCanvasContent(snap)
            }
        }
        setContentView(composeView)
    }
}

@Composable
private fun CastingCanvasContent(snap: CastingSnapshot) {
    val bgColor = Color(snap.castingBackground.argb)
    if (snap.castingMode == CastingMode.HIDE) {
        Box(modifier = Modifier.fillMaxSize().background(bgColor))
        return
    }

    var viewportSize by remember { mutableStateOf(IntSize.Zero) }
    val density = LocalDensity.current
    val pageW = snap.page.pageWidth
    val pageH = snap.page.pageHeight

    val (renderScale, renderPan) = if (snap.castingMode == CastingMode.PRESENTATION &&
        viewportSize.width > 0 && viewportSize.height > 0
    ) {
        val fit = min(
            viewportSize.width.toFloat() / pageW,
            viewportSize.height.toFloat() / pageH
        ) * 0.96f
        val px = (viewportSize.width - pageW * fit) * 0.5f
        val py = (viewportSize.height - pageH * fit) * 0.5f
        fit to Offset(px, py)
    } else {
        snap.phoneScale to snap.phonePanOffset
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
            .onSizeChanged { viewportSize = it }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            withTransform({
                translate(left = renderPan.x, top = renderPan.y)
                scale(scaleX = renderScale, scaleY = renderScale, pivot = Offset.Zero)
            }) {
                clipRect(0f, 0f, pageW, pageH) {
                    drawPaperTemplate(snap.page.template, snap.page.paperTheme, pageW, pageH)
                    for (stroke in snap.page.strokes) {
                        drawCastingStroke(stroke)
                    }
                    snap.liveStroke?.let { drawCastingStroke(it) }
                    for (strip in snap.page.tapeStrips) {
                        val base = Color(strip.colorArgb)
                        if (strip.isRevealed) {
                            drawLine(
                                color = base.copy(alpha = 0.25f),
                                start = Offset(strip.startX, strip.startY),
                                end = Offset(strip.endX, strip.endY),
                                strokeWidth = strip.thickness,
                                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f))
                            )
                        } else {
                            drawLine(
                                color = base.copy(alpha = 0.96f),
                                start = Offset(strip.startX, strip.startY),
                                end = Offset(strip.endX, strip.endY),
                                strokeWidth = strip.thickness
                            )
                        }
                    }
                    if (snap.laserPoints.isNotEmpty() && snap.laserAlpha > 0.01f) {
                        val laserColor = Color(snap.laserColorArgb)
                        if (snap.laserMode == LaserPointerMode.DOT) {
                            val pt = snap.laserPoints.last()
                            drawCircle(laserColor.copy(alpha = 0.28f * snap.laserAlpha), 20f, pt)
                            drawCircle(laserColor.copy(alpha = 0.85f * snap.laserAlpha), 9f, pt)
                            drawCircle(Color.White.copy(alpha = 0.95f * snap.laserAlpha), 4.5f, pt)
                        } else {
                            val path = Path().apply {
                                moveTo(snap.laserPoints[0].x, snap.laserPoints[0].y)
                                for (i in 1 until snap.laserPoints.size) {
                                    lineTo(snap.laserPoints[i].x, snap.laserPoints[i].y)
                                }
                            }
                            drawPath(
                                path,
                                laserColor.copy(alpha = 0.30f * snap.laserAlpha),
                                style = ComposeStroke(width = 16f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path,
                                laserColor.copy(alpha = 0.92f * snap.laserAlpha),
                                style = ComposeStroke(width = 6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                            drawPath(
                                path,
                                Color.White.copy(alpha = 0.85f * snap.laserAlpha),
                                style = ComposeStroke(width = 2.5f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }
                }
            }
        }

        // Clean overlay for photos, sticky notes, stickers, elements, and text
        val pageWidthDp = with(density) { pageW.toDp() }
        val pageHeightDp = with(density) { pageH.toDp() }
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .wrapContentSize(align = Alignment.TopStart, unbounded = true)
                .requiredSize(pageWidthDp, pageHeightDp)
                .graphicsLayer {
                    translationX = renderPan.x
                    translationY = renderPan.y
                    scaleX = renderScale
                    scaleY = renderScale
                    transformOrigin = TransformOrigin(0f, 0f)
                }
                .clipToBounds()
        ) {
            snap.page.backgroundImagePath?.let { path ->
                val bmp = remember(path) { runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull() }
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
            snap.page.photos.forEach { photo ->
                val bmp = remember(photo.filePath) { runCatching { BitmapFactory.decodeFile(photo.filePath)?.asImageBitmap() }.getOrNull() }
                if (bmp != null) {
                    Image(
                        bitmap = bmp,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .offset { IntOffset(photo.x.roundToInt(), photo.y.roundToInt()) }
                            .size(with(density) { photo.width.toDp() }, with(density) { photo.height.toDp() })
                            .graphicsLayer { rotationZ = photo.rotationDeg }
                            .clip(RoundedCornerShape(8.dp))
                    )
                }
            }
            snap.page.stickyNotes.forEach { note ->
                Box(
                    modifier = Modifier
                        .offset { IntOffset(note.x.roundToInt(), note.y.roundToInt()) }
                        .size(with(density) { note.width.toDp() }, with(density) { note.height.toDp() })
                        .graphicsLayer { rotationZ = note.rotationDeg }
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(note.colorArgb))
                        .padding(10.dp)
                ) {
                    Text(
                        text = note.text,
                        color = Color(0xFF1F2933),
                        fontSize = 14.sp,
                        fontFamily = GoogleSansFontFamily
                    )
                }
            }
            snap.page.elements.forEach { el ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .offset { IntOffset(el.x.roundToInt(), el.y.roundToInt()) }
                        .size(with(density) { el.width.toDp() }, with(density) { el.height.toDp() })
                        .graphicsLayer { rotationZ = el.rotationDeg }
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(el.colorArgb).copy(alpha = 0.16f))
                        .border(2.dp, Color(el.colorArgb), RoundedCornerShape(14.dp))
                        .padding(8.dp)
                ) {
                    Text(
                        text = el.label,
                        color = Color(el.colorArgb),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        fontFamily = GoogleSansFontFamily
                    )
                }
            }
            snap.page.stickers.forEach { s ->
                Text(
                    text = s.symbol,
                    fontSize = s.sizeSp.sp,
                    modifier = Modifier
                        .offset { IntOffset(s.x.roundToInt(), s.y.roundToInt()) }
                        .graphicsLayer { rotationZ = s.rotationDeg }
                )
            }
            snap.page.textAnnotations.forEach { ann ->
                val maxW = with(density) { (pageW - ann.x - 16f).coerceAtLeast(80f).toDp() }
                Text(
                    text = ann.text,
                    color = Color(ann.colorArgb),
                    fontSize = ann.fontSizeSp.sp,
                    fontWeight = if (ann.isBold) FontWeight.Bold else FontWeight.Normal,
                    fontStyle = if (ann.isItalic) FontStyle.Italic else FontStyle.Normal,
                    fontFamily = GoogleSansFontFamily,
                    modifier = Modifier
                        .offset { IntOffset(ann.x.roundToInt(), ann.y.roundToInt()) }
                        .widthIn(max = maxW)
                        .graphicsLayer { rotationZ = ann.rotationDeg }
                        .background(ann.backgroundArgb?.let { Color(it) } ?: Color.Transparent, RoundedCornerShape(6.dp))
                        .padding(horizontal = if (ann.backgroundArgb != null) 6.dp else 2.dp, vertical = 2.dp)
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawCastingStroke(stroke: Stroke) {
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
            path,
            color = Color(stroke.colorArgb).copy(alpha = (stroke.alpha * 0.28f).coerceIn(0f, 1f)),
            style = ComposeStroke(
                width = effectiveWidth * 1.35f,
                cap = StrokeCap.Round,
                join = if (stroke.isShape) StrokeJoin.Miter else StrokeJoin.Round
            )
        )
    }
    drawPath(
        path,
        color = color,
        style = ComposeStroke(
            width = effectiveWidth,
            cap = if (stroke.isHighlighter) StrokeCap.Square else StrokeCap.Round,
            join = if (stroke.isShape) StrokeJoin.Miter else StrokeJoin.Round
        )
    )
}

private tailrec fun Context.findActivity(): ComponentActivity? = when (this) {
    is ComponentActivity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
