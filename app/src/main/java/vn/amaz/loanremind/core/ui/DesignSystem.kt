package vn.amaz.loanremind.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.ChevronLeft
import androidx.compose.material.icons.outlined.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.getValue
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens

private val CardShape = RoundedCornerShape(20.dp)
private val GlassShape = RoundedCornerShape(24.dp)

enum class GlassVariant { Clear, Frosted, Tinted, Deep }

@Composable
fun LiquidGlass(
    modifier: Modifier = Modifier,
    variant: GlassVariant = GlassVariant.Frosted,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    val interactionSource = androidx.compose.runtime.remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val base = when (variant) {
        GlassVariant.Clear -> Color.White.copy(alpha = 0.48f)
        GlassVariant.Frosted -> LoanRemindTokens.Surface.copy(alpha = 0.78f)
        GlassVariant.Tinted -> LoanRemindTokens.IceBlue.copy(alpha = 0.86f)
        GlassVariant.Deep -> LoanRemindTokens.DeepNavy
    }
    val edge = when (variant) {
        GlassVariant.Deep -> LoanRemindTokens.GlacierBlue.copy(alpha = 0.42f)
        else -> Color.White.copy(alpha = 0.82f)
    }
    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = onClick,
        )
    } else Modifier
    val elevation by animateDpAsState(if (pressed) 6.dp else 16.dp, label = "glass elevation")
    val sheenAlpha by animateFloatAsState(if (pressed) 0.30f else 0.16f, label = "glass sheen")
    Box(
        modifier = modifier
            .then(clickableModifier)
            .shadow(elevation, GlassShape, ambientColor = LoanRemindTokens.MidnightNavy.copy(alpha = 0.12f), spotColor = LoanRemindTokens.PrimaryBlue.copy(alpha = 0.16f))
            .clip(GlassShape)
            .background(base)
            .border(1.dp, edge, GlassShape)
            .drawWithCache {
                val opticalWash = Brush.linearGradient(
                    colors = listOf(
                        LoanRemindTokens.Specular.copy(alpha = sheenAlpha),
                        Color.Transparent,
                        LoanRemindTokens.MidnightNavy.copy(alpha = if (variant == GlassVariant.Deep) 0.08f else 0.025f),
                    ),
                    start = androidx.compose.ui.geometry.Offset.Zero,
                    end = androidx.compose.ui.geometry.Offset(size.width, size.height),
                )
                onDrawWithContent {
                    drawRoundRect(brush = opticalWash, cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()))
                    drawContent()
                    drawLine(
                        color = Color.White.copy(alpha = if (pressed) 0.46f else 0.24f),
                        start = androidx.compose.ui.geometry.Offset(24.dp.toPx(), 1.dp.toPx()),
                        end = androidx.compose.ui.geometry.Offset(size.width - 24.dp.toPx(), 1.dp.toPx()),
                        strokeWidth = if (pressed) 2.dp.toPx() else 1.2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                    drawRoundRect(
                        color = edge.copy(alpha = if (pressed) 0.82f else 0.52f),
                        style = Stroke(width = if (pressed) 2.dp.toPx() else 1.dp.toPx(), cap = StrokeCap.Round),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx()),
                    )
                }
            }
            .padding(1.dp),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(GlassShape)
                .background(Color.White.copy(alpha = if (variant == GlassVariant.Deep) 0.04f else 0.18f))
        ) { content() }
    }
}

@Composable
fun PrimaryActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick, enabled = enabled, modifier = modifier.height(56.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.buttonColors(containerColor = LoanRemindTokens.PrimaryBlue, contentColor = Color.White, disabledContainerColor = LoanRemindTokens.Disabled, disabledContentColor = LoanRemindTokens.SecondaryText)) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SecondaryActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(onClick, enabled = enabled, modifier = modifier.height(56.dp), shape = RoundedCornerShape(18.dp), colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White.copy(alpha = 0.48f), contentColor = LoanRemindTokens.PrimaryBlue, disabledContentColor = LoanRemindTokens.Disabled)) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    LiquidGlass(
        modifier = modifier.sizeIn(minWidth = 48.dp, minHeight = 48.dp),
        variant = GlassVariant.Clear,
        onClick = if (enabled) onClick else null,
    ) {
        Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDescription, tint = if (enabled) LoanRemindTokens.PrimaryBlue else LoanRemindTokens.Disabled)
        }
    }
}

@Composable
fun SearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Tìm kiếm",
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier.fillMaxWidth(),
        placeholder = { Text(placeholder) },
        singleLine = true,
        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = LoanRemindTokens.SecondaryText) },
        shape = RoundedCornerShape(16.dp),
        textStyle = MaterialTheme.typography.bodyLarge,
    )
}

@Composable
fun DateSelector(
    label: String,
    value: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LiquidGlass(modifier = modifier.fillMaxWidth(), variant = GlassVariant.Clear, onClick = onClick) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText)
                Text(value, style = MaterialTheme.typography.titleMedium)
            }
            Icon(Icons.Outlined.ChevronRight, contentDescription = null, tint = LoanRemindTokens.PrimaryBlue)
        }
    }
}

@Composable
fun SelectionControl(
    label: String,
    selected: Boolean,
    onSelected: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    multiple: Boolean = false,
) {
    Row(
        modifier = modifier.fillMaxWidth().clip(CardShape).clickable(role = Role.RadioButton, onClick = onSelected).padding(horizontal = 4.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (multiple) Checkbox(checked = selected, onCheckedChange = { onSelected() }) else RadioButton(selected = selected, onClick = onSelected)
        Column(Modifier.padding(start = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(label, style = MaterialTheme.typography.bodyLarge)
            if (supportingText != null) Text(supportingText, style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText)
        }
    }
}

@Composable
fun MessagePreviewSurface(
    recipient: String,
    message: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth().clip(CardShape).background(LoanRemindTokens.Surface.copy(alpha = 0.92f)).border(1.dp, LoanRemindTokens.Border, CardShape).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Xem trước tin nhắn", style = MaterialTheme.typography.titleMedium)
        Text("Gửi đến · $recipient", style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText)
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}

enum class FeedbackTone { Neutral, Success, Warning, Error }

@Composable
fun FeedbackSurface(
    title: String,
    message: String,
    tone: FeedbackTone = FeedbackTone.Neutral,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
) {
    val accent = when (tone) {
        FeedbackTone.Neutral -> LoanRemindTokens.PrimaryBlue
        FeedbackTone.Success -> LoanRemindTokens.Success
        FeedbackTone.Warning -> LoanRemindTokens.Warning
        FeedbackTone.Error -> LoanRemindTokens.Error
    }
    LiquidGlass(modifier = modifier.fillMaxWidth(), variant = GlassVariant.Frosted) {
        Row(Modifier.fillMaxWidth().padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            if (loading) CircularProgressIndicator(color = accent, strokeWidth = 3.dp, modifier = Modifier.padding(end = 14.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = accent)
                Text(message, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun ScreenHeader(title: String, modifier: Modifier = Modifier, subtitle: String? = null, navigationIcon: ImageVector? = null, onNavigationClick: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onNavigationClick != null) {
            IconButton(onClick = onNavigationClick, modifier = Modifier.semantics { contentDescription = "Quay lại" }) {
                Icon(navigationIcon ?: Icons.Outlined.ChevronLeft, contentDescription = null)
            }
            Spacer(Modifier.width(8.dp))
        }
        Column {
            Text(title, style = MaterialTheme.typography.headlineSmall)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText)
        }
    }
}

@Composable
fun MonthlySummaryCard(monthLabel: String, amountLabel: String, amount: String, supportingText: String, modifier: Modifier = Modifier) {
    LiquidGlass(modifier.fillMaxWidth(), GlassVariant.Deep) {
        Column(Modifier.padding(24.dp)) {
            Text(monthLabel, color = LoanRemindTokens.IceBlue, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(16.dp))
            Text(amountLabel, color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium)
            FinancialAmount(amount, Modifier.padding(top = 4.dp), Color.White)
            Text(supportingText, color = LoanRemindTokens.IceBlue, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
        }
    }
}

@Composable
fun FinancialAmount(amount: String, modifier: Modifier = Modifier, color: Color = LoanRemindTokens.PrimaryText) {
    Text(amount, modifier, color = color, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
}

@Composable
fun BorrowerCard(name: String, detail: String, amount: String, status: String, modifier: Modifier = Modifier, statusTone: StatusTone = StatusTone.Neutral) {
    LiquidGlass(modifier.fillMaxWidth(), GlassVariant.Frosted) {
        Column(Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.weight(1f)) {
                    Text(name, style = MaterialTheme.typography.titleLarge)
                    Text(detail, style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText, modifier = Modifier.padding(top = 4.dp))
                }
                StatusIndicator(status, statusTone)
            }
            HorizontalDivider(color = LoanRemindTokens.Border, modifier = Modifier.padding(vertical = 16.dp))
            FinancialAmount(amount, color = LoanRemindTokens.PrimaryBlue)
        }
    }
}

enum class StatusTone { Neutral, Success, Warning, Error }

@Composable
fun StatusIndicator(text: String, tone: StatusTone, modifier: Modifier = Modifier) {
    val color = when (tone) {
        StatusTone.Neutral -> LoanRemindTokens.SecondaryText
        StatusTone.Success -> LoanRemindTokens.Success
        StatusTone.Warning -> LoanRemindTokens.Warning
        StatusTone.Error -> LoanRemindTokens.Error
    }
    Text(text, color = color, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, modifier = modifier.clip(RoundedCornerShape(50)).background(color.copy(alpha = 0.10f)).padding(horizontal = 12.dp, vertical = 8.dp))
}

@Composable
fun ProgressIndicator(progress: Float, modifier: Modifier = Modifier, label: String? = null) {
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (label != null) Text(label, style = MaterialTheme.typography.bodyMedium)
        LinearProgressIndicator(progress = { progress.coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(50)))
    }
}

@Composable
fun StepIndicator(currentStep: Int, totalSteps: Int, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(totalSteps) { index ->
            Box(Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(50)).background(if (index < currentStep) LoanRemindTokens.PrimaryBlue else LoanRemindTokens.Border))
        }
    }
}

@Composable
fun NumericInput(value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier) {
    OutlinedTextField(value, { onValueChange(it.filter(Char::isDigit)) }, modifier.fillMaxWidth(), label = { Text(label) }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), textStyle = MaterialTheme.typography.bodyLarge)
}

@Composable
fun EmptyState(title: String, message: String, modifier: Modifier = Modifier, action: (@Composable () -> Unit)? = null) {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge)
        Text(message, style = MaterialTheme.typography.bodyLarge, color = LoanRemindTokens.SecondaryText)
        action?.invoke()
    }
}

@Composable
fun LoadingState(modifier: Modifier = Modifier, label: String = "Đang tải…") {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CircularProgressIndicator(color = LoanRemindTokens.PrimaryBlue)
        Text(label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
fun ErrorState(title: String, message: String, modifier: Modifier = Modifier, onRetry: (() -> Unit)? = null) {
    Column(modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = LoanRemindTokens.Error)
        Text(message, style = MaterialTheme.typography.bodyLarge, color = LoanRemindTokens.SecondaryText)
        if (onRetry != null) SecondaryActionButton("Thử lại", onRetry)
    }
}

@Composable
fun ConfirmationDialog(title: String, message: String, onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(onDismissRequest = onDismiss, title = { Text(title, style = MaterialTheme.typography.titleLarge) }, text = { Text(message, style = MaterialTheme.typography.bodyLarge) }, confirmButton = { PrimaryActionButton("Xác nhận", onConfirm) }, dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } })
}

data class BottomNavItem(val label: String, val icon: ImageVector, val contentDescription: String)

@Composable
fun AppBottomNavigation(items: List<BottomNavItem>, selectedIndex: Int, onItemSelected: (Int) -> Unit) {
    LiquidGlass(modifier = Modifier.fillMaxWidth().navigationBarsPadding(), variant = GlassVariant.Frosted) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
            items.forEachIndexed { index, item ->
                val selected = selectedIndex == index
                Column(
                    Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(role = Role.Button, onClick = { onItemSelected(index) })
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(item.icon, contentDescription = item.contentDescription, tint = if (selected) LoanRemindTokens.PrimaryBlue else LoanRemindTokens.SecondaryText)
                    Text(item.label, color = if (selected) LoanRemindTokens.PrimaryBlue else LoanRemindTokens.SecondaryText, style = MaterialTheme.typography.labelLarge)
                    Box(Modifier.width(if (selected) 24.dp else 0.dp).height(3.dp).clip(RoundedCornerShape(50)).background(LoanRemindTokens.PrimaryBlue))
                }
            }
        }
    }
}

@Composable
fun LogoMark(modifier: Modifier = Modifier, contentDescription: String? = "Loan Remind") {
    androidx.compose.foundation.Image(
        painter = androidx.compose.ui.res.painterResource(vn.amaz.loanremind.R.drawable.ic_loan_remind_logo),
        contentDescription = contentDescription,
        modifier = modifier,
    )
}
