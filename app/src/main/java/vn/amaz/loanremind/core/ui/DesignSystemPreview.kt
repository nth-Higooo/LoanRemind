package vn.amaz.loanremind.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import vn.amaz.loanremind.core.ui.theme.LoanRemindTheme

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun DesignSystemPreview() {
    LoanRemindTheme {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            ScreenHeader("Tổng quan", subtitle = "Tháng 12, 2026")
            MonthlySummaryCard("Tổng quan tháng này", "Tổng tiền dự kiến", "12.500.000 đ", "8 người vay cần được nhắc")
            BorrowerCard("Nguyễn Văn A", "Khoản vay mẫu", "1.250.000 đ", "Chưa nhắc", statusTone = StatusTone.Warning)
            ProgressIndicator(0.65f, label = "Tiến độ kiểm tra")
            StepIndicator(2, 4)
            NumericInput("1250000", {}, "Số tiền (VND)")
            StatusIndicator("Đã xác nhận", StatusTone.Success)
            StatusIndicator("Cần kiểm tra", StatusTone.Error)
            Text("Trạng thái rỗng, tải và lỗi dùng chung theo cùng hệ thống chữ.", style = MaterialTheme.typography.bodyLarge)
            PrimaryActionButton("Tiếp tục", {})
            SecondaryActionButton("Xem chi tiết", {})
            AppBottomNavigation(
                items = listOf(
                    BottomNavItem("Trang chủ", Icons.Outlined.Home, "Trang chủ"),
                    BottomNavItem("Danh bạ", Icons.Outlined.People, "Danh bạ"),
                    BottomNavItem("Lịch sử", Icons.Outlined.Schedule, "Lịch sử"),
                ),
                selectedIndex = 0,
                onItemSelected = {},
            )
        }
    }
}
