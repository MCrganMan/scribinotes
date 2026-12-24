package com.scribinotes.app.ui.theme

import android.os.Build
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.scribinotes.app.R

val SlateBlue = Color(0xFF2B5B84)
val WarmPaper = Color(0xFFF6F3EC)
val InkCharcoal = Color(0xFF1F2933)
val SoftBorder = Color(0xFFD9E2EC)

enum class AppThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class AppColorPalette(
    val label: String,
    val previewPrimary: Color,
    val previewContainer: Color,
    val previewTertiary: Color
) {
    DYNAMIC("Dynamic", Color(0xFF6750A4), Color(0xFFEADDFF), Color(0xFF7D5260)),
    EXPRESSIVE_INDIGO("Indigo", Color(0xFF4355B9), Color(0xFFDEE1FF), Color(0xFF73517A)),
    OCEAN_SLATE("Slate", Color(0xFF2B5B84), Color(0xFFD6E4F0), Color(0xFF8B5E3C)),
    FOREST_SAGE("Sage", Color(0xFF2B6A4E), Color(0xFFB7F1D0), Color(0xFF3E6373)),
    TERRACOTTA("Coral", Color(0xFFA8442A), Color(0xFFFFDBD1), Color(0xFF6E5D2E)),
    BERRY_PLUM("Berry", Color(0xFF843B72), Color(0xFFFFD7F0), Color(0xFF805158))
}

val GoogleSansFontFamily = FontFamily(
    Font(R.font.google_sans_regular, FontWeight.Normal),
    Font(R.font.google_sans_medium, FontWeight.Medium),
    Font(R.font.google_sans_semibold, FontWeight.SemiBold),
    Font(R.font.google_sans_bold, FontWeight.Bold)
)

private val DefaultTypography = Typography()

val ScribiTypography = Typography(
    displayLarge = DefaultTypography.displayLarge.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.Bold),
    displayMedium = DefaultTypography.displayMedium.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.Bold),
    displaySmall = DefaultTypography.displaySmall.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.SemiBold),
    headlineLarge = DefaultTypography.headlineLarge.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.Bold),
    headlineMedium = DefaultTypography.headlineMedium.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.SemiBold),
    headlineSmall = DefaultTypography.headlineSmall.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.SemiBold),
    titleLarge = DefaultTypography.titleLarge.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.SemiBold),
    titleMedium = DefaultTypography.titleMedium.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.SemiBold),
    titleSmall = DefaultTypography.titleSmall.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.Medium),
    bodyLarge = DefaultTypography.bodyLarge.copy(fontFamily = GoogleSansFontFamily),
    bodyMedium = DefaultTypography.bodyMedium.copy(fontFamily = GoogleSansFontFamily),
    bodySmall = DefaultTypography.bodySmall.copy(fontFamily = GoogleSansFontFamily),
    labelLarge = DefaultTypography.labelLarge.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.SemiBold),
    labelMedium = DefaultTypography.labelMedium.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.Medium),
    labelSmall = DefaultTypography.labelSmall.copy(fontFamily = GoogleSansFontFamily, fontWeight = FontWeight.Medium)
)

val ScribiExpressiveShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

private val IndigoLight = lightColorScheme(
    primary = Color(0xFF4355B9),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDEE1FF),
    onPrimaryContainer = Color(0xFF00105C),
    secondary = Color(0xFF5B5D72),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0E1F9),
    onSecondaryContainer = Color(0xFF181A2C),
    tertiary = Color(0xFF73517A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFED6FF),
    onTertiaryContainer = Color(0xFF2B0E33),
    background = Color(0xFFFBF8FF),
    onBackground = Color(0xFF1B1B21),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF1B1B21),
    surfaceVariant = Color(0xFFE4E1EC),
    onSurfaceVariant = Color(0xFF46464F),
    surfaceContainerLow = Color(0xFFF5F2FA),
    surfaceContainer = Color(0xFFEFEDF5),
    surfaceContainerHigh = Color(0xFFE9E7EF),
    outline = Color(0xFFC7C5D0),
    outlineVariant = Color(0xFFE4E1EC)
)

private val IndigoDark = darkColorScheme(
    primary = Color(0xFFBAC3FF),
    onPrimary = Color(0xFF0E218A),
    primaryContainer = Color(0xFF293CA0),
    onPrimaryContainer = Color(0xFFDEE1FF),
    secondary = Color(0xFFC4C5DD),
    onSecondary = Color(0xFF2D2F42),
    secondaryContainer = Color(0xFF434659),
    onSecondaryContainer = Color(0xFFE0E1F9),
    tertiary = Color(0xFFE1B7E6),
    onTertiary = Color(0xFF422349),
    tertiaryContainer = Color(0xFF5A3961),
    onTertiaryContainer = Color(0xFFFED6FF),
    background = Color(0xFF131318),
    onBackground = Color(0xFFE4E1E9),
    surface = Color(0xFF1B1B21),
    onSurface = Color(0xFFE4E1E9),
    surfaceVariant = Color(0xFF46464F),
    onSurfaceVariant = Color(0xFFC7C5D0),
    surfaceContainerLow = Color(0xFF1B1B21),
    surfaceContainer = Color(0xFF1F1F25),
    surfaceContainerHigh = Color(0xFF2A2930),
    outline = Color(0xFF5E5D67),
    outlineVariant = Color(0xFF46464F)
)

private val SlateLight = lightColorScheme(
    primary = SlateBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD6E4F0),
    onPrimaryContainer = Color(0xFF102A43),
    secondary = Color(0xFF5C7C99),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFDCE7F1),
    onSecondaryContainer = Color(0xFF1B3044),
    tertiary = Color(0xFF8B5E3C),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFBE1CC),
    onTertiaryContainer = Color(0xFF331C08),
    background = WarmPaper,
    onBackground = InkCharcoal,
    surface = Color.White,
    onSurface = InkCharcoal,
    surfaceVariant = Color(0xFFECE8DF),
    onSurfaceVariant = Color(0xFF52606D),
    surfaceContainerLow = Color(0xFFF2EFE7),
    surfaceContainer = Color(0xFFECE8DF),
    surfaceContainerHigh = Color(0xFFE6E1D7),
    outline = SoftBorder,
    outlineVariant = Color(0xFFE6E1D7)
)

private val SlateDark = darkColorScheme(
    primary = Color(0xFF9AC9F2),
    onPrimary = Color(0xFF003252),
    primaryContainer = Color(0xFF1A466B),
    onPrimaryContainer = Color(0xFFD6E4F0),
    secondary = Color(0xFFB3C9DE),
    onSecondary = Color(0xFF23394D),
    secondaryContainer = Color(0xFF384F64),
    onSecondaryContainer = Color(0xFFDCE7F1),
    tertiary = Color(0xFFE9BA96),
    onTertiary = Color(0xFF4B280D),
    tertiaryContainer = Color(0xFF693E1E),
    onTertiaryContainer = Color(0xFFFBE1CC),
    background = Color(0xFF121518),
    onBackground = Color(0xFFE2E6EB),
    surface = Color(0xFF1A1E23),
    onSurface = Color(0xFFE2E6EB),
    surfaceVariant = Color(0xFF414A54),
    onSurfaceVariant = Color(0xFFC1CBD4),
    surfaceContainerLow = Color(0xFF1A1E23),
    surfaceContainer = Color(0xFF1F242A),
    surfaceContainerHigh = Color(0xFF293038),
    outline = Color(0xFF55606B),
    outlineVariant = Color(0xFF414A54)
)

private val SageLight = lightColorScheme(
    primary = Color(0xFF2B6A4E),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFB7F1D0),
    onPrimaryContainer = Color(0xFF002114),
    secondary = Color(0xFF4E6356),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1E8D8),
    onSecondaryContainer = Color(0xFF0C1F15),
    tertiary = Color(0xFF3E6373),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC2E8FA),
    onTertiaryContainer = Color(0xFF001F29),
    background = Color(0xFFF6FBF6),
    onBackground = Color(0xFF171D19),
    surface = Color.White,
    onSurface = Color(0xFF171D19),
    surfaceVariant = Color(0xFFDBE5DD),
    onSurfaceVariant = Color(0xFF404943),
    surfaceContainerLow = Color(0xFFF0F5F0),
    surfaceContainer = Color(0xFFEAEFEA),
    surfaceContainerHigh = Color(0xFFE4EAE4),
    outline = Color(0xFFBFC9C1),
    outlineVariant = Color(0xFFDBE5DD)
)

private val SageDark = darkColorScheme(
    primary = Color(0xFF9BD4B4),
    onPrimary = Color(0xFF003824),
    primaryContainer = Color(0xFF0E5137),
    onPrimaryContainer = Color(0xFFB7F1D0),
    secondary = Color(0xFFB5CCBC),
    onSecondary = Color(0xFF203529),
    secondaryContainer = Color(0xFF374B3F),
    onSecondaryContainer = Color(0xFFD1E8D8),
    tertiary = Color(0xFFA6CCDD),
    onTertiary = Color(0xFF093543),
    tertiaryContainer = Color(0xFF254B5A),
    onTertiaryContainer = Color(0xFFC2E8FA),
    background = Color(0xFF101512),
    onBackground = Color(0xFFE0E4DF),
    surface = Color(0xFF171D19),
    onSurface = Color(0xFFE0E4DF),
    surfaceVariant = Color(0xFF404943),
    onSurfaceVariant = Color(0xFFBFC9C1),
    surfaceContainerLow = Color(0xFF171D19),
    surfaceContainer = Color(0xFF1C231E),
    surfaceContainerHigh = Color(0xFF262D28),
    outline = Color(0xFF59645C),
    outlineVariant = Color(0xFF404943)
)

private val CoralLight = lightColorScheme(
    primary = Color(0xFFA8442A),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDBD1),
    onPrimaryContainer = Color(0xFF3B0900),
    secondary = Color(0xFF77564E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFDBD1),
    onSecondaryContainer = Color(0xFF2C150F),
    tertiary = Color(0xFF6E5D2E),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF9E0A6),
    onTertiaryContainer = Color(0xFF241A00),
    background = Color(0xFFFFF8F6),
    onBackground = Color(0xFF231917),
    surface = Color.White,
    onSurface = Color(0xFF231917),
    surfaceVariant = Color(0xFFF5DDD7),
    onSurfaceVariant = Color(0xFF53433F),
    surfaceContainerLow = Color(0xFFFFF1ED),
    surfaceContainer = Color(0xFFFCEAE5),
    surfaceContainerHigh = Color(0xFFF6E4DF),
    outline = Color(0xFFD8C2BC),
    outlineVariant = Color(0xFFF5DDD7)
)

private val CoralDark = darkColorScheme(
    primary = Color(0xFFFFB5A0),
    onPrimary = Color(0xFF601400),
    primaryContainer = Color(0xFF862A13),
    onPrimaryContainer = Color(0xFFFFDBD1),
    secondary = Color(0xFFE7BDB2),
    onSecondary = Color(0xFF442A22),
    secondaryContainer = Color(0xFF5D3F38),
    onSecondaryContainer = Color(0xFFFFDBD1),
    tertiary = Color(0xFFDCC48C),
    onTertiary = Color(0xFF3C2F04),
    tertiaryContainer = Color(0xFF554519),
    onTertiaryContainer = Color(0xFFF9E0A6),
    background = Color(0xFF1A110F),
    onBackground = Color(0xFFF1DFDA),
    surface = Color(0xFF231917),
    onSurface = Color(0xFFF1DFDA),
    surfaceVariant = Color(0xFF53433F),
    onSurfaceVariant = Color(0xFFD8C2BC),
    surfaceContainerLow = Color(0xFF231917),
    surfaceContainer = Color(0xFF281E1C),
    surfaceContainerHigh = Color(0xFF332825),
    outline = Color(0xFF6F5C57),
    outlineVariant = Color(0xFF53433F)
)

private val BerryLight = lightColorScheme(
    primary = Color(0xFF843B72),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD7F0),
    onPrimaryContainer = Color(0xFF36002E),
    secondary = Color(0xFF6E5866),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF8DBEC),
    onSecondaryContainer = Color(0xFF271622),
    tertiary = Color(0xFF805158),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFD9DE),
    onTertiaryContainer = Color(0xFF321017),
    background = Color(0xFFFFF7FA),
    onBackground = Color(0xFF21191F),
    surface = Color.White,
    onSurface = Color(0xFF21191F),
    surfaceVariant = Color(0xFFEEDEE7),
    onSurfaceVariant = Color(0xFF4F444B),
    surfaceContainerLow = Color(0xFFFCF0F6),
    surfaceContainer = Color(0xFFF6EAF0),
    surfaceContainerHigh = Color(0xFFF0E4EA),
    outline = Color(0xFFD2C2CC),
    outlineVariant = Color(0xFFEEDEE7)
)

private val BerryDark = darkColorScheme(
    primary = Color(0xFFF7B0E2),
    onPrimary = Color(0xFF500A42),
    primaryContainer = Color(0xFF692259),
    onPrimaryContainer = Color(0xFFFFD7F0),
    secondary = Color(0xFFDBBFCE),
    onSecondary = Color(0xFF3E2B37),
    secondaryContainer = Color(0xFF55414E),
    onSecondaryContainer = Color(0xFFF8DBEC),
    tertiary = Color(0xFFF2B7C0),
    onTertiary = Color(0xFF4B252B),
    tertiaryContainer = Color(0xFF653B41),
    onTertiaryContainer = Color(0xFFFFD9DE),
    background = Color(0xFF181116),
    onBackground = Color(0xFFECDFE7),
    surface = Color(0xFF21191F),
    onSurface = Color(0xFFECDFE7),
    surfaceVariant = Color(0xFF4F444B),
    onSurfaceVariant = Color(0xFFD2C2CC),
    surfaceContainerLow = Color(0xFF21191F),
    surfaceContainer = Color(0xFF261E24),
    surfaceContainerHigh = Color(0xFF30282E),
    outline = Color(0xFF6A5B64),
    outlineVariant = Color(0xFF4F444B)
)

val NotebookCoverPalette = listOf(
    0xFF2B5B84L, // Slate Blue
    0xFF3E7C67L, // Forest Teal
    0xFFB85C38L, // Terracotta
    0xFF5D4E8EL, // Plum
    0xFFC29B38L, // Ochre
    0xFF334E68L  // Deep Navy
)

val InkPalette = listOf(
    0xFF1F2933L, // Charcoal
    0xFF2B5B84L, // Blue
    0xFFD64545L, // Red
    0xFF2F855AL, // Green
    0xFF6B46C1L, // Purple
    0xFFD69E2EL, // Amber
    0xFFFFFFFFL  // White
)

val HighlighterPalette = listOf(
    0xFFFFE066L, // Yellow
    0xFF9AE6B4L, // Mint
    0xFF90CDF4L, // Sky
    0xFFFBB6CEL, // Pink
    0xFFFBD38DL  // Peach
)

@Composable
fun ScribiNotesTheme(
    palette: AppColorPalette = AppColorPalette.DYNAMIC,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = when (themeMode) {
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme: ColorScheme = when (palette) {
        AppColorPalette.DYNAMIC -> {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            } else {
                if (darkTheme) IndigoDark else IndigoLight
            }
        }
        AppColorPalette.EXPRESSIVE_INDIGO -> if (darkTheme) IndigoDark else IndigoLight
        AppColorPalette.OCEAN_SLATE -> if (darkTheme) SlateDark else SlateLight
        AppColorPalette.FOREST_SAGE -> if (darkTheme) SageDark else SageLight
        AppColorPalette.TERRACOTTA -> if (darkTheme) CoralDark else CoralLight
        AppColorPalette.BERRY_PLUM -> if (darkTheme) BerryDark else BerryLight
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = ScribiTypography,
        shapes = ScribiExpressiveShapes,
        content = content
    )
}

@Composable
fun ColorPalettePickerSection(
    selectedPalette: AppColorPalette,
    selectedThemeMode: AppThemeMode,
    onSelectPalette: (AppColorPalette) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Text(
            text = "Theme Mode",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AppThemeMode.entries.forEach { mode ->
                FilterChip(
                    selected = selectedThemeMode == mode,
                    onClick = { onSelectThemeMode(mode) },
                    shape = RoundedCornerShape(50),
                    label = {
                        Text(mode.label, style = MaterialTheme.typography.labelMedium)
                    }
                )
            }
        }

        Text(
            text = "Color Palette",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )

        // Plain Rows of 3 swatches (ZERO Lazy* so it works safely inside dialogs and menus)
        AppColorPalette.entries.chunked(3).forEach { rowItems ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                rowItems.forEach { palette ->
                    val isSelected = palette == selectedPalette
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { onSelectPalette(palette) }
                            .padding(vertical = 6.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (isSelected) 3.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    shape = CircleShape
                                )
                                .padding(3.dp)
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape)
                            ) {
                                val w = size.width
                                val h = size.height
                                // Top half primary
                                drawArc(
                                    color = palette.previewPrimary,
                                    startAngle = 180f,
                                    sweepAngle = 180f,
                                    useCenter = true,
                                    topLeft = Offset.Zero,
                                    size = Size(w, h)
                                )
                                // Bottom-left container
                                drawArc(
                                    color = palette.previewContainer,
                                    startAngle = 90f,
                                    sweepAngle = 90f,
                                    useCenter = true,
                                    topLeft = Offset.Zero,
                                    size = Size(w, h)
                                )
                                // Bottom-right tertiary
                                drawArc(
                                    color = palette.previewTertiary,
                                    startAngle = 0f,
                                    sweepAngle = 90f,
                                    useCenter = true,
                                    topLeft = Offset.Zero,
                                    size = Size(w, h)
                                )
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else if (palette == AppColorPalette.DYNAMIC) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "Dynamic",
                                    tint = Color.White.copy(alpha = 0.9f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                        Text(
                            text = palette.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
