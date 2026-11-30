package com.papic.vault.core.designsystem

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Immutable
data class PapicPalette(
    val isLight: Boolean,
    val backgroundPrimary: Color,
    val backgroundSecondary: Color,
    val backgroundElevated: Color,
    val surfacePrimary: Color,
    val surfaceSecondary: Color,
    val surfaceCard: Color,
    val surfaceCardStrong: Color,
    val surfaceModal: Color,
    val surfaceInput: Color,
    val surfaceGlass: Color,
    val surfaceInverse: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val textDisabled: Color,
    val textOnInverse: Color,
    val textLink: Color,
    val accentPrimary: Color,
    val accentSecondary: Color,
    val interactiveFocus: Color,
    val interactivePressed: Color,
    val interactiveSelected: Color,
    val borderSubtle: Color,
    val borderDefault: Color,
    val borderStrong: Color,
    val borderHighlight: Color,
    val divider: Color,
    val successMain: Color,
    val successContainer: Color,
    val successOnContainer: Color,
    val warningMain: Color,
    val warningContainer: Color,
    val warningOnContainer: Color,
    val errorMain: Color,
    val errorContainer: Color,
    val errorOnContainer: Color,
    val infoMain: Color,
    val infoContainer: Color,
    val infoOnContainer: Color,
    val glowStop0: Color,
    val glowStop1: Color,
    val glowStop2: Color,
    val ambientBottom: Color,
    val scrimDialog: Color,
    val scrimSheet: Color,
    val navBgTop: Color,
    val navBgBottom: Color,
    val navActivePill: Color,
    val logoTint: Color
)

val DarkPapicPalette = PapicPalette(
    isLight = false,
    backgroundPrimary = Color(0xFF070B12),
    backgroundSecondary = Color(0xFF0B111B),
    backgroundElevated = Color(0xFF101826),
    surfacePrimary = Color(0xFF111A27),
    surfaceSecondary = Color(0xFF162030),
    surfaceCard = Color(0x0DFFFFFF),
    surfaceCardStrong = Color(0x14FFFFFF),
    surfaceModal = Color(0xF50F1724),
    surfaceInput = Color(0x0FFFFFFF),
    surfaceGlass = Color(0x991A2434),
    surfaceInverse = Color(0xFFFFFFFF),
    textPrimary = Color(0xFFF5F7FA),
    textSecondary = Color(0xFFA9B4C2),
    textTertiary = Color(0xFF7C8898),
    textDisabled = Color(0xFF4F5B6B),
    textOnInverse = Color(0xFF0B111B),
    textLink = Color(0xFF8DBBFF),
    accentPrimary = Color(0xFFFFFFFF),
    accentSecondary = Color(0xFF8EA6C1),
    interactiveFocus = Color(0xFF6FA8FF),
    interactivePressed = Color(0x1AFFFFFF),
    interactiveSelected = Color(0x296FA8FF),
    borderSubtle = Color(0x14FFFFFF),
    borderDefault = Color(0x1FFFFFFF),
    borderStrong = Color(0x33FFFFFF),
    borderHighlight = Color(0x29FFFFFF),
    divider = Color(0x0FFFFFFF),
    successMain = Color(0xFF34D17A),
    successContainer = Color(0x2434D17A),
    successOnContainer = Color(0xFF7BE8A8),
    warningMain = Color(0xFFF5A524),
    warningContainer = Color(0x24F5A524),
    warningOnContainer = Color(0xFFFFC766),
    errorMain = Color(0xFFFF5C5C),
    errorContainer = Color(0x24FF5C5C),
    errorOnContainer = Color(0xFFFF8F8F),
    infoMain = Color(0xFF5B9DFF),
    infoContainer = Color(0x245B9DFF),
    infoOnContainer = Color(0xFF8DBBFF),
    glowStop0 = Color(0x8C8FA3B8),
    glowStop1 = Color(0x6152667F),
    glowStop2 = Color(0x38243247),
    ambientBottom = Color(0x2E2A3D57),
    scrimDialog = Color(0xA304070C),
    scrimSheet = Color(0x8F04070C),
    navBgTop = Color(0xE0141D2B),
    navBgBottom = Color(0xF5070B12),
    navActivePill = Color(0x1AFFFFFF),
    logoTint = Color(0xFFFFFFFF)
)

val LightPapicPalette = PapicPalette(
    isLight = true,
    backgroundPrimary = Color(0xFFF3F6FB),
    backgroundSecondary = Color(0xFFEAF0F8),
    backgroundElevated = Color(0xFFFFFFFF),
    surfacePrimary = Color(0xFFFFFFFF),
    surfaceSecondary = Color(0xFFF7F9FC),
    surfaceCard = Color(0xE6FFFFFF),
    surfaceCardStrong = Color(0xFFFFFFFF),
    surfaceModal = Color(0xFCFFFFFF),
    surfaceInput = Color(0xFFFFFFFF),
    surfaceGlass = Color(0xCCFFFFFF),
    surfaceInverse = Color(0xFF0B111B),
    textPrimary = Color(0xFF0B111B),
    textSecondary = Color(0xFF475569),
    textTertiary = Color(0xFF64748B),
    textDisabled = Color(0xFF94A3B8),
    textOnInverse = Color(0xFFFFFFFF),
    textLink = Color(0xFF1D63D8),
    accentPrimary = Color(0xFF0B111B),
    accentSecondary = Color(0xFF4B6584),
    interactiveFocus = Color(0xFF2563EB),
    interactivePressed = Color(0x120B111B),
    interactiveSelected = Color(0x1A2563EB),
    borderSubtle = Color(0x140B111B),
    borderDefault = Color(0x1F0B111B),
    borderStrong = Color(0x330B111B),
    borderHighlight = Color(0xFFFFFFFF),
    divider = Color(0x120B111B),
    successMain = Color(0xFF16A34A),
    successContainer = Color(0x1F16A34A),
    successOnContainer = Color(0xFF15803D),
    warningMain = Color(0xFFD97706),
    warningContainer = Color(0x1FD97706),
    warningOnContainer = Color(0xFFB45309),
    errorMain = Color(0xFFDC2626),
    errorContainer = Color(0x1FDC2626),
    errorOnContainer = Color(0xFFB91C1C),
    infoMain = Color(0xFF2563EB),
    infoContainer = Color(0x1A2563EB),
    infoOnContainer = Color(0xFF1D4ED8),
    glowStop0 = Color(0x99B4CBE6),
    glowStop1 = Color(0x66C9DBF0),
    glowStop2 = Color(0x33DCE7F5),
    ambientBottom = Color(0x26A9C2DF),
    scrimDialog = Color(0x660B111B),
    scrimSheet = Color(0x520B111B),
    navBgTop = Color(0xEBF7F9FC),
    navBgBottom = Color(0xFAFFFFFF),
    navActivePill = Color(0x140B111B),
    logoTint = Color(0xFF0B111B)
)

val LocalPapicPalette = staticCompositionLocalOf { DarkPapicPalette }

/**
 * Dynamic theme-aware accessor for all PAPIC Vault colors.
 */
object PapicColors {
    val IsLight: Boolean @Composable get() = LocalPapicPalette.current.isLight
    val BackgroundPrimary: Color @Composable get() = LocalPapicPalette.current.backgroundPrimary
    val BackgroundSecondary: Color @Composable get() = LocalPapicPalette.current.backgroundSecondary
    val BackgroundElevated: Color @Composable get() = LocalPapicPalette.current.backgroundElevated
    val SurfacePrimary: Color @Composable get() = LocalPapicPalette.current.surfacePrimary
    val SurfaceSecondary: Color @Composable get() = LocalPapicPalette.current.surfaceSecondary
    val SurfaceCard: Color @Composable get() = LocalPapicPalette.current.surfaceCard
    val SurfaceCardStrong: Color @Composable get() = LocalPapicPalette.current.surfaceCardStrong
    val SurfaceModal: Color @Composable get() = LocalPapicPalette.current.surfaceModal
    val SurfaceInput: Color @Composable get() = LocalPapicPalette.current.surfaceInput
    val SurfaceGlass: Color @Composable get() = LocalPapicPalette.current.surfaceGlass
    val SurfaceInverse: Color @Composable get() = LocalPapicPalette.current.surfaceInverse
    val TextPrimary: Color @Composable get() = LocalPapicPalette.current.textPrimary
    val TextSecondary: Color @Composable get() = LocalPapicPalette.current.textSecondary
    val TextTertiary: Color @Composable get() = LocalPapicPalette.current.textTertiary
    val TextDisabled: Color @Composable get() = LocalPapicPalette.current.textDisabled
    val TextOnInverse: Color @Composable get() = LocalPapicPalette.current.textOnInverse
    val TextLink: Color @Composable get() = LocalPapicPalette.current.textLink
    val AccentPrimary: Color @Composable get() = LocalPapicPalette.current.accentPrimary
    val AccentSecondary: Color @Composable get() = LocalPapicPalette.current.accentSecondary
    val InteractiveFocus: Color @Composable get() = LocalPapicPalette.current.interactiveFocus
    val InteractivePressed: Color @Composable get() = LocalPapicPalette.current.interactivePressed
    val InteractiveSelected: Color @Composable get() = LocalPapicPalette.current.interactiveSelected
    val BorderSubtle: Color @Composable get() = LocalPapicPalette.current.borderSubtle
    val BorderDefault: Color @Composable get() = LocalPapicPalette.current.borderDefault
    val BorderStrong: Color @Composable get() = LocalPapicPalette.current.borderStrong
    val BorderHighlight: Color @Composable get() = LocalPapicPalette.current.borderHighlight
    val Divider: Color @Composable get() = LocalPapicPalette.current.divider
    val SuccessMain: Color @Composable get() = LocalPapicPalette.current.successMain
    val SuccessContainer: Color @Composable get() = LocalPapicPalette.current.successContainer
    val SuccessOnContainer: Color @Composable get() = LocalPapicPalette.current.successOnContainer
    val WarningMain: Color @Composable get() = LocalPapicPalette.current.warningMain
    val WarningContainer: Color @Composable get() = LocalPapicPalette.current.warningContainer
    val WarningOnContainer: Color @Composable get() = LocalPapicPalette.current.warningOnContainer
    val ErrorMain: Color @Composable get() = LocalPapicPalette.current.errorMain
    val ErrorContainer: Color @Composable get() = LocalPapicPalette.current.errorContainer
    val ErrorOnContainer: Color @Composable get() = LocalPapicPalette.current.errorOnContainer
    val InfoMain: Color @Composable get() = LocalPapicPalette.current.infoMain
    val InfoContainer: Color @Composable get() = LocalPapicPalette.current.infoContainer
    val InfoOnContainer: Color @Composable get() = LocalPapicPalette.current.infoOnContainer
    val GlowStop0: Color @Composable get() = LocalPapicPalette.current.glowStop0
    val GlowStop1: Color @Composable get() = LocalPapicPalette.current.glowStop1
    val GlowStop2: Color @Composable get() = LocalPapicPalette.current.glowStop2
    val AmbientBottom: Color @Composable get() = LocalPapicPalette.current.ambientBottom
    val NavBgTop: Color @Composable get() = LocalPapicPalette.current.navBgTop
    val NavBgBottom: Color @Composable get() = LocalPapicPalette.current.navBgBottom
    val NavActivePill: Color @Composable get() = LocalPapicPalette.current.navActivePill
    val LogoTint: Color @Composable get() = LocalPapicPalette.current.logoTint
}

object PapicSpacing {
    val S1 = 4.dp
    val S2 = 8.dp
    val S3 = 12.dp
    val S4 = 16.dp
    val S5 = 20.dp
    val S6 = 24.dp
    val S8 = 32.dp
}

object PapicRadius {
    val Xs = RoundedCornerShape(8.dp)
    val Sm = RoundedCornerShape(12.dp)
    val Md = RoundedCornerShape(16.dp)
    val Lg = RoundedCornerShape(20.dp)
    val Xl = RoundedCornerShape(28.dp)
    val Pill = RoundedCornerShape(999.dp)
}

object PapicType {
    val DisplayLarge: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-0.9).sp, color = PapicColors.TextPrimary
    )
    val DisplayMedium: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.6).sp, color = PapicColors.TextPrimary
    )
    val HeadingLarge: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp, lineHeight = 30.sp, letterSpacing = (-0.4).sp, color = PapicColors.TextPrimary
    )
    val HeadingMedium: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp, lineHeight = 26.sp, letterSpacing = (-0.3).sp, color = PapicColors.TextPrimary
    )
    val HeadingSmall: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp, lineHeight = 22.sp, letterSpacing = (-0.2).sp, color = PapicColors.TextPrimary
    )
    val Subheading: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 15.sp, lineHeight = 21.sp, letterSpacing = (-0.1).sp, color = PapicColors.TextPrimary
    )
    val BodyLarge: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 22.sp, color = PapicColors.TextPrimary
    )
    val BodyMedium: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 14.sp, lineHeight = 20.sp, color = PapicColors.TextSecondary
    )
    val BodySmall: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Normal,
        fontSize = 13.sp, lineHeight = 18.sp, color = PapicColors.TextSecondary
    )
    val LabelLarge: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 20.sp, color = PapicColors.TextPrimary
    )
    val LabelMedium: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.2.sp, color = PapicColors.TextSecondary
    )
    val LabelSmall: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.Medium,
        fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.3.sp, color = PapicColors.TextTertiary
    )
    val Mono: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Medium,
        fontSize = 14.sp, lineHeight = 21.sp, color = PapicColors.TextPrimary
    )
    val NumericLarge: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp, lineHeight = 34.sp, letterSpacing = (-0.5).sp,
        fontFeatureSettings = "tnum", color = PapicColors.TextPrimary
    )
    val NumericMedium: TextStyle @Composable get() = TextStyle(
        fontFamily = FontFamily.SansSerif, fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp, lineHeight = 24.sp, letterSpacing = (-0.3).sp,
        fontFeatureSettings = "tnum", color = PapicColors.TextPrimary
    )
}

@Composable
fun PapicVaultTheme(
    isLightTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val palette = if (isLightTheme) LightPapicPalette else DarkPapicPalette
    val colorScheme = if (isLightTheme) {
        lightColorScheme(
            primary = palette.accentPrimary,
            onPrimary = palette.textOnInverse,
            secondary = palette.accentSecondary,
            onSecondary = Color.White,
            background = palette.backgroundPrimary,
            onBackground = palette.textPrimary,
            surface = palette.surfacePrimary,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceSecondary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.borderDefault,
            outlineVariant = palette.borderSubtle,
            error = palette.errorMain,
            onError = Color.White,
            scrim = palette.scrimDialog
        )
    } else {
        darkColorScheme(
            primary = palette.accentPrimary,
            onPrimary = palette.textOnInverse,
            secondary = palette.accentSecondary,
            onSecondary = palette.textOnInverse,
            background = palette.backgroundPrimary,
            onBackground = palette.textPrimary,
            surface = palette.surfacePrimary,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceSecondary,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.borderDefault,
            outlineVariant = palette.borderSubtle,
            error = palette.errorMain,
            onError = Color.White,
            scrim = palette.scrimDialog
        )
    }

    CompositionLocalProvider(LocalPapicPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography(
                displayLarge = PapicType.DisplayLarge,
                displayMedium = PapicType.DisplayMedium,
                headlineLarge = PapicType.HeadingLarge,
                headlineMedium = PapicType.HeadingMedium,
                headlineSmall = PapicType.HeadingSmall,
                titleMedium = PapicType.Subheading,
                bodyLarge = PapicType.BodyLarge,
                bodyMedium = PapicType.BodyMedium,
                bodySmall = PapicType.BodySmall,
                labelLarge = PapicType.LabelLarge,
                labelMedium = PapicType.LabelMedium,
                labelSmall = PapicType.LabelSmall
            ),
            shapes = Shapes(
                small = PapicRadius.Sm,
                medium = PapicRadius.Md,
                large = PapicRadius.Lg,
                extraLarge = PapicRadius.Xl
            ),
            content = content
        )
    }
}
