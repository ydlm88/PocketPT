package com.example.pocketpt.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext


private val DarkColorScheme = darkColorScheme(
    //primary = Gold80,
    //onPrimary = Black,
    //secondary = GoldGrey80,
    primary = CrimsonGrey80,
    onPrimary = White,
    secondary = CrimsonGrey80,
    tertiary = Sand80,
    onTertiary = White,
    background = Black,
    surface = Black,
    onBackground = White,
    //onSurface = Gold80
)

private val LightColorScheme = lightColorScheme(
    primary = Navy40,
    onPrimary = White,
    secondary = NavyGrey40,
    tertiary = SteelNavy40,
    background = White,
    surface = White,
    onBackground = Navy40,
    onSurface = Navy40
)

@Composable
fun PocketPTTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Disable dynamic color so Material3 cannot override colors
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme =
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        } else {
            if (darkTheme) DarkColorScheme else LightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
