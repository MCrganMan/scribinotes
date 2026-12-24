package com.scribinotes.app.ui.library

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.DriveFileMove
import androidx.compose.material.icons.automirrored.filled.NoteAdd
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.scribinotes.app.model.CastingBackground
import com.scribinotes.app.model.CastingMode
import com.scribinotes.app.model.CoverDesign
import com.scribinotes.app.model.Notebook
import com.scribinotes.app.model.PageLayoutMode
import com.scribinotes.app.model.PaperSizeSpec
import com.scribinotes.app.model.PaperTemplate
import com.scribinotes.app.model.PaperTheme
import com.scribinotes.app.model.ScrollDirection
import com.scribinotes.app.model.ToolbarPosition
import com.scribinotes.app.ui.settings.SettingsScreen
import com.scribinotes.app.ui.theme.AppColorPalette
import com.scribinotes.app.ui.theme.AppThemeMode
import kotlin.math.roundToInt

private enum class LibraryTab(val label: String) {
    HOME("Home"),
    MANAGE("Manage"),
    FAVORITES("Favorites"),
    SETTINGS("Settings")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LibraryScreen(
    notebooks: List<Notebook>,
    customFolders: List<String> = emptyList(),
    selectedFolder: String?,
    searchQuery: String,
    appColorPalette: AppColorPalette = AppColorPalette.DYNAMIC,
    appThemeMode: AppThemeMode = AppThemeMode.SYSTEM,
    scrollDirection: ScrollDirection = ScrollDirection.HORIZONTAL,
    pageLayoutMode: PageLayoutMode = PageLayoutMode.SINGLE,
    seamlessPageContinuation: Boolean = true,
    toolbarPosition: ToolbarPosition = ToolbarPosition.TOP_CENTER,
    stylusOnlyMode: Boolean = false,
    castingEnabled: Boolean = false,
    castingMode: CastingMode = CastingMode.DEFAULT,
    castingBackground: CastingBackground = CastingBackground.BLACK,
    onSelectAppColorPalette: (AppColorPalette) -> Unit = {},
    onSelectAppThemeMode: (AppThemeMode) -> Unit = {},
    onSetScrollDirection: (ScrollDirection) -> Unit = {},
    onSetPageLayoutMode: (PageLayoutMode) -> Unit = {},
    onSetSeamlessPageContinuation: (Boolean) -> Unit = {},
    onSetToolbarPosition: (ToolbarPosition) -> Unit = {},
    onSetStylusOnlyMode: (Boolean) -> Unit = {},
    onSetCastingEnabled: (Boolean) -> Unit = {},
    onSetCastingMode: (CastingMode) -> Unit = {},
    onSetCastingBackground: (CastingBackground) -> Unit = {},
    onSelectFolder: (String?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenNotebook: (String) -> Unit,
    onCreateNotebook: (
        title: String,
        folder: String,
        coverColorArgb: Long,
        coverDesign: CoverDesign,
        coverImagePath: String?,
        paperSize: PaperSizeSpec,
        template: PaperTemplate,
        paperTheme: PaperTheme
    ) -> Unit,
    onCopyCoverPhoto: (Uri) -> String? = { null },
    onCreateFolder: (String) -> Unit = {},
    onDeleteFolder: (String) -> Unit = {},
    onMoveNotebookToFolder: (String, String) -> Unit = { _, _ -> },
    onImportFile: (Uri) -> Unit = {},
    onRenameNotebook: (String, String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onDeleteNotebook: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf(LibraryTab.HOME) }
    var showSearch by remember { mutableStateOf(false) }
    var showNewMenu by remember { mutableStateOf(false) }
    var showNewFolderDialog by remember { mutableStateOf(false) }
    var showNewNotebookScreen by remember { mutableStateOf(false) }
    var renamingNotebook by remember { mutableStateOf<Notebook?>(null) }
    var movingNotebook by remember { mutableStateOf<Notebook?>(null) }
    var deletingFolder by remember { mutableStateOf<String?>(null) }
    var openingNotebook by remember { mutableStateOf<Notebook?>(null) }

    // Drag-to-folder state
    val folderBounds = remember { mutableStateMapOf<String, Rect>() }
    var draggedNotebook by remember { mutableStateOf<Notebook?>(null) }
    var dragPosition by remember { mutableStateOf(Offset.Zero) }
    var hoveredFolder by remember { mutableStateOf<String?>(null) }

    val importFileLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            onImportFile(uri)
        }
    }

    val allFolders = remember(notebooks, customFolders) {
        (customFolders + notebooks.map { it.folder }.filter { it.isNotBlank() })
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .sorted()
    }

    val currentFolder = if (activeTab == LibraryTab.HOME) selectedFolder?.takeIf { it.isNotBlank() } else null

    val visibleHomeNotebooks = remember(notebooks, currentFolder, searchQuery) {
        notebooks.filter { nb ->
            val matchesSearch = searchQuery.isBlank() ||
                nb.title.contains(searchQuery, ignoreCase = true) ||
                nb.folder.contains(searchQuery, ignoreCase = true)
            if (!matchesSearch) return@filter false
            when {
                searchQuery.isNotBlank() -> true
                currentFolder != null -> nb.folder == currentFolder
                else -> nb.folder.isBlank()
            }
        }
    }

    val visibleFavoriteNotebooks = remember(notebooks, searchQuery) {
        notebooks.filter { nb ->
            nb.isFavorite && (searchQuery.isBlank() || nb.title.contains(searchQuery, ignoreCase = true))
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    navigationIcon = {
                        if (activeTab == LibraryTab.HOME && currentFolder != null && !showSearch) {
                            IconButton(onClick = { onSelectFolder(null) }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to root")
                            }
                        }
                    },
                    title = {
                        if (showSearch && activeTab != LibraryTab.SETTINGS) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = onSearchQueryChange,
                                placeholder = { Text("Search notebooks...") },
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(onClick = {
                                        onSearchQueryChange("")
                                        showSearch = false
                                    }) {
                                        Icon(Icons.Default.Close, contentDescription = "Close search")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        } else {
                            val titleText = when (activeTab) {
                                LibraryTab.HOME -> currentFolder ?: "ScribiNotes"
                                LibraryTab.MANAGE -> "Manage Files"
                                LibraryTab.FAVORITES -> "Favorites"
                                LibraryTab.SETTINGS -> "Settings"
                            }
                            Text(
                                text = titleText,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                )
            },
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = activeTab == LibraryTab.HOME,
                        onClick = {
                            activeTab = LibraryTab.HOME
                        },
                        icon = {
                            Icon(
                                if (activeTab == LibraryTab.HOME) Icons.Filled.Home else Icons.Outlined.Home,
                                contentDescription = "Home"
                            )
                        },
                        label = { Text(LibraryTab.HOME.label) }
                    )
                    NavigationBarItem(
                        selected = activeTab == LibraryTab.MANAGE,
                        onClick = {
                            activeTab = LibraryTab.MANAGE
                            showSearch = false
                        },
                        icon = {
                            Icon(
                                if (activeTab == LibraryTab.MANAGE) Icons.Filled.Folder else Icons.Outlined.Folder,
                                contentDescription = "Manage"
                            )
                        },
                        label = { Text(LibraryTab.MANAGE.label) }
                    )
                    NavigationBarItem(
                        selected = activeTab == LibraryTab.FAVORITES,
                        onClick = {
                            activeTab = LibraryTab.FAVORITES
                        },
                        icon = {
                            Icon(
                                if (activeTab == LibraryTab.FAVORITES) Icons.Filled.Star else Icons.Outlined.StarBorder,
                                contentDescription = "Favorites"
                            )
                        },
                        label = { Text(LibraryTab.FAVORITES.label) }
                    )
                    NavigationBarItem(
                        selected = activeTab == LibraryTab.SETTINGS,
                        onClick = {
                            activeTab = LibraryTab.SETTINGS
                            showSearch = false
                        },
                        icon = {
                            Icon(
                                if (activeTab == LibraryTab.SETTINGS) Icons.Filled.Settings else Icons.Outlined.Settings,
                                contentDescription = "Settings"
                            )
                        },
                        label = { Text(LibraryTab.SETTINGS.label) }
                    )
                }
            },
            floatingActionButton = {
                if (activeTab != LibraryTab.SETTINGS) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box {
                            ExtendedFloatingActionButton(
                                onClick = { showNewMenu = true },
                                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                                text = { Text("New") },
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            DropdownMenu(
                                expanded = showNewMenu,
                                onDismissRequest = { showNewMenu = false },
                                shape = RoundedCornerShape(20.dp),
                                containerColor = MaterialTheme.colorScheme.surface
                            ) {
                                DropdownMenuItem(
                                    text = { Text("New Folder") },
                                    leadingIcon = { Icon(Icons.Default.CreateNewFolder, contentDescription = null) },
                                    onClick = {
                                        showNewMenu = false
                                        showNewFolderDialog = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("New Note") },
                                    leadingIcon = { Icon(Icons.AutoMirrored.Filled.NoteAdd, contentDescription = null) },
                                    onClick = {
                                        showNewMenu = false
                                        showNewNotebookScreen = true
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Column {
                                            Text("Import Files")
                                            Text(
                                                "PDF, PPTX, DOCX, PPT, DOC",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    },
                                    leadingIcon = { Icon(Icons.Default.UploadFile, contentDescription = null) },
                                    onClick = {
                                        showNewMenu = false
                                        importFileLauncher.launch(
                                            arrayOf(
                                                "application/pdf",
                                                "application/vnd.openxmlformats-officedocument.presentationml.presentation",
                                                "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                                                "application/vnd.ms-powerpoint",
                                                "application/msword",
                                                "*/*"
                                            )
                                        )
                                    }
                                )
                            }
                        }

                        FloatingActionButton(
                            onClick = {
                                showSearch = !showSearch
                                if (!showSearch) onSearchQueryChange("")
                            },
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                        ) {
                            Icon(
                                if (showSearch) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Search"
                            )
                        }
                    }
                }
            }
        ) { padding ->
            when (activeTab) {
                LibraryTab.HOME -> {
                    val showRootFolders = currentFolder == null && searchQuery.isBlank() && allFolders.isNotEmpty()
                    if (!showRootFolders && visibleHomeNotebooks.isEmpty()) {
                        EmptyLibraryState(
                            title = if (currentFolder != null) "Folder is empty" else "No notebooks yet",
                            subtitle = "Tap \"New\" to create a note, add a folder, or import files.",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 152.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                        ) {
                            if (showRootFolders) {
                                item(span = { GridItemSpan(maxLineSpan) }, key = "folders_header") {
                                    Text(
                                        text = "Folders",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                    )
                                }
                                items(allFolders, key = { "folder_$it" }) { folderName ->
                                    val count = notebooks.count { it.folder == folderName }
                                    val isDropTarget = hoveredFolder == folderName
                                    FolderCard(
                                        name = folderName,
                                        itemCount = count,
                                        isDropTarget = isDropTarget,
                                        onClick = { onSelectFolder(folderName) },
                                        onDelete = { deletingFolder = folderName },
                                        modifier = Modifier.onGloballyPositioned { coords ->
                                            folderBounds[folderName] = coords.boundsInRoot()
                                        }
                                    )
                                }
                                if (visibleHomeNotebooks.isNotEmpty()) {
                                    item(span = { GridItemSpan(maxLineSpan) }, key = "notes_header") {
                                        Text(
                                            text = "Notes",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                                        )
                                    }
                                }
                            }

                            items(visibleHomeNotebooks, key = { it.id }) { nb ->
                                var itemOrigin by remember { mutableStateOf(Offset.Zero) }
                                val dragModifier = if (currentFolder == null && allFolders.isNotEmpty() && searchQuery.isBlank()) {
                                    Modifier
                                        .onGloballyPositioned { coords ->
                                            itemOrigin = coords.boundsInRoot().topLeft
                                        }
                                        .pointerInput(nb.id, allFolders) {
                                            detectDragGesturesAfterLongPress(
                                                onDragStart = { startOffset ->
                                                    draggedNotebook = nb
                                                    dragPosition = itemOrigin + startOffset
                                                    hoveredFolder = folderBounds.entries
                                                        .firstOrNull { (_, rect) -> rect.contains(dragPosition) }?.key
                                                },
                                                onDrag = { change, dragAmount ->
                                                    change.consume()
                                                    dragPosition += dragAmount
                                                    hoveredFolder = folderBounds.entries
                                                        .firstOrNull { (_, rect) -> rect.contains(dragPosition) }?.key
                                                },
                                                onDragEnd = {
                                                    val target = hoveredFolder
                                                    val moving = draggedNotebook
                                                    if (moving != null && target != null) {
                                                        onMoveNotebookToFolder(moving.id, target)
                                                    }
                                                    draggedNotebook = null
                                                    hoveredFolder = null
                                                },
                                                onDragCancel = {
                                                    draggedNotebook = null
                                                    hoveredFolder = null
                                                }
                                            )
                                        }
                                } else {
                                    Modifier
                                }
                                NotebookCard(
                                    notebook = nb,
                                    isDragging = draggedNotebook?.id == nb.id,
                                    onClick = { openingNotebook = nb },
                                    onToggleFavorite = { onToggleFavorite(nb.id) },
                                    onRename = { renamingNotebook = nb },
                                    onMoveToFolder = { movingNotebook = nb },
                                    onDelete = { onDeleteNotebook(nb.id) },
                                    modifier = dragModifier
                                )
                            }
                        }
                    }
                }

                LibraryTab.MANAGE -> {
                    ManageFilesExplorer(
                        notebooks = notebooks,
                        folders = allFolders,
                        searchQuery = searchQuery,
                        onOpenNotebook = { nb -> openingNotebook = nb },
                        onOpenFolder = { folder ->
                            onSelectFolder(folder)
                            activeTab = LibraryTab.HOME
                        },
                        onMoveNotebook = { nb -> movingNotebook = nb },
                        onRenameNotebook = { nb -> renamingNotebook = nb },
                        onDeleteNotebook = onDeleteNotebook,
                        onDeleteFolder = { deletingFolder = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    )
                }

                LibraryTab.FAVORITES -> {
                    if (visibleFavoriteNotebooks.isEmpty()) {
                        EmptyLibraryState(
                            title = "No favorites yet",
                            subtitle = "Star any notebook to keep it pinned here.",
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                        )
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 152.dp),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(padding)
                        ) {
                            items(visibleFavoriteNotebooks, key = { it.id }) { nb ->
                                NotebookCard(
                                    notebook = nb,
                                    isDragging = false,
                                    onClick = { openingNotebook = nb },
                                    onToggleFavorite = { onToggleFavorite(nb.id) },
                                    onRename = { renamingNotebook = nb },
                                    onMoveToFolder = { movingNotebook = nb },
                                    onDelete = { onDeleteNotebook(nb.id) }
                                )
                            }
                        }
                    }
                }

                LibraryTab.SETTINGS -> {
                    SettingsScreen(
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
                        onSelectAppColorPalette = onSelectAppColorPalette,
                        onSelectAppThemeMode = onSelectAppThemeMode,
                        onSetScrollDirection = onSetScrollDirection,
                        onSetPageLayoutMode = onSetPageLayoutMode,
                        onSetSeamlessPageContinuation = onSetSeamlessPageContinuation,
                        onSetToolbarPosition = onSetToolbarPosition,
                        onSetStylusOnlyMode = onSetStylusOnlyMode,
                        onSetCastingEnabled = onSetCastingEnabled,
                        onSetCastingMode = onSetCastingMode,
                        onSetCastingBackground = onSetCastingBackground,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                    )
                }
            }
        }

        // Floating drag ghost when dragging a notebook onto a folder
        draggedNotebook?.let { nb ->
            Surface(
                shape = RoundedCornerShape(14.dp),
                shadowElevation = 10.dp,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            (dragPosition.x - 60f).roundToInt(),
                            (dragPosition.y - 40f).roundToInt()
                        )
                    }
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.DriveFileMove,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = hoveredFolder?.let { "Move to $it" } ?: nb.title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Full-screen New Notebook creator
        AnimatedVisibility(
            visible = showNewNotebookScreen,
            enter = fadeIn(tween(220)),
            exit = fadeOut(tween(180))
        ) {
            NewNotebookScreen(
                defaultFolder = currentFolder ?: "",
                onCopyCoverPhoto = onCopyCoverPhoto,
                onCreate = { title, folder, coverColor, coverDesign, coverImagePath, paperSize, template, theme ->
                    showNewNotebookScreen = false
                    onCreateNotebook(title, folder, coverColor, coverDesign, coverImagePath, paperSize, template, theme)
                },
                onClose = { showNewNotebookScreen = false }
            )
        }

        // 3D book-opening animation overlay
        openingNotebook?.let { nb ->
            BookOpeningOverlay(
                notebook = nb,
                onFinished = {
                    openingNotebook = null
                    onOpenNotebook(nb.id)
                }
            )
        }
    }

    if (showNewFolderDialog) {
        var folderName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showNewFolderDialog = false },
            title = { Text("New Folder") },
            text = {
                OutlinedTextField(
                    value = folderName,
                    onValueChange = { folderName = it },
                    label = { Text("Folder name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = folderName.isNotBlank(),
                    onClick = {
                        onCreateFolder(folderName.trim())
                        showNewFolderDialog = false
                    }
                ) {
                    Text("Create")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewFolderDialog = false }) { Text("Cancel") }
            }
        )
    }

    renamingNotebook?.let { nb ->
        var title by remember(nb.id) { mutableStateOf(nb.title) }
        AlertDialog(
            onDismissRequest = { renamingNotebook = null },
            title = { Text("Rename Notebook") },
            text = {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        onRenameNotebook(nb.id, title.trim())
                        renamingNotebook = null
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { renamingNotebook = null }) { Text("Cancel") }
            }
        )
    }

    movingNotebook?.let { nb ->
        AlertDialog(
            onDismissRequest = { movingNotebook = null },
            title = { Text("Move \"${nb.title}\"") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (nb.folder.isBlank()) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onMoveNotebookToFolder(nb.id, "")
                                movingNotebook = null
                            }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Icon(Icons.Default.Home, contentDescription = null, modifier = Modifier.size(18.dp))
                            Text("Root Directory", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    allFolders.forEach { folder ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (nb.folder == folder) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onMoveNotebookToFolder(nb.id, folder)
                                    movingNotebook = null
                                }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Icon(Icons.Default.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
                                Text(folder, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { movingNotebook = null }) { Text("Close") }
            }
        )
    }

    deletingFolder?.let { folder ->
        AlertDialog(
            onDismissRequest = { deletingFolder = null },
            title = { Text("Delete \"$folder\"?") },
            text = { Text("Notes inside this folder will be moved back to the root directory.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteFolder(folder)
                    if (selectedFolder == folder) onSelectFolder(null)
                    deletingFolder = null
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingFolder = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun FolderCard(
    name: String,
    itemCount: Int,
    isDropTarget: Boolean,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDropTarget) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isDropTarget) {
                    Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(18.dp))
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)
        ) {
            Icon(
                imageVector = if (isDropTarget) Icons.Default.FolderOpen else Icons.Default.Folder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$itemCount ${if (itemCount == 1) "note" else "notes"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Folder options", modifier = Modifier.size(18.dp))
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Delete Folder", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(Icons.Default.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun NotebookCard(
    notebook: Notebook,
    isDragging: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRename: () -> Unit,
    onMoveToFolder: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isDragging) 0.dp else 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = if (isDragging) 0.35f else 1f }
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.76f)
            ) {
                CoverPreviewBox(
                    title = notebook.title,
                    design = notebook.coverDesign,
                    colorArgb = notebook.coverColorArgb,
                    imagePath = notebook.coverImagePath,
                    modifier = Modifier.fillMaxSize()
                )
                IconButton(
                    onClick = onToggleFavorite,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(32.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.28f))
                ) {
                    Icon(
                        imageVector = if (notebook.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Favorite",
                        tint = if (notebook.isFavorite) Color(0xFFFFD54F) else Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = notebook.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${notebook.pages.size} ${if (notebook.pages.size == 1) "page" else "pages"} · ${notebook.paperSize.label}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Box {
                    IconButton(onClick = { menuExpanded = true }, modifier = Modifier.size(32.dp)) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", modifier = Modifier.size(18.dp))
                    }
                    DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Rename") },
                            onClick = {
                                menuExpanded = false
                                onRename()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Move to Folder") },
                            onClick = {
                                menuExpanded = false
                                onMoveToFolder()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ManageFilesExplorer(
    notebooks: List<Notebook>,
    folders: List<String>,
    searchQuery: String,
    onOpenNotebook: (Notebook) -> Unit,
    onOpenFolder: (String) -> Unit,
    onMoveNotebook: (Notebook) -> Unit,
    onRenameNotebook: (Notebook) -> Unit,
    onDeleteNotebook: (String) -> Unit,
    onDeleteFolder: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredNotebooks = remember(notebooks, searchQuery) {
        if (searchQuery.isBlank()) notebooks
        else notebooks.filter {
            it.title.contains(searchQuery, ignoreCase = true) ||
                it.folder.contains(searchQuery, ignoreCase = true)
        }
    }
    val rootNotes = filteredNotebooks.filter { it.folder.isBlank() }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
    ) {
        item(key = "root_header") {
            Text(
                text = "Root Directory (${rootNotes.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
        }
        items(rootNotes, key = { "manage_root_${it.id}" }) { nb ->
            ManageNotebookRow(
                notebook = nb,
                onOpen = { onOpenNotebook(nb) },
                onMove = { onMoveNotebook(nb) },
                onRename = { onRenameNotebook(nb) },
                onDelete = { onDeleteNotebook(nb.id) }
            )
        }
        folders.forEach { folder ->
            val folderNotes = filteredNotebooks.filter { it.folder == folder }
            item(key = "manage_folder_$folder") {
                Spacer(Modifier.height(6.dp))
                FolderCard(
                    name = folder,
                    itemCount = folderNotes.size,
                    isDropTarget = false,
                    onClick = { onOpenFolder(folder) },
                    onDelete = { onDeleteFolder(folder) }
                )
            }
            items(folderNotes, key = { "manage_note_${it.id}" }) { nb ->
                ManageNotebookRow(
                    notebook = nb,
                    onOpen = { onOpenNotebook(nb) },
                    onMove = { onMoveNotebook(nb) },
                    onRename = { onRenameNotebook(nb) },
                    onDelete = { onDeleteNotebook(nb.id) },
                    modifier = Modifier.padding(start = 20.dp)
                )
            }
        }
    }
}

@Composable
private fun ManageNotebookRow(
    notebook: Notebook,
    onOpen: () -> Unit,
    onMove: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(width = 36.dp, height = 46.dp)
            ) {
                CoverPreviewBox(
                    title = "",
                    design = notebook.coverDesign,
                    colorArgb = notebook.coverColorArgb,
                    imagePath = notebook.coverImagePath,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = notebook.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${notebook.pages.size} pages · ${notebook.paperSize.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Options")
                }
                DropdownMenu(expanded = menuExpanded, onDismissRequest = { menuExpanded = false }) {
                    DropdownMenuItem(
                        text = { Text("Move to Folder") },
                        onClick = {
                            menuExpanded = false
                            onMove()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Rename") },
                        onClick = {
                            menuExpanded = false
                            onRename()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLibraryState(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier.padding(32.dp)
    ) {
        Icon(
            imageVector = Icons.Default.FolderOpen,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
            modifier = Modifier.size(56.dp)
        )
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun BookOpeningOverlay(
    notebook: Notebook,
    onFinished: () -> Unit
) {
    val progress = remember(notebook.id) { Animatable(0f) }
    val density = LocalDensity.current.density

    LaunchedEffect(notebook.id) {
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 380, easing = FastOutSlowInEasing)
        )
        onFinished()
    }

    val p = progress.value
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f + p * 0.45f))
    ) {
        val scale = 0.72f + p * 0.48f
        Box(
            modifier = Modifier
                .width(240.dp)
                .aspectRatio(0.74f)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            // Inside white paper page revealed beneath the cover
            Surface(
                shape = RoundedCornerShape(10.dp),
                shadowElevation = 8.dp,
                color = Color.White,
                modifier = Modifier.fillMaxSize()
            ) {}
            // 3D flipping notebook cover
            CoverPreviewBox(
                title = notebook.title,
                design = notebook.coverDesign,
                colorArgb = notebook.coverColorArgb,
                imagePath = notebook.coverImagePath,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        rotationY = -p * 105f
                        transformOrigin = TransformOrigin(0f, 0.5f)
                        cameraDistance = 14f * density
                        alpha = (1f - (p - 0.65f).coerceAtLeast(0f) * 2.8f).coerceIn(0f, 1f)
                    }
            )
        }
    }
}
