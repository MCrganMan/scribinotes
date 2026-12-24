package com.scribinotes.app.ui.viewmodel

import android.app.Application
import android.content.Context
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.scribinotes.app.ui.theme.AppColorPalette
import com.scribinotes.app.ui.theme.AppThemeMode
import com.scribinotes.app.data.AudioRecorderPlayer
import com.scribinotes.app.data.NotebookRepository
import com.scribinotes.app.data.PdfExporter
import com.scribinotes.app.data.StrokeGeometry
import com.scribinotes.app.model.AudioRecording
import com.scribinotes.app.model.EraserMode
import com.scribinotes.app.model.LassoDrawMode
import com.scribinotes.app.model.LassoSelectionOutline
import com.scribinotes.app.model.MathToolType
import com.scribinotes.app.model.NotePage
import com.scribinotes.app.model.Notebook
import com.scribinotes.app.model.PageLayoutMode
import com.scribinotes.app.model.PagePhoto
import com.scribinotes.app.model.PageSticker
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

class ScribiNotesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = NotebookRepository(application.applicationContext)
    private val themePrefs = application.getSharedPreferences("scribinotes_theme_prefs", Context.MODE_PRIVATE)
    private val audioHelper = AudioRecorderPlayer()
    private var recordingTimerJob: Job? = null

    private val _appColorPalette = MutableStateFlow(
        themePrefs.getString("color_palette", null)
            ?.let { name -> AppColorPalette.entries.find { it.name == name } }
            ?: AppColorPalette.DYNAMIC
    )
    val appColorPalette: StateFlow<AppColorPalette> = _appColorPalette.asStateFlow()

    private val _appThemeMode = MutableStateFlow(
        themePrefs.getString("theme_mode", null)
            ?.let { name -> AppThemeMode.entries.find { it.name == name } }
            ?: AppThemeMode.SYSTEM
    )
    val appThemeMode: StateFlow<AppThemeMode> = _appThemeMode.asStateFlow()

    fun setAppColorPalette(palette: AppColorPalette) {
        _appColorPalette.value = palette
        themePrefs.edit().putString("color_palette", palette.name).apply()
    }

    fun setAppThemeMode(mode: AppThemeMode) {
        _appThemeMode.value = mode
        themePrefs.edit().putString("theme_mode", mode.name).apply()
    }

    private val _notebooks = MutableStateFlow(repository.loadAll())
    val notebooks: StateFlow<List<Notebook>> = _notebooks.asStateFlow()

    private val _selectedFolder = MutableStateFlow<String?>(null) // null = All, FAVORITES_FILTER = Favorites
    val selectedFolder: StateFlow<String?> = _selectedFolder.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _activeNotebookId = MutableStateFlow<String?>(null)
    val activeNotebookId: StateFlow<String?> = _activeNotebookId.asStateFlow()

    private val _openTabIds = MutableStateFlow<List<String>>(emptyList())
    val openTabIds: StateFlow<List<String>> = _openTabIds.asStateFlow()

    private val pageIndexByNotebook = mutableMapOf<String, Int>()

    private val _activePageIndex = MutableStateFlow(0)
    val activePageIndex: StateFlow<Int> = _activePageIndex.asStateFlow()

    // Editor tool & category state
    private val _activeCategory = MutableStateFlow(UtilityCategory.PENS)
    val activeCategory: StateFlow<UtilityCategory> = _activeCategory.asStateFlow()

    private var lastPenTool: ToolType = ToolType.PEN
    private var lastToolsTool: ToolType = ToolType.TEXT

    private val _activeTool = MutableStateFlow(ToolType.PEN)
    val activeTool: StateFlow<ToolType> = _activeTool.asStateFlow()

    private val _activeMathTool = MutableStateFlow<MathToolType?>(null)
    val activeMathTool: StateFlow<MathToolType?> = _activeMathTool.asStateFlow()

    private val _penStyle = MutableStateFlow(PenStyle.BALLPOINT)
    val penStyle: StateFlow<PenStyle> = _penStyle.asStateFlow()

    private val _shapeType = MutableStateFlow(ShapeType.AUTO)
    val shapeType: StateFlow<ShapeType> = _shapeType.asStateFlow()

    // Per-tool independent colors and widths (fixes bug where changing one tool's color changed others)
    private val _toolColors = MutableStateFlow(
        mapOf(
            ToolType.PEN to 0xFF1F2933L,
            ToolType.PENCIL to 0xFF3E4C59L,
            ToolType.HIGHLIGHTER to 0xFFFFE066L,
            ToolType.SHAPE to 0xFF1F2933L,
            ToolType.TEXT to 0xFF1F2933L,
            ToolType.TAPE to 0xFFF2C94CL
        )
    )
    val toolColors: StateFlow<Map<ToolType, Long>> = _toolColors.asStateFlow()

    private val _toolWidths = MutableStateFlow(
        mapOf(
            ToolType.PEN to 4f,
            ToolType.PENCIL to 3.5f,
            ToolType.HIGHLIGHTER to 24f,
            ToolType.SHAPE to 4f
        )
    )
    val toolWidths: StateFlow<Map<ToolType, Float>> = _toolWidths.asStateFlow()

    private val _customColors = MutableStateFlow<List<Long>>(emptyList())
    val customColors: StateFlow<List<Long>> = _customColors.asStateFlow()

    // Per-tool smart ink toggles
    private val _holdForShapeEnabled = MutableStateFlow(
        mapOf(
            ToolType.PEN to true,
            ToolType.PENCIL to true,
            ToolType.HIGHLIGHTER to true
        )
    )
    val holdForShapeEnabled: StateFlow<Map<ToolType, Boolean>> = _holdForShapeEnabled.asStateFlow()

    private val _scribbleToEraseEnabled = MutableStateFlow(
        mapOf(
            ToolType.PEN to true,
            ToolType.PENCIL to true,
            ToolType.HIGHLIGHTER to false
        )
    )
    val scribbleToEraseEnabled: StateFlow<Map<ToolType, Boolean>> = _scribbleToEraseEnabled.asStateFlow()

    private val _stylusOnlyMode = MutableStateFlow(false)
    val stylusOnlyMode: StateFlow<Boolean> = _stylusOnlyMode.asStateFlow()

    private val _scrollDirection = MutableStateFlow(ScrollDirection.VERTICAL)
    val scrollDirection: StateFlow<ScrollDirection> = _scrollDirection.asStateFlow()

    private val _pageLayoutMode = MutableStateFlow(PageLayoutMode.SINGLE)
    val pageLayoutMode: StateFlow<PageLayoutMode> = _pageLayoutMode.asStateFlow()

    private val _seamlessPageContinuation = MutableStateFlow(false)
    val seamlessPageContinuation: StateFlow<Boolean> = _seamlessPageContinuation.asStateFlow()

    private val _eraserMode = MutableStateFlow(EraserMode.STROKE)
    val eraserMode: StateFlow<EraserMode> = _eraserMode.asStateFlow()

    private val _eraserSize = MutableStateFlow(22f)
    val eraserSize: StateFlow<Float> = _eraserSize.asStateFlow()

    private val _toolbarPosition = MutableStateFlow(ToolbarPosition.TOP_CENTER)
    val toolbarPosition: StateFlow<ToolbarPosition> = _toolbarPosition.asStateFlow()

    // Audio recording state
    private val _showRecordingPanel = MutableStateFlow(false)
    val showRecordingPanel: StateFlow<Boolean> = _showRecordingPanel.asStateFlow()

    private val _isRecording = MutableStateFlow(false)
    val isRecording: StateFlow<Boolean> = _isRecording.asStateFlow()

    private val _recordingElapsedMs = MutableStateFlow(0L)
    val recordingElapsedMs: StateFlow<Long> = _recordingElapsedMs.asStateFlow()

    private val _playingRecordingId = MutableStateFlow<String?>(null)
    val playingRecordingId: StateFlow<String?> = _playingRecordingId.asStateFlow()

    private val _recordingStatus = MutableStateFlow<String?>(null)
    val recordingStatus: StateFlow<String?> = _recordingStatus.asStateFlow()

    // Lasso state, config & clipboard
    private val _lassoDrawMode = MutableStateFlow(LassoDrawMode.FREEHAND)
    val lassoDrawMode: StateFlow<LassoDrawMode> = _lassoDrawMode.asStateFlow()

    private val _lassoSelectionOutline = MutableStateFlow(LassoSelectionOutline.SQUARE)
    val lassoSelectionOutline: StateFlow<LassoSelectionOutline> = _lassoSelectionOutline.asStateFlow()

    private val _selectedLassoOutline = MutableStateFlow<List<StrokePoint>>(emptyList())
    val selectedLassoOutline: StateFlow<List<StrokePoint>> = _selectedLassoOutline.asStateFlow()

    private val _selectedStrokeIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedStrokeIds: StateFlow<Set<String>> = _selectedStrokeIds.asStateFlow()

    private val _selectedTextIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedTextIds: StateFlow<Set<String>> = _selectedTextIds.asStateFlow()

    private val _selectedStickerIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedStickerIds: StateFlow<Set<String>> = _selectedStickerIds.asStateFlow()

    private val _selectedPhotoIds = MutableStateFlow<Set<String>>(emptySet())
    val selectedPhotoIds: StateFlow<Set<String>> = _selectedPhotoIds.asStateFlow()

    private val _selectedObject = MutableStateFlow<SelectedObjectRef?>(null)
    val selectedObject: StateFlow<SelectedObjectRef?> = _selectedObject.asStateFlow()

    private val _lassoPolygon = MutableStateFlow<List<StrokePoint>>(emptyList())
    val lassoPolygon: StateFlow<List<StrokePoint>> = _lassoPolygon.asStateFlow()

    private val _clipboardStrokes = MutableStateFlow<List<Stroke>>(emptyList())
    val clipboardStrokes: StateFlow<List<Stroke>> = _clipboardStrokes.asStateFlow()

    private var clipboardTexts: List<TextAnnotation> = emptyList()
    private var clipboardStickers: List<PageSticker> = emptyList()
    private var clipboardPhotos: List<PagePhoto> = emptyList()

    private val _hasObjectClipboard = MutableStateFlow(false)
    val hasObjectClipboard: StateFlow<Boolean> = _hasObjectClipboard.asStateFlow()

    // Undo / redo stacks per pageId
    private val undoStacks = mutableMapOf<String, ArrayDeque<NotePage>>()
    private val redoStacks = mutableMapOf<String, ArrayDeque<NotePage>>()

    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()

    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private val _exportStatus = MutableStateFlow<String?>(null)
    val exportStatus: StateFlow<String?> = _exportStatus.asStateFlow()

    // Library actions
    fun setSelectedFolder(folder: String?) {
        _selectedFolder.value = folder
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun createNotebook(
        title: String,
        folder: String,
        coverColorArgb: Long,
        template: PaperTemplate,
        paperTheme: PaperTheme
    ) {
        val cleanTitle = title.trim().ifBlank { "Untitled Notebook" }
        val cleanFolder = folder.trim().ifBlank { "General" }
        val notebook = Notebook(
            title = cleanTitle,
            folder = cleanFolder,
            coverColorArgb = coverColorArgb,
            pages = listOf(NotePage(template = template, paperTheme = paperTheme))
        )
        _notebooks.value = repository.upsert(_notebooks.value, notebook)
        openNotebook(notebook.id)
    }

    fun renameNotebook(id: String, newTitle: String) {
        val existing = _notebooks.value.find { it.id == id } ?: return
        val cleanTitle = newTitle.trim().ifBlank { return }
        val updated = existing.copy(title = cleanTitle, updatedAt = System.currentTimeMillis())
        _notebooks.value = repository.upsert(_notebooks.value, updated)
    }

    fun toggleFavorite(id: String) {
        val existing = _notebooks.value.find { it.id == id } ?: return
        val updated = existing.copy(isFavorite = !existing.isFavorite)
        _notebooks.value = repository.upsert(_notebooks.value, updated)
    }

    fun deleteNotebook(id: String) {
        _notebooks.value = repository.delete(_notebooks.value, id)
        _openTabIds.value = _openTabIds.value.filterNot { it == id }
        pageIndexByNotebook.remove(id)
        if (_activeNotebookId.value == id) {
            val nextId = _openTabIds.value.lastOrNull()
            if (nextId != null) {
                switchTab(nextId)
            } else {
                closeNotebook()
            }
        }
    }

    fun openNotebook(id: String) {
        val notebook = _notebooks.value.find { it.id == id } ?: return
        if (id !in _openTabIds.value) {
            _openTabIds.value = _openTabIds.value + id
        }
        val savedIdx = (pageIndexByNotebook[id] ?: 0).coerceIn(0, notebook.pages.lastIndex)
        _activeNotebookId.value = notebook.id
        _activePageIndex.value = savedIdx
        clearLasso()
        syncUndoRedoFlags()
    }

    fun switchTab(id: String) {
        val notebook = _notebooks.value.find { it.id == id } ?: return
        if (id !in _openTabIds.value) {
            _openTabIds.value = _openTabIds.value + id
        }
        val savedIdx = (pageIndexByNotebook[id] ?: 0).coerceIn(0, notebook.pages.lastIndex)
        _activeNotebookId.value = id
        _activePageIndex.value = savedIdx
        clearLasso()
        syncUndoRedoFlags()
    }

    fun closeTab(id: String) {
        val remaining = _openTabIds.value.filterNot { it == id }
        _openTabIds.value = remaining
        pageIndexByNotebook.remove(id)
        if (_activeNotebookId.value == id) {
            val nextId = remaining.lastOrNull()
            if (nextId != null) {
                switchTab(nextId)
            } else {
                closeNotebook()
            }
        }
    }

    fun closeNotebook() {
        stopPlaybackIfActive()
        _showRecordingPanel.value = false
        _activeMathTool.value = null
        _activeNotebookId.value = null
        _activePageIndex.value = 0
        clearLasso()
        syncUndoRedoFlags()
    }

    fun activeNotebook(): Notebook? =
        _activeNotebookId.value?.let { id -> _notebooks.value.find { it.id == id } }

    fun activePage(): NotePage? {
        val nb = activeNotebook() ?: return null
        return nb.pages.getOrNull(_activePageIndex.value)
    }

    // Page actions
    fun goToPage(index: Int) {
        val nb = activeNotebook() ?: return
        if (index in nb.pages.indices) {
            _activePageIndex.value = index
            pageIndexByNotebook[nb.id] = index
            clearLasso()
            syncUndoRedoFlags()
        }
    }

    fun addPage() {
        val nb = activeNotebook() ?: return
        val current = activePage()
        val newPage = NotePage(
            template = current?.template ?: PaperTemplate.RULED,
            paperTheme = current?.paperTheme ?: PaperTheme.WHITE
        )
        val insertIndex = (_activePageIndex.value + 1).coerceAtMost(nb.pages.size)
        val updatedPages = nb.pages.toMutableList().apply { add(insertIndex, newPage) }
        val updatedNb = nb.copy(pages = updatedPages, updatedAt = System.currentTimeMillis())
        _notebooks.value = repository.upsert(_notebooks.value, updatedNb)
        _activePageIndex.value = insertIndex
        pageIndexByNotebook[nb.id] = insertIndex
        clearLasso()
        syncUndoRedoFlags()
    }

    fun updatePageTemplate(template: PaperTemplate) {
        mutateActivePage { page -> page.copy(template = template) }
    }

    fun updatePageTheme(theme: PaperTheme) {
        mutateActivePage { page -> page.copy(paperTheme = theme) }
    }

    // Category & tool selection
    fun selectCategory(category: UtilityCategory) {
        when (category) {
            UtilityCategory.PENS -> {
                _activeCategory.value = UtilityCategory.PENS
                _activeTool.value = lastPenTool
                clearLasso()
            }
            UtilityCategory.TOOLS -> {
                _activeCategory.value = UtilityCategory.TOOLS
                _activeTool.value = lastToolsTool
                clearLasso()
            }
            UtilityCategory.LASSO -> {
                _activeCategory.value = UtilityCategory.LASSO
                _activeTool.value = ToolType.LASSO
            }
            UtilityCategory.RECORDINGS -> {
                _showRecordingPanel.value = !_showRecordingPanel.value
            }
        }
    }

    fun selectTool(tool: ToolType) {
        _activeTool.value = tool
        when (tool) {
            ToolType.PEN, ToolType.PENCIL, ToolType.HIGHLIGHTER, ToolType.SHAPE, ToolType.ERASER -> {
                lastPenTool = tool
                _activeCategory.value = UtilityCategory.PENS
                clearLasso()
            }
            ToolType.TEXT, ToolType.TAPE -> {
                lastToolsTool = tool
                _activeCategory.value = UtilityCategory.TOOLS
                clearLasso()
            }
            ToolType.LASSO -> {
                _activeCategory.value = UtilityCategory.LASSO
            }
        }
    }

    fun setActiveMathTool(tool: MathToolType?) {
        _activeMathTool.value = tool
    }

    fun selectPenStyle(style: PenStyle) {
        _penStyle.value = style
    }

    fun selectShapeType(shape: ShapeType) {
        _shapeType.value = shape
    }

    fun selectColorForTool(tool: ToolType, colorArgb: Long) {
        _toolColors.value = _toolColors.value.toMutableMap().apply { put(tool, colorArgb) }
    }

    fun addCustomColor(colorArgb: Long, applyToTool: ToolType) {
        if (colorArgb !in _customColors.value) {
            _customColors.value = (_customColors.value + colorArgb).takeLast(12)
        }
        selectColorForTool(applyToTool, colorArgb)
    }

    fun selectWidthForTool(tool: ToolType, width: Float) {
        _toolWidths.value = _toolWidths.value.toMutableMap().apply { put(tool, width) }
    }

    fun setHoldForShape(tool: ToolType, enabled: Boolean) {
        _holdForShapeEnabled.value = _holdForShapeEnabled.value.toMutableMap().apply { put(tool, enabled) }
    }

    fun setScribbleToErase(tool: ToolType, enabled: Boolean) {
        _scribbleToEraseEnabled.value = _scribbleToEraseEnabled.value.toMutableMap().apply { put(tool, enabled) }
    }

    fun setLassoDrawMode(mode: LassoDrawMode) {
        _lassoDrawMode.value = mode
        if (mode == LassoDrawMode.SQUARE) {
            _lassoSelectionOutline.value = LassoSelectionOutline.SQUARE
        }
    }

    fun setLassoSelectionOutline(outline: LassoSelectionOutline) {
        if (_lassoDrawMode.value == LassoDrawMode.SQUARE) {
            _lassoSelectionOutline.value = LassoSelectionOutline.SQUARE
        } else {
            _lassoSelectionOutline.value = outline
        }
    }

    fun setScrollDirection(direction: ScrollDirection) {
        _scrollDirection.value = direction
    }

    fun setPageLayoutMode(mode: PageLayoutMode) {
        _pageLayoutMode.value = mode
    }

    fun setSeamlessPageContinuation(enabled: Boolean) {
        _seamlessPageContinuation.value = enabled
    }

    fun setEraserMode(mode: EraserMode) {
        _eraserMode.value = mode
    }

    fun setEraserSize(size: Float) {
        _eraserSize.value = size.coerceIn(8f, 48f)
    }

    fun setToolbarPosition(position: ToolbarPosition) {
        _toolbarPosition.value = position
    }

    fun setActivePageIndex(index: Int) {
        val nb = activeNotebook() ?: return
        if (index in nb.pages.indices && index != _activePageIndex.value) {
            _activePageIndex.value = index
            pageIndexByNotebook[nb.id] = index
            clearLasso()
            syncUndoRedoFlags()
        }
    }

    // Tape strip actions
    fun addTapeStrip(strip: TapeStrip) {
        mutateActivePage { page ->
            page.copy(tapeStrips = page.tapeStrips + strip)
        }
    }

    fun toggleTapeReveal(id: String) {
        mutateActivePage { page ->
            page.copy(
                tapeStrips = page.tapeStrips.map { strip ->
                    if (strip.id == id) strip.copy(isRevealed = !strip.isRevealed) else strip
                }
            )
        }
    }

    fun toggleAllTapeReveal() {
        val page = activePage() ?: return
        if (page.tapeStrips.isEmpty()) return
        val shouldReveal = page.tapeStrips.any { !it.isRevealed }
        mutateActivePage { p ->
            p.copy(tapeStrips = p.tapeStrips.map { it.copy(isRevealed = shouldReveal) })
        }
    }

    fun clearAllTape() {
        val page = activePage() ?: return
        if (page.tapeStrips.isEmpty()) return
        mutateActivePage { p -> p.copy(tapeStrips = emptyList()) }
    }

    // Audio recording actions
    fun setShowRecordingPanel(show: Boolean) {
        _showRecordingPanel.value = show
    }

    fun startAudioRecording() {
        if (_isRecording.value) return
        stopPlaybackIfActive()
        val result = audioHelper.startRecording(getApplication())
        result.fold(
            onSuccess = {
                _isRecording.value = true
                _recordingElapsedMs.value = 0L
                recordingTimerJob?.cancel()
                recordingTimerJob = viewModelScope.launch {
                    val startMs = System.currentTimeMillis()
                    while (_isRecording.value) {
                        _recordingElapsedMs.value = System.currentTimeMillis() - startMs
                        delay(250L)
                    }
                }
            },
            onFailure = {
                _recordingStatus.value = "Could not start recording: ${it.message ?: "unknown error"}"
            }
        )
    }

    fun stopAudioRecording() {
        if (!_isRecording.value) return
        _isRecording.value = false
        recordingTimerJob?.cancel()
        recordingTimerJob = null
        val saved = audioHelper.stopRecording()
        _recordingElapsedMs.value = 0L
        if (saved == null) {
            _recordingStatus.value = "Recording too short or failed"
            return
        }
        val (file, durationMs) = saved
        val nb = activeNotebook() ?: return
        val recording = AudioRecording(
            title = "Recording #${nb.recordings.size + 1}",
            filePath = file.absolutePath,
            durationMs = durationMs
        )
        val updatedNb = nb.copy(
            recordings = listOf(recording) + nb.recordings,
            updatedAt = System.currentTimeMillis()
        )
        _notebooks.value = repository.upsert(_notebooks.value, updatedNb)
    }

    fun togglePlayRecording(recording: AudioRecording) {
        if (_playingRecordingId.value == recording.id) {
            stopPlaybackIfActive()
            return
        }
        if (_isRecording.value) {
            stopAudioRecording()
        }
        stopPlaybackIfActive()
        val result = audioHelper.play(recording.filePath) {
            _playingRecordingId.value = null
        }
        result.fold(
            onSuccess = { _playingRecordingId.value = recording.id },
            onFailure = {
                _playingRecordingId.value = null
                _recordingStatus.value = "Could not play audio: ${it.message ?: "file missing"}"
            }
        )
    }

    fun deleteRecording(id: String) {
        if (_playingRecordingId.value == id) {
            stopPlaybackIfActive()
        }
        val nb = activeNotebook() ?: return
        val target = nb.recordings.find { it.id == id }
        if (target != null) {
            runCatching { File(target.filePath).delete() }
        }
        val updatedNb = nb.copy(
            recordings = nb.recordings.filterNot { it.id == id },
            updatedAt = System.currentTimeMillis()
        )
        _notebooks.value = repository.upsert(_notebooks.value, updatedNb)
    }

    fun clearRecordingStatus() {
        _recordingStatus.value = null
    }

    private fun stopPlaybackIfActive() {
        audioHelper.stopPlayback()
        _playingRecordingId.value = null
    }

    // Drawing / editing mutations
    fun addStroke(stroke: Stroke) {
        if (stroke.points.isEmpty()) return
        mutateActivePage { page ->
            page.copy(strokes = page.strokes + stroke)
        }
    }

    fun eraseAt(x: Float, y: Float, radius: Float = _eraserSize.value): Boolean {
        val page = activePage() ?: return false
        val effectiveRadius = when (_eraserMode.value) {
            EraserMode.STROKE -> radius
            EraserMode.STANDARD -> radius
            EraserMode.PRECISION -> (radius * 0.45f).coerceAtLeast(4f)
        }
        val remainingStrokes = when (_eraserMode.value) {
            EraserMode.STROKE -> page.strokes.filterNot {
                StrokeGeometry.isStrokeHit(it, x, y, effectiveRadius)
            }
            EraserMode.STANDARD, EraserMode.PRECISION -> page.strokes.flatMap {
                StrokeGeometry.eraseStrokePartial(it, x, y, effectiveRadius)
            }
        }
        val remainingTapes = page.tapeStrips.filterNot {
            StrokeGeometry.isTapeHit(it, x, y, effectiveRadius * 0.4f)
        }
        if (remainingStrokes == page.strokes && remainingTapes.size == page.tapeStrips.size) {
            return false
        }
        mutateActivePage {
            it.copy(strokes = remainingStrokes, tapeStrips = remainingTapes)
        }
        return true
    }

    fun scribbleErase(bounds: FloatArray): Boolean {
        val page = activePage() ?: return false
        val hitIds = StrokeGeometry.strokesIntersectingBounds(page.strokes, bounds)
        if (hitIds.isEmpty()) return false
        mutateActivePage { p ->
            p.copy(strokes = p.strokes.filterNot { it.id in hitIds })
        }
        return true
    }

    fun updateLassoPolygon(points: List<StrokePoint>) {
        _lassoPolygon.value = points
    }

    fun selectObject(ref: SelectedObjectRef?) {
        if (ref != null) {
            _selectedStrokeIds.value = emptySet()
            _selectedTextIds.value = emptySet()
            _selectedStickerIds.value = emptySet()
            _selectedPhotoIds.value = emptySet()
            _lassoPolygon.value = emptyList()
            _selectedLassoOutline.value = emptyList()
        }
        _selectedObject.value = ref
    }

    fun finalizeLasso() {
        val page = activePage() ?: return
        val polygon = _lassoPolygon.value
        val strokes = page.strokes
            .filter { StrokeGeometry.isStrokeInLasso(it, polygon) }
            .map { it.id }
            .toSet()
        val texts = page.textAnnotations
            .filter { StrokeGeometry.isPointInPolygon(it.x + 20f, it.y + 12f, polygon) }
            .map { it.id }
            .toSet()
        val stickers = page.stickers
            .filter { StrokeGeometry.isPointInPolygon(it.x + 20f, it.y + 20f, polygon) }
            .map { it.id }
            .toSet()
        val photos = page.photos
            .filter { StrokeGeometry.isPointInPolygon(it.x + it.width * 0.5f, it.y + it.height * 0.5f, polygon) }
            .map { it.id }
            .toSet()

        val anySelected = strokes.isNotEmpty() || texts.isNotEmpty() || stickers.isNotEmpty() || photos.isNotEmpty()
        if (anySelected) {
            _selectedObject.value = null
        }
        _selectedStrokeIds.value = strokes
        _selectedTextIds.value = texts
        _selectedStickerIds.value = stickers
        _selectedPhotoIds.value = photos
        _selectedLassoOutline.value = if (anySelected) polygon else emptyList()
        _lassoPolygon.value = emptyList()
    }

    fun moveSelectedStrokes(dx: Float, dy: Float) {
        val strokeIds = _selectedStrokeIds.value
        val textIds = _selectedTextIds.value
        val stickerIds = _selectedStickerIds.value
        val photoIds = _selectedPhotoIds.value
        if (strokeIds.isEmpty() && textIds.isEmpty() && stickerIds.isEmpty() && photoIds.isEmpty()) return
        val nb = activeNotebook() ?: return
        val pageIdx = _activePageIndex.value
        val page = nb.pages.getOrNull(pageIdx) ?: return
        val updatedStrokes = page.strokes.map { stroke ->
            if (stroke.id in strokeIds) StrokeGeometry.translateStroke(stroke, dx, dy) else stroke
        }
        val updatedTexts = page.textAnnotations.map { ann ->
            if (ann.id in textIds) ann.copy(x = (ann.x + dx).coerceIn(0f, 760f), y = (ann.y + dy).coerceIn(0f, 1080f)) else ann
        }
        val updatedStickers = page.stickers.map { s ->
            if (s.id in stickerIds) s.copy(x = (s.x + dx).coerceIn(0f, 770f), y = (s.y + dy).coerceIn(0f, 1100f)) else s
        }
        val updatedPhotos = page.photos.map { p ->
            if (p.id in photoIds) p.copy(
                x = (p.x + dx).coerceIn(0f, 794f - p.width * 0.3f),
                y = (p.y + dy).coerceIn(0f, 1123f - p.height * 0.3f)
            ) else p
        }
        if (_selectedLassoOutline.value.isNotEmpty()) {
            _selectedLassoOutline.value = _selectedLassoOutline.value.map { pt ->
                pt.copy(x = pt.x + dx, y = pt.y + dy)
            }
        }
        val updatedPages = nb.pages.toMutableList().apply {
            set(
                pageIdx,
                page.copy(
                    strokes = updatedStrokes,
                    textAnnotations = updatedTexts,
                    stickers = updatedStickers,
                    photos = updatedPhotos
                )
            )
        }
        val updatedNb = nb.copy(pages = updatedPages, updatedAt = System.currentTimeMillis())
        _notebooks.value = repository.upsert(_notebooks.value, updatedNb)
    }

    fun snapshotBeforeLassoMove() {
        val page = activePage() ?: return
        val hasAny = _selectedStrokeIds.value.isNotEmpty() ||
            _selectedTextIds.value.isNotEmpty() ||
            _selectedStickerIds.value.isNotEmpty() ||
            _selectedPhotoIds.value.isNotEmpty()
        if (!hasAny) return
        pushUndo(page)
    }

    fun copySelectedStrokes() {
        val page = activePage() ?: return
        val strokeIds = _selectedStrokeIds.value
        val textIds = _selectedTextIds.value
        val stickerIds = _selectedStickerIds.value
        val photoIds = _selectedPhotoIds.value
        if (strokeIds.isEmpty() && textIds.isEmpty() && stickerIds.isEmpty() && photoIds.isEmpty()) return
        _clipboardStrokes.value = page.strokes.filter { it.id in strokeIds }
        clipboardTexts = page.textAnnotations.filter { it.id in textIds }
        clipboardStickers = page.stickers.filter { it.id in stickerIds }
        clipboardPhotos = page.photos.filter { it.id in photoIds }
        syncObjectClipboardFlag()
    }

    fun cutSelectedStrokes() {
        copySelectedStrokes()
        deleteSelectedStrokes()
    }

    fun pasteStrokes() {
        val strokeClips = _clipboardStrokes.value
        val textClips = clipboardTexts
        val stickerClips = clipboardStickers
        val photoClips = clipboardPhotos
        if (strokeClips.isEmpty() && textClips.isEmpty() && stickerClips.isEmpty() && photoClips.isEmpty()) return

        val strokeClones = strokeClips.map { original ->
            val shifted = StrokeGeometry.translateStroke(original, 24f, 24f)
            shifted.copy(
                id = UUID.randomUUID().toString(),
                points = shifted.points.map { pt ->
                    pt.copy(
                        x = pt.x.coerceIn(0f, 794f),
                        y = pt.y.coerceIn(0f, 1123f)
                    )
                }
            )
        }
        val textClones = textClips.map { t ->
            t.copy(
                id = UUID.randomUUID().toString(),
                x = (t.x + 24f).coerceIn(0f, 760f),
                y = (t.y + 24f).coerceIn(0f, 1080f)
            )
        }
        val stickerClones = stickerClips.map { s ->
            s.copy(
                id = UUID.randomUUID().toString(),
                x = (s.x + 24f).coerceIn(0f, 770f),
                y = (s.y + 24f).coerceIn(0f, 1100f)
            )
        }
        val photoClones = photoClips.map { p ->
            p.copy(
                id = UUID.randomUUID().toString(),
                x = (p.x + 24f).coerceIn(0f, 794f - p.width * 0.3f),
                y = (p.y + 24f).coerceIn(0f, 1123f - p.height * 0.3f)
            )
        }

        mutateActivePage { page ->
            page.copy(
                strokes = page.strokes + strokeClones,
                textAnnotations = page.textAnnotations + textClones,
                stickers = page.stickers + stickerClones,
                photos = page.photos + photoClones
            )
        }
        _activeCategory.value = UtilityCategory.LASSO
        _activeTool.value = ToolType.LASSO
        _selectedObject.value = null
        _selectedStrokeIds.value = strokeClones.map { it.id }.toSet()
        _selectedTextIds.value = textClones.map { it.id }.toSet()
        _selectedStickerIds.value = stickerClones.map { it.id }.toSet()
        _selectedPhotoIds.value = photoClones.map { it.id }.toSet()
        _selectedLassoOutline.value = emptyList()
    }

    fun recolorSelectedStrokes(colorArgb: Long) {
        val ids = _selectedStrokeIds.value
        if (ids.isEmpty()) return
        mutateActivePage { page ->
            page.copy(
                strokes = page.strokes.map { stroke ->
                    if (stroke.id in ids) stroke.copy(colorArgb = colorArgb) else stroke
                }
            )
        }
    }

    fun resizeSelectedStrokes(scaleFactor: Float) {
        val ids = _selectedStrokeIds.value
        if (ids.isEmpty()) return
        val page = activePage() ?: return
        val selected = page.strokes.filter { it.id in ids }
        val bbox = StrokeGeometry.boundingBox(selected) ?: return
        val cx = (bbox[0] + bbox[2]) * 0.5f
        val cy = (bbox[1] + bbox[3]) * 0.5f
        if (_selectedLassoOutline.value.isNotEmpty()) {
            _selectedLassoOutline.value = _selectedLassoOutline.value.map { pt ->
                pt.copy(
                    x = cx + (pt.x - cx) * scaleFactor,
                    y = cy + (pt.y - cy) * scaleFactor
                )
            }
        }
        mutateActivePage { p ->
            p.copy(
                strokes = p.strokes.map { stroke ->
                    if (stroke.id in ids) StrokeGeometry.scaleStroke(stroke, scaleFactor, cx, cy) else stroke
                }
            )
        }
    }

    fun deleteSelectedStrokes() {
        val strokeIds = _selectedStrokeIds.value
        val textIds = _selectedTextIds.value
        val stickerIds = _selectedStickerIds.value
        val photoIds = _selectedPhotoIds.value
        if (strokeIds.isEmpty() && textIds.isEmpty() && stickerIds.isEmpty() && photoIds.isEmpty()) return
        mutateActivePage { page ->
            page.copy(
                strokes = page.strokes.filterNot { it.id in strokeIds },
                textAnnotations = page.textAnnotations.filterNot { it.id in textIds },
                stickers = page.stickers.filterNot { it.id in stickerIds },
                photos = page.photos.filterNot { it.id in photoIds }
            )
        }
        clearLasso()
    }

    fun clearLasso() {
        _selectedStrokeIds.value = emptySet()
        _selectedTextIds.value = emptySet()
        _selectedStickerIds.value = emptySet()
        _selectedPhotoIds.value = emptySet()
        _selectedObject.value = null
        _lassoPolygon.value = emptyList()
        _selectedLassoOutline.value = emptyList()
    }

    private fun syncObjectClipboardFlag() {
        _hasObjectClipboard.value = clipboardTexts.isNotEmpty() || clipboardStickers.isNotEmpty() || clipboardPhotos.isNotEmpty()
    }

    fun copySelectedObject() {
        val ref = _selectedObject.value ?: return
        val page = activePage() ?: return
        clipboardTexts = emptyList()
        clipboardStickers = emptyList()
        clipboardPhotos = emptyList()
        when (ref.type) {
            SelectedObjectType.TEXT -> {
                page.textAnnotations.find { it.id == ref.id }?.let { clipboardTexts = listOf(it) }
            }
            SelectedObjectType.STICKER -> {
                page.stickers.find { it.id == ref.id }?.let { clipboardStickers = listOf(it) }
            }
            SelectedObjectType.PHOTO -> {
                page.photos.find { it.id == ref.id }?.let { clipboardPhotos = listOf(it) }
            }
        }
        syncObjectClipboardFlag()
    }

    fun cutSelectedObject() {
        copySelectedObject()
        deleteSelectedObject()
    }

    fun pasteObjectClipboard() {
        val page = activePage() ?: return
        when {
            clipboardPhotos.isNotEmpty() -> {
                val p = clipboardPhotos.first()
                val clone = p.copy(
                    id = UUID.randomUUID().toString(),
                    x = (p.x + 24f).coerceIn(0f, 794f - p.width * 0.3f),
                    y = (p.y + 24f).coerceIn(0f, 1123f - p.height * 0.3f)
                )
                mutateActivePage { pg -> pg.copy(photos = pg.photos + clone) }
                selectObject(SelectedObjectRef(SelectedObjectType.PHOTO, clone.id))
            }
            clipboardStickers.isNotEmpty() -> {
                val s = clipboardStickers.first()
                val clone = s.copy(
                    id = UUID.randomUUID().toString(),
                    x = (s.x + 24f).coerceIn(0f, 770f),
                    y = (s.y + 24f).coerceIn(0f, 1100f)
                )
                mutateActivePage { pg -> pg.copy(stickers = pg.stickers + clone) }
                selectObject(SelectedObjectRef(SelectedObjectType.STICKER, clone.id))
            }
            clipboardTexts.isNotEmpty() -> {
                val t = clipboardTexts.first()
                val clone = t.copy(
                    id = UUID.randomUUID().toString(),
                    x = (t.x + 24f).coerceIn(0f, 760f),
                    y = (t.y + 24f).coerceIn(0f, 1080f)
                )
                mutateActivePage { pg -> pg.copy(textAnnotations = pg.textAnnotations + clone) }
                selectObject(SelectedObjectRef(SelectedObjectType.TEXT, clone.id))
            }
        }
    }

    fun duplicateSelectedObject() {
        val ref = _selectedObject.value ?: return
        val page = activePage() ?: return
        when (ref.type) {
            SelectedObjectType.PHOTO -> {
                val target = page.photos.find { it.id == ref.id } ?: return
                val clone = target.copy(
                    id = UUID.randomUUID().toString(),
                    x = (target.x + 24f).coerceIn(0f, 794f - target.width * 0.3f),
                    y = (target.y + 24f).coerceIn(0f, 1123f - target.height * 0.3f)
                )
                mutateActivePage { pg -> pg.copy(photos = pg.photos + clone) }
                selectObject(SelectedObjectRef(SelectedObjectType.PHOTO, clone.id))
            }
            SelectedObjectType.STICKER -> {
                val target = page.stickers.find { it.id == ref.id } ?: return
                val clone = target.copy(
                    id = UUID.randomUUID().toString(),
                    x = (target.x + 24f).coerceIn(0f, 770f),
                    y = (target.y + 24f).coerceIn(0f, 1100f)
                )
                mutateActivePage { pg -> pg.copy(stickers = pg.stickers + clone) }
                selectObject(SelectedObjectRef(SelectedObjectType.STICKER, clone.id))
            }
            SelectedObjectType.TEXT -> {
                val target = page.textAnnotations.find { it.id == ref.id } ?: return
                val clone = target.copy(
                    id = UUID.randomUUID().toString(),
                    x = (target.x + 24f).coerceIn(0f, 760f),
                    y = (target.y + 24f).coerceIn(0f, 1080f)
                )
                mutateActivePage { pg -> pg.copy(textAnnotations = pg.textAnnotations + clone) }
                selectObject(SelectedObjectRef(SelectedObjectType.TEXT, clone.id))
            }
        }
    }

    fun deleteSelectedObject() {
        val ref = _selectedObject.value ?: return
        when (ref.type) {
            SelectedObjectType.PHOTO -> deletePhoto(ref.id)
            SelectedObjectType.STICKER -> deleteSticker(ref.id)
            SelectedObjectType.TEXT -> deleteTextAnnotation(ref.id)
        }
        _selectedObject.value = null
    }

    // Text annotations
    fun addOrUpdateTextAnnotation(annotation: TextAnnotation) {
        val clean = annotation.text.trim()
        if (clean.isEmpty()) {
            deleteTextAnnotation(annotation.id)
            return
        }
        mutateActivePage { page ->
            val idx = page.textAnnotations.indexOfFirst { it.id == annotation.id }
            val updated = if (idx >= 0) {
                page.textAnnotations.toMutableList().apply { set(idx, annotation.copy(text = clean)) }
            } else {
                page.textAnnotations + annotation.copy(text = clean)
            }
            page.copy(textAnnotations = updated)
        }
    }

    fun deleteTextAnnotation(id: String) {
        if (_selectedObject.value?.id == id) _selectedObject.value = null
        mutateActivePage { page ->
            page.copy(textAnnotations = page.textAnnotations.filterNot { it.id == id })
        }
    }

    fun moveTextAnnotation(id: String, x: Float, y: Float) {
        val nb = activeNotebook() ?: return
        val pageIdx = _activePageIndex.value
        val page = nb.pages.getOrNull(pageIdx) ?: return
        val updated = page.textAnnotations.map { ann ->
            if (ann.id == id) ann.copy(x = x.coerceIn(0f, 760f), y = y.coerceIn(0f, 1080f)) else ann
        }
        val updatedPages = nb.pages.toMutableList().apply {
            set(pageIdx, page.copy(textAnnotations = updated))
        }
        _notebooks.value = repository.upsert(
            _notebooks.value,
            nb.copy(pages = updatedPages, updatedAt = System.currentTimeMillis())
        )
    }

    fun rotateTextAnnotation(id: String, rotationDeg: Float) {
        mutateActivePage { page ->
            page.copy(
                textAnnotations = page.textAnnotations.map { ann ->
                    if (ann.id == id) ann.copy(rotationDeg = rotationDeg) else ann
                }
            )
        }
    }

    fun resizeTextAnnotation(id: String, fontSizeSp: Float) {
        mutateActivePage { page ->
            page.copy(
                textAnnotations = page.textAnnotations.map { ann ->
                    if (ann.id == id) ann.copy(fontSizeSp = fontSizeSp.coerceIn(10f, 72f)) else ann
                }
            )
        }
    }

    // Stickers
    fun addSticker(symbol: String, x: Float = 397f, y: Float = 360f) {
        val sticker = PageSticker(x = x, y = y, symbol = symbol)
        mutateActivePage { page ->
            page.copy(stickers = page.stickers + sticker)
        }
        selectObject(SelectedObjectRef(SelectedObjectType.STICKER, sticker.id))
    }

    fun moveSticker(id: String, x: Float, y: Float) {
        val nb = activeNotebook() ?: return
        val pageIdx = _activePageIndex.value
        val page = nb.pages.getOrNull(pageIdx) ?: return
        val updated = page.stickers.map { s ->
            if (s.id == id) s.copy(x = x.coerceIn(16f, 770f), y = y.coerceIn(16f, 1100f)) else s
        }
        val updatedPages = nb.pages.toMutableList().apply {
            set(pageIdx, page.copy(stickers = updated))
        }
        _notebooks.value = repository.upsert(
            _notebooks.value,
            nb.copy(pages = updatedPages, updatedAt = System.currentTimeMillis())
        )
    }

    fun resizeSticker(id: String, sizeSp: Float) {
        mutateActivePage { page ->
            page.copy(
                stickers = page.stickers.map { s ->
                    if (s.id == id) s.copy(sizeSp = sizeSp.coerceIn(24f, 160f)) else s
                }
            )
        }
    }

    fun rotateSticker(id: String, rotationDeg: Float) {
        mutateActivePage { page ->
            page.copy(
                stickers = page.stickers.map { s ->
                    if (s.id == id) s.copy(rotationDeg = rotationDeg) else s
                }
            )
        }
    }

    fun deleteSticker(id: String) {
        if (_selectedObject.value?.id == id) _selectedObject.value = null
        mutateActivePage { page ->
            page.copy(stickers = page.stickers.filterNot { it.id == id })
        }
    }

    // Photos
    fun importPhotoFromUri(uri: Uri) {
        val app = getApplication<Application>()
        runCatching {
            val photosDir = File(app.filesDir, "scribinotes/photos").apply { mkdirs() }
            val destFile = File(photosDir, "photo_${UUID.randomUUID()}.jpg")
            app.contentResolver.openInputStream(uri)?.use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            } ?: return@runCatching

            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(destFile.absolutePath, opts)
            val rawW = opts.outWidth.takeIf { it > 0 }?.toFloat() ?: 260f
            val rawH = opts.outHeight.takeIf { it > 0 }?.toFloat() ?: 200f
            val targetW = 280f
            val targetH = (targetW * (rawH / rawW)).coerceIn(100f, 480f)
            val photo = PagePhoto(
                x = (794f - targetW) * 0.5f,
                y = 220f,
                width = targetW,
                height = targetH,
                filePath = destFile.absolutePath
            )
            mutateActivePage { page ->
                page.copy(photos = page.photos + photo)
            }
            selectObject(SelectedObjectRef(SelectedObjectType.PHOTO, photo.id))
        }
    }

    fun movePhoto(id: String, x: Float, y: Float) {
        val nb = activeNotebook() ?: return
        val pageIdx = _activePageIndex.value
        val page = nb.pages.getOrNull(pageIdx) ?: return
        val updated = page.photos.map { p ->
            if (p.id == id) p.copy(x = x.coerceIn(0f, 794f - p.width * 0.3f), y = y.coerceIn(0f, 1123f - p.height * 0.3f)) else p
        }
        val updatedPages = nb.pages.toMutableList().apply {
            set(pageIdx, page.copy(photos = updated))
        }
        _notebooks.value = repository.upsert(
            _notebooks.value,
            nb.copy(pages = updatedPages, updatedAt = System.currentTimeMillis())
        )
    }

    fun resizePhoto(id: String, width: Float, height: Float) {
        mutateActivePage { page ->
            page.copy(
                photos = page.photos.map { p ->
                    if (p.id == id) p.copy(
                        width = width.coerceIn(80f, 740f),
                        height = height.coerceIn(60f, 960f)
                    ) else p
                }
            )
        }
    }

    fun rotatePhoto(id: String, rotationDeg: Float) {
        mutateActivePage { page ->
            page.copy(
                photos = page.photos.map { p ->
                    if (p.id == id) p.copy(rotationDeg = rotationDeg) else p
                }
            )
        }
    }

    fun deletePhoto(id: String) {
        if (_selectedObject.value?.id == id) _selectedObject.value = null
        val page = activePage()
        val target = page?.photos?.find { it.id == id }
        if (target != null) {
            runCatching { File(target.filePath).delete() }
        }
        mutateActivePage { p ->
            p.copy(photos = p.photos.filterNot { it.id == id })
        }
    }

    // Undo / Redo
    fun undo() {
        val nb = activeNotebook() ?: return
        val pageIdx = _activePageIndex.value
        val current = nb.pages.getOrNull(pageIdx) ?: return
        val stack = undoStacks[current.id] ?: return
        if (stack.isEmpty()) return
        val previous = stack.removeLast()
        redoStacks.getOrPut(current.id) { ArrayDeque() }.addLast(current)
        val updatedPages = nb.pages.toMutableList().apply { set(pageIdx, previous) }
        _notebooks.value = repository.upsert(
            _notebooks.value,
            nb.copy(pages = updatedPages, updatedAt = System.currentTimeMillis())
        )
        clearLasso()
        syncUndoRedoFlags()
    }

    fun redo() {
        val nb = activeNotebook() ?: return
        val pageIdx = _activePageIndex.value
        val current = nb.pages.getOrNull(pageIdx) ?: return
        val stack = redoStacks[current.id] ?: return
        if (stack.isEmpty()) return
        val next = stack.removeLast()
        undoStacks.getOrPut(current.id) { ArrayDeque() }.addLast(current)
        val updatedPages = nb.pages.toMutableList().apply { set(pageIdx, next) }
        _notebooks.value = repository.upsert(
            _notebooks.value,
            nb.copy(pages = updatedPages, updatedAt = System.currentTimeMillis())
        )
        clearLasso()
        syncUndoRedoFlags()
    }

    fun exportActiveNotebookPdf() {
        val nb = activeNotebook() ?: return
        val result: Result<File> = PdfExporter.exportNotebook(getApplication(), nb)
        _exportStatus.value = result.fold(
            onSuccess = { "Exported PDF to ${it.name}" },
            onFailure = { "Export failed: ${it.message ?: "unknown error"}" }
        )
    }

    fun clearExportStatus() {
        _exportStatus.value = null
    }

    override fun onCleared() {
        super.onCleared()
        recordingTimerJob?.cancel()
        audioHelper.release()
    }

    private fun pushUndo(page: NotePage) {
        val stack = undoStacks.getOrPut(page.id) { ArrayDeque() }
        stack.addLast(page)
        if (stack.size > MAX_UNDO_DEPTH) {
            stack.removeFirst()
        }
        redoStacks[page.id]?.clear()
        syncUndoRedoFlags()
    }

    private fun mutateActivePage(transform: (NotePage) -> NotePage) {
        val nb = activeNotebook() ?: return
        val pageIdx = _activePageIndex.value
        val current = nb.pages.getOrNull(pageIdx) ?: return
        pushUndo(current)
        val updatedPage = transform(current)
        val updatedPages = nb.pages.toMutableList().apply { set(pageIdx, updatedPage) }
        val updatedNb = nb.copy(pages = updatedPages, updatedAt = System.currentTimeMillis())
        _notebooks.value = repository.upsert(_notebooks.value, updatedNb)
        syncUndoRedoFlags()
    }

    private fun syncUndoRedoFlags() {
        val pageId = activePage()?.id
        _canUndo.value = pageId != null && (undoStacks[pageId]?.isNotEmpty() == true)
        _canRedo.value = pageId != null && (redoStacks[pageId]?.isNotEmpty() == true)
    }

    companion object {
        const val FAVORITES_FILTER = "__FAVORITES__"
        private const val MAX_UNDO_DEPTH = 40
    }
}
