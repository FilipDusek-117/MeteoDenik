package cz.utb.meteodenik.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val SvetleBarvy = lightColorScheme(
    primary = ModraDen,
    secondary = SedaDen,
    background = PozadiDen,
    surface = PozadiDen,
    surfaceVariant = PozadiKartyDen
)

private val TmaveBarvy = darkColorScheme(
    primary = ModraNoc,
    secondary = SedaNoc,
    background = PozadiNoc,
    surface = PozadiNoc,
    surfaceVariant = PozadiKartyNoc
)

@Composable
fun MeteoDenikTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Off by default (exercise 6.3): with dynamic color on API 31+ the wallpaper palette
    // would override our own light/dark schemes and the change would not be visible.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> TmaveBarvy
        else -> SvetleBarvy
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
