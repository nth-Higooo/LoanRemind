package vn.amaz.loanremind.feature.workflow

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.SecondaryActionButton
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.StepIndicator
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens
import vn.amaz.loanremind.data.local.DatabaseProvider

@Composable
fun SmsDeliveryScreen(onBack: () -> Unit, onOpenZalo: () -> Unit = {}, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val database = DatabaseProvider.get(context)
    val scope = rememberCoroutineScope()
    var confirmedCount by remember { mutableStateOf(0) }
    var message by remember { mutableStateOf("Chưa bắt đầu gửi.") }
    var permissionRequested by remember { mutableStateOf(false) }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted -> message = if (granted) "Đã cấp quyền. Bạn có thể bắt đầu gửi từng tin." else "Chưa được cấp quyền gửi SMS." }
    LaunchedEffect(Unit) { database.monthlyStatementDao().observeAll().first().firstOrNull()?.let { statement -> confirmedCount = database.notificationDao().observeForStatement(statement.id).first().count { it.status == "CONFIRMED" } } }
    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Đang gửi thông báo", onNavigationClick = onBack)
        StepIndicator(4, 4)
        Text("$confirmedCount tin đã xác nhận", style = androidx.compose.material3.MaterialTheme.typography.titleLarge)
        Text("SMS có thể phát sinh cước nhà mạng. Ứng dụng không tự động gửi lại khi kết quả không rõ.", color = LoanRemindTokens.SecondaryText)
        Text(message)
        PrimaryActionButton("Cấp quyền gửi SMS", { permissionRequested = true; permissionLauncher.launch(Manifest.permission.SEND_SMS) }, Modifier.fillMaxWidth(), enabled = !permissionRequested && ContextCompat.checkSelfPermission(context, Manifest.permission.SEND_SMS) != PackageManager.PERMISSION_GRANTED)
        Text("Hãy kiểm tra từng người nhận trước khi gửi. Có thể dùng ứng dụng SMS hệ thống khi native SMS không khả dụng.", color = LoanRemindTokens.SecondaryText)
        SecondaryActionButton("Gửi tin nhắn Zalo", onOpenZalo, modifier = Modifier.fillMaxWidth())
    }
}
