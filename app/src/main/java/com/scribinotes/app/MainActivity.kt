package com.scribinotes.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.scribinotes.app.ui.editor.EditorScreen
import com.scribinotes.app.ui.library.LibraryScreen
import com.scribinotes.app.ui.theme.ScribiNotesTheme
import com.scribinotes.app.ui.viewmodel.ScribiNotesViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val vm: ScribiNotesViewModel = viewModel()
            val appColorPalette by vm.appColorPalette.collectAsState()
            val appThemeMode by vm.appThemeMode.collectAsState()
            ScribiNotesTheme(
                palette = appColorPalette,
                themeMode = appThemeMode
            ) {
                ScribiNotesApp(vm = vm)
            }
        }
    }
}

@Composable
fun ScribiNotesApp(vm: ScribiNotesViewModel = viewModel()) {
    val appColorPalette by vm.appColorPalette.collectAsState()
    val appThemeMode by vm.appThemeMode.collectAsState()
    val notebooks by vm.notebooks.collectAsState()
    val customFolders by vm.customFolders.collectAsState()
    val selectedFolder by vm.selectedFolder.collectAsState()
    val searchQuery by vm.searchQuery.collectAsState()
    val activeNotebookId by vm.activeNotebookId.collectAsState()
    val openTabIds by vm.openTabIds.collectAsState()
    val activePageIndex by vm.activePageIndex.collectAsState()

    val activeCategory by vm.activeCategory.collectAsState()
    val activeTool by vm.activeTool.collectAsState()
    val activeMathTool by vm.activeMathTool.collectAsState()
    val penStyle by vm.penStyle.collectAsState()
    val shapeType by vm.shapeType.collectAsState()
    val toolColors by vm.toolColors.collectAsState()
    val toolWidths by vm.toolWidths.collectAsState()
    val customColors by vm.customColors.collectAsState()
    val holdForShapeEnabled by vm.holdForShapeEnabled.collectAsState()
    val scribbleToEraseEnabled by vm.scribbleToEraseEnabled.collectAsState()
    val lassoDrawMode by vm.lassoDrawMode.collectAsState()
    val lassoSelectionOutline by vm.lassoSelectionOutline.collectAsState()
    val selectedLassoOutline by vm.selectedLassoOutline.collectAsState()
    val stylusOnlyMode by vm.stylusOnlyMode.collectAsState()
    val showStylusPrompt by vm.showStylusPrompt.collectAsState()
    val scrollDirection by vm.scrollDirection.collectAsState()
    val pageLayoutMode by vm.pageLayoutMode.collectAsState()
    val seamlessPageContinuation by vm.seamlessPageContinuation.collectAsState()
    val eraserMode by vm.eraserMode.collectAsState()
    val eraserSize by vm.eraserSize.collectAsState()
    val laserPointerMode by vm.laserPointerMode.collectAsState()
    val laserColorArgb by vm.laserColorArgb.collectAsState()
    val zoomWindowEnabled by vm.zoomWindowEnabled.collectAsState()
    val castingEnabled by vm.castingEnabled.collectAsState()
    val castingMode by vm.castingMode.collectAsState()
    val castingBackground by vm.castingBackground.collectAsState()
    val toolbarPosition by vm.toolbarPosition.collectAsState()
    val canUndo by vm.canUndo.collectAsState()
    val canRedo by vm.canRedo.collectAsState()
    val selectedStrokeIds by vm.selectedStrokeIds.collectAsState()
    val selectedTextIds by vm.selectedTextIds.collectAsState()
    val selectedStickerIds by vm.selectedStickerIds.collectAsState()
    val selectedPhotoIds by vm.selectedPhotoIds.collectAsState()
    val selectedStickyNoteIds by vm.selectedStickyNoteIds.collectAsState()
    val selectedElementIds by vm.selectedElementIds.collectAsState()
    val selectedObject by vm.selectedObject.collectAsState()
    val hasObjectClipboard by vm.hasObjectClipboard.collectAsState()
    val clipboardStrokes by vm.clipboardStrokes.collectAsState()
    val lassoPolygon by vm.lassoPolygon.collectAsState()
    val showRecordingPanel by vm.showRecordingPanel.collectAsState()
    val isRecording by vm.isRecording.collectAsState()
    val recordingElapsedMs by vm.recordingElapsedMs.collectAsState()
    val playingRecordingId by vm.playingRecordingId.collectAsState()
    val recordingStatus by vm.recordingStatus.collectAsState()
    val exportStatus by vm.exportStatus.collectAsState()

    val activeNotebook = activeNotebookId?.let { id -> notebooks.find { it.id == id } }
    val activePage = activeNotebook?.pages?.getOrNull(activePageIndex)
    val openTabs = openTabIds.mapNotNull { id -> notebooks.find { it.id == id } }

    if (activeNotebook != null && activePage != null) {
        EditorScreen(
            notebook = activeNotebook,
            openTabs = openTabs,
            page = activePage,
            pageIndex = activePageIndex,
            activeCategory = activeCategory,
            activeTool = activeTool,
            activeMathTool = activeMathTool,
            penStyle = penStyle,
            shapeType = shapeType,
            toolColors = toolColors,
            toolWidths = toolWidths,
            customColors = customColors,
            holdForShapeEnabled = holdForShapeEnabled,
            scribbleToEraseEnabled = scribbleToEraseEnabled,
            lassoDrawMode = lassoDrawMode,
            lassoSelectionOutline = lassoSelectionOutline,
            selectedLassoOutline = selectedLassoOutline,
            stylusOnlyMode = stylusOnlyMode,
            scrollDirection = scrollDirection,
            pageLayoutMode = pageLayoutMode,
            seamlessPageContinuation = seamlessPageContinuation,
            appColorPalette = appColorPalette,
            appThemeMode = appThemeMode,
            onSelectAppColorPalette = vm::setAppColorPalette,
            onSelectAppThemeMode = vm::setAppThemeMode,
            eraserMode = eraserMode,
            eraserSize = eraserSize,
            toolbarPosition = toolbarPosition,
            canUndo = canUndo,
            canRedo = canRedo,
            selectedStrokeIds = selectedStrokeIds,
            selectedTextIds = selectedTextIds,
            selectedStickerIds = selectedStickerIds,
            selectedPhotoIds = selectedPhotoIds,
            selectedStickyNoteIds = selectedStickyNoteIds,
            selectedElementIds = selectedElementIds,
            selectedObject = selectedObject,
            laserPointerMode = laserPointerMode,
            laserColorArgb = laserColorArgb,
            zoomWindowEnabled = zoomWindowEnabled,
            showStylusPrompt = showStylusPrompt,
            castingEnabled = castingEnabled,
            castingMode = castingMode,
            castingBackground = castingBackground,
            onSetLaserPointerMode = vm::setLaserPointerMode,
            onToggleZoomWindow = vm::toggleZoomWindow,
            onDismissZoomWindow = { vm.setZoomWindowEnabled(false) },
            onStylusDetected = vm::onStylusDetected,
            onConfirmStylusPrompt = vm::confirmStylusPrompt,
            onAddStickyNote = vm::addStickyNote,
            onUpdateStickyNote = vm::updateStickyNote,
            onMoveStickyNote = vm::moveStickyNote,
            onResizeStickyNote = vm::resizeStickyNote,
            onRotateStickyNote = vm::rotateStickyNote,
            onDeleteStickyNote = vm::deleteStickyNote,
            onAddElement = vm::addElement,
            onMoveElement = vm::moveElement,
            onResizeElement = vm::resizeElement,
            onRotateElement = vm::rotateElement,
            onDeleteElement = vm::deleteElement,
            hasObjectClipboard = hasObjectClipboard,
            hasClipboard = clipboardStrokes.isNotEmpty() || hasObjectClipboard,
            lassoPolygon = lassoPolygon,
            showRecordingPanel = showRecordingPanel,
            isRecording = isRecording,
            recordingElapsedMs = recordingElapsedMs,
            playingRecordingId = playingRecordingId,
            recordingStatus = recordingStatus,
            exportStatus = exportStatus,
            onBack = vm::closeNotebook,
            onSwitchTab = vm::switchTab,
            onCloseTab = vm::closeTab,
            onPrevPage = vm::goToPrevPage,
            onNextPage = vm::goToNextPage,
            onSelectPage = vm::setActivePageIndex,
            onAddPage = vm::addPage,
            onUpdateTemplate = vm::updatePageTemplate,
            onUpdateTheme = vm::updatePageTheme,
            onSetScrollDirection = vm::setScrollDirection,
            onSetPageLayoutMode = vm::setPageLayoutMode,
            onSetSeamlessPageContinuation = vm::setSeamlessPageContinuation,
            onSetEraserMode = vm::setEraserMode,
            onSetEraserSize = vm::setEraserSize,
            onSetToolbarPosition = vm::setToolbarPosition,
            onSelectCategory = vm::selectCategory,
            onSelectTool = vm::selectTool,
            onSetActiveMathTool = vm::setActiveMathTool,
            onSelectPenStyle = vm::selectPenStyle,
            onSelectShapeType = vm::selectShapeType,
            onSelectColorForTool = vm::selectColorForTool,
            onAddCustomColor = vm::addCustomColor,
            onSelectWidthForTool = vm::selectWidthForTool,
            onSetHoldForShape = vm::setHoldForShape,
            onSetScribbleToErase = vm::setScribbleToErase,
            onSetLassoDrawMode = vm::setLassoDrawMode,
            onSetLassoSelectionOutline = vm::setLassoSelectionOutline,
            onUndo = vm::undo,
            onRedo = vm::redo,
            onExportPdf = vm::exportActiveNotebookPdf,
            onClearExportStatus = vm::clearExportStatus,
            onStartRecording = vm::startAudioRecording,
            onStopRecording = vm::stopAudioRecording,
            onTogglePlayRecording = vm::togglePlayRecording,
            onDeleteRecording = vm::deleteRecording,
            onDismissRecordingPanel = { vm.setShowRecordingPanel(false) },
            onClearRecordingStatus = vm::clearRecordingStatus,
            onAddStroke = vm::addStroke,
            onAddTapeStrip = vm::addTapeStrip,
            onToggleTapeReveal = vm::toggleTapeReveal,
            onToggleAllTapeReveal = vm::toggleAllTapeReveal,
            onClearAllTape = vm::clearAllTape,
            onEraseAt = vm::eraseAt,
            onScribbleErase = vm::scribbleErase,
            onLassoPolygonChange = vm::updateLassoPolygon,
            onFinalizeLasso = vm::finalizeLasso,
            onSnapshotBeforeLassoMove = vm::snapshotBeforeLassoMove,
            onMoveSelectedStrokes = vm::moveSelectedStrokes,
            onCutSelection = vm::cutSelectedStrokes,
            onCopySelection = vm::copySelectedStrokes,
            onPasteSelection = vm::pasteStrokes,
            onRecolorSelection = vm::recolorSelectedStrokes,
            onResizeSelection = vm::resizeSelectedStrokes,
            onDeleteSelectedStrokes = vm::deleteSelectedStrokes,
            onClearLasso = vm::clearLasso,
            onSelectObject = vm::selectObject,
            onDuplicateSelectedObject = vm::duplicateSelectedObject,
            onCopySelectedObject = vm::copySelectedObject,
            onCutSelectedObject = vm::cutSelectedObject,
            onPasteObject = vm::pasteObjectClipboard,
            onDeleteSelectedObject = vm::deleteSelectedObject,
            onSaveTextAnnotation = vm::addOrUpdateTextAnnotation,
            onDeleteTextAnnotation = vm::deleteTextAnnotation,
            onMoveTextAnnotation = vm::moveTextAnnotation,
            onRotateTextAnnotation = vm::rotateTextAnnotation,
            onResizeTextAnnotation = vm::resizeTextAnnotation,
            onAddSticker = vm::addSticker,
            onMoveSticker = vm::moveSticker,
            onResizeSticker = vm::resizeSticker,
            onRotateSticker = vm::rotateSticker,
            onDeleteSticker = vm::deleteSticker,
            onImportPhoto = vm::importPhotoFromUri,
            onMovePhoto = vm::movePhoto,
            onResizePhoto = vm::resizePhoto,
            onRotatePhoto = vm::rotatePhoto,
            onDeletePhoto = vm::deletePhoto
        )
    } else {
        LibraryScreen(
            notebooks = notebooks,
            customFolders = customFolders,
            selectedFolder = selectedFolder,
            searchQuery = searchQuery,
            appColorPalette = appColorPalette,
            appThemeMode = appThemeMode,
            scrollDirection = scrollDirection,
            pageLayoutMode = pageLayoutMode,
            seamlessPageContinuation = seamlessPageContinuation,
            toolbarPosition = toolbarPosition,
            stylusOnlyMode = stylusOnlyMode,
            castingEnabled = castingEnabled,
            castingMode = castingMode,
            castingBackground = castingBackground,
            onSelectAppColorPalette = vm::setAppColorPalette,
            onSelectAppThemeMode = vm::setAppThemeMode,
            onSetScrollDirection = vm::setScrollDirection,
            onSetPageLayoutMode = vm::setPageLayoutMode,
            onSetSeamlessPageContinuation = vm::setSeamlessPageContinuation,
            onSetToolbarPosition = vm::setToolbarPosition,
            onSetStylusOnlyMode = vm::setStylusOnlyMode,
            onSetCastingEnabled = vm::setCastingEnabled,
            onSetCastingMode = vm::setCastingMode,
            onSetCastingBackground = vm::setCastingBackground,
            onSelectFolder = vm::setSelectedFolder,
            onSearchQueryChange = vm::setSearchQuery,
            onOpenNotebook = vm::openNotebook,
            onCreateNotebook = vm::createNotebook,
            onCopyCoverPhoto = vm::copyCoverPhotoFromUri,
            onCreateFolder = vm::createFolder,
            onDeleteFolder = vm::deleteFolder,
            onMoveNotebookToFolder = vm::moveNotebookToFolder,
            onImportFile = { uri -> vm.importFileFromUri(uri) },
            onRenameNotebook = vm::renameNotebook,
            onToggleFavorite = vm::toggleFavorite,
            onDeleteNotebook = vm::deleteNotebook
        )
    }
}
