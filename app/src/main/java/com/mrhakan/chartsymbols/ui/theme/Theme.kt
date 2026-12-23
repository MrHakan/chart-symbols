package com.mrhakan.chartsymbols.ui.theme

import android.app.Activity
import android.graphics.Typeface
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.res.ResourcesCompat
import androidx.core.view.WindowCompat
import com.mrhakan.chartsymbols.R
import com.mrhakan.chartsymbols.study.Palette

val Archivo = FontFamily(
    Font(R.font.archivo_regular, FontWeight.Normal),
    Font(R.font.archivo_semibold, FontWeight.SemiBold),
    Font(R.font.archivo_bold, FontWeight.Bold),
    Font(R.font.archivo_italic, FontWeight.Normal, FontStyle.Italic),
    Font(R.font.archivo_semibold_italic, FontWeight.SemiBold, FontStyle.Italic)
)

/** Wide capitals, like the title block of a chart. */
val ArchivoWide = FontFamily(Font(R.font.archivo_wide_bold, FontWeight.Bold))

/** Typefaces for lettering that is drawn into charts and symbols. */
@Immutable
class Lettering(val upright: Typeface, val uprightBold: Typeface, val sloping: Typeface, val slopingBold: Typeface)

val LocalChartColors = staticCompositionLocalOf { DayColors }
val LocalLettering = staticCompositionLocalOf<Lettering> { error("No lettering") }

object Chart {
    val colors: ChartColors @Composable get() = LocalChartColors.current
}

private fun style(size: Int, line: Int, weight: FontWeight = FontWeight.Normal, family: FontFamily = Archivo, spacing: Float = 0f) =
    TextStyle(fontFamily = family, fontWeight = weight, fontSize = size.sp, lineHeight = line.sp, letterSpacing = spacing.sp)

private val Type = Typography(
    displaySmall = style(34, 38, FontWeight.Bold, ArchivoWide),
    headlineMedium = style(24, 29, FontWeight.Bold),
    headlineSmall = style(20, 25, FontWeight.SemiBold),
    titleLarge = style(18, 23, FontWeight.SemiBold),
    titleMedium = style(16, 21, FontWeight.SemiBold),
    titleSmall = style(14, 18, FontWeight.SemiBold),
    bodyLarge = style(17, 25),
    bodyMedium = style(15, 21),
    bodySmall = style(13, 18),
    labelLarge = style(16, 20, FontWeight.SemiBold),
    labelMedium = style(13, 16, FontWeight.SemiBold),
    labelSmall = style(12, 14, FontWeight.SemiBold)
)

@Composable
fun ChartTheme(palette: Palette, content: @Composable () -> Unit) {
    val colors = when (palette) {
        Palette.SYSTEM -> if (isSystemInDarkTheme()) DuskColors else DayColors
        Palette.DAY -> DayColors
        Palette.DUSK -> DuskColors
        Palette.NIGHT -> NightColors
    }
    val context = LocalContext.current
    val lettering = remember(context) {
        fun face(id: Int) = ResourcesCompat.getFont(context, id) ?: Typeface.SANS_SERIF
        Lettering(face(R.font.archivo_regular), face(R.font.archivo_bold), face(R.font.archivo_italic), face(R.font.archivo_semibold_italic))
    }
    // The palette is chosen in the app, so the system bar icons follow it rather than the system theme.
    val view = LocalView.current
    val activity = context as? Activity
    if (activity != null) SideEffect {
        WindowCompat.getInsetsController(activity.window, view).apply { isAppearanceLightStatusBars = !colors.dark; isAppearanceLightNavigationBars = !colors.dark }
    }
    val base = if (colors.dark) darkColorScheme() else lightColorScheme()
    val scheme = base.copy(
        primary = colors.accent, onPrimary = colors.onAccent, primaryContainer = colors.wash, onPrimaryContainer = colors.ink,
        secondary = colors.ink, onSecondary = colors.paper, secondaryContainer = colors.wash, onSecondaryContainer = colors.ink,
        background = colors.wash, onBackground = colors.ink, surface = colors.paper, onSurface = colors.ink,
        surfaceVariant = colors.wash, onSurfaceVariant = colors.quiet, surfaceTint = Color.Transparent,
        surfaceContainer = colors.paper, surfaceContainerHigh = colors.paper, surfaceContainerLow = colors.paper,
        outline = colors.quiet, outlineVariant = colors.rule, error = colors.wrong
    )
    CompositionLocalProvider(LocalChartColors provides colors, LocalLettering provides lettering) {
        MaterialTheme(
            colorScheme = scheme, typography = Type,
            shapes = Shapes(extraSmall = RoundedCornerShape(4.dp), small = RoundedCornerShape(6.dp), medium = RoundedCornerShape(8.dp), large = RoundedCornerShape(10.dp)),
            content = content
        )
    }
}
