package vn.amaz.loanremind.feature.history

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import vn.amaz.loanremind.core.ui.*
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens
import vn.amaz.loanremind.data.local.*
import java.time.LocalDate

@Composable
fun HistoryScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val database = DatabaseProvider.get(LocalContext.current)
    var periods by remember { mutableStateOf<List<Pair<MonthlyStatementEntity, List<NotificationEntity>>>>(emptyList()) }
    LaunchedEffect(Unit) { periods = database.monthlyStatementDao().observeAll().first().map { it to database.notificationDao().observeForStatement(it.id).first() } }
    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Lịch sử", onNavigationClick = onBack)
        if (periods.isEmpty()) EmptyState("Chưa có lịch sử", "Các kỳ đã xác nhận sẽ xuất hiện tại đây.")
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) { items(periods, key = { it.first.id }) { (statement, notifications) -> HistoryPeriodCard(statement, notifications) } }
    }
}

@Composable
private fun HistoryPeriodCard(statement: MonthlyStatementEntity, notifications: List<NotificationEntity>) {
    val deadline = LocalDate.ofEpochDay(statement.deadlineEpochDay)
    val submitted = notifications.count { it.status == "SUBMITTED" || it.status == "DELIVERED" }
    val delivered = notifications.count { it.status == "DELIVERED" }
    val zaloConfirmed = notifications.count { it.status == "MANUALLY_CONFIRMED" }
    val unresolved = notifications.count { it.status == "UNKNOWN" || it.status == "FAILED" || it.status == "CONFIRMED" }
    LiquidGlass(Modifier.fillMaxWidth(), GlassVariant.Frosted) { Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(statement.period, style = MaterialTheme.typography.titleLarge)
        Text("Hạn chót: ${deadline.dayOfMonth}/${deadline.monthValue}")
        Text("Thông báo: ${notifications.size} • SMS đã gửi: $submitted • Đã báo giao: $delivered")
        Text("Zalo xác nhận thủ công: $zaloConfirmed • Chưa giải quyết: $unresolved", color = if (unresolved > 0) LoanRemindTokens.Warning else LoanRemindTokens.SecondaryText)
        notifications.filter { it.status in setOf("MANUALLY_CONFIRMED", "DELIVERED", "UNKNOWN", "FAILED") }.forEach { Text("${it.recipientSnapshot}: ${it.messageSnapshot}", color = LoanRemindTokens.SecondaryText) }
    } }
}
