package vn.amaz.loanremind.feature.workflow

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.SecondaryActionButton
import vn.amaz.loanremind.core.ui.GlassVariant
import vn.amaz.loanremind.core.ui.LiquidGlass
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.StepIndicator
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens
import vn.amaz.loanremind.data.local.DatabaseProvider
import vn.amaz.loanremind.data.local.NotificationEntity
import vn.amaz.loanremind.messaging.ZaloShareHelper

@Composable
fun ZaloDeliveryScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val database = DatabaseProvider.get(context)
    val scope = rememberCoroutineScope()
    var pending by remember { mutableStateOf<List<NotificationEntity>>(emptyList()) }
    var current by remember { mutableStateOf<NotificationEntity?>(null) }
    var status by remember { mutableStateOf("Tin chưa được gửi.") }
    LaunchedEffect(Unit) {
        database.monthlyStatementDao().observeAll().first().firstOrNull()?.let { statement ->
            pending = database.notificationDao().observePendingZalo(statement.id).first()
            current = pending.firstOrNull()
        }
    }
    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Gửi tin nhắn Zalo", onNavigationClick = onBack)
        StepIndicator(4, 4)
        current?.let { message ->
            Text(message.recipientSnapshot, style = androidx.compose.material3.MaterialTheme.typography.headlineSmall)
            LiquidGlass(Modifier.fillMaxWidth(), GlassVariant.Frosted) {
                Text(message.messageSnapshot, modifier = Modifier.fillMaxWidth().padding(20.dp))
            }
            Text("Đã sao chép và mở Zalo chưa đồng nghĩa với đã gửi.", color = LoanRemindTokens.SecondaryText)
            PrimaryActionButton("Sao chép và mở Zalo", {
                ZaloShareHelper.copyMessage(context, message.messageSnapshot)
                val intent = ZaloShareHelper.shareIntent(message.messageSnapshot)
                if (ZaloShareHelper.isZaloAvailable(context)) intent.setPackage("com.zing.zalo")
                runCatching { context.startActivity(Intent.createChooser(intent, "Chia sẻ qua Zalo")) }.onFailure { status = "Không mở được Zalo; tin đã được sao chép để dán thủ công." }
                status = "Sau khi gửi thủ công, hãy xác nhận bên dưới."
            }, Modifier.fillMaxWidth())
            SecondaryActionButton("Tôi đã gửi xong", {
                scope.launch {
                    if (database.notificationDao().confirmManual(message.id, System.currentTimeMillis()) == 1) {
                        pending = pending.drop(1); current = pending.firstOrNull(); status = "Đã ghi nhận xác nhận thủ công."
                    }
                }
            }, Modifier.fillMaxWidth())
            Text("Có thể quay lại mà không xác nhận; tin sẽ vẫn ở trạng thái pending.", color = LoanRemindTokens.SecondaryText)
        } ?: Text("Không còn tin Zalo đang chờ xác nhận.")
        Text(status)
    }
}
