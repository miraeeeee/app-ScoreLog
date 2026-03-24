package org.delcom.scorelog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val WinGreen = Color(0xFF4CAF50)
val LoseRed = Color(0xFFF44336)
val DrawGray = Color(0xFF9E9E9E)
val ScoreLogBlue = Color(0xFF1565C0)

private val LightColors = lightColorScheme(
    primary = ScoreLogBlue,
    onPrimary = Color.White,
    background = Color(0xFFF5F5F5),
    surface = Color.White,
)

@Composable
fun ScoreLogTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
