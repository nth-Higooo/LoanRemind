package vn.amaz.loanremind.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LoanRemindColors = lightColorScheme(
    primary = Color(0xFF125C91),
    secondary = Color(0xFF3989B7),
    background = Color(0xFFF5F7FA),
    surface = Color.White,
    onBackground = Color(0xFF14283D),
    onSurface = Color(0xFF14283D),
)

@Composable
fun LoanRemindTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LoanRemindColors, content = content)
}
