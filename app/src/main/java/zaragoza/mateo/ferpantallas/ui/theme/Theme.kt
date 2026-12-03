package zaragoza.mateo.ferpantallas.ui.theme

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Density
import androidx.core.view.WindowCompat

// Same values as the iOS AppTheme
private val AccentBlue = Color(0xFF1F4094)
private val DestructiveText = Color(0xFFC72929)

private val BackgroundLight = Color(0xFFF7F7FA)
private val BackgroundDark = Color(0xFF0F121C)

private val SurfaceLight = Color.White
private val SurfaceDark = Color(0xFF1C1F2E)

private val TextPrimaryLight = Color(0xFF141724)
private val TextPrimaryDark = Color.White

private val TextSecondaryLight = Color(0xFF141724).copy(alpha = 0.6f)
private val TextSecondaryDark = Color.White.copy(alpha = 0.7f)

private val ChoiceOffLight = Color(0xFFBDBDBD)
private val ChoiceOffDark = Color(0xFF6B6B6B)

private val BorderLight = Color.Black.copy(alpha = 0.1f)
private val BorderDark = Color.White.copy(alpha = 0.15f)

@Composable
fun FERPantallasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    textScale: Float = 1f,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = AccentBlue,
            onPrimary = Color.White,
            secondary = TextSecondaryDark,
            onSecondary = Color.White,
            tertiary = TextSecondaryDark,
            onTertiary = Color.White,
            error = DestructiveText,
            onError = Color.White,
            background = BackgroundDark,
            onBackground = TextPrimaryDark,
            surface = SurfaceDark,
            onSurface = TextPrimaryDark,
            onSurfaceVariant = TextSecondaryDark,
            surfaceVariant = SurfaceDark,
            surfaceContainer = SurfaceDark,
            surfaceContainerLow = SurfaceDark,
            surfaceContainerHigh = SurfaceDark,
            surfaceContainerHighest = SurfaceDark,
            outline = ChoiceOffDark,
            outlineVariant = BorderDark,
        )
    } else {
        lightColorScheme(
            primary = AccentBlue,
            onPrimary = Color.White,
            secondary = TextSecondaryLight,
            onSecondary = Color.White,
            tertiary = TextSecondaryLight,
            onTertiary = Color.White,
            error = DestructiveText,
            onError = Color.White,
            background = BackgroundLight,
            onBackground = TextPrimaryLight,
            surface = SurfaceLight,
            onSurface = TextPrimaryLight,
            onSurfaceVariant = TextSecondaryLight,
            surfaceVariant = SurfaceLight,
            surfaceContainer = SurfaceLight,
            surfaceContainerLow = SurfaceLight,
            surfaceContainerHigh = SurfaceLight,
            surfaceContainerHighest = SurfaceLight,
            outline = ChoiceOffLight,
            outlineVariant = BorderLight,
        )
    }

    val view = LocalView.current
    val activity = view.context.findActivity()
    if (!view.isInEditMode && activity != null) {
        SideEffect {
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !darkTheme
            controller.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
    ) {
        val density = LocalDensity.current
        CompositionLocalProvider(
            LocalContentColor provides colorScheme.onSurface,
            LocalDensity provides Density(
                density = density.density,
                fontScale = density.fontScale * textScale,
            ),
        ) {
            content()
        }
    }
}

private fun Context.findActivity(): Activity? {
    var current: Context = this
    while (current is ContextWrapper) {
        if (current is Activity) {
            return current
        }
        current = current.baseContext
    }
    return null
}