package vn.amaz.loanremind.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.YearMonth
import vn.amaz.loanremind.core.ui.FeedbackSurface
import vn.amaz.loanremind.core.ui.FeedbackTone
import vn.amaz.loanremind.core.ui.GlassIconButton
import vn.amaz.loanremind.core.ui.GlassVariant
import vn.amaz.loanremind.core.ui.LiquidGlass
import vn.amaz.loanremind.core.ui.LogoMark
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.ProgressIndicator
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.StepIndicator
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens

data class HomeUiState(
    val periodLabel: String,
    val deadlineLabel: String,
    val statementExists: Boolean,
    val statementStatus: String? = null,
) {
    val progressStep: Int
        get() = when (statementStatus) {
            "CONFIRMED" -> 4
            "READY" -> 3
            "REVIEWED" -> 2
            "DRAFT" -> 1
            else -> 0
        }

    val actionLabel: String get() = if (statementExists) "Tiếp tục kỳ thu" else "Bắt đầu kỳ thu"

    val actionSupportingText: String
        get() = if (statementExists) "Bạn có thể tiếp tục từ bảng kê đã lưu và kiểm tra trước khi gửi."
        else "Thêm bảng kê tháng này. Ứng dụng sẽ lưu lại để bạn kiểm tra từng bước."

    companion object {
        fun emptyNow(): HomeUiState {
            val period = YearMonth.now()
            return HomeUiState(period.toVietnameseLabel(), period.atDay(3).toVietnameseLabel(), false)
        }
    }
}

private fun YearMonth.toVietnameseLabel() = "Tháng ${monthValue.toString().padStart(2, '0')}, $year"
private fun LocalDate.toVietnameseLabel() = "${dayOfMonth.toString().padStart(2, '0')}/${monthValue.toString().padStart(2, '0')}/$year"

@Composable
fun HomeScreen(
    onStartWorkflow: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
    state: HomeUiState = HomeUiState.emptyNow(),
) {
    Column(modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            LogoMark(Modifier.size(48.dp))
            Spacer(Modifier.width(12.dp))
            ScreenHeader("Trang chủ", modifier = Modifier.weight(1f), subtitle = state.periodLabel)
            GlassIconButton(Icons.Outlined.Settings, "Mở cài đặt", onOpenSettings)
        }
        LiquidGlass(Modifier.fillMaxWidth(), GlassVariant.Deep) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(if (state.statementExists) "Kỳ thu đang thực hiện" else "Kỳ thu tiếp theo", color = LoanRemindTokens.IceBlue, style = MaterialTheme.typography.bodyLarge)
                Text("Hạn chót chung", color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.76f), style = MaterialTheme.typography.bodyMedium)
                Text(state.deadlineLabel, color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.displaySmall)
                Text(state.actionSupportingText, color = LoanRemindTokens.IceBlue, style = MaterialTheme.typography.bodyLarge)
                PrimaryActionButton(state.actionLabel, onStartWorkflow, Modifier.fillMaxWidth())
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("Tiến độ tháng này", style = MaterialTheme.typography.titleMedium)
                Text("${state.progressStep}/4 bước", style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText)
            }
            StepIndicator(state.progressStep, 4)
            ProgressIndicator(state.progressStep / 4f, label = when (state.progressStep) {
                0 -> "Chưa bắt đầu"
                1 -> "Đã bắt đầu chuẩn bị bảng kê"
                2 -> "Đã kiểm tra tiền thu"
                3 -> "Đang chờ xác nhận tin nhắn"
                else -> "Đã hoàn tất kỳ thu"
            })
        }
        if (!state.statementExists) {
            FeedbackSurface("Chưa có hồ sơ tháng này", "Bắt đầu bằng nút chính ở trên. Không có dữ liệu nào được tự động tạo.", FeedbackTone.Neutral)
        } else if (state.progressStep < 4) {
            FeedbackSurface("Còn việc cần hoàn tất", "Kiểm tra từng bước trước khi xác nhận gửi thông báo.", FeedbackTone.Warning)
        }
        Text("Làm việc cục bộ · bạn luôn xác nhận trước khi gửi", style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText)
    }
}
