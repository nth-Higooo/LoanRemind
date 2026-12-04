package vn.amaz.loanremind.feature.workflow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import vn.amaz.loanremind.core.ui.EmptyState
import vn.amaz.loanremind.core.ui.FeedbackSurface
import vn.amaz.loanremind.core.ui.FeedbackTone
import vn.amaz.loanremind.core.ui.MessagePreviewSurface
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.StepIndicator
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens
import vn.amaz.loanremind.data.local.DatabaseProvider
import vn.amaz.loanremind.data.local.NotificationEntity

@Composable
fun MessageReviewScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val database = DatabaseProvider.get(LocalContext.current)
    val scope = rememberCoroutineScope()
    var statement by remember { mutableStateOf<vn.amaz.loanremind.data.local.MonthlyStatementEntity?>(null) }
    var messages by remember { mutableStateOf<List<NotificationEntity>>(emptyList()) }
    var confirmed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        statement = database.monthlyStatementDao().observeAll().first().firstOrNull()
        statement?.let {
            messages = database.notificationDao().observeForStatement(it.id).first()
            confirmed = messages.isNotEmpty() && messages.all { notification -> notification.status == "CONFIRMED" }
        }
    }
    val ready = messages.isNotEmpty()
    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Kiểm tra tin nhắn", onNavigationClick = onBack)
        StepIndicator(3, 4)
        Text("Mỗi bản xem trước hiển thị đúng người nhận và nội dung đã lưu. Chỉ xác nhận sau khi bạn kiểm tra toàn bộ.", color = LoanRemindTokens.SecondaryText, style = androidx.compose.material3.MaterialTheme.typography.bodyLarge)
        if (!ready) EmptyState("Chưa có tin nhắn để xem", "Thiếu bản ghi tài chính đã xác minh hoặc mapping người nhận. Không có dữ liệu thật nào được tạo.")
        else {
            LazyColumn(Modifier.weight(1f, fill = false), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(messages, key = { it.id }) { message ->
                    MessagePreviewSurface(message.recipientSnapshot, message.messageSnapshot)
                }
            }
        }
        if (confirmed) FeedbackSurface("Đã xác nhận bản nháp", "Nội dung và người nhận đã được lưu. Việc gửi vẫn cần bước tiếp theo.", FeedbackTone.Success)
        else if (ready) FeedbackSurface("Cần xác nhận rõ ràng", "Thao tác này chỉ lưu snapshot xác nhận; chưa gửi SMS hoặc Zalo.", FeedbackTone.Warning)
        PrimaryActionButton("Xác nhận nội dung", onClick = {
            if (!confirmed && ready) scope.launch { messages.forEach { database.notificationDao().updateStatus(it.id, "CONFIRMED", System.currentTimeMillis()) }; confirmed = true }
        }, modifier = Modifier.fillMaxWidth(), enabled = ready && !confirmed)
        Text("Kênh SMS/Zalo chưa được tích hợp; thao tác này chỉ lưu snapshot xác nhận.", color = LoanRemindTokens.SecondaryText)
    }
}
