package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val BoutiqueLightColors = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = OnTerracotta,
    primaryContainer = TerracottaSoft,
    onPrimaryContainer = TerracottaDark,
    secondary = OchreGold,
    onSecondary = EspressoInk,
    secondaryContainer = OchreContainer,
    onSecondaryContainer = OnOchreContainer,
    tertiary = WhatsAppGreen,
    onTertiary = OnTerracotta,
    tertiaryContainer = WhatsAppSoft,
    onTertiaryContainer = WhatsAppDarkText,
    background = LinenBackground,
    onBackground = EspressoInk,
    surface = WarmSurface,
    onSurface = EspressoInk,
    surfaceVariant = SandSurfaceVariant,
    onSurfaceVariant = CocoaMuted,
    outline = ClayOutline,
    outlineVariant = SoftOutlineVariant,
    error = PromoRed,
    onError = OnTerracotta,
    errorContainer = PromoSoft,
    onErrorContainer = PromoRed
)

private val BoutiqueDarkColors = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = TerracottaDarkContainer,
    primaryContainer = TerracottaDarkContainer,
    onPrimaryContainer = TerracottaSoft,
    secondary = OchreGold,
    onSecondary = EspressoInk,
    secondaryContainer = OnOchreContainer,
    onSecondaryContainer = OchreContainer,
    tertiary = WhatsAppGreenBright,
    onTertiary = EspressoInk,
    tertiaryContainer = WhatsAppDarkText,
    onTertiaryContainer = WhatsAppSoft,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMuted,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant,
    error = PromoRed,
    onError = OnTerracotta,
    errorContainer = PromoRed,
    onErrorContainer = PromoSoft
)

val BoutiqueShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BoutiqueKoraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) BoutiqueDarkColors else BoutiqueLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = BoutiqueShapes,
        content = content
    )
}
