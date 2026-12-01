package vn.amaz.loanremind.feature.workflow

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.amaz.loanremind.core.ui.EmptyState
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.StepIndicator
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens

private val steps = listOf("Chụp bảng kê", "Kiểm tra tiền thu", "Kiểm tra tin nhắn", "Gửi thông báo")

@Composable
fun WorkflowScreen(step: Int, onBack: () -> Unit, onNext: (Int) -> Unit, modifier: Modifier = Modifier) {
    val safeStep = step.coerceIn(1, steps.size)
    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        ScreenHeader(steps[safeStep - 1], onNavigationClick = onBack)
        StepIndicator(safeStep, steps.size)
        Text("Bước $safeStep / ${steps.size}", style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText)
        EmptyState("Màn hình đang phát triển", "Chức năng của bước này chưa được kết nối trong Phase 03. Không có dữ liệu thật hoặc hành động gửi nào được thực hiện.")
        PrimaryActionButton(if (safeStep == steps.size) "Hoàn tất xem trước" else "Tiếp tục", { onNext(safeStep + 1) }, modifier = Modifier.fillMaxWidth())
    }
}
