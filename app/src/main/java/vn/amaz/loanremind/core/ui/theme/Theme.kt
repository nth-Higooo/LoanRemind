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
    val DeepNavy = Color(0xFF102D46)
    val PrimaryBlue = Color(0xFF125C91)
    val OceanBlue = Color(0xFF3989B7)
    val IceBlue = Color(0xFFEAF3FA)
    val Background = Color(0xFFF5F7FA)
    val Surface = Color(0xFFFFFFFF)
    val PrimaryText = Color(0xFF14283D)
    val SecondaryText = Color(0xFF536779)
    val Border = Color(0xFFDCE5ED)
    val Success = Color(0xFF16794B)
    val Warning = Color(0xFFB45309)
    val Error = Color(0xFFB42318)
}

private val LoanRemindColors = lightColorScheme(
    primary = LoanRemindTokens.PrimaryBlue,
    onPrimary = LoanRemindTokens.Surface,
    primaryContainer = LoanRemindTokens.IceBlue,
    onPrimaryContainer = LoanRemindTokens.DeepNavy,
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
    displaySmall = TextStyle(fontSize = 30.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold),
    headlineSmall = TextStyle(fontSize = 28.sp, lineHeight = 36.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontSize = 22.sp, lineHeight = 28.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 20.sp, lineHeight = 26.sp, fontWeight = FontWeight.SemiBold),
    bodyLarge = TextStyle(fontSize = 18.sp, lineHeight = 26.sp),
    bodyMedium = TextStyle(fontSize = 16.sp, lineHeight = 24.sp),
    labelLarge = TextStyle(fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold),
)

@Composable
fun LoanRemindTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = LoanRemindColors, typography = LoanRemindTypography, content = content)
}
