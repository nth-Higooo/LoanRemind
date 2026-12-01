package vn.amaz.loanremind.core.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens

private val CardShape = RoundedCornerShape(20.dp)

@Composable
fun PrimaryActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick, enabled = enabled, modifier = modifier.height(56.dp), shape = RoundedCornerShape(16.dp)) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun SecondaryActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    OutlinedButton(onClick, enabled = enabled, modifier = modifier.height(56.dp), shape = RoundedCornerShape(16.dp)) {
        Text(text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun ScreenHeader(title: String, modifier: Modifier = Modifier, subtitle: String? = null, navigationIcon: ImageVector? = null, onNavigationClick: (() -> Unit)? = null) {
    Row(modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        if (onNavigationClick != null) {
            IconButton(onClick = onNavigationClick, modifier = Modifier.semantics { contentDescription = "Quay lại" }) {
                if (navigationIcon != null) Icon(navigationIcon, contentDescription = null) else Text("‹", style = MaterialTheme.typography.headlineSmall)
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
    Column(modifier.fillMaxWidth().clip(CardShape).background(LoanRemindTokens.DeepNavy).padding(24.dp)) {
        Text(monthLabel, color = LoanRemindTokens.IceBlue, style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(16.dp))
        Text(amountLabel, color = Color.White.copy(alpha = 0.82f), style = MaterialTheme.typography.bodyMedium)
        FinancialAmount(amount, Modifier.padding(top = 4.dp), Color.White)
        Text(supportingText, color = LoanRemindTokens.IceBlue, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
fun FinancialAmount(amount: String, modifier: Modifier = Modifier, color: Color = LoanRemindTokens.PrimaryText) {
    Text(amount, modifier, color = color, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
}

@Composable
fun BorrowerCard(name: String, detail: String, amount: String, status: String, modifier: Modifier = Modifier, statusTone: StatusTone = StatusTone.Neutral) {
    Column(modifier.fillMaxWidth().clip(CardShape).background(LoanRemindTokens.Surface).padding(20.dp)) {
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
    NavigationBar(containerColor = LoanRemindTokens.Surface) {
        items.forEachIndexed { index, item ->
            NavigationBarItem(selected = selectedIndex == index, onClick = { onItemSelected(index) }, icon = { Icon(item.icon, contentDescription = item.contentDescription) }, label = { Text(item.label) })
        }
    }
}
