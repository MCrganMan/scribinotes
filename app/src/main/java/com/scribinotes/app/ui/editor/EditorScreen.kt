package com.scribinotes.app.ui.editor

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Flare
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.OpenInFull
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.StickyNote2
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke as ComposeStroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.scribinotes.app.model.AudioRecording
import com.scribinotes.app.model.CastingBackground
import com.scribinotes.app.model.CastingMode
import com.scribinotes.app.model.EraserMode
import com.scribinotes.app.model.LaserPointerMode
import com.scribinotes.app.model.LassoDrawMode
import com.scribinotes.app.model.LassoSelectionOutline
import com.scribinotes.app.model.MathToolType
import com.scribinotes.app.model.NotePage
import com.scribinotes.app.model.Notebook
import com.scribinotes.app.model.PageElement
import com.scribinotes.app.model.PageLayoutMode
import com.scribinotes.app.model.PageStickyNote
import com.scribinotes.app.model.PaperTemplate
import com.scribinotes.app.model.PaperTheme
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
import com.scribinotes.app.model.ToolbarPosition
import com.scribinotes.app.model.UtilityCategory
import com.scribinotes.app.ui.theme.AppColorPalette
import com.scribinotes.app.ui.theme.AppThemeMode
import com.scribinotes.app.ui.theme.ColorPalettePickerSection
import com.scribinotes.app.ui.theme.HighlighterPalette
import com.scribinotes.app.ui.theme.InkPalette
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private enum class BottomHudMode { HIDDEN, PAGE_NAV, ZOOM }

private val DefaultTapePalette = listOf(0xFFF2C94CL, 0xFF6FCF97L, 0xFF56CCF2L, 0xFFF2994AL, 0xFFBB6BD9L, 0xFFEB5757L)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    notebook: Notebook,
    openTabs: List<Notebook>,
    page: NotePage,
    pageIndex: Int,
    activeCategory: UtilityCategory,
    activeTool: ToolType,
    activeMathTool: MathToolType?,
    penStyle: PenStyle,
    shapeType: ShapeType,
    toolColors: Map<ToolType, Long>,
    toolWidths: Map<ToolType, Float>,
    customColors: List<Long>,
    holdForShapeEnabled: Map<ToolType, Boolean>,
    scribbleToEraseEnabled: Map<ToolType, Boolean>,
    lassoDrawMode: LassoDrawMode,
    lassoSelectionOutline: LassoSelectionOutline,
    selectedLassoOutline: List<StrokePoint>,
    stylusOnlyMode: Boolean,
    scrollDirection: ScrollDirection,
    pageLayoutMode: PageLayoutMode,
    seamlessPageContinuation: Boolean = false,
    appColorPalette: AppColorPalette = AppColorPalette.DYNAMIC,
    appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onSelectAppColorPalette: (AppColorPalette) -> Unit = {},
    onSelectAppThemeMode: (AppThemeMode) -> Unit = {},
    eraserMode: EraserMode = EraserMode.STROKE,
    eraserSize: Float = 22f,
    toolbarPosition: ToolbarPosition,
    canUndo: Boolean,
    canRedo: Boolean,
    selectedStrokeIds: Set<String>,
    selectedTextIds: Set<String> = emptySet(),
    selectedStickerIds: Set<String> = emptySet(),
    selectedPhotoIds: Set<String> = emptySet(),
    selectedStickyNoteIds: Set<String> = emptySet(),
    selectedElementIds: Set<String> = emptySet(),
    selectedObject: SelectedObjectRef? = null,
    laserPointerMode: LaserPointerMode = LaserPointerMode.DOT,
    laserColorArgb: Long = 0xFFE53935L,
    zoomWindowEnabled: Boolean = false,
    showStylusPrompt: Boolean = false,
    castingEnabled: Boolean = true,
    castingMode: CastingMode = CastingMode.DEFAULT,
    castingBackground: CastingBackground = CastingBackground.BLACK,
    onSetLaserPointerMode: (LaserPointerMode) -> Unit = {},
    onToggleZoomWindow: () -> Unit = {},
    onDismissZoomWindow: () -> Unit = {},
    onStylusDetected: () -> Unit = {},
    onConfirmStylusPrompt: (Boolean) -> Unit = {},
    onAddStickyNote: (Long, String) -> Unit = { _, _ -> },
    onUpdateStickyNote: (PageStickyNote) -> Unit = {},
    onMoveStickyNote: (String, Float, Float) -> Unit = { _, _, _ -> },
    onResizeStickyNote: (String, Float, Float) -> Unit = { _, _, _ -> },
    onRotateStickyNote: (String, Float) -> Unit = { _, _ -> },
    onDeleteStickyNote: (String) -> Unit = {},
    onAddElement: (String, String, Long) -> Unit = { _, _, _ -> },
    onMoveElement: (String, Float, Float) -> Unit = { _, _, _ -> },
    onResizeElement: (String, Float, Float) -> Unit = { _, _, _ -> },
    onRotateElement: (String, Float) -> Unit = { _, _ -> },
    onDeleteElement: (String) -> Unit = {},
    hasObjectClipboard: Boolean = false,
    hasClipboard: Boolean,
    lassoPolygon: List<StrokePoint>,
    showRecordingPanel: Boolean,
    isRecording: Boolean,
    recordingElapsedMs: Long,
    playingRecordingId: String?,
    recordingStatus: String?,
    exportStatus: String?,
    onBack: () -> Unit,
    onSwitchTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onSelectPage: (Int) -> Unit,
    onAddPage: () -> Unit,
    onUpdateTemplate: (PaperTemplate) -> Unit,
    onUpdateTheme: (PaperTheme) -> Unit,
    onSetScrollDirection: (ScrollDirection) -> Unit,
    onSetPageLayoutMode: (PageLayoutMode) -> Unit,
    onSetSeamlessPageContinuation: (Boolean) -> Unit = {},
    onSetEraserMode: (EraserMode) -> Unit = {},
    onSetEraserSize: (Float) -> Unit = {},
    onSetToolbarPosition: (ToolbarPosition) -> Unit,
    onSelectCategory: (UtilityCategory) -> Unit,
    onSelectTool: (ToolType) -> Unit,
    onSetActiveMathTool: (MathToolType?) -> Unit,
    onSelectPenStyle: (PenStyle) -> Unit,
    onSelectShapeType: (ShapeType) -> Unit,
    onSelectColorForTool: (ToolType, Long) -> Unit,
    onAddCustomColor: (Long, ToolType) -> Unit,
    onSelectWidthForTool: (ToolType, Float) -> Unit,
    onSetHoldForShape: (ToolType, Boolean) -> Unit,
    onSetScribbleToErase: (ToolType, Boolean) -> Unit,
    onSetLassoDrawMode: (LassoDrawMode) -> Unit,
    onSetLassoSelectionOutline: (LassoSelectionOutline) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onExportPdf: () -> Unit,
    onClearExportStatus: () -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePlayRecording: (AudioRecording) -> Unit,
    onDeleteRecording: (String) -> Unit,
    onDismissRecordingPanel: () -> Unit,
    onClearRecordingStatus: () -> Unit,
    onAddStroke: (Stroke) -> Unit,
    onAddTapeStrip: (TapeStrip) -> Unit,
    onToggleTapeReveal: (String) -> Unit,
    onToggleAllTapeReveal: () -> Unit,
    onClearAllTape: () -> Unit,
    onEraseAt: (Float, Float) -> Boolean,
    onScribbleErase: (FloatArray) -> Boolean,
    onLassoPolygonChange: (List<StrokePoint>) -> Unit,
    onFinalizeLasso: () -> Unit,
    onSnapshotBeforeLassoMove: () -> Unit,
    onMoveSelectedStrokes: (Float, Float) -> Unit,
    onCutSelection: () -> Unit,
    onCopySelection: () -> Unit,
    onPasteSelection: () -> Unit,
    onRecolorSelection: (Long) -> Unit,
    onResizeSelection: (Float) -> Unit,
    onDeleteSelectedStrokes: () -> Unit,
    onClearLasso: () -> Unit,
    onSelectObject: (SelectedObjectRef?) -> Unit = {},
    onDuplicateSelectedObject: () -> Unit = {},
    onCopySelectedObject: () -> Unit = {},
    onCutSelectedObject: () -> Unit = {},
    onPasteObject: () -> Unit = {},
    onDeleteSelectedObject: () -> Unit = {},
    onSaveTextAnnotation: (TextAnnotation) -> Unit,
    onDeleteTextAnnotation: (String) -> Unit,
    onMoveTextAnnotation: (String, Float, Float) -> Unit = { _, _, _ -> },
    onRotateTextAnnotation: (String, Float) -> Unit = { _, _ -> },
    onResizeTextAnnotation: (String, Float) -> Unit = { _, _ -> },
    onAddSticker: (String) -> Unit = {},
    onMoveSticker: (String, Float, Float) -> Unit = { _, _, _ -> },
    onResizeSticker: (String, Float) -> Unit = { _, _ -> },
    onRotateSticker: (String, Float) -> Unit = { _, _ -> },
    onDeleteSticker: (String) -> Unit = {},
    onImportPhoto: (Uri) -> Unit = {},
    onMovePhoto: (String, Float, Float) -> Unit = { _, _, _ -> },
    onResizePhoto: (String, Float, Float) -> Unit = { _, _, _ -> },
    onRotatePhoto: (String, Float) -> Unit = { _, _ -> },
    onDeletePhoto: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val isTablet = LocalConfiguration.current.screenWidthDp >= 600

    val activeColor = toolColors[activeTool] ?: 0xFF1F2933L
    val activeTapeColor = toolColors[ToolType.TAPE] ?: 0xFFF2C94CL
    val activeWidth = toolWidths[activeTool] ?: 4f
    val activeHoldForShape = holdForShapeEnabled[activeTool] ?: true
    val activeScribbleToErase = scribbleToEraseEnabled[activeTool] ?: false

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartRecording()
        } else {
            scope.launch {
                snackbarHostState.showSnackbar("Microphone permission is required to record audio.")
            }
        }
    }

    val requestStartRecording: () -> Unit = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            onStartRecording()
        } else {
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportPhoto(uri)
        }
    }

    var showTabsDialog by remember { mutableStateOf(false) }
    var openConfigTool by remember { mutableStateOf<ToolType?>(null) }
    var lastConfigTool by remember { mutableStateOf<ToolType?>(null) }
    if (openConfigTool != null) {
        lastConfigTool = openConfigTool
    }
    var showLassoConfig by remember { mutableStateOf(false) }
    var customColorTargetTool by remember { mutableStateOf<ToolType?>(null) }
    var isDraggingToolbar by remember { mutableStateOf(false) }
    var hoveredDockPos by remember { mutableStateOf<ToolbarPosition?>(null) }
    var editSelectedTextTick by remember { mutableIntStateOf(0) }

    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    // Key zoom on notebook.id so switching pages preserves the user's zoom level
    var scale by remember(notebook.id) { mutableFloatStateOf(1f) }
    var panOffset by remember(notebook.id) { mutableStateOf(Offset.Zero) }

    fun centeredPanForPage(
        targetPage: NotePage = page,
        targetScale: Float = scale
    ): Offset {
        if (containerSize.width <= 0 || containerSize.height <= 0) return Offset.Zero
        val scaledW = targetPage.pageWidth * targetScale
        val scaledH = targetPage.pageHeight * targetScale
        return Offset(
            x = (containerSize.width - scaledW) * 0.5f,
            y = (containerSize.height - scaledH) * 0.5f
        )
    }

    var hasCenteredInitial by remember(notebook.id) { mutableStateOf(false) }
    LaunchedEffect(notebook.id, containerSize) {
        if (!hasCenteredInitial && containerSize.width > 0 && containerSize.height > 0) {
            panOffset = centeredPanForPage(page, scale)
            hasCenteredInitial = true
        }
    }

    val seamlessThreshold = if (isTablet) 1.2f else 1.0f
    val showAdjacentPages = pageLayoutMode == PageLayoutMode.SINGLE &&
        seamlessPageContinuation &&
        scale > seamlessThreshold
    val effectiveLayoutMode = pageLayoutMode

    var liveCastingStroke by remember { mutableStateOf<Stroke?>(null) }
    var liveCastingLaser by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var liveCastingLaserAlpha by remember { mutableFloatStateOf(0f) }

    CastingDisplayHost(
        enabled = castingEnabled,
        snapshot = CastingSnapshot(
            page = page,
            castingMode = castingMode,
            castingBackground = castingBackground,
            phoneScale = scale,
            phonePanOffset = panOffset,
            liveStroke = liveCastingStroke,
            laserPoints = liveCastingLaser,
            laserMode = laserPointerMode,
            laserColorArgb = laserColorArgb,
            laserAlpha = liveCastingLaserAlpha
        )
    )

    var hudMode by remember { mutableStateOf(BottomHudMode.PAGE_NAV) }
    var hudInteractionTick by remember { mutableIntStateOf(1) }

    var swipeOffsetX by remember { mutableFloatStateOf(0f) }
    val animatedSwipeOffsetX by animateFloatAsState(
        targetValue = swipeOffsetX,
        animationSpec = if (swipeOffsetX == 0f) {
            spring(dampingRatio = 0.85f, stiffness = 420f)
        } else {
            snap()
        },
        label = "swipeOffsetX"
    )
    var holdAddPageProgress by remember { mutableFloatStateOf(0f) }

    val showPageNavHud: () -> Unit = {
        hudMode = BottomHudMode.PAGE_NAV
        hudInteractionTick++
    }

    val showZoomHud: () -> Unit = {
        hudMode = BottomHudMode.ZOOM
        hudInteractionTick++
    }

    val refreshCurrentHud: () -> Unit = {
        if (hudMode == BottomHudMode.HIDDEN) {
            hudMode = BottomHudMode.PAGE_NAV
        }
        hudInteractionTick++
    }

    fun zoomAroundCenter(newTargetScale: Float) {
        val oldScale = scale
        val clamped = newTargetScale.coerceIn(0.5f, 4f)
        val factor = clamped / oldScale
        val center = Offset(containerSize.width * 0.5f, containerSize.height * 0.5f)
        if (containerSize.width > 0 && containerSize.height > 0) {
            panOffset = (panOffset - center) * factor + center
        }
        scale = clamped
        showZoomHud()
    }

    val handleCategoryClick: (UtilityCategory) -> Unit = { cat ->
        if (cat == UtilityCategory.LASSO && activeCategory == UtilityCategory.LASSO) {
            showLassoConfig = !showLassoConfig
        } else {
            showLassoConfig = false
            onSelectCategory(cat)
        }
    }

    LaunchedEffect(hudInteractionTick) {
        if (hudInteractionTick > 0) {
            delay(1000L)
            hudMode = BottomHudMode.HIDDEN
        }
    }

    LaunchedEffect(exportStatus) {
        if (!exportStatus.isNullOrBlank()) {
            snackbarHostState.showSnackbar(exportStatus)
            onClearExportStatus()
        }
    }

    LaunchedEffect(recordingStatus) {
        if (!recordingStatus.isNullOrBlank()) {
            snackbarHostState.showSnackbar(recordingStatus)
            onClearRecordingStatus()
        }
    }

    val listState = rememberLazyListState(initialFirstVisibleItemIndex = pageIndex)
    LaunchedEffect(listState, effectiveLayoutMode) {
        if (effectiveLayoutMode == PageLayoutMode.CONTINUOUS) {
            snapshotFlow { listState.firstVisibleItemIndex }
                .distinctUntilChanged()
                .collect { idx ->
                    if (idx in notebook.pages.indices) {
                        onSelectPage(idx)
                    }
                }
        }
    }
    LaunchedEffect(listState, pageLayoutMode) {
        if (pageLayoutMode == PageLayoutMode.CONTINUOUS) {
            snapshotFlow { listState.isScrollInProgress }
                .collect { scrolling ->
                    if (scrolling) {
                        showPageNavHud()
                    }
                }
        }
    }
    LaunchedEffect(pageIndex, effectiveLayoutMode) {
        if (effectiveLayoutMode == PageLayoutMode.CONTINUOUS &&
            !listState.isScrollInProgress &&
            pageIndex in notebook.pages.indices &&
            listState.firstVisibleItemIndex != pageIndex
        ) {
            listState.animateScrollToItem(pageIndex)
        }
    }

    val isToolbarAtBottom = toolbarPosition == ToolbarPosition.BOTTOM_LEFT ||
        toolbarPosition == ToolbarPosition.BOTTOM_CENTER ||
        toolbarPosition == ToolbarPosition.BOTTOM_RIGHT
    val bottomHudPadding = if (isToolbarAtBottom) 76.dp else 16.dp

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    title = {
                        if (isTablet) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = notebook.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    items(openTabs, key = { it.id }) { tab ->
                                        val isActive = tab.id == notebook.id
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = if (isActive) {
                                                MaterialTheme.colorScheme.primaryContainer
                                            } else {
                                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                            },
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable { onSwitchTab(tab.id) }
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(start = 10.dp, end = 4.dp, top = 4.dp, bottom = 4.dp)
                                            ) {
                                                Text(
                                                    text = tab.title,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.widthIn(max = 140.dp)
                                                )
                                                IconButton(
                                                    onClick = { onCloseTab(tab.id) },
                                                    modifier = Modifier.size(22.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Default.Close,
                                                        contentDescription = "Close tab",
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = notebook.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        if (isTablet) {
                            // Tablet: Lasso, Pens (old Icons.Default.Edit), Tools, Recordings left of Settings
                            Box {
                                CategoryIconButton(
                                    icon = Icons.Default.SelectAll,
                                    label = "Lasso",
                                    selected = activeCategory == UtilityCategory.LASSO,
                                    onClick = { handleCategoryClick(UtilityCategory.LASSO) }
                                )
                                LassoConfigDropdown(
                                    expanded = showLassoConfig,
                                    lassoDrawMode = lassoDrawMode,
                                    lassoSelectionOutline = lassoSelectionOutline,
                                    hasClipboard = hasClipboard,
                                    onSelectDrawMode = onSetLassoDrawMode,
                                    onSelectOutline = onSetLassoSelectionOutline,
                                    onPaste = {
                                        onPasteSelection()
                                        showLassoConfig = false
                                    },
                                    onDismiss = { showLassoConfig = false }
                                )
                            }
                            CategoryIconButton(
                                icon = Icons.Default.Edit,
                                label = "Pens",
                                selected = activeCategory == UtilityCategory.PENS,
                                onClick = { handleCategoryClick(UtilityCategory.PENS) }
                            )
                            CategoryIconButton(
                                icon = Icons.Default.Category,
                                label = "Tools",
                                selected = activeCategory == UtilityCategory.TOOLS,
                                onClick = { handleCategoryClick(UtilityCategory.TOOLS) }
                            )
                            CategoryIconButton(
                                icon = Icons.Default.Mic,
                                label = "Recordings",
                                selected = showRecordingPanel,
                                showBadgeDot = isRecording,
                                onClick = { handleCategoryClick(UtilityCategory.RECORDINGS) }
                            )
                            VerticalDivider(
                                modifier = Modifier
                                    .height(24.dp)
                                    .padding(horizontal = 4.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
                            )
                        } else {
                            IconButton(onClick = { showTabsDialog = true }) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(22.dp)
                                        .border(
                                            width = 1.8.dp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                ) {
                                    Text(
                                        text = "${openTabs.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                )
                if (!isTablet) {
                    UtilityCategoryBar(
                        activeCategory = activeCategory,
                        showRecordingPanel = showRecordingPanel,
                        isRecording = isRecording,
                        showLassoConfig = showLassoConfig,
                        lassoDrawMode = lassoDrawMode,
                        lassoSelectionOutline = lassoSelectionOutline,
                        hasClipboard = hasClipboard,
                        onSelectCategory = handleCategoryClick,
                        onSelectLassoDrawMode = onSetLassoDrawMode,
                        onSelectLassoOutline = onSetLassoSelectionOutline,
                        onPasteFromLasso = {
                            onPasteSelection()
                            showLassoConfig = false
                        },
                        onDismissLassoConfig = { showLassoConfig = false }
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            }
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFFE0DDD5))
                .onSizeChanged { containerSize = it }
        ) {
            AnimatedContent(
                targetState = effectiveLayoutMode,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(tween(260), initialScale = 0.96f))
                        .togetherWith(fadeOut(tween(200)) + scaleOut(tween(200), targetScale = 0.96f))
                },
                label = "layoutModeContinuation",
                modifier = Modifier.fillMaxSize()
            ) { currentMode ->
            if (currentMode == PageLayoutMode.SINGLE) {
                if (showAdjacentPages) {
                    // Persistent NoteCanvas during Seamless Page Continuation so crossing pages
                    // never cancels the active drag gesture or flashes a slide transition.
                    NoteCanvas(
                        page = page,
                        scale = scale,
                        panOffset = panOffset,
                        onScaleChange = { scale = it },
                        onPanChange = { panOffset = it },
                        onScrollInteracted = showPageNavHud,
                        onZoomInteracted = showZoomHud,
                        isSinglePageMode = true,
                        prevPage = notebook.pages.getOrNull(pageIndex - 1),
                        nextPage = notebook.pages.getOrNull(pageIndex + 1),
                        showAdjacentPages = true,
                        onCrossToPrevPage = { newPan ->
                            if (pageIndex > 0) {
                                panOffset = newPan
                                showPageNavHud()
                                onPrevPage()
                            }
                        },
                        onCrossToNextPage = { newPan ->
                            if (pageIndex < notebook.pages.lastIndex) {
                                panOffset = newPan
                                showPageNavHud()
                                onNextPage()
                            }
                        },
                        isFirstPage = pageIndex == 0,
                        isLastPage = pageIndex == notebook.pages.lastIndex,
                        onSwipeOffsetChange = { swipeOffsetX = it },
                        onSwipePrevPage = {
                            if (pageIndex > 0) {
                                panOffset = centeredPanForPage(notebook.pages.getOrNull(pageIndex - 1) ?: page, scale)
                                showPageNavHud()
                                onPrevPage()
                            }
                        },
                        onSwipeNextPage = {
                            if (pageIndex < notebook.pages.lastIndex) {
                                panOffset = centeredPanForPage(notebook.pages.getOrNull(pageIndex + 1) ?: page, scale)
                                showPageNavHud()
                                onNextPage()
                            }
                        },
                        onHoldAddPageProgress = { holdAddPageProgress = it },
                        onHoldAddPageTriggered = {
                            holdAddPageProgress = 0f
                            swipeOffsetX = 0f
                            panOffset = centeredPanForPage(page, scale)
                            showPageNavHud()
                            onAddPage()
                        },
                        activeTool = activeTool,
                        activeMathTool = activeMathTool,
                        onDismissMathTool = { onSetActiveMathTool(null) },
                        penStyle = penStyle,
                        shapeType = shapeType,
                        selectedColor = activeColor,
                        tapeColor = activeTapeColor,
                        strokeWidth = activeWidth,
                        eraserMode = eraserMode,
                        eraserSize = eraserSize,
                        holdForShapeEnabled = activeHoldForShape,
                        scribbleToEraseEnabled = activeScribbleToErase,
                        lassoDrawMode = lassoDrawMode,
                        lassoSelectionOutline = lassoSelectionOutline,
                        selectedLassoOutline = selectedLassoOutline,
                        stylusOnlyMode = stylusOnlyMode,
                        selectedStrokeIds = selectedStrokeIds,
                        lassoPolygon = lassoPolygon,
                        onAddStroke = onAddStroke,
                        onAddTapeStrip = onAddTapeStrip,
                        onToggleTapeReveal = onToggleTapeReveal,
                        onEraseAt = onEraseAt,
                        onScribbleErase = onScribbleErase,
                        onLassoPolygonChange = onLassoPolygonChange,
                        onFinalizeLasso = onFinalizeLasso,
                        onSnapshotBeforeLassoMove = onSnapshotBeforeLassoMove,
                        onMoveSelectedStrokes = onMoveSelectedStrokes,
                        onClearLasso = onClearLasso,
                        onSaveTextAnnotation = onSaveTextAnnotation,
                        onDeleteTextAnnotation = onDeleteTextAnnotation,
                        onMoveTextAnnotation = onMoveTextAnnotation,
                        selectedTextIds = selectedTextIds,
                        selectedStickerIds = selectedStickerIds,
                        selectedPhotoIds = selectedPhotoIds,
                        selectedObject = selectedObject,
                        editSelectedTextTick = editSelectedTextTick,
                        onSelectObject = onSelectObject,
                        onRotateTextAnnotation = onRotateTextAnnotation,
                        onResizeTextAnnotation = onResizeTextAnnotation,
                        onRotateSticker = onRotateSticker,
                        onRotatePhoto = onRotatePhoto,
                        scrollDirection = scrollDirection,
                        selectedStickyNoteIds = selectedStickyNoteIds,
                        selectedElementIds = selectedElementIds,
                        laserPointerMode = laserPointerMode,
                        laserColorArgb = laserColorArgb,
                        zoomWindowEnabled = zoomWindowEnabled,
                        onDismissZoomWindow = onDismissZoomWindow,
                        onStylusDetected = onStylusDetected,
                        onLiveCastingChange = { stroke, pts, alpha ->
                            liveCastingStroke = stroke
                            liveCastingLaser = pts
                            liveCastingLaserAlpha = alpha
                        },
                        onUpdateStickyNote = onUpdateStickyNote,
                        onMoveStickyNote = onMoveStickyNote,
                        onResizeStickyNote = onResizeStickyNote,
                        onRotateStickyNote = onRotateStickyNote,
                        onDeleteStickyNote = onDeleteStickyNote,
                        onMoveElement = onMoveElement,
                        onResizeElement = onResizeElement,
                        onRotateElement = onRotateElement,
                        onDeleteElement = onDeleteElement,
                        onMoveSticker = onMoveSticker,
                        onResizeSticker = onResizeSticker,
                        onDeleteSticker = onDeleteSticker,
                        onMovePhoto = onMovePhoto,
                        onResizePhoto = onResizePhoto,
                        onDeletePhoto = onDeletePhoto,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    // Natural slide directions along the active scroll axis
                    AnimatedContent(
                        targetState = pageIndex,
                        transitionSpec = {
                            val forward = targetState > initialState
                            val slideSpec = tween<androidx.compose.ui.unit.IntOffset>(260, easing = FastOutSlowInEasing)
                            val fadeInSpec = tween<Float>(240, easing = FastOutSlowInEasing)
                            val fadeOutSpec = tween<Float>(180, easing = FastOutSlowInEasing)
                            if (scrollDirection == ScrollDirection.HORIZONTAL) {
                                val enterX: (Int) -> Int = { w -> if (forward) w / 2 else -w / 2 }
                                val exitX: (Int) -> Int = { w -> if (forward) -w / 2 else w / 2 }
                                (slideInHorizontally(animationSpec = slideSpec, initialOffsetX = enterX) +
                                    fadeIn(animationSpec = fadeInSpec))
                                    .togetherWith(
                                        slideOutHorizontally(animationSpec = slideSpec, targetOffsetX = exitX) +
                                            fadeOut(animationSpec = fadeOutSpec)
                                    )
                            } else {
                                val enterY: (Int) -> Int = { h -> if (forward) h / 2 else -h / 2 }
                                val exitY: (Int) -> Int = { h -> if (forward) -h / 2 else h / 2 }
                                (slideInVertically(animationSpec = slideSpec, initialOffsetY = enterY) +
                                    fadeIn(animationSpec = fadeInSpec))
                                    .togetherWith(
                                        slideOutVertically(animationSpec = slideSpec, targetOffsetY = exitY) +
                                            fadeOut(animationSpec = fadeOutSpec)
                                    )
                            }
                        },
                        label = "singlePageTransition",
                        modifier = Modifier.fillMaxSize()
                    ) { animatedIndex ->
                        val displayPage = notebook.pages.getOrNull(animatedIndex) ?: page
                        NoteCanvas(
                            page = displayPage,
                            scale = scale,
                            panOffset = panOffset,
                            onScaleChange = { scale = it },
                            onPanChange = { panOffset = it },
                            onScrollInteracted = showPageNavHud,
                            onZoomInteracted = showZoomHud,
                            isSinglePageMode = true,
                            prevPage = notebook.pages.getOrNull(animatedIndex - 1),
                            nextPage = notebook.pages.getOrNull(animatedIndex + 1),
                            showAdjacentPages = false,
                            onCrossToPrevPage = { newPan ->
                                if (pageIndex > 0) {
                                    panOffset = newPan
                                    showPageNavHud()
                                    onPrevPage()
                                }
                            },
                            onCrossToNextPage = { newPan ->
                                if (pageIndex < notebook.pages.lastIndex) {
                                    panOffset = newPan
                                    showPageNavHud()
                                    onNextPage()
                                }
                            },
                            isFirstPage = animatedIndex == 0,
                            isLastPage = animatedIndex == notebook.pages.lastIndex,
                            onSwipeOffsetChange = { swipeOffsetX = it },
                            onSwipePrevPage = {
                                if (pageIndex > 0) {
                                    panOffset = centeredPanForPage(notebook.pages.getOrNull(pageIndex - 1) ?: page, scale)
                                    showPageNavHud()
                                    onPrevPage()
                                }
                            },
                            onSwipeNextPage = {
                                if (pageIndex < notebook.pages.lastIndex) {
                                    panOffset = centeredPanForPage(notebook.pages.getOrNull(pageIndex + 1) ?: page, scale)
                                    showPageNavHud()
                                    onNextPage()
                                }
                            },
                            onHoldAddPageProgress = { holdAddPageProgress = it },
                            onHoldAddPageTriggered = {
                                holdAddPageProgress = 0f
                                swipeOffsetX = 0f
                                panOffset = centeredPanForPage(page, scale)
                                showPageNavHud()
                                onAddPage()
                            },
                            activeTool = activeTool,
                            activeMathTool = activeMathTool,
                            onDismissMathTool = { onSetActiveMathTool(null) },
                            penStyle = penStyle,
                            shapeType = shapeType,
                            selectedColor = activeColor,
                            tapeColor = activeTapeColor,
                            strokeWidth = activeWidth,
                            eraserMode = eraserMode,
                            eraserSize = eraserSize,
                            holdForShapeEnabled = activeHoldForShape,
                            scribbleToEraseEnabled = activeScribbleToErase,
                            lassoDrawMode = lassoDrawMode,
                            lassoSelectionOutline = lassoSelectionOutline,
                            selectedLassoOutline = selectedLassoOutline,
                            stylusOnlyMode = stylusOnlyMode,
                            selectedStrokeIds = if (animatedIndex == pageIndex) selectedStrokeIds else emptySet(),
                            lassoPolygon = if (animatedIndex == pageIndex) lassoPolygon else emptyList(),
                            onAddStroke = onAddStroke,
                            onAddTapeStrip = onAddTapeStrip,
                            onToggleTapeReveal = onToggleTapeReveal,
                            onEraseAt = onEraseAt,
                            onScribbleErase = onScribbleErase,
                            onLassoPolygonChange = onLassoPolygonChange,
                            onFinalizeLasso = onFinalizeLasso,
                            onSnapshotBeforeLassoMove = onSnapshotBeforeLassoMove,
                            onMoveSelectedStrokes = onMoveSelectedStrokes,
                            onClearLasso = onClearLasso,
                            onSaveTextAnnotation = onSaveTextAnnotation,
                            onDeleteTextAnnotation = onDeleteTextAnnotation,
                            onMoveTextAnnotation = onMoveTextAnnotation,
                            selectedTextIds = selectedTextIds,
                            selectedStickerIds = selectedStickerIds,
                            selectedPhotoIds = selectedPhotoIds,
                            selectedObject = selectedObject,
                            editSelectedTextTick = editSelectedTextTick,
                            onSelectObject = onSelectObject,
                            onRotateTextAnnotation = onRotateTextAnnotation,
                            onResizeTextAnnotation = onResizeTextAnnotation,
                            onRotateSticker = onRotateSticker,
                            onRotatePhoto = onRotatePhoto,
                            scrollDirection = scrollDirection,
                            selectedStickyNoteIds = selectedStickyNoteIds,
                            selectedElementIds = selectedElementIds,
                            laserPointerMode = laserPointerMode,
                            laserColorArgb = laserColorArgb,
                            zoomWindowEnabled = zoomWindowEnabled,
                            onDismissZoomWindow = onDismissZoomWindow,
                            onStylusDetected = onStylusDetected,
                            onLiveCastingChange = { stroke, pts, alpha ->
                                liveCastingStroke = stroke
                                liveCastingLaser = pts
                                liveCastingLaserAlpha = alpha
                            },
                            onUpdateStickyNote = onUpdateStickyNote,
                            onMoveStickyNote = onMoveStickyNote,
                            onResizeStickyNote = onResizeStickyNote,
                            onRotateStickyNote = onRotateStickyNote,
                            onDeleteStickyNote = onDeleteStickyNote,
                            onMoveElement = onMoveElement,
                            onResizeElement = onResizeElement,
                            onRotateElement = onRotateElement,
                            onDeleteElement = onDeleteElement,
                            onMoveSticker = onMoveSticker,
                            onResizeSticker = onResizeSticker,
                            onDeleteSticker = onDeleteSticker,
                            onMovePhoto = onMovePhoto,
                            onResizePhoto = onResizePhoto,
                            onDeletePhoto = onDeletePhoto,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val drag = if (animatedIndex == pageIndex) animatedSwipeOffsetX else 0f
                                    if (scrollDirection == ScrollDirection.HORIZONTAL) {
                                        translationX = drag
                                        translationY = 0f
                                    } else {
                                        translationX = 0f
                                        translationY = drag
                                    }
                                }
                        )
                    }
                }
            } else {
                val pageCardWidthDp = with(density) { (PAGE_WIDTH * scale).toDp() }
                val pageCardHeightDp = with(density) { (PAGE_HEIGHT * scale).toDp() }
                if (scrollDirection == ScrollDirection.VERTICAL) {
                    LazyColumn(
                        state = listState,
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(notebook.pages, key = { _, p -> p.id }) { idx, p ->
                            Box(
                                modifier = Modifier
                                    .size(width = pageCardWidthDp, height = pageCardHeightDp)
                                    .clip(RoundedCornerShape(4.dp))
                            ) {
                                NoteCanvas(
                                    page = p,
                                    scale = scale,
                                    panOffset = Offset.Zero,
                                    onScaleChange = { scale = it },
                                    onPanChange = {},
                                    onScrollInteracted = showPageNavHud,
                                    onZoomInteracted = showZoomHud,
                                    onPageFocused = { onSelectPage(idx) },
                                    allowSingleFingerPanWhenStylusOnly = false,
                                    activeTool = activeTool,
                                    activeMathTool = if (idx == pageIndex) activeMathTool else null,
                                    onDismissMathTool = { onSetActiveMathTool(null) },
                                    penStyle = penStyle,
                                    shapeType = shapeType,
                                    selectedColor = activeColor,
                                    tapeColor = activeTapeColor,
                                    strokeWidth = activeWidth,
                                    eraserMode = eraserMode,
                                    eraserSize = eraserSize,
                                    holdForShapeEnabled = activeHoldForShape,
                                    scribbleToEraseEnabled = activeScribbleToErase,
                                    lassoDrawMode = lassoDrawMode,
                                    lassoSelectionOutline = lassoSelectionOutline,
                                    selectedLassoOutline = if (idx == pageIndex) selectedLassoOutline else emptyList(),
                                    stylusOnlyMode = stylusOnlyMode,
                                    selectedStrokeIds = if (idx == pageIndex) selectedStrokeIds else emptySet(),
                                    lassoPolygon = if (idx == pageIndex) lassoPolygon else emptyList(),
                                    onAddStroke = onAddStroke,
                                    onAddTapeStrip = onAddTapeStrip,
                                    onToggleTapeReveal = onToggleTapeReveal,
                                    onEraseAt = onEraseAt,
                                    onScribbleErase = onScribbleErase,
                                    onLassoPolygonChange = onLassoPolygonChange,
                                    onFinalizeLasso = onFinalizeLasso,
                                    onSnapshotBeforeLassoMove = onSnapshotBeforeLassoMove,
                                    onMoveSelectedStrokes = onMoveSelectedStrokes,
                                    onClearLasso = onClearLasso,
                                    onSaveTextAnnotation = onSaveTextAnnotation,
                                    onDeleteTextAnnotation = onDeleteTextAnnotation,
                                    onMoveTextAnnotation = onMoveTextAnnotation,
                        selectedTextIds = selectedTextIds,
                        selectedStickerIds = selectedStickerIds,
                        selectedPhotoIds = selectedPhotoIds,
                        selectedObject = selectedObject,
                        editSelectedTextTick = editSelectedTextTick,
                        onSelectObject = onSelectObject,
                        onRotateTextAnnotation = onRotateTextAnnotation,
                        onResizeTextAnnotation = onResizeTextAnnotation,
                        onRotateSticker = onRotateSticker,
                        onRotatePhoto = onRotatePhoto,
                        scrollDirection = scrollDirection,
                        selectedStickyNoteIds = selectedStickyNoteIds,
                        selectedElementIds = selectedElementIds,
                        laserPointerMode = laserPointerMode,
                        laserColorArgb = laserColorArgb,
                        zoomWindowEnabled = zoomWindowEnabled,
                        onDismissZoomWindow = onDismissZoomWindow,
                        onStylusDetected = onStylusDetected,
                        onLiveCastingChange = { stroke, pts, alpha ->
                            liveCastingStroke = stroke
                            liveCastingLaser = pts
                            liveCastingLaserAlpha = alpha
                        },
                        onUpdateStickyNote = onUpdateStickyNote,
                        onMoveStickyNote = onMoveStickyNote,
                        onResizeStickyNote = onResizeStickyNote,
                        onRotateStickyNote = onRotateStickyNote,
                        onDeleteStickyNote = onDeleteStickyNote,
                        onMoveElement = onMoveElement,
                        onResizeElement = onResizeElement,
                        onRotateElement = onRotateElement,
                        onDeleteElement = onDeleteElement,
                                    onMoveSticker = onMoveSticker,
                                    onResizeSticker = onResizeSticker,
                                    onDeleteSticker = onDeleteSticker,
                                    onMovePhoto = onMovePhoto,
                                    onResizePhoto = onResizePhoto,
                                    onDeletePhoto = onDeletePhoto,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        item(key = "add_page_footer") {
                            OutlinedButton(
                                onClick = {
                                    onAddPage()
                                    showPageNavHud()
                                },
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add New Page")
                            }
                        }
                    }
                } else {
                    LazyRow(
                        state = listState,
                        contentPadding = PaddingValues(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        itemsIndexed(notebook.pages, key = { _, p -> p.id }) { idx, p ->
                            Box(
                                modifier = Modifier
                                    .size(width = pageCardWidthDp, height = pageCardHeightDp)
                                    .clip(RoundedCornerShape(4.dp))
                            ) {
                                NoteCanvas(
                                    page = p,
                                    scale = scale,
                                    panOffset = Offset.Zero,
                                    onScaleChange = { scale = it },
                                    onPanChange = {},
                                    onScrollInteracted = showPageNavHud,
                                    onZoomInteracted = showZoomHud,
                                    onPageFocused = { onSelectPage(idx) },
                                    allowSingleFingerPanWhenStylusOnly = false,
                                    activeTool = activeTool,
                                    activeMathTool = if (idx == pageIndex) activeMathTool else null,
                                    onDismissMathTool = { onSetActiveMathTool(null) },
                                    penStyle = penStyle,
                                    shapeType = shapeType,
                                    selectedColor = activeColor,
                                    tapeColor = activeTapeColor,
                                    strokeWidth = activeWidth,
                                    eraserMode = eraserMode,
                                    eraserSize = eraserSize,
                                    holdForShapeEnabled = activeHoldForShape,
                                    scribbleToEraseEnabled = activeScribbleToErase,
                                    lassoDrawMode = lassoDrawMode,
                                    lassoSelectionOutline = lassoSelectionOutline,
                                    selectedLassoOutline = if (idx == pageIndex) selectedLassoOutline else emptyList(),
                                    stylusOnlyMode = stylusOnlyMode,
                                    selectedStrokeIds = if (idx == pageIndex) selectedStrokeIds else emptySet(),
                                    lassoPolygon = if (idx == pageIndex) lassoPolygon else emptyList(),
                                    onAddStroke = onAddStroke,
                                    onAddTapeStrip = onAddTapeStrip,
                                    onToggleTapeReveal = onToggleTapeReveal,
                                    onEraseAt = onEraseAt,
                                    onScribbleErase = onScribbleErase,
                                    onLassoPolygonChange = onLassoPolygonChange,
                                    onFinalizeLasso = onFinalizeLasso,
                                    onSnapshotBeforeLassoMove = onSnapshotBeforeLassoMove,
                                    onMoveSelectedStrokes = onMoveSelectedStrokes,
                                    onClearLasso = onClearLasso,
                                    onSaveTextAnnotation = onSaveTextAnnotation,
                                    onDeleteTextAnnotation = onDeleteTextAnnotation,
                                    onMoveTextAnnotation = onMoveTextAnnotation,
                        selectedTextIds = selectedTextIds,
                        selectedStickerIds = selectedStickerIds,
                        selectedPhotoIds = selectedPhotoIds,
                        selectedObject = selectedObject,
                        editSelectedTextTick = editSelectedTextTick,
                        onSelectObject = onSelectObject,
                        onRotateTextAnnotation = onRotateTextAnnotation,
                        onResizeTextAnnotation = onResizeTextAnnotation,
                        onRotateSticker = onRotateSticker,
                        onRotatePhoto = onRotatePhoto,
                        scrollDirection = scrollDirection,
                        selectedStickyNoteIds = selectedStickyNoteIds,
                        selectedElementIds = selectedElementIds,
                        laserPointerMode = laserPointerMode,
                        laserColorArgb = laserColorArgb,
                        zoomWindowEnabled = zoomWindowEnabled,
                        onDismissZoomWindow = onDismissZoomWindow,
                        onStylusDetected = onStylusDetected,
                        onLiveCastingChange = { stroke, pts, alpha ->
                            liveCastingStroke = stroke
                            liveCastingLaser = pts
                            liveCastingLaserAlpha = alpha
                        },
                        onUpdateStickyNote = onUpdateStickyNote,
                        onMoveStickyNote = onMoveStickyNote,
                        onResizeStickyNote = onResizeStickyNote,
                        onRotateStickyNote = onRotateStickyNote,
                        onDeleteStickyNote = onDeleteStickyNote,
                        onMoveElement = onMoveElement,
                        onResizeElement = onResizeElement,
                        onRotateElement = onRotateElement,
                        onDeleteElement = onDeleteElement,
                                    onMoveSticker = onMoveSticker,
                                    onResizeSticker = onResizeSticker,
                                    onDeleteSticker = onDeleteSticker,
                                    onMovePhoto = onMovePhoto,
                                    onResizePhoto = onResizePhoto,
                                    onDeletePhoto = onDeletePhoto,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        item(key = "add_page_footer_h") {
                            OutlinedButton(
                                onClick = {
                                    onAddPage()
                                    showPageNavHud()
                                },
                                modifier = Modifier.padding(horizontal = 8.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Add New Page")
                            }
                        }
                    }
                }
            }
            } // end AnimatedContent(effectiveLayoutMode)

            // 8 corner/edge dock target dots shown while dragging the floating utilities bar
            if (isDraggingToolbar) {
                ToolbarPosition.entries.forEach { pos ->
                    val isHovered = hoveredDockPos == pos
                    Box(
                        modifier = Modifier
                            .align(pos.toAlignment())
                            .padding(20.dp)
                            .size(if (isHovered) 22.dp else 14.dp)
                            .clip(CircleShape)
                            .background(
                                if (isHovered) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.28f)
                            )
                            .border(
                                width = if (isHovered) 3.dp else 1.5.dp,
                                color = Color.White.copy(alpha = if (isHovered) 0.95f else 0.7f),
                                shape = CircleShape
                            )
                    )
                }
            }

            // Floating movable 100%-rounded utilities bar (hidden in Lasso mode until something is selected)
            val totalLassoSelected = selectedStrokeIds.size + selectedTextIds.size +
                selectedStickerIds.size + selectedPhotoIds.size +
                selectedStickyNoteIds.size + selectedElementIds.size
            val totalSelectedCount = if (selectedObject != null) 1 else totalLassoSelected
            val showFloatingBar = activeCategory != UtilityCategory.LASSO || totalSelectedCount > 0
            AnimatedVisibility(
                visible = showFloatingBar,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(toolbarPosition.toAlignment())
                    .padding(12.dp)
            ) {
                FloatingUtilitiesBar(
                    toolbarPosition = toolbarPosition,
                    containerSize = containerSize,
                    activeCategory = activeCategory,
                    activeTool = activeTool,
                    activeMathTool = activeMathTool,
                    openConfigTool = openConfigTool,
                    penStyle = penStyle,
                    shapeType = shapeType,
                    toolColors = toolColors,
                    toolWidths = toolWidths,
                    customColors = customColors,
                    eraserMode = eraserMode,
                    eraserSize = eraserSize,
                    laserPointerMode = laserPointerMode,
                    zoomWindowEnabled = zoomWindowEnabled,
                    holdForShapeEnabled = holdForShapeEnabled,
                    scribbleToEraseEnabled = scribbleToEraseEnabled,
                    hasLassoSelection = totalLassoSelected > 0,
                    selectedObject = selectedObject,
                    totalSelectedCount = totalSelectedCount,
                    hasObjectClipboard = hasObjectClipboard,
                    hasClipboard = hasClipboard,
                    hasTapeStrips = page.tapeStrips.isNotEmpty(),
                    onSetLaserPointerMode = onSetLaserPointerMode,
                    onToggleZoomWindow = onToggleZoomWindow,
                    onAddStickyNote = onAddStickyNote,
                    onAddElement = onAddElement,
                    onEditSelectedText = { editSelectedTextTick++ },
                    onDuplicateSelectedObject = onDuplicateSelectedObject,
                    onCopySelectedObject = onCopySelectedObject,
                    onCutSelectedObject = onCutSelectedObject,
                    onPasteObject = onPasteObject,
                    onDeleteSelectedObject = onDeleteSelectedObject,
                    onDismissSelectedObject = { onSelectObject(null) },
                    onMoveToolbar = onSetToolbarPosition,
                    onDragStateChange = { dragging, hovered ->
                        isDraggingToolbar = dragging
                        hoveredDockPos = hovered
                    },
                    onToolClick = { tool ->
                        if (activeTool == tool) {
                            openConfigTool = if (openConfigTool == tool) null else tool
                        } else {
                            onSelectTool(tool)
                            openConfigTool = null
                        }
                    },
                    onDismissConfig = { openConfigTool = null },
                    onSetActiveMathTool = onSetActiveMathTool,
                    onSelectPenStyle = onSelectPenStyle,
                    onSelectShapeType = onSelectShapeType,
                    onSelectColorForTool = onSelectColorForTool,
                    onOpenCustomColorPicker = { tool ->
                        openConfigTool = null
                        customColorTargetTool = tool
                    },
                    onSelectWidthForTool = onSelectWidthForTool,
                    onSetEraserMode = onSetEraserMode,
                    onSetEraserSize = onSetEraserSize,
                    onSetHoldForShape = onSetHoldForShape,
                    onSetScribbleToErase = onSetScribbleToErase,
                    onAddSticker = onAddSticker,
                    onImportPhotoClick = { photoPickerLauncher.launch("image/*") },
                    onToggleAllTapeReveal = onToggleAllTapeReveal,
                    onClearAllTape = onClearAllTape,
                    onCutSelection = onCutSelection,
                    onCopySelection = onCopySelection,
                    onPasteSelection = onPasteSelection,
                    onRecolorSelection = onRecolorSelection,
                    onResizeSelection = onResizeSelection,
                    onDeleteSelection = onDeleteSelectedStrokes,
                    onClearSelection = onClearLasso
                )
            }

            // Symmetric animated tool configuration popover (exact reverse close animation)
            val popoverAlignment = when (toolbarPosition) {
                ToolbarPosition.TOP_LEFT, ToolbarPosition.TOP_CENTER, ToolbarPosition.TOP_RIGHT -> Alignment.TopCenter
                ToolbarPosition.BOTTOM_LEFT, ToolbarPosition.BOTTOM_CENTER, ToolbarPosition.BOTTOM_RIGHT -> Alignment.BottomCenter
                ToolbarPosition.CENTER_LEFT, ToolbarPosition.CENTER_RIGHT -> Alignment.Center
            }
            val popoverPadding = when (toolbarPosition) {
                ToolbarPosition.TOP_LEFT, ToolbarPosition.TOP_CENTER, ToolbarPosition.TOP_RIGHT -> PaddingValues(top = 74.dp, start = 16.dp, end = 16.dp)
                ToolbarPosition.BOTTOM_LEFT, ToolbarPosition.BOTTOM_CENTER, ToolbarPosition.BOTTOM_RIGHT -> PaddingValues(bottom = 74.dp, start = 16.dp, end = 16.dp)
                ToolbarPosition.CENTER_LEFT, ToolbarPosition.CENTER_RIGHT -> PaddingValues(horizontal = 74.dp, vertical = 16.dp)
            }
            AnimatedVisibility(
                visible = openConfigTool != null,
                enter = fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.88f) + expandVertically(tween(180)),
                exit = fadeOut(tween(180)) + scaleOut(tween(180), targetScale = 0.88f) + shrinkVertically(tween(180)),
                modifier = Modifier.fillMaxSize()
            ) {
                val configTool = lastConfigTool
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }
                        ) { openConfigTool = null }
                ) {
                    if (configTool != null) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            tonalElevation = 6.dp,
                            shadowElevation = 10.dp,
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .align(popoverAlignment)
                                .padding(popoverPadding)
                                .clickable(
                                    indication = null,
                                    interactionSource = remember { MutableInteractionSource() }
                                ) { /* consume clicks inside popover */ }
                        ) {
                            ToolConfigPopoverContent(
                                tool = configTool,
                                penStyle = penStyle,
                                shapeType = shapeType,
                                selectedColor = toolColors[configTool] ?: 0xFF1F2933L,
                                customColors = customColors,
                                strokeWidth = toolWidths[configTool] ?: 4f,
                                eraserMode = eraserMode,
                                eraserSize = eraserSize,
                                laserPointerMode = laserPointerMode,
                                holdForShape = holdForShapeEnabled[configTool] ?: true,
                                scribbleToErase = scribbleToEraseEnabled[configTool] ?: false,
                                hasTapeStrips = page.tapeStrips.isNotEmpty(),
                                onSelectPenStyle = onSelectPenStyle,
                                onSelectShapeType = onSelectShapeType,
                                onSelectColor = { color -> onSelectColorForTool(configTool, color) },
                                onAddCustomColorClick = {
                                    openConfigTool = null
                                    customColorTargetTool = configTool
                                },
                                onSelectWidth = { width -> onSelectWidthForTool(configTool, width) },
                                onSetEraserMode = onSetEraserMode,
                                onSetEraserSize = onSetEraserSize,
                                onSetLaserPointerMode = onSetLaserPointerMode,
                                onToggleHoldForShape = { enabled -> onSetHoldForShape(configTool, enabled) },
                                onToggleScribbleToErase = { enabled -> onSetScribbleToErase(configTool, enabled) },
                                onToggleAllTapeReveal = {
                                    onToggleAllTapeReveal()
                                    openConfigTool = null
                                },
                                onClearAllTape = {
                                    onClearAllTape()
                                    openConfigTool = null
                                }
                            )
                        }
                    }
                }
            }

            // Floating Audio Recording Panel
            AnimatedVisibility(
                visible = showRecordingPanel,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 12.dp, end = 12.dp)
            ) {
                RecordingPanelCard(
                    recordings = notebook.recordings,
                    isRecording = isRecording,
                    elapsedMs = recordingElapsedMs,
                    playingRecordingId = playingRecordingId,
                    onStartRecording = requestStartRecording,
                    onStopRecording = onStopRecording,
                    onTogglePlay = onTogglePlayRecording,
                    onDeleteRecording = onDeleteRecording,
                    onClose = onDismissRecordingPanel
                )
            }

            // Hold-to-add-page progress pill (aligned to RIGHT edge since you swipe LEFT on the last page!)
            AnimatedVisibility(
                visible = holdAddPageProgress > 0f,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 20.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        CircularProgressIndicator(
                            progress = { holdAddPageProgress },
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Hold to add page...",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            // Unified auto-hiding bottom-left pill: Page Nav OR Zoom controls
            AnimatedVisibility(
                visible = hudMode != BottomHudMode.HIDDEN,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 16.dp, end = 16.dp, bottom = bottomHudPadding)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 4.dp,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                ) {
                    if (hudMode == BottomHudMode.ZOOM) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = { zoomAroundCenter(scale / 1.25f) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "Zoom out", modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "${(scale * 100f).roundToInt()}%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        scale = 1f
                                        panOffset = centeredPanForPage(page, 1f)
                                        showZoomHud()
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                            IconButton(
                                onClick = { zoomAroundCenter(scale * 1.25f) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Zoom in", modifier = Modifier.size(18.dp))
                            }
                        }
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (pageLayoutMode == PageLayoutMode.CONTINUOUS && pageIndex > 0) {
                                        scope.launch { listState.animateScrollToItem(pageIndex - 1) }
                                    } else if (!showAdjacentPages) {
                                        panOffset = centeredPanForPage(notebook.pages.getOrNull(pageIndex - 1) ?: page, scale)
                                    }
                                    onPrevPage()
                                    showPageNavHud()
                                },
                                enabled = pageIndex > 0,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                    contentDescription = "Previous page",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = "${pageIndex + 1} of ${notebook.pages.size}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = {
                                    if (pageLayoutMode == PageLayoutMode.CONTINUOUS && pageIndex < notebook.pages.lastIndex) {
                                        scope.launch { listState.animateScrollToItem(pageIndex + 1) }
                                    } else if (!showAdjacentPages) {
                                        panOffset = centeredPanForPage(notebook.pages.getOrNull(pageIndex + 1) ?: page, scale)
                                    }
                                    onNextPage()
                                    showPageNavHud()
                                },
                                enabled = pageIndex < notebook.pages.lastIndex,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Next page",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Auto-hiding bottom-right pill: Undo & Redo
            AnimatedVisibility(
                visible = hudMode != BottomHudMode.HIDDEN,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(start = 16.dp, end = 16.dp, bottom = bottomHudPadding)
            ) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 4.dp,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        IconButton(
                            onClick = {
                                onUndo()
                                refreshCurrentHud()
                            },
                            enabled = canUndo,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Undo,
                                contentDescription = "Undo",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = {
                                onRedo()
                                refreshCurrentHud()
                            },
                            enabled = canRedo,
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.AutoMirrored.Filled.Redo,
                                contentDescription = "Redo",
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    customColorTargetTool?.let { targetTool ->
        CustomColorPickerDialog(
            initialColorArgb = toolColors[targetTool] ?: 0xFF1F2933L,
            onDismiss = { customColorTargetTool = null },
            onConfirm = { newColorArgb ->
                onAddCustomColor(newColorArgb, targetTool)
                customColorTargetTool = null
            }
        )
    }

    if (showStylusPrompt) {
        AlertDialog(
            onDismissRequest = { onConfirmStylusPrompt(false) },
            title = { Text("Stylus Detected") },
            text = {
                Text(
                    "Enable Stylus-Only Mode for palm rejection? When enabled, your stylus writes and draws while fingers smoothly pan and zoom the page. You can change this anytime in Settings."
                )
            },
            confirmButton = {
                TextButton(onClick = { onConfirmStylusPrompt(true) }) {
                    Text("Enable Stylus-Only")
                }
            },
            dismissButton = {
                TextButton(onClick = { onConfirmStylusPrompt(false) }) {
                    Text("Keep Finger + Stylus")
                }
            }
        )
    }

    if (showTabsDialog) {
        TabsOverviewDialog(
            openTabs = openTabs,
            activeNotebookId = notebook.id,
            onSelectTab = { id ->
                showTabsDialog = false
                onSwitchTab(id)
            },
            onCloseTab = { id ->
                onCloseTab(id)
                if (openTabs.size <= 1) {
                    showTabsDialog = false
                }
            },
            onOpenLibrary = {
                showTabsDialog = false
                onBack()
            },
            onDismiss = { showTabsDialog = false }
        )
    }
}

private fun ToolbarPosition.toAlignment(): Alignment = when (this) {
    ToolbarPosition.TOP_LEFT -> Alignment.TopStart
    ToolbarPosition.TOP_CENTER -> Alignment.TopCenter
    ToolbarPosition.TOP_RIGHT -> Alignment.TopEnd
    ToolbarPosition.CENTER_LEFT -> Alignment.CenterStart
    ToolbarPosition.CENTER_RIGHT -> Alignment.CenterEnd
    ToolbarPosition.BOTTOM_LEFT -> Alignment.BottomStart
    ToolbarPosition.BOTTOM_CENTER -> Alignment.BottomCenter
    ToolbarPosition.BOTTOM_RIGHT -> Alignment.BottomEnd
}

private fun ToolbarPosition.isVertical(): Boolean =
    this == ToolbarPosition.CENTER_LEFT || this == ToolbarPosition.CENTER_RIGHT

private fun snapToNearestToolbarPosition(point: Offset, size: IntSize): ToolbarPosition {
    if (size.width <= 0 || size.height <= 0) return ToolbarPosition.TOP_CENTER
    val nx = (point.x / size.width.toFloat()).coerceIn(0f, 1f)
    val ny = (point.y / size.height.toFloat()).coerceIn(0f, 1f)
    val col = when {
        nx < 0.33f -> 0
        nx > 0.67f -> 2
        else -> 1
    }
    val row = when {
        ny < 0.33f -> 0
        ny > 0.67f -> 2
        else -> 1
    }
    return when {
        row == 0 && col == 0 -> ToolbarPosition.TOP_LEFT
        row == 0 && col == 1 -> ToolbarPosition.TOP_CENTER
        row == 0 && col == 2 -> ToolbarPosition.TOP_RIGHT
        row == 1 && col == 0 -> ToolbarPosition.CENTER_LEFT
        row == 1 && col == 2 -> ToolbarPosition.CENTER_RIGHT
        row == 2 && col == 0 -> ToolbarPosition.BOTTOM_LEFT
        row == 2 && col == 1 -> ToolbarPosition.BOTTOM_CENTER
        row == 2 && col == 2 -> ToolbarPosition.BOTTOM_RIGHT
        else -> if (nx < 0.5f) ToolbarPosition.CENTER_LEFT else ToolbarPosition.CENTER_RIGHT
    }
}

private fun anchorEstimate(position: ToolbarPosition, size: IntSize): Offset {
    val x = when (position) {
        ToolbarPosition.TOP_LEFT, ToolbarPosition.CENTER_LEFT, ToolbarPosition.BOTTOM_LEFT -> size.width * 0.16f
        ToolbarPosition.TOP_CENTER, ToolbarPosition.BOTTOM_CENTER -> size.width * 0.5f
        ToolbarPosition.TOP_RIGHT, ToolbarPosition.CENTER_RIGHT, ToolbarPosition.BOTTOM_RIGHT -> size.width * 0.84f
    }
    val y = when (position) {
        ToolbarPosition.TOP_LEFT, ToolbarPosition.TOP_CENTER, ToolbarPosition.TOP_RIGHT -> size.height * 0.12f
        ToolbarPosition.CENTER_LEFT, ToolbarPosition.CENTER_RIGHT -> size.height * 0.5f
        ToolbarPosition.BOTTOM_LEFT, ToolbarPosition.BOTTOM_CENTER, ToolbarPosition.BOTTOM_RIGHT -> size.height * 0.88f
    }
    return Offset(x, y)
}

@Composable
private fun FloatingUtilitiesBar(
    toolbarPosition: ToolbarPosition,
    containerSize: IntSize,
    activeCategory: UtilityCategory,
    activeTool: ToolType,
    activeMathTool: MathToolType?,
    openConfigTool: ToolType?,
    penStyle: PenStyle,
    shapeType: ShapeType,
    toolColors: Map<ToolType, Long>,
    toolWidths: Map<ToolType, Float>,
    customColors: List<Long>,
    eraserMode: EraserMode,
    eraserSize: Float,
    laserPointerMode: LaserPointerMode = LaserPointerMode.TRAIL,
    zoomWindowEnabled: Boolean = false,
    holdForShapeEnabled: Map<ToolType, Boolean>,
    scribbleToEraseEnabled: Map<ToolType, Boolean>,
    hasLassoSelection: Boolean,
    selectedObject: SelectedObjectRef? = null,
    totalSelectedCount: Int = 0,
    hasObjectClipboard: Boolean = false,
    hasClipboard: Boolean,
    hasTapeStrips: Boolean,
    onSetLaserPointerMode: (LaserPointerMode) -> Unit = {},
    onToggleZoomWindow: () -> Unit = {},
    onAddStickyNote: (Long, String) -> Unit = { _, _ -> },
    onAddElement: (String, String, Long) -> Unit = { _, _, _ -> },
    onEditSelectedText: () -> Unit = {},
    onDuplicateSelectedObject: () -> Unit = {},
    onCopySelectedObject: () -> Unit = {},
    onCutSelectedObject: () -> Unit = {},
    onPasteObject: () -> Unit = {},
    onDeleteSelectedObject: () -> Unit = {},
    onDismissSelectedObject: () -> Unit = {},
    onMoveToolbar: (ToolbarPosition) -> Unit,
    onDragStateChange: (Boolean, ToolbarPosition?) -> Unit,
    onToolClick: (ToolType) -> Unit,
    onDismissConfig: () -> Unit,
    onSetActiveMathTool: (MathToolType?) -> Unit,
    onSelectPenStyle: (PenStyle) -> Unit,
    onSelectShapeType: (ShapeType) -> Unit,
    onSelectColorForTool: (ToolType, Long) -> Unit,
    onOpenCustomColorPicker: (ToolType) -> Unit,
    onSelectWidthForTool: (ToolType, Float) -> Unit,
    onSetEraserMode: (EraserMode) -> Unit,
    onSetEraserSize: (Float) -> Unit,
    onSetHoldForShape: (ToolType, Boolean) -> Unit,
    onSetScribbleToErase: (ToolType, Boolean) -> Unit,
    onAddSticker: (String) -> Unit,
    onImportPhotoClick: () -> Unit,
    onToggleAllTapeReveal: () -> Unit,
    onClearAllTape: () -> Unit,
    onCutSelection: () -> Unit,
    onCopySelection: () -> Unit,
    onPasteSelection: () -> Unit,
    onRecolorSelection: (Long) -> Unit,
    onResizeSelection: (Float) -> Unit,
    onDeleteSelection: () -> Unit,
    onClearSelection: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isVertical = toolbarPosition.isVertical()
    var dragOffset by remember(toolbarPosition) { mutableStateOf(Offset.Zero) }
    var colorMenuExpanded by remember { mutableStateOf(false) }
    var resizeMenuExpanded by remember { mutableStateOf(false) }
    var mathMenuExpanded by remember { mutableStateOf(false) }
    var stickerMenuExpanded by remember { mutableStateOf(false) }
    var elementsMenuExpanded by remember { mutableStateOf(false) }

    val dragHandleModifier = Modifier
        .size(width = if (isVertical) 32.dp else 24.dp, height = if (isVertical) 24.dp else 32.dp)
        .pointerInput(toolbarPosition, containerSize) {
            detectDragGestures(
                onDragStart = {
                    val start = anchorEstimate(toolbarPosition, containerSize)
                    val target = snapToNearestToolbarPosition(start + dragOffset, containerSize)
                    onDragStateChange(true, target)
                },
                onDragEnd = {
                    val start = anchorEstimate(toolbarPosition, containerSize)
                    val target = snapToNearestToolbarPosition(start + dragOffset, containerSize)
                    dragOffset = Offset.Zero
                    onDragStateChange(false, null)
                    onMoveToolbar(target)
                },
                onDragCancel = {
                    dragOffset = Offset.Zero
                    onDragStateChange(false, null)
                }
            ) { change, dragAmount ->
                change.consume()
                dragOffset += dragAmount
                val start = anchorEstimate(toolbarPosition, containerSize)
                val target = snapToNearestToolbarPosition(start + dragOffset, containerSize)
                onDragStateChange(true, target)
            }
        }

    val currentPenIcon = when (penStyle) {
        PenStyle.BALLPOINT -> BallpointPenIcon
        PenStyle.FOUNTAIN -> PenNibIcon
        PenStyle.BRUSH -> BrushPenIcon
    }

    val dragHandle: @Composable () -> Unit = {
        Box(contentAlignment = Alignment.Center, modifier = dragHandleModifier) {
            Icon(
                imageVector = Icons.Default.DragIndicator,
                contentDescription = "Move toolbar",
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(18.dp)
            )
        }
    }

    val barContent: @Composable () -> Unit = {

        if (selectedObject != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                modifier = Modifier.padding(horizontal = 4.dp)
            ) {
                Text(
                    text = "1 selected",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            if (selectedObject.type == SelectedObjectType.TEXT || selectedObject.type == SelectedObjectType.STICKY_NOTE) {
                IconButton(onClick = onEditSelectedText, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(19.dp))
                }
            }
            IconButton(onClick = onDuplicateSelectedObject, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Duplicate", modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onCutSelectedObject, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ContentCut, contentDescription = "Cut", modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onCopySelectedObject, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(19.dp))
            }
            if (hasObjectClipboard) {
                IconButton(onClick = onPasteObject, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.ContentPaste, contentDescription = "Paste", modifier = Modifier.size(19.dp))
                }
            }
            IconButton(onClick = onDeleteSelectedObject, modifier = Modifier.size(38.dp)) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(19.dp)
                )
            }
            IconButton(onClick = onDismissSelectedObject, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Close, contentDescription = "Deselect", modifier = Modifier.size(18.dp))
            }
        } else if (hasLassoSelection) {
            if (totalSelectedCount > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.9f),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "$totalSelectedCount selected",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            IconButton(onClick = onCutSelection, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ContentCut, contentDescription = "Cut", modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onCopySelection, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(19.dp))
            }
            IconButton(onClick = onPasteSelection, enabled = hasClipboard, modifier = Modifier.size(38.dp)) {
                Icon(Icons.Default.ContentPaste, contentDescription = "Paste", modifier = Modifier.size(19.dp))
            }

            BarSeparator(isVertical = isVertical)

            Box {
                IconButton(onClick = { colorMenuExpanded = true }, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.Palette, contentDescription = "Change color", modifier = Modifier.size(19.dp))
                }
                DropdownMenu(
                    expanded = colorMenuExpanded,
                    onDismissRequest = { colorMenuExpanded = false },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 10.dp)
                            .width(220.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Change Color", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        ColorPaletteGrid(
                            palette = InkPalette + customColors,
                            selectedColor = toolColors[ToolType.PEN] ?: 0xFF1F2933L,
                            onSelectColor = { color ->
                                onRecolorSelection(color)
                                colorMenuExpanded = false
                            },
                            onAddCustomClick = null
                        )
                    }
                }
            }

            BarSeparator(isVertical = isVertical)

            Box {
                IconButton(onClick = { resizeMenuExpanded = true }, modifier = Modifier.size(38.dp)) {
                    Icon(Icons.Default.OpenInFull, contentDescription = "Resize", modifier = Modifier.size(19.dp))
                }
                DropdownMenu(
                    expanded = resizeMenuExpanded,
                    onDismissRequest = { resizeMenuExpanded = false },
                    shape = RoundedCornerShape(20.dp),
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Resize", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(0.75f to "0.75x", 0.9f to "0.9x", 1.15f to "1.15x", 1.35f to "1.35x").forEach { (factor, label) ->
                                FilterChip(
                                    selected = false,
                                    onClick = { onResizeSelection(factor) },
                                    label = { Text(label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }

            IconButton(onClick = onDeleteSelection, modifier = Modifier.size(38.dp)) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Remove",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(19.dp)
                )
            }
        } else {
            // Shape tool is inside the PENS category alongside Pen, Pencil, Highlighter, and Eraser
            val tools = when (activeCategory) {
                UtilityCategory.PENS -> listOf(
                    Triple(ToolType.PEN, currentPenIcon, "Pen"),
                    Triple(ToolType.PENCIL, PencilIcon, "Pencil"),
                    Triple(ToolType.HIGHLIGHTER, HighlighterIcon, "Highlighter"),
                    Triple(ToolType.SHAPE, Icons.Default.Category, "Shape"),
                    Triple(ToolType.ERASER, EraserIcon, "Eraser"),
                    Triple(ToolType.LASER, Icons.Default.Flare, "Laser")
                )
                UtilityCategory.TOOLS -> listOf(
                    Triple(ToolType.TEXT, Icons.Default.TextFields, "Text"),
                    Triple(ToolType.TAPE, TapeIcon, "Tape")
                )
                UtilityCategory.LASSO, UtilityCategory.RECORDINGS -> emptyList()
            }

            tools.forEach { (tool, icon, contentDesc) ->
                val selected = activeTool == tool
                Box {
                    IconButton(
                        onClick = { onToolClick(tool) },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = contentDesc,
                            tint = if (selected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            if (activeCategory == UtilityCategory.TOOLS) {
                // Math Tools button
                Box {
                    IconButton(
                        onClick = { mathMenuExpanded = true },
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (activeMathTool != null) MaterialTheme.colorScheme.primaryContainer
                                else Color.Transparent
                            )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Straighten,
                            contentDescription = "Math tools",
                            tint = if (activeMathTool != null) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    // ZERO LazyRow/LazyColumn inside DropdownMenu!
                    DropdownMenu(
                        expanded = mathMenuExpanded,
                        onDismissRequest = { mathMenuExpanded = false },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .width(260.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Math Tools", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = activeMathTool == null,
                                    onClick = {
                                        onSetActiveMathTool(null)
                                        mathMenuExpanded = false
                                    },
                                    label = { Text("Off", style = MaterialTheme.typography.labelSmall) }
                                )
                                FilterChip(
                                    selected = activeMathTool == MathToolType.RULER,
                                    onClick = {
                                        onSetActiveMathTool(if (activeMathTool == MathToolType.RULER) null else MathToolType.RULER)
                                        mathMenuExpanded = false
                                    },
                                    label = { Text(MathToolType.RULER.label, style = MaterialTheme.typography.labelSmall) }
                                )
                                FilterChip(
                                    selected = activeMathTool == MathToolType.PROTRACTOR,
                                    onClick = {
                                        onSetActiveMathTool(if (activeMathTool == MathToolType.PROTRACTOR) null else MathToolType.PROTRACTOR)
                                        mathMenuExpanded = false
                                    },
                                    label = { Text(MathToolType.PROTRACTOR.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = activeMathTool == MathToolType.COMPASS,
                                    onClick = {
                                        onSetActiveMathTool(if (activeMathTool == MathToolType.COMPASS) null else MathToolType.COMPASS)
                                        mathMenuExpanded = false
                                    },
                                    label = { Text(MathToolType.COMPASS.label, style = MaterialTheme.typography.labelSmall) }
                                )
                                FilterChip(
                                    selected = activeMathTool == MathToolType.TRIANGLE,
                                    onClick = {
                                        onSetActiveMathTool(if (activeMathTool == MathToolType.TRIANGLE) null else MathToolType.TRIANGLE)
                                        mathMenuExpanded = false
                                    },
                                    label = { Text(MathToolType.TRIANGLE.label, style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }

                // Sticker picker button
                Box {
                    IconButton(
                        onClick = { stickerMenuExpanded = true },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEmotions,
                            contentDescription = "Stickers",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    // ZERO LazyRow/LazyColumn inside DropdownMenu!
                    DropdownMenu(
                        expanded = stickerMenuExpanded,
                        onDismissRequest = { stickerMenuExpanded = false },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        val stickerRows = listOf(
                            listOf("⭐", "❤️", "✅", "📌"),
                            listOf("💡", "🔥", "🎯", "✨"),
                            listOf("📝", "👍", "🎉", "⚠️")
                        )
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text("Stickers", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            stickerRows.forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    row.forEach { symbol ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clickable {
                                                    onAddSticker(symbol)
                                                    stickerMenuExpanded = false
                                                }
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(symbol, fontSize = 22.sp)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Photo import button
                IconButton(
                    onClick = onImportPhotoClick,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = "Add Photo",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Elements preset picker button (ZERO LazyRow/LazyColumn inside DropdownMenu!)
                Box {
                    IconButton(
                        onClick = { elementsMenuExpanded = true },
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Widgets,
                            contentDescription = "Elements",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = elementsMenuExpanded,
                        onDismissRequest = { elementsMenuExpanded = false },
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .width(220.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("Elements", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            val presets = listOf(
                                Triple("Callout", "callout", 0xFFE8F1FFL),
                                Triple("Banner", "banner", 0xFFFFF3CDL),
                                Triple("Pill", "pill", 0xFFE6F4EAL),
                                Triple("Note Box", "box", 0xFFFCE8E6L)
                            )
                            presets.chunked(2).forEach { rowItems ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    rowItems.forEach { (label, kind, color) ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = Color(color),
                                            modifier = Modifier
                                                .weight(1f)
                                                .clickable {
                                                    onAddElement(kind, label, color)
                                                    elementsMenuExpanded = false
                                                }
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF1F2933)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Sticky Note button
                IconButton(
                    onClick = { onAddStickyNote(0xFFFFF3B0L, "Note") },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.StickyNote2,
                        contentDescription = "Add Sticky Note",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Zoom Window toggle button
                IconButton(
                    onClick = onToggleZoomWindow,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (zoomWindowEnabled) MaterialTheme.colorScheme.primaryContainer
                            else Color.Transparent
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.CropFree,
                        contentDescription = "Zoom Window",
                        tint = if (zoomWindowEnabled) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (activeCategory == UtilityCategory.TOOLS && hasClipboard) {
                IconButton(onClick = onPasteSelection, modifier = Modifier.size(40.dp)) {
                    Icon(
                        imageVector = Icons.Default.ContentPaste,
                        contentDescription = "Paste",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(50),
        shadowElevation = 6.dp,
        tonalElevation = 3.dp,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
        modifier = modifier.graphicsLayer {
            translationX = dragOffset.x
            translationY = dragOffset.y
        }
    ) {
        if (isVertical) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                dragHandle()
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    barContent()
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                dragHandle()
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    barContent()
                }
            }
        }
    }
}

@Composable
private fun BarSeparator(isVertical: Boolean) {
    if (isVertical) {
        HorizontalDivider(
            modifier = Modifier
                .width(24.dp)
                .padding(vertical = 4.dp),
            color = MaterialTheme.colorScheme.outline
        )
    } else {
        VerticalDivider(
            modifier = Modifier
                .height(24.dp)
                .padding(horizontal = 4.dp),
            color = MaterialTheme.colorScheme.outline
        )
    }
}

@Composable
private fun ToolConfigPopoverContent(
    tool: ToolType,
    penStyle: PenStyle,
    shapeType: ShapeType,
    selectedColor: Long,
    customColors: List<Long>,
    strokeWidth: Float,
    eraserMode: EraserMode,
    eraserSize: Float,
    laserPointerMode: LaserPointerMode = LaserPointerMode.TRAIL,
    holdForShape: Boolean,
    scribbleToErase: Boolean,
    hasTapeStrips: Boolean,
    onSelectPenStyle: (PenStyle) -> Unit,
    onSelectShapeType: (ShapeType) -> Unit,
    onSelectColor: (Long) -> Unit,
    onAddCustomColorClick: () -> Unit,
    onSelectWidth: (Float) -> Unit,
    onSetEraserMode: (EraserMode) -> Unit,
    onSetEraserSize: (Float) -> Unit,
    onSetLaserPointerMode: (LaserPointerMode) -> Unit = {},
    onToggleHoldForShape: (Boolean) -> Unit,
    onToggleScribbleToErase: (Boolean) -> Unit,
    onToggleAllTapeReveal: () -> Unit,
    onClearAllTape: () -> Unit
) {
    // ZERO LazyRow/LazyColumn anywhere inside DropdownMenu!
    Column(
        modifier = Modifier
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .width(284.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        val headerTitle = when (tool) {
            ToolType.PEN -> "Pen Settings"
            ToolType.PENCIL -> "Pencil Settings"
            ToolType.HIGHLIGHTER -> "Highlighter Settings"
            ToolType.SHAPE -> "Shape Tool"
            ToolType.TAPE -> "Removable Tape"
            ToolType.TEXT -> "Text Settings"
            ToolType.ERASER -> "Eraser Settings"
            ToolType.LASER -> "Laser Pointer"
            ToolType.LASSO -> "Lasso"
        }
        Text(
            text = headerTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))

        when (tool) {
            ToolType.PEN -> {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PenStyle.entries.forEach { style ->
                        val icon = when (style) {
                            PenStyle.BALLPOINT -> BallpointPenIcon
                            PenStyle.FOUNTAIN -> PenNibIcon
                            PenStyle.BRUSH -> BrushPenIcon
                        }
                        FilterChip(
                            selected = penStyle == style,
                            onClick = { onSelectPenStyle(style) },
                            shape = RoundedCornerShape(14.dp),
                            label = { Text(style.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
                            leadingIcon = {
                                Icon(icon, contentDescription = null, modifier = Modifier.size(15.dp))
                            }
                        )
                    }
                }
                StrokeWidthSliderRow(
                    value = strokeWidth,
                    range = 1.5f..16f,
                    colorArgb = selectedColor,
                    onValueChange = onSelectWidth
                )
                ColorPaletteGrid(
                    palette = InkPalette + customColors,
                    selectedColor = selectedColor,
                    onSelectColor = onSelectColor,
                    onAddCustomClick = onAddCustomColorClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ToggleOptionRow("Hold for Shape", holdForShape, onToggleHoldForShape)
                ToggleOptionRow("Scribble to Erase", scribbleToErase, onToggleScribbleToErase)
            }
            ToolType.PENCIL -> {
                StrokeWidthSliderRow(
                    value = strokeWidth,
                    range = 1.5f..12f,
                    colorArgb = selectedColor,
                    onValueChange = onSelectWidth
                )
                ColorPaletteGrid(
                    palette = InkPalette + customColors,
                    selectedColor = selectedColor,
                    onSelectColor = onSelectColor,
                    onAddCustomClick = onAddCustomColorClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ToggleOptionRow("Hold for Shape", holdForShape, onToggleHoldForShape)
                ToggleOptionRow("Scribble to Erase", scribbleToErase, onToggleScribbleToErase)
            }
            ToolType.HIGHLIGHTER -> {
                StrokeWidthSliderRow(
                    value = strokeWidth,
                    range = 12f..42f,
                    colorArgb = selectedColor,
                    onValueChange = onSelectWidth
                )
                ColorPaletteGrid(
                    palette = HighlighterPalette + customColors,
                    selectedColor = selectedColor,
                    onSelectColor = onSelectColor,
                    onAddCustomClick = onAddCustomColorClick
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                ToggleOptionRow("Hold for Shape", holdForShape, onToggleHoldForShape)
                ToggleOptionRow("Scribble to Erase", scribbleToErase, onToggleScribbleToErase)
            }
            ToolType.SHAPE -> {
                Text(
                    text = "Auto snaps freehand strokes into crisp shapes on release.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ShapeType.entries.forEach { shape ->
                        FilterChip(
                            selected = shapeType == shape,
                            onClick = { onSelectShapeType(shape) },
                            shape = RoundedCornerShape(14.dp),
                            label = { Text(shape.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                StrokeWidthSliderRow(
                    value = strokeWidth,
                    range = 1.5f..16f,
                    colorArgb = selectedColor,
                    onValueChange = onSelectWidth
                )
                ColorPaletteGrid(
                    palette = InkPalette + customColors,
                    selectedColor = selectedColor,
                    onSelectColor = onSelectColor,
                    onAddCustomClick = onAddCustomColorClick
                )
            }
            ToolType.TAPE -> {
                Text(
                    text = "Drag to mask notes. Tap any tape strip to peek or cover.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                ColorPaletteGrid(
                    palette = DefaultTapePalette + customColors,
                    selectedColor = selectedColor,
                    onSelectColor = onSelectColor,
                    onAddCustomClick = onAddCustomColorClick
                )
                if (hasTapeStrips) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = onToggleAllTapeReveal) { Text("Reveal / Hide All") }
                        TextButton(onClick = onClearAllTape) {
                            Text("Clear All", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
            ToolType.TEXT -> {
                ColorPaletteGrid(
                    palette = InkPalette + customColors,
                    selectedColor = selectedColor,
                    onSelectColor = onSelectColor,
                    onAddCustomClick = onAddCustomColorClick
                )
            }
            ToolType.ERASER -> {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EraserMode.entries.forEach { mode ->
                        FilterChip(
                            selected = eraserMode == mode,
                            onClick = { onSetEraserMode(mode) },
                            shape = RoundedCornerShape(14.dp),
                            label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                val modeDesc = when (eraserMode) {
                    EraserMode.STROKE -> "Removes entire strokes and tape strips on contact."
                    EraserMode.STANDARD -> "Splits and erases only the part inside the circle."
                    EraserMode.PRECISION -> "Fine partial eraser for tiny details."
                }
                Text(
                    text = modeDesc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                val previewDiameter = when (eraserMode) {
                    EraserMode.PRECISION -> (eraserSize * 0.45f).coerceIn(6f, 28f)
                    EraserMode.STROKE, EraserMode.STANDARD -> eraserSize.coerceIn(8f, 34f)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(previewDiameter.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE53935).copy(alpha = 0.16f))
                                .border(1.8.dp, Color(0xFFE53935), CircleShape)
                        )
                    }
                    Slider(
                        value = eraserSize,
                        onValueChange = onSetEraserSize,
                        valueRange = 8f..48f,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${eraserSize.roundToInt()}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(24.dp)
                    )
                }
            }
            ToolType.LASER -> {
                Text(
                    text = "Pointer fades out 0.5s after you stop drawing.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(
                        selected = laserPointerMode == LaserPointerMode.DOT,
                        onClick = { onSetLaserPointerMode(LaserPointerMode.DOT) },
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Dot", style = MaterialTheme.typography.labelSmall) }
                    )
                    FilterChip(
                        selected = laserPointerMode == LaserPointerMode.TRAIL,
                        onClick = { onSetLaserPointerMode(LaserPointerMode.TRAIL) },
                        shape = RoundedCornerShape(14.dp),
                        label = { Text("Writing", style = MaterialTheme.typography.labelSmall) }
                    )
                }
                val laserColors = listOf(0xFFE53935L, 0xFF1E88E5L, 0xFF43A047L, 0xFFFB8C00L, 0xFF8E24AAL)
                ColorPaletteGrid(
                    palette = laserColors + customColors,
                    selectedColor = selectedColor,
                    onSelectColor = onSelectColor,
                    onAddCustomClick = onAddCustomColorClick
                )
            }
            ToolType.LASSO -> Unit
        }
    }
}

@Composable
private fun StrokeWidthSliderRow(
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    colorArgb: Long,
    onValueChange: (Float) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.size(28.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(value.coerceIn(4f, 22f).dp)
                    .clip(CircleShape)
                    .background(Color(colorArgb))
            )
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${value.roundToInt()}pt",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(30.dp)
        )
    }
}

@Composable
private fun ToggleOptionRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium
        )
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun ColorPaletteGrid(
    palette: List<Long>,
    selectedColor: Long,
    onSelectColor: (Long) -> Unit,
    onAddCustomClick: (() -> Unit)?
) {
    val distinctPalette = palette.distinct()
    val chunks = distinctPalette.chunked(6)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        chunks.forEachIndexed { rowIdx, rowColors ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                rowColors.forEach { colorArgb ->
                    val selected = selectedColor == colorArgb
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(Color(colorArgb))
                            .border(
                                width = if (selected) 3.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                                shape = CircleShape
                            )
                            .clickable { onSelectColor(colorArgb) }
                    )
                }
                if (onAddCustomClick != null && rowIdx == chunks.lastIndex && rowColors.size < 6) {
                    CustomColorAddButton(onClick = onAddCustomClick)
                }
            }
        }
        if (onAddCustomClick != null && (chunks.isEmpty() || chunks.last().size >= 6)) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CustomColorAddButton(onClick = onAddCustomClick)
            }
        }
    }
}

@Composable
private fun CustomColorAddButton(onClick: () -> Unit) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(28.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(onClick = onClick)
    ) {
        Icon(
            Icons.Default.Add,
            contentDescription = "Add custom color",
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CustomColorPickerDialog(
    initialColorArgb: Long,
    onDismiss: () -> Unit,
    onConfirm: (Long) -> Unit
) {
    val initColor = Color(initialColorArgb)
    var red by remember { mutableFloatStateOf(initColor.red * 255f) }
    var green by remember { mutableFloatStateOf(initColor.green * 255f) }
    var blue by remember { mutableFloatStateOf(initColor.blue * 255f) }

    val previewColor = Color(red.roundToInt(), green.roundToInt(), blue.roundToInt())
    val hexString = String.format("#%02X%02X%02X", red.roundToInt(), green.roundToInt(), blue.roundToInt())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Custom Color") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(previewColor)
                            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                    )
                    Text(
                        text = hexString,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                RgbSliderRow("R", red) { red = it }
                RgbSliderRow("G", green) { green = it }
                RgbSliderRow("B", blue) { blue = it }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(previewColor.toArgb().toLong() and 0xFFFFFFFFL) }) {
                Text("Add Color")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun RgbSliderRow(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.width(16.dp))
        Slider(value = value, onValueChange = onValueChange, valueRange = 0f..255f, modifier = Modifier.weight(1f))
        Text("${value.roundToInt()}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.width(28.dp))
    }
}

@Composable
private fun LassoConfigDropdown(
    expanded: Boolean,
    lassoDrawMode: LassoDrawMode,
    lassoSelectionOutline: LassoSelectionOutline,
    hasClipboard: Boolean,
    onSelectDrawMode: (LassoDrawMode) -> Unit,
    onSelectOutline: (LassoSelectionOutline) -> Unit,
    onPaste: () -> Unit,
    onDismiss: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(20.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .width(230.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Lasso Settings", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            Text("Selection Mode", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LassoDrawMode.entries.forEach { mode ->
                    FilterChip(
                        selected = lassoDrawMode == mode,
                        onClick = { onSelectDrawMode(mode) },
                        label = { Text(mode.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Text("Selected Outline", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                LassoSelectionOutline.entries.forEach { outline ->
                    val enabled = lassoDrawMode == LassoDrawMode.FREEHAND || outline == LassoSelectionOutline.SQUARE
                    FilterChip(
                        selected = lassoSelectionOutline == outline,
                        enabled = enabled,
                        onClick = { onSelectOutline(outline) },
                        label = { Text(outline.label, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            if (lassoDrawMode == LassoDrawMode.SQUARE) {
                Text(
                    text = "Outline stays Square while Selection Mode is Square.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (hasClipboard) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                TextButton(onClick = onPaste) {
                    Icon(Icons.Default.ContentPaste, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Paste")
                }
            }
        }
    }
}

@Composable
private fun TabsOverviewDialog(
    openTabs: List<Notebook>,
    activeNotebookId: String,
    onSelectTab: (String) -> Unit,
    onCloseTab: (String) -> Unit,
    onOpenLibrary: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open Tabs (${openTabs.size})")
                TextButton(onClick = onOpenLibrary) {
                    Text("Library")
                }
            }
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp)
            ) {
                items(openTabs, key = { it.id }) { tab ->
                    val isActive = tab.id == activeNotebookId
                    val previewPage = tab.pages.firstOrNull() ?: NotePage()
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 4.dp else 1.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isActive) 2.dp else 1.dp,
                                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectTab(tab.id) }
                    ) {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                IconButton(
                                    onClick = { onCloseTab(tab.id) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Close,
                                        contentDescription = "Close tab",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = tab.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 6.dp)
                                )
                            }

                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(PAGE_WIDTH / PAGE_HEIGHT)
                            ) {
                                val sx = size.width / PAGE_WIDTH
                                val sy = size.height / PAGE_HEIGHT
                                clipRect(0f, 0f, size.width, size.height) {
                                    withTransform({ scale(sx, sy, pivot = Offset.Zero) }) {
                                        drawPaperTemplate(
                                            template = previewPage.template,
                                            theme = previewPage.paperTheme,
                                            pageWidth = PAGE_WIDTH,
                                            pageHeight = PAGE_HEIGHT
                                        )
                                        for (stroke in previewPage.strokes) {
                                            val pts = stroke.points
                                            if (pts.isEmpty()) continue
                                            val color = Color(stroke.colorArgb).copy(alpha = stroke.alpha.coerceIn(0f, 1f))
                                            if (pts.size == 1) {
                                                drawCircle(color, stroke.strokeWidth * 0.5f, Offset(pts[0].x, pts[0].y))
                                            } else {
                                                val path = Path().apply {
                                                    moveTo(pts[0].x, pts[0].y)
                                                    for (i in 1 until pts.size) {
                                                        lineTo(pts[i].x, pts[i].y)
                                                    }
                                                }
                                                drawPath(
                                                    path = path,
                                                    color = color,
                                                    style = ComposeStroke(
                                                        width = stroke.strokeWidth,
                                                        cap = if (stroke.isHighlighter) StrokeCap.Square else StrokeCap.Round,
                                                        join = if (stroke.isShape) StrokeJoin.Miter else StrokeJoin.Round
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun EditorSettingsDialog(
    scrollDirection: ScrollDirection,
    pageLayoutMode: PageLayoutMode,
    seamlessPageContinuation: Boolean,
    appColorPalette: AppColorPalette,
    appThemeMode: AppThemeMode,
    onSelectAppColorPalette: (AppColorPalette) -> Unit,
    onSelectAppThemeMode: (AppThemeMode) -> Unit,
    toolbarPosition: ToolbarPosition,
    currentTemplate: PaperTemplate,
    currentTheme: PaperTheme,
    onSetScrollDirection: (ScrollDirection) -> Unit,
    onSetPageLayoutMode: (PageLayoutMode) -> Unit,
    onSetSeamlessPageContinuation: (Boolean) -> Unit,
    onSetToolbarPosition: (ToolbarPosition) -> Unit,
    onUpdateTemplate: (PaperTemplate) -> Unit,
    onUpdateTheme: (PaperTheme) -> Unit,
    onExportPdf: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = { Text("Notebook Settings", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                Text("Appearance & Color Palette", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                ColorPalettePickerSection(
                    selectedPalette = appColorPalette,
                    selectedThemeMode = appThemeMode,
                    onSelectPalette = onSelectAppColorPalette,
                    onSelectThemeMode = onSelectAppThemeMode
                )

                HorizontalDivider()

                Text("Toolbar Position", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ToolbarPosition.entries) { pos ->
                        FilterChip(
                            selected = toolbarPosition == pos,
                            onClick = { onSetToolbarPosition(pos) },
                            label = { Text(pos.label) }
                        )
                    }
                }

                Text("Scroll Direction", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScrollDirection.entries.forEach { dir ->
                        FilterChip(
                            selected = scrollDirection == dir,
                            onClick = { onSetScrollDirection(dir) },
                            label = { Text(dir.label) }
                        )
                    }
                }

                Text("Page View", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PageLayoutMode.entries.forEach { mode ->
                        FilterChip(
                            selected = pageLayoutMode == mode,
                            onClick = { onSetPageLayoutMode(mode) },
                            label = { Text(mode.label) }
                        )
                    }
                }

                if (pageLayoutMode == PageLayoutMode.SINGLE) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                            Text(
                                text = "Seamless Page Continuation",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Switch to continuous view when zoomed past 100% (120% on tablets)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = seamlessPageContinuation,
                            onCheckedChange = onSetSeamlessPageContinuation
                        )
                    }
                }

                HorizontalDivider()

                Text("Paper Template", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    itemsIndexed(PaperTemplate.entries) { _, tmpl ->
                        FilterChip(
                            selected = currentTemplate == tmpl,
                            onClick = { onUpdateTemplate(tmpl) },
                            label = { Text(tmpl.label) }
                        )
                    }
                }

                Text("Paper Theme", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PaperTheme.entries.forEach { theme ->
                        FilterChip(
                            selected = currentTheme == theme,
                            onClick = { onUpdateTheme(theme) },
                            label = { Text(theme.label) }
                        )
                    }
                }

                Spacer(Modifier.height(2.dp))
                OutlinedButton(
                    onClick = onExportPdf,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Export PDF")
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        }
    )
}

@Composable
private fun UtilityCategoryBar(
    activeCategory: UtilityCategory,
    showRecordingPanel: Boolean,
    isRecording: Boolean,
    showLassoConfig: Boolean,
    lassoDrawMode: LassoDrawMode,
    lassoSelectionOutline: LassoSelectionOutline,
    hasClipboard: Boolean,
    onSelectCategory: (UtilityCategory) -> Unit,
    onSelectLassoDrawMode: (LassoDrawMode) -> Unit,
    onSelectLassoOutline: (LassoSelectionOutline) -> Unit,
    onPasteFromLasso: () -> Unit,
    onDismissLassoConfig: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.CenterStart)) {
                CategoryIconButton(
                    icon = Icons.Default.SelectAll,
                    label = "Lasso",
                    selected = activeCategory == UtilityCategory.LASSO,
                    onClick = { onSelectCategory(UtilityCategory.LASSO) }
                )
                LassoConfigDropdown(
                    expanded = showLassoConfig,
                    lassoDrawMode = lassoDrawMode,
                    lassoSelectionOutline = lassoSelectionOutline,
                    hasClipboard = hasClipboard,
                    onSelectDrawMode = onSelectLassoDrawMode,
                    onSelectOutline = onSelectLassoOutline,
                    onPaste = onPasteFromLasso,
                    onDismiss = onDismissLassoConfig
                )
            }

            // Center: old Icons.Default.Edit for Pens, Category for Tools
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.Center)
            ) {
                CategoryIconButton(
                    icon = Icons.Default.Edit,
                    label = "Pens",
                    selected = activeCategory == UtilityCategory.PENS,
                    onClick = { onSelectCategory(UtilityCategory.PENS) }
                )
                CategoryIconButton(
                    icon = Icons.Default.Category,
                    label = "Tools",
                    selected = activeCategory == UtilityCategory.TOOLS,
                    onClick = { onSelectCategory(UtilityCategory.TOOLS) }
                )
            }

            CategoryIconButton(
                icon = Icons.Default.Mic,
                label = "Recordings",
                selected = showRecordingPanel,
                showBadgeDot = isRecording,
                onClick = { onSelectCategory(UtilityCategory.RECORDINGS) },
                modifier = Modifier.align(Alignment.CenterEnd)
            )
        }
    }
}

@Composable
private fun CategoryIconButton(
    icon: ImageVector,
    label: String,
    selected: Boolean,
    showBadgeDot: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(
                    if (selected) MaterialTheme.colorScheme.primaryContainer
                    else Color.Transparent
                )
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
        if (showBadgeDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(5.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFD64545))
            )
        }
    }
}

@Composable
private fun RecordingPanelCard(
    recordings: List<AudioRecording>,
    isRecording: Boolean,
    elapsedMs: Long,
    playingRecordingId: String?,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onTogglePlay: (AudioRecording) -> Unit,
    onDeleteRecording: (String) -> Unit,
    onClose: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 8.dp,
        tonalElevation = 4.dp,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
        modifier = Modifier
            .width(280.dp)
            .heightIn(max = 360.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        Icons.Default.Mic,
                        contentDescription = null,
                        tint = if (isRecording) Color(0xFFD64545) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Audio Notes",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(28.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = if (isRecording) Color(0xFFD64545) else MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        if (isRecording) onStopRecording() else onStartRecording()
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.padding(vertical = 10.dp, horizontal = 14.dp)
                ) {
                    Icon(
                        imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = null,
                        tint = if (isRecording) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isRecording) "Stop  •  ${formatDurationMs(elapsedMs)}" else "Start Recording",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isRecording) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            if (recordings.isEmpty()) {
                Text(
                    text = "No recordings yet for this notebook.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            } else {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                ) {
                    items(recordings, key = { it.id }) { rec ->
                        val isPlaying = playingRecordingId == rec.id
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isPlaying) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                )
                                .padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            IconButton(
                                onClick = { onTogglePlay(rec) },
                                modifier = Modifier.size(32.dp)
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = if (isPlaying) "Stop" else "Play",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rec.title,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = formatDurationMs(rec.durationMs),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(
                                onClick = { onDeleteRecording(rec.id) },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = "Delete recording",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatDurationMs(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return "%02d:%02d".format(minutes, seconds)
}

// --- Custom Crisp Tool Icons ---

private val BallpointPenIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BallpointPen",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Sleek tapered barrel
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(4f, 20f)
            lineTo(7.2f, 14.2f)
            lineTo(16.6f, 4.8f)
            lineTo(19.2f, 7.4f)
            lineTo(9.8f, 16.8f)
            close()
        }
        // Subtle grip ring
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.7f,
            strokeLineCap = StrokeCap.Round
        ) {
            moveTo(14.5f, 6.9f)
            lineTo(17.1f, 9.5f)
        }
        // Fine ballpoint tip dot
        path(fill = SolidColor(Color.Black)) {
            moveTo(4.6f, 19.4f)
            arcToRelative(1.1f, 1.1f, 0f, true, true, -2.2f, 0f)
            arcToRelative(1.1f, 1.1f, 0f, true, true, 2.2f, 0f)
        }
    }.build()
}

private val PenNibIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "PenNib",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Classic symmetrical fountain pen nib rotated 45°
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(3.5f, 20.5f)
            lineTo(7.5f, 10.5f)
            lineTo(13.5f, 4.5f)
            lineTo(19.5f, 10.5f)
            lineTo(13.5f, 16.5f)
            close()
        }
        // Center nib slit
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round
        ) {
            moveTo(3.5f, 20.5f)
            lineTo(10.2f, 13.8f)
        }
        // Breather hole
        path(fill = SolidColor(Color.Black)) {
            moveTo(12.2f, 11.8f)
            arcToRelative(1.4f, 1.4f, 0f, true, true, -2.8f, 0f)
            arcToRelative(1.4f, 1.4f, 0f, true, true, 2.8f, 0f)
        }
    }.build()
}

private val BrushPenIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "BrushPen",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Clean angled handle
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.9f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(10.2f, 11.2f)
            lineTo(17.4f, 4f)
            lineTo(20f, 6.6f)
            lineTo(12.8f, 13.8f)
            close()
        }
        // Smooth teardrop brush head
        path(
            fill = SolidColor(Color.Black),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.2f,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(10.2f, 11.2f)
            curveTo(7.4f, 11.8f, 5.4f, 14.5f, 4f, 20f)
            curveTo(9.5f, 18.6f, 12.2f, 16.6f, 12.8f, 13.8f)
            close()
        }
    }.build()
}

private val PencilIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Pencil",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(4f, 20f)
            lineTo(5.5f, 14.5f)
            lineTo(16.5f, 3.5f)
            curveTo(17.3f, 2.7f, 18.7f, 2.7f, 19.5f, 3.5f)
            lineTo(20.5f, 4.5f)
            curveTo(21.3f, 5.3f, 21.3f, 6.7f, 20.5f, 7.5f)
            lineTo(9.5f, 18.5f)
            close()
        }
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.8f,
            strokeLineCap = StrokeCap.Round
        ) {
            moveTo(14.5f, 5.5f)
            lineTo(18.5f, 9.5f)
        }
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round
        ) {
            moveTo(5.5f, 14.5f)
            lineTo(9.5f, 18.5f)
        }
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.4f,
            strokeLineCap = StrokeCap.Round
        ) {
            moveTo(7.5f, 16.5f)
            lineTo(16.5f, 7.5f)
        }
    }.build()
}

private val HighlighterIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Highlighter",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(9f, 13f)
            lineTo(16.5f, 4f)
            curveTo(17.3f, 3.2f, 18.5f, 3.2f, 19.3f, 4f)
            lineTo(20f, 4.7f)
            curveTo(20.8f, 5.5f, 20.8f, 6.7f, 20f, 7.5f)
            lineTo(12.5f, 16.5f)
            close()
        }
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(9f, 13f)
            lineTo(5.5f, 16.5f)
            lineTo(9f, 18.5f)
            lineTo(12.5f, 16.5f)
        }
        path(fill = SolidColor(Color.Black)) {
            moveTo(3f, 19.5f)
            horizontalLineTo(17f)
            verticalLineTo(22f)
            horizontalLineTo(3f)
            close()
        }
    }.build()
}

private val TapeIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Tape",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        // Masking tape strip with serrated/torn left and right edges
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(3f, 7f)
            lineTo(21f, 7f)
            lineTo(19.5f, 9.5f)
            lineTo(21f, 12f)
            lineTo(19.5f, 14.5f)
            lineTo(21f, 17f)
            lineTo(3f, 17f)
            lineTo(4.5f, 14.5f)
            lineTo(3f, 12f)
            lineTo(4.5f, 9.5f)
            close()
        }
        // Diagonal adhesive texture lines
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.6f,
            strokeLineCap = StrokeCap.Round
        ) {
            moveTo(8f, 15.5f)
            lineTo(11f, 8.5f)
            moveTo(13f, 15.5f)
            lineTo(16f, 8.5f)
        }
    }.build()
}

private val EraserIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "Eraser",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(20f, 20f)
            horizontalLineTo(7f)
            lineTo(3.5f, 16.5f)
            curveTo(2.7f, 15.7f, 2.7f, 14.3f, 3.5f, 13.5f)
            lineTo(13.5f, 3.5f)
            curveTo(14.3f, 2.7f, 15.7f, 2.7f, 16.5f, 3.5f)
            lineTo(20.5f, 7.5f)
            curveTo(21.3f, 8.3f, 21.3f, 9.7f, 20.5f, 10.5f)
            lineTo(11f, 20f)
        }
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round
        ) {
            moveTo(8.5f, 8.5f)
            lineTo(15.5f, 15.5f)
        }
    }.build()
}
