package com.scribinotes.app.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scribinotes.app.model.CastingBackground
import com.scribinotes.app.model.CastingMode
import com.scribinotes.app.model.PageLayoutMode
import com.scribinotes.app.model.ScrollDirection
import com.scribinotes.app.model.ToolbarPosition
import com.scribinotes.app.ui.theme.AppColorPalette
import com.scribinotes.app.ui.theme.AppThemeMode
import com.scribinotes.app.ui.theme.ColorPalettePickerSection

@Composable
fun SettingsScreen(
    appColorPalette: AppColorPalette,
    appThemeMode: AppThemeMode,
    scrollDirection: ScrollDirection,
    pageLayoutMode: PageLayoutMode,
    seamlessPageContinuation: Boolean,
    toolbarPosition: ToolbarPosition,
    stylusOnlyMode: Boolean,
    castingEnabled: Boolean,
    castingMode: CastingMode,
    castingBackground: CastingBackground,
    onSelectAppColorPalette: (AppColorPalette) -> Unit,
    onSelectAppThemeMode: (AppThemeMode) -> Unit,
    onSetScrollDirection: (ScrollDirection) -> Unit,
    onSetPageLayoutMode: (PageLayoutMode) -> Unit,
    onSetSeamlessPageContinuation: (Boolean) -> Unit,
    onSetToolbarPosition: (ToolbarPosition) -> Unit,
    onSetStylusOnlyMode: (Boolean) -> Unit,
    onSetCastingEnabled: (Boolean) -> Unit,
    onSetCastingMode: (CastingMode) -> Unit,
    onSetCastingBackground: (CastingBackground) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        item {
            SettingsCard(title = "Appearance & Color Palette") {
                ColorPalettePickerSection(
                    selectedPalette = appColorPalette,
                    selectedThemeMode = appThemeMode,
                    onSelectPalette = onSelectAppColorPalette,
                    onSelectThemeMode = onSelectAppThemeMode
                )
            }
        }

        item {
            SettingsCard(title = "Editor & Navigation") {
                Text("Toolbar Dock Position", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ToolbarPosition.entries) { pos ->
                        FilterChip(
                            selected = toolbarPosition == pos,
                            onClick = { onSetToolbarPosition(pos) },
                            shape = RoundedCornerShape(50),
                            label = { Text(pos.label, style = MaterialTheme.typography.labelMedium) }
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text("Scroll Direction", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ScrollDirection.entries.forEach { dir ->
                        FilterChip(
                            selected = scrollDirection == dir,
                            onClick = { onSetScrollDirection(dir) },
                            shape = RoundedCornerShape(50),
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
                            shape = RoundedCornerShape(50),
                            label = { Text(mode.label) }
                        )
                    }
                }

                SettingsToggleRow(
                    title = "Seamless Page Continuation",
                    subtitle = "Reveal previous & next pages side-by-side when zoomed past 100% (120% on tablets).",
                    checked = seamlessPageContinuation,
                    onCheckedChange = onSetSeamlessPageContinuation
                )
            }
        }

        item {
            SettingsCard(title = "Stylus & Palm Rejection") {
                SettingsToggleRow(
                    title = "Stylus-Only Mode",
                    subtitle = "Stylus draws & erases; fingers pan, scroll, and zoom.",
                    checked = stylusOnlyMode,
                    onCheckedChange = onSetStylusOnlyMode
                )
            }
        }

        item {
            SettingsCard(title = "Casting Mode") {
                SettingsToggleRow(
                    title = "Enable External Display Casting",
                    subtitle = "Automatically returns to normal when leaving a note or switching apps.",
                    checked = castingEnabled,
                    onCheckedChange = onSetCastingEnabled
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text("Display Mode", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CastingMode.entries.chunked(2).forEach { rowModes ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            rowModes.forEach { mode ->
                                FilterChip(
                                    selected = castingMode == mode,
                                    onClick = { onSetCastingMode(mode) },
                                    shape = RoundedCornerShape(14.dp),
                                    label = { Text(mode.label, style = MaterialTheme.typography.labelMedium) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
                Text(
                    text = castingMode.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Text("External Backdrop", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CastingBackground.entries.forEach { bg ->
                        FilterChip(
                            selected = castingBackground == bg,
                            onClick = { onSetCastingBackground(bg) },
                            shape = RoundedCornerShape(50),
                            label = { Text(bg.label) }
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(24.dp))
            Text(
                text = "ScribiNotes v1 • Beta 2",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp)
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            content()
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp)
        ) {
            Text(title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
