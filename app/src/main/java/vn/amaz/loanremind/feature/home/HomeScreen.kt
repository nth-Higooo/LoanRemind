package vn.amaz.loanremind.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import vn.amaz.loanremind.core.ui.MonthlySummaryCard
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens

@Composable
fun HomeScreen(onStartWorkflow: () -> Unit, onOpenSettings: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(modifier = Modifier.fillMaxWidth()) {
            ScreenHeader("Trang chủ", modifier = Modifier.weight(1f), subtitle = "Tháng 12, 2026")
            IconButton(onClick = onOpenSettings, modifier = Modifier.semantics { contentDescription = "Mở cài đặt" }) {
                Icon(Icons.Outlined.Settings, contentDescription = null)
            }
        }
        MonthlySummaryCard("Kỳ thu hiện tại", "Hạn chót chung", "03/12/2026", "Dữ liệu mẫu — chưa có hồ sơ thực tế")
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Bắt đầu kỳ thu", style = MaterialTheme.typography.titleMedium)
            Text("Thực hiện từng bước và kiểm tra lại trước khi gửi thông báo.", style = MaterialTheme.typography.bodyLarge, color = LoanRemindTokens.SecondaryText)
        }
        PrimaryActionButton("Chụp bảng kê", onStartWorkflow, modifier = Modifier.fillMaxWidth())
        Text("Tính năng đang phát triển — chưa kết nối camera, dữ liệu hoặc gửi tin nhắn.", style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText)
    }
}
