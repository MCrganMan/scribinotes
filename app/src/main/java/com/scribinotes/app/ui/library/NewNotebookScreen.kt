package com.scribinotes.app.ui.library

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.scribinotes.app.model.CoverDesign
import com.scribinotes.app.model.PaperSizeCategory
import com.scribinotes.app.model.PaperSizeSpec
import com.scribinotes.app.model.PaperTemplate
import com.scribinotes.app.model.PaperTheme
import com.scribinotes.app.ui.editor.drawPaperTemplate
import com.scribinotes.app.ui.theme.NotebookCoverPalette
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewNotebookScreen(
    defaultFolder: String = "",
    onCopyCoverPhoto: (Uri) -> String?,
    onCreate: (
        title: String,
        folder: String,
        coverColorArgb: Long,
        coverDesign: CoverDesign,
        coverImagePath: String?,
        paperSize: PaperSizeSpec,
        template: PaperTemplate,
        paperTheme: PaperTheme
    ) -> Unit,
    onClose: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var editingCover by remember { mutableStateOf(true) }
    var coverDesign by remember { mutableStateOf(CoverDesign.CLASSIC_SPINE) }
    var coverColor by remember { mutableLongStateOf(NotebookCoverPalette.first()) }
    var coverImagePath by remember { mutableStateOf<String?>(null) }

    var sizeCategory by remember { mutableStateOf(PaperSizeCategory.ISO) }
    var paperSize by remember { mutableStateOf(PaperSizeSpec.ISO_A4) }
    var paperTheme by remember { mutableStateOf(PaperTheme.WHITE) }
    var paperTemplate by remember { mutableStateOf(PaperTemplate.RULED) }

    var isMerging by remember { mutableStateOf(false) }
    val mergeProgress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    val coverPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val path = onCopyCoverPhoto(uri)
            if (path != null) {
                coverImagePath = path
                coverDesign = CoverDesign.IMPORT_PHOTO
            }
        }
    }

    val sizesInCategory = remember(sizeCategory) {
        PaperSizeSpec.entries.filter { it.category == sizeCategory }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                    navigationIcon = {
                        IconButton(onClick = onClose, enabled = !isMerging) {
                            Icon(Icons.Default.Close, contentDescription = "Close")
                        }
                    },
                    title = {
                        Text("New Notebook", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    },
                    actions = {
                        Button(
                            enabled = !isMerging,
                            shape = RoundedCornerShape(50),
                            onClick = {
                                if (!isMerging) {
                                    isMerging = true
                                    scope.launch {
                                        mergeProgress.animateTo(
                                            targetValue = 1f,
                                            animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                                        )
                                        onCreate(
                                            title,
                                            defaultFolder,
                                            coverColor,
                                            coverDesign,
                                            coverImagePath,
                                            paperSize,
                                            paperTemplate,
                                            paperTheme
                                        )
                                    }
                                }
                            },
                            modifier = Modifier.padding(end = 8.dp)
                        ) {
                            Text("Create", fontWeight = FontWeight.SemiBold)
                        }
                    }
                )
            }
        ) { padding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(MaterialTheme.colorScheme.background)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Top Row: Cover & Paper live preview (tap either to configure!)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp)
                        .graphicsLayer { alpha = (1f - mergeProgress.value * 0.9f).coerceIn(0f, 1f) }
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = if (editingCover) 2.5.dp else 1.dp,
                                color = if (editingCover) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { editingCover = true }
                            .padding(12.dp)
                    ) {
                        CoverPreviewBox(
                            title = title.ifBlank { "Untitled" },
                            design = coverDesign,
                            colorArgb = coverColor,
                            imagePath = coverImagePath,
                            modifier = Modifier
                                .width(112.dp)
                                .aspectRatio(0.75f)
                        )
                        Text(
                            "Cover",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (editingCover) FontWeight.Bold else FontWeight.Medium,
                            color = if (editingCover) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .border(
                                width = if (!editingCover) 2.5.dp else 1.dp,
                                color = if (!editingCover) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                shape = RoundedCornerShape(18.dp)
                            )
                            .clickable { editingCover = false }
                            .padding(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(112.dp)
                                .aspectRatio((paperSize.widthPx / paperSize.heightPx).coerceIn(0.6f, 1.3f))
                                .clip(RoundedCornerShape(8.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(8.dp))
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawPaperTemplate(paperTemplate, paperTheme, size.width, size.height)
                            }
                        }
                        Text(
                            "Paper • ${paperSize.label}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (!editingCover) FontWeight.Bold else FontWeight.Medium,
                            color = if (!editingCover) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Title Input
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Notebook title") },
                    placeholder = { Text("e.g., Physics Lecture Notes") },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Segmented switcher for Cover vs Paper
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = editingCover,
                        onClick = { editingCover = true },
                        shape = RoundedCornerShape(50),
                        label = { Text("Cover Config") }
                    )
                    FilterChip(
                        selected = !editingCover,
                        onClick = { editingCover = false },
                        shape = RoundedCornerShape(50),
                        label = { Text("Paper Config") }
                    )
                }

                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        if (editingCover) {
                            Text("Cover Design", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(CoverDesign.entries) { design ->
                                    val selected = coverDesign == design
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .border(
                                                width = if (selected) 2.5.dp else 1.dp,
                                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                if (design == CoverDesign.IMPORT_PHOTO) {
                                                    coverPhotoPicker.launch("image/*")
                                                } else {
                                                    coverDesign = design
                                                }
                                            }
                                            .padding(8.dp)
                                    ) {
                                        if (design == CoverDesign.IMPORT_PHOTO) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .size(width = 58.dp, height = 74.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                            ) {
                                                Icon(Icons.Default.Image, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                            }
                                        } else {
                                            CoverPreviewBox(
                                                title = "",
                                                design = design,
                                                colorArgb = coverColor,
                                                imagePath = null,
                                                modifier = Modifier.size(width = 58.dp, height = 74.dp)
                                            )
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            design.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
                                        )
                                    }
                                }
                            }

                            if (coverDesign.supportsColor) {
                                Text("Cover Color", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    NotebookCoverPalette.forEach { color ->
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(Color(color))
                                                .border(
                                                    width = if (coverColor == color) 3.dp else 0.dp,
                                                    color = if (coverColor == color) MaterialTheme.colorScheme.primary else Color.Transparent,
                                                    shape = CircleShape
                                                )
                                                .clickable { coverColor = color }
                                        )
                                    }
                                }
                            }
                        } else {
                            Text("Paper Size Category", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PaperSizeCategory.entries) { cat ->
                                    FilterChip(
                                        selected = sizeCategory == cat,
                                        onClick = { sizeCategory = cat },
                                        shape = RoundedCornerShape(50),
                                        label = { Text(cat.label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            Text("Paper Size", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(sizesInCategory) { spec ->
                                    FilterChip(
                                        selected = paperSize == spec,
                                        onClick = { paperSize = spec },
                                        shape = RoundedCornerShape(50),
                                        label = { Text(spec.label, style = MaterialTheme.typography.labelSmall) }
                                    )
                                }
                            }

                            Text("Paper Color", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                PaperTheme.entries.forEach { theme ->
                                    FilterChip(
                                        selected = paperTheme == theme,
                                        onClick = { paperTheme = theme },
                                        shape = RoundedCornerShape(50),
                                        label = { Text(theme.label) }
                                    )
                                }
                            }

                            Text("Paper Template", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PaperTemplate.entries) { tmpl ->
                                    FilterChip(
                                        selected = paperTemplate == tmpl,
                                        onClick = { paperTemplate = tmpl },
                                        shape = RoundedCornerShape(50),
                                        label = { Text(tmpl.label) }
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }

        // Merge-to-Center Create Animation Overlay
        if (isMerging) {
            val p = mergeProgress.value
            val offsetX = (1f - p) * 90f
            val scaleUp = 1f + p * 1.45f
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background.copy(alpha = (0.35f + p * 0.65f).coerceIn(0f, 1f)))
            ) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .aspectRatio(0.75f)
                        .graphicsLayer {
                            translationX = offsetX
                            scaleX = scaleUp
                            scaleY = scaleUp
                            alpha = (1f - (p - 0.72f).coerceAtLeast(0f) / 0.28f).coerceIn(0f, 1f)
                        }
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(paperTheme.backgroundArgb))
                )
                CoverPreviewBox(
                    title = title.ifBlank { "Untitled" },
                    design = coverDesign,
                    colorArgb = coverColor,
                    imagePath = coverImagePath,
                    modifier = Modifier
                        .width(120.dp)
                        .aspectRatio(0.75f)
                        .graphicsLayer {
                            translationX = -offsetX
                            scaleX = scaleUp
                            scaleY = scaleUp
                            alpha = (1f - (p - 0.72f).coerceAtLeast(0f) / 0.28f).coerceIn(0f, 1f)
                        }
                )
            }
        }
    }
}

@Composable
fun CoverPreviewBox(
    title: String,
    design: CoverDesign,
    colorArgb: Long,
    imagePath: String?,
    modifier: Modifier = Modifier
) {
    val coverColor = Color(colorArgb)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(coverColor)
    ) {
        if (design == CoverDesign.IMPORT_PHOTO && imagePath != null) {
            val bmp = remember(imagePath) {
                runCatching { BitmapFactory.decodeFile(imagePath)?.asImageBitmap() }.getOrNull()
            }
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = "Custom cover",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            when (design) {
                CoverDesign.CLASSIC_SPINE -> {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(10.dp)
                            .background(Color.Black.copy(alpha = 0.22f))
                    )
                }
                CoverDesign.GRID_LEATHER -> {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val step = 14f
                        var x = step
                        while (x < size.width) {
                            drawLine(Color.White.copy(alpha = 0.14f), androidx.compose.ui.geometry.Offset(x, 0f), androidx.compose.ui.geometry.Offset(x, size.height), 1f)
                            x += step
                        }
                        var y = step
                        while (y < size.height) {
                            drawLine(Color.White.copy(alpha = 0.14f), androidx.compose.ui.geometry.Offset(0f, y), androidx.compose.ui.geometry.Offset(size.width, y), 1f)
                            y += step
                        }
                    }
                }
                CoverDesign.PASTEL_BAND -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(0.35f)
                            .align(Alignment.BottomCenter)
                            .background(Color.White.copy(alpha = 0.28f))
                    )
                }
                CoverDesign.RIBBON -> {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(8.dp)
                            .align(Alignment.CenterEnd)
                            .padding(end = 12.dp)
                            .background(Color(0xFFF2C94CL))
                    )
                }
                CoverDesign.MINIMAL, CoverDesign.IMPORT_PHOTO -> Unit
            }
        }

        if (title.isNotBlank()) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color.White.copy(alpha = 0.88f),
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(horizontal = 8.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1F2933),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                )
            }
        }
    }
}
