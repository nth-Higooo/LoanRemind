package vn.amaz.loanremind.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object LoanRemindTokens {
    // Figma source of truth: pale sea-glass environment with deep teal focal surfaces.
    val MidnightNavy = Color(0xFF173F4A)
    val DeepNavy = Color(0xFF2C6874)
    val PrimaryBlue = Color(0xFF138B8D)
    val OceanBlue = Color(0xFF2B9694)
    val GlacierBlue = Color(0xFF9DD9DC)
    val IceBlue = Color(0xFFD9F4F4)
    val Background = Color(0xFFE8F4F5)
    val Surface = Color(0xFFF8FCFB)
    val ElevatedSurface = Color(0xFFFFFFFF)
    val GlassSurface = Color(0xC7F8FCFB)
    val PrimaryText = Color(0xFF173F4A)
    val SecondaryText = Color(0xFF365E68)
    val Disabled = Color(0xFF9BAEB2)
    val Border = Color(0xFFD2E4E5)
    val Success = Color(0xFF17765E)
    val SuccessSurface = Color(0xFFD5F0E5)
    val Warning = Color(0xFFB96D2D)
    val WarningSurface = Color(0xFFFFE4C2)
    val Error = Color(0xFFB42318)
    val ErrorSurface = Color(0xFFFFE0DE)
    val Specular = Color.White
}

object LoanRemindMotion {
    const val PressMillis = 120
    const val SurfaceMillis = 220
    const val ScreenMillis = 320
}

private val LoanRemindColors = lightColorScheme(
    primary = LoanRemindTokens.PrimaryBlue,
    onPrimary = LoanRemindTokens.Surface,
    primaryContainer = LoanRemindTokens.IceBlue,
    onPrimaryContainer = LoanRemindTokens.MidnightNavy,
    secondary = LoanRemindTokens.OceanBlue,
    onSecondary = LoanRemindTokens.Surface,
    background = LoanRemindTokens.Background,
    onBackground = LoanRemindTokens.PrimaryText,
    surface = LoanRemindTokens.Surface,
    onSurface = LoanRemindTokens.PrimaryText,
    surfaceVariant = LoanRemindTokens.IceBlue,
    onSurfaceVariant = LoanRemindTokens.SecondaryText,
    outline = LoanRemindTokens.Border,
    error = LoanRemindTokens.Error,
)

private val LoanRemindTypography = Typography(
    displaySmall = TextStyle(fontSize = 32.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 26.sp, lineHeight = 34.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 20.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 18.sp, lineHeight = 27.sp),
    bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    labelLarge = TextStyle(fontSize = 17.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun LoanRemindTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LoanRemindColors, typography = LoanRemindTypography, content = content)
}
