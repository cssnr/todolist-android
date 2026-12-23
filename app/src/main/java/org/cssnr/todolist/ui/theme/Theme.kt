package org.cssnr.todolist.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.materialkolor.rememberDynamicColorScheme
import org.cssnr.todolist.data.SettingsRepository
import org.cssnr.todolist.data.ThemeMode

/**
 * Whether this device can supply Material You's dynamic colors.
 *
 * The system tonal palette is an Android 12 (API 31) feature with no equivalent below it, so
 * this is the single predicate the theme and the appearance settings must both agree on; a
 * second, independently written copy of this check is how the two drift apart.
 */
val dynamicColorSupported: Boolean
    get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/**
 * The color scheme for the current dynamic/static choice in the current light/dark mode.
 *
 * A static seed is expanded into the whole Material 3 scheme by MaterialKolor (Google's own
 * Material Color Utilities algorithm, SchemeTonalSpot at contrast 0.0), the same variant
 * Material You uses on Android 12/13.
 *
 * Dynamic only means anything on Android 12+; below that the platform exposes no wallpaper
 * colors to read, so a stored "dynamic" choice falls back to the seed the picker writes. That
 * is the only scheme available there, and it keeps the seed picker meaningful on every device
 * the app supports.
 */
@Composable
fun colorSchemeFor(
    dynamic: Boolean,
    seedColor: Color,
    darkTheme: Boolean,
    pureBlack: Boolean = false,
): ColorScheme {
    val base = when {
        dynamic && dynamicColorSupported -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        // The baseline builders return the untouched Material 3 baseline with no overrides.
        dynamic -> if (darkTheme) darkColorScheme() else lightColorScheme()

        else -> rememberDynamicColorScheme(seedColor = seedColor, isDark = darkTheme)
    }
    return if (pureBlack && darkTheme) base.toPureBlack() else base
}

private fun ColorScheme.toPureBlack(): ColorScheme = copy(
    background = Color.Black,
    surface = Color.Black,
    surfaceDim = Color.Black,
    surfaceBright = Color.Black,
    surfaceContainerLowest = Color.Black,
    surfaceContainerLow = Color(0xFF0A0A0A),
    surfaceContainer = Color(0xFF121212),
    surfaceContainerHigh = Color(0xFF1A1A1A),
    surfaceContainerHighest = Color(0xFF222222),
    surfaceVariant = Color(0xFF1A1A1A),
)

/**
 * The vivid seed color for a hue on the picker ramp (saturation and value fixed at 1).
 * Slider, preview, and theme all derive from the persisted hue through this one function,
 * so the three can never disagree.
 */
fun seedColorForHue(hue: Float): Color =
    Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))

@Composable
fun TodoListTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamic: Boolean = true,
    seedHue: Float = SettingsRepository.DEFAULT_SEED_HUE,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    pureBlack: Boolean = false,
    content: @Composable () -> Unit,
) {
    val resolvedDark = when (themeMode) {
        ThemeMode.SYSTEM -> darkTheme
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    MaterialTheme(
        colorScheme = colorSchemeFor(
            dynamic = dynamic,
            seedColor = seedColorForHue(seedHue),
            darkTheme = resolvedDark,
            pureBlack = pureBlack,
        ),
        typography = Typography,
        content = content,
    )
}
