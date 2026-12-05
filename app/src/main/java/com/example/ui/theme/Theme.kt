package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.preferences.KidyCharacterConfig
import com.example.i18n.AppLanguage
import com.example.i18n.ArabicStrings
import com.example.i18n.EnglishStrings
import com.example.i18n.LocalStrings

val LocalKidyCharacter = staticCompositionLocalOf { KidyCharacterConfig() }

private val ColorSurfaceVariant = androidx.compose.ui.graphics.Color(0xFFEFF6FF)

private val KidyLightColorScheme = lightColorScheme(
    primary = KidyDeepSky,
    onPrimary = KidyPureWhite,
    primaryContainer = KidyLightBlue,
    onPrimaryContainer = KidyInkDark,
    secondary = KidyLavender,
    onSecondary = KidyPureWhite,
    secondaryContainer = KidySoftPurple,
    onSecondaryContainer = KidyDeepPurple,
    tertiary = KidySunnyYellow,
    onTertiary = KidyInkDark,
    tertiaryContainer = KidySoftCream,
    onTertiaryContainer = KidyInkDark,
    background = KidySoftCloud,
    onBackground = KidyInkDark,
    surface = KidyPureWhite,
    onSurface = KidyInkDark,
    surfaceVariant = ColorSurfaceVariant,
    onSurfaceVariant = KidyInkMuted,
    outline = KidyOutlineSoft,
    error = KidyErrorRed,
    onError = KidyPureWhite
)

val KidyShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(22.dp),
    large = RoundedCornerShape(30.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun KidyTheme(
    language: AppLanguage = AppLanguage.ARABIC,
    characterConfig: KidyCharacterConfig = KidyCharacterConfig(),
    content: @Composable () -> Unit
) {
    val strings = if (language == AppLanguage.ARABIC) ArabicStrings else EnglishStrings
    val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr

    CompositionLocalProvider(
        LocalStrings provides strings,
        LocalLayoutDirection provides layoutDirection,
        LocalKidyCharacter provides characterConfig
    ) {
        MaterialTheme(
            colorScheme = KidyLightColorScheme,
            typography = kidyTypography(isArabic = language == AppLanguage.ARABIC),
            shapes = KidyShapes,
            content = content
        )
    }
}
