package com.nessuno6.snapswipe.ui.oneui

import android.graphics.Typeface
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

object OneUiGray {
    val G01 = Color(0xFFFCFCFF)
    val G05 = Color(0xFFF3F3F5)
    val G10 = Color(0xFFE9E9EC)
    val G15 = Color(0xFFE4E4E7)
    val G20 = Color(0xFFCCCCCE)
    val G30 = Color(0xFFB7B7BB)
    val G40 = Color(0xFFA3A3A7)
    val G50 = Color(0xFF848487)
    val G60 = Color(0xFF636368)
    val G70 = Color(0xFF4D4D52)
    val G80 = Color(0xFF3A3A3D)
    val G90 = Color(0xFF252528)
    val G95 = Color(0xFF17171A)
    val G100 = Color(0xFF010102)
}

@Immutable
data class OneUiColors(
    val isDark: Boolean,
    val isM3Expressive: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceContainer: Color,
    val surfaceContainerHigh: Color,
    val onSurface: Color,
    val onSurfaceVariant: Color,
    val onSurfaceTertiary: Color,
    val divider: Color,
    val glass: Color,
    val glassTint: Color,
    val glassRim: Color,
    val pressed: Color,
    val selectedCapsule: Color,
    val scrim: Color,
    val toast: Color,
    val onToast: Color,
    val accent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val positive: Color,
    val negative: Color,
    val warning: Color,
)

val OneUiLightColors = OneUiColors(
    isDark = false,
    isM3Expressive = false,
    background = OneUiGray.G05,
    surface = OneUiGray.G01,
    surfaceContainer = OneUiGray.G15,
    surfaceContainerHigh = OneUiGray.G20,
    onSurface = OneUiGray.G100,
    onSurfaceVariant = OneUiGray.G60,
    onSurfaceTertiary = OneUiGray.G50,
    divider = Color(0x14000000),
    glass = Color(0xCCFCFCFF),
    glassTint = Color.Transparent,
    glassRim = Color(0x0D000000),
    pressed = Color(0x1A000000),
    selectedCapsule = Color(0x21000000),
    scrim = Color(0x0D000000),
    toast = Color(0xF23A3A3D),
    onToast = OneUiGray.G01,
    accent = Color(0xFF387AFF),
    accentContainer = Color(0x1F387AFF),
    onAccentContainer = Color(0xFF387AFF),
    positive = Color(0xFF25B871),
    negative = Color(0xFFE8453C),
    warning = Color(0xFFF59E1B),
)

val OneUiDarkColors = OneUiColors(
    isDark = true,
    isM3Expressive = false,
    background = OneUiGray.G100,
    surface = OneUiGray.G95,
    surfaceContainer = OneUiGray.G90,
    surfaceContainerHigh = OneUiGray.G80,
    onSurface = OneUiGray.G01,
    onSurfaceVariant = OneUiGray.G40,
    onSurfaceTertiary = OneUiGray.G50,
    divider = Color(0x1AFFFFFF),
    glass = Color(0xCC3A3A3D),
    glassTint = Color(0x1AFFFFFF),
    glassRim = Color(0x1FFFFFFF),
    pressed = Color(0x33FFFFFF),
    selectedCapsule = Color(0x3DFFFFFF),
    scrim = Color(0x0D000000),
    toast = Color(0xF24D4D52),
    onToast = OneUiGray.G01,
    accent = Color(0xFF528BFF),
    accentContainer = Color(0x29528BFF),
    onAccentContainer = Color(0xFF9AC0FF),
    positive = Color(0xFF25B871),
    negative = Color(0xFFFF6B61),
    warning = Color(0xFFFFB547),
)

object OneUiShapes {
    val Capsule = CircleShape
    val Card = RoundedCornerShape(26.dp)
    val ExpressiveCard = RoundedCornerShape(30.dp)
    val Panel = RoundedCornerShape(28.dp)
    val TileSmall = RoundedCornerShape(16.dp)
    val Thumb = RoundedCornerShape(12.dp)
}

object OneUiDimens {
    val PageMargin = 10.dp
    val TopPillHeight = 48.dp
    val TopPillTopOffset = 10.dp
    val TopPillEndMargin = 12.dp
    val BottomNavHeight = 56.dp
    val BottomNavOffset = 8.dp
    val ActionSlot = 40.dp
    val EdgeVeilBottom = 117.dp
    val EdgeVeilTopExtra = 35.dp
    val ElevationMd = 4.dp
    val IconSize = 24.dp
    val ListRowSingle = 56.dp
    val ListRowDouble = 68.dp
}

@Immutable
data class OneUiType(
    val hero: TextStyle,
    val heroSubtitle: TextStyle,
    val toolbarTitle: TextStyle,
    val subpageTitle: TextStyle,
    val sectionHeader: TextStyle,
    val sectionLabel: TextStyle,
    val listPrimary: TextStyle,
    val listSecondary: TextStyle,
    val body: TextStyle,
    val button: TextStyle,
    val chip: TextStyle,
    val caption: TextStyle,
)

@OptIn(ExperimentalTextApi::class)
private val SamsungOneUiSansFontFamily: FontFamily by lazy {
    val vfFile = File("/system/fonts/OneUISans-VF.ttf")
    if (vfFile.exists() && vfFile.canRead()) {
        runCatching {
            FontFamily(
                Font(vfFile, FontWeight.Light, variationSettings = FontVariation.Settings(FontVariation.weight(300))),
                Font(vfFile, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
                Font(vfFile, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
                Font(vfFile, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
                Font(vfFile, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
            )
        }.getOrElse {
            runCatching { FontFamily(Typeface.create("sec", Typeface.NORMAL)) }.getOrDefault(FontFamily.Default)
        }
    } else {
        runCatching { FontFamily(Typeface.create("sec", Typeface.NORMAL)) }.getOrDefault(FontFamily.Default)
    }
}

private fun ts(family: FontFamily, size: Int, weight: FontWeight, line: Int) =
    TextStyle(fontFamily = family, fontSize = size.sp, fontWeight = weight, lineHeight = line.sp)

private fun buildTypography(family: FontFamily) = OneUiType(
    hero = ts(family, 32, FontWeight.Bold, 38),
    heroSubtitle = ts(family, 14, FontWeight.Normal, 20),
    toolbarTitle = ts(family, 20, FontWeight.Bold, 26),
    subpageTitle = ts(family, 19, FontWeight.SemiBold, 24),
    sectionHeader = ts(family, 18, FontWeight.Bold, 24),
    sectionLabel = ts(family, 13, FontWeight.Medium, 18),
    listPrimary = ts(family, 17, FontWeight.Normal, 22),
    listSecondary = ts(family, 13, FontWeight.Normal, 18),
    body = ts(family, 15, FontWeight.Normal, 22),
    button = ts(family, 15, FontWeight.SemiBold, 20),
    chip = ts(family, 14, FontWeight.Medium, 18),
    caption = ts(family, 12, FontWeight.Normal, 16),
)

val OneUiTypography = buildTypography(SamsungOneUiSansFontFamily)
val M3ExpressiveTypography = buildTypography(FontFamily.SansSerif)

val LocalOneUiColors = staticCompositionLocalOf { OneUiLightColors }
val LocalOneUiType = staticCompositionLocalOf { OneUiTypography }

object OneUi {
    val colors: OneUiColors @Composable @ReadOnlyComposable get() = LocalOneUiColors.current
    val type: OneUiType @Composable @ReadOnlyComposable get() = LocalOneUiType.current
}

private val M3EFallbackLight = lightColorScheme(
    primary = Color(0xFF5B4BDB),
    onPrimary = Color(0xFFFCFCFF),
    primaryContainer = Color(0xFFE5DEFF),
    onPrimaryContainer = Color(0xFF1A0662),
    secondary = Color(0xFF006B58),
    secondaryContainer = Color(0xFFA7F2DD),
    onSecondaryContainer = Color(0xFF002019),
    error = Color(0xFFBA1A1A),
    background = Color(0xFFF6F2FA),
    surface = Color(0xFFFCFAFF),
    surfaceContainer = Color(0xFFEDE8F4),
    surfaceContainerHigh = Color(0xFFE4DEF0),
    onBackground = Color(0xFF1B1B21),
    onSurface = Color(0xFF1B1B21),
    onSurfaceVariant = Color(0xFF47464F),
    outlineVariant = Color(0xFFC8C5D0),
)

private val M3EFallbackDark = darkColorScheme(
    primary = Color(0xFFC8BFFF),
    onPrimary = Color(0xFF2E1A86),
    primaryContainer = Color(0xFF4433C1),
    onPrimaryContainer = Color(0xFFE5DEFF),
    secondary = Color(0xFF8BD5C1),
    secondaryContainer = Color(0xFF005142),
    onSecondaryContainer = Color(0xFFA7F2DD),
    error = Color(0xFFFFB4AB),
    background = Color(0xFF121118),
    surface = Color(0xFF1C1B24),
    surfaceContainer = Color(0xFF252430),
    surfaceContainerHigh = Color(0xFF302E3D),
    onBackground = Color(0xFFE6E1EC),
    onSurface = Color(0xFFE6E1EC),
    onSurfaceVariant = Color(0xFFC8C5D0),
    outlineVariant = Color(0xFF47464F),
)

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun OneUiTheme(
    useM3Expressive: Boolean = true,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current

    if (useM3Expressive) {
        val m3Scheme = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && darkTheme -> dynamicDarkColorScheme(context)
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !darkTheme -> dynamicLightColorScheme(context)
            darkTheme -> M3EFallbackDark
            else -> M3EFallbackLight
        }
        val expressiveColors = OneUiColors(
            isDark = darkTheme,
            isM3Expressive = true,
            background = m3Scheme.background,
            surface = m3Scheme.surfaceContainerLow,
            surfaceContainer = m3Scheme.surfaceContainerHigh,
            surfaceContainerHigh = m3Scheme.surfaceContainerHighest,
            onSurface = m3Scheme.onSurface,
            onSurfaceVariant = m3Scheme.onSurfaceVariant,
            onSurfaceTertiary = m3Scheme.onSurfaceVariant.copy(alpha = 0.65f),
            divider = m3Scheme.outlineVariant.copy(alpha = 0.45f),
            glass = m3Scheme.surfaceContainerHigh,
            glassTint = Color.Transparent,
            glassRim = m3Scheme.outlineVariant.copy(alpha = 0.35f),
            pressed = m3Scheme.primary.copy(alpha = 0.14f),
            selectedCapsule = m3Scheme.secondaryContainer,
            scrim = Color(0x33000000),
            toast = m3Scheme.inverseSurface,
            onToast = m3Scheme.inverseOnSurface,
            accent = m3Scheme.primary,
            accentContainer = m3Scheme.primaryContainer,
            onAccentContainer = m3Scheme.onPrimaryContainer,
            positive = if (darkTheme) Color(0xFF6ADBA3) else Color(0xFF188652),
            negative = m3Scheme.error,
            warning = if (darkTheme) Color(0xFFFFB547) else Color(0xFFD9820B),
        )
        CompositionLocalProvider(
            LocalOneUiColors provides expressiveColors,
            LocalOneUiType provides M3ExpressiveTypography,
        ) {
            MaterialExpressiveTheme(
                colorScheme = m3Scheme,
                motionScheme = MotionScheme.expressive(),
                content = content,
            )
        }
    } else {
        val c = if (darkTheme) OneUiDarkColors else OneUiLightColors
        val m3 = if (darkTheme) {
            darkColorScheme(
                primary = c.accent,
                background = c.background,
                surface = c.surface,
                surfaceContainer = c.surfaceContainer,
                onBackground = c.onSurface,
                onSurface = c.onSurface,
                onSurfaceVariant = c.onSurfaceVariant,
                outlineVariant = c.divider,
            )
        } else {
            lightColorScheme(
                primary = c.accent,
                background = c.background,
                surface = c.surface,
                surfaceContainer = c.surfaceContainer,
                onBackground = c.onSurface,
                onSurface = c.onSurface,
                onSurfaceVariant = c.onSurfaceVariant,
                outlineVariant = c.divider,
            )
        }
        CompositionLocalProvider(
            LocalOneUiColors provides c,
            LocalOneUiType provides OneUiTypography,
        ) {
            MaterialTheme(colorScheme = m3, content = content)
        }
    }
}
