package vn.amaz.loanremind.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import vn.amaz.loanremind.core.ui.theme.LoanRemindTheme
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens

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

/** Development-only visual checkpoint for UX-01. Not connected to production navigation. */
@Preview(showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun LiquidGlassMaterialLabPreview() {
    LoanRemindTheme {
        Box(
            Modifier
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF07182B), Color(0xFF174B73), Color(0xFFDCECF7)),
                    ),
                )
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Material Lab · UX-01", color = Color.White, style = MaterialTheme.typography.headlineSmall)
                Text("Prototype optique — aucune donnée nghiệp vụ", color = Color.White.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium)
                GlassLabSample(GlassVariant.Clear, "Clear Glass", "Điều khiển nổi nhẹ", Color.White)
                GlassLabSample(GlassVariant.Frosted, "Frosted Glass", "Lớp phủ điều hướng", LoanRemindTokens.PrimaryText)
                GlassLabSample(GlassVariant.Tinted, "Tinted Glass", "Tóm tắt theo ngữ cảnh", LoanRemindTokens.PrimaryText)
                GlassLabSample(GlassVariant.Deep, "Deep Glass", "Điểm nhấn kỳ thu", Color.White)
                SolidLabSample()
            }
        }
    }
}

@Composable
private fun GlassLabSample(variant: GlassVariant, title: String, description: String, contentColor: Color) {
    LiquidGlass(Modifier.fillMaxWidth(), variant, onClick = {}) {
        Row(Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(title, color = contentColor, style = MaterialTheme.typography.titleMedium)
                Text(description, color = contentColor.copy(alpha = 0.78f), style = MaterialTheme.typography.bodyMedium)
            }
            Text("↗", color = contentColor, style = MaterialTheme.typography.titleLarge)
        }
    }
}

@Composable
private fun SolidLabSample() {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(20.dp))
            .background(LoanRemindTokens.Surface)
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text("Solid Surface", style = MaterialTheme.typography.titleMedium)
        Text("Dữ liệu nhạy cảm và trường nhập liệu", style = MaterialTheme.typography.bodyMedium, color = LoanRemindTokens.SecondaryText)
    }
}

/** UX-02 state board: component contracts are exercised without production data or navigation. */
@Preview(showBackground = true, widthDp = 390, heightDp = 1200)
@Composable
private fun ComponentLibraryStatesPreview() {
    LoanRemindTheme {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Component library · UX-02", style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GlassIconButton(Icons.Outlined.Settings, "Mở cài đặt", {})
                GlassIconButton(Icons.Outlined.Settings, "Đang tắt", {}, enabled = false)
            }
            PrimaryActionButton("Tiếp tục", {})
            SecondaryActionButton("Quay lại", {}, enabled = false)
            SearchField("Nguyễn", {}, placeholder = "Tìm người vay")
            DateSelector("Hạn chót chung", "03/12/2026", {})
            SelectionControl("SMS", selected = true, onSelected = {}, supportingText = "Gửi qua tin nhắn điện thoại")
            SelectionControl("Zalo", selected = false, onSelected = {}, supportingText = "Cần xác nhận thủ công")
            SelectionControl("Lưu lựa chọn này", selected = true, onSelected = {}, multiple = true)
            MessagePreviewSurface("Nguyễn Văn A", "Tb thu tiền lãi vay t12 là … cảm ơn.")
            FeedbackSurface("Đã lưu bản nháp", "Bạn có thể tiếp tục kiểm tra bất cứ lúc nào.", FeedbackTone.Success)
            FeedbackSurface("Đang xử lý", "Đang đọc bảng kê…", loading = true)
            FeedbackSurface("Cần kiểm tra", "Một trang ảnh chưa đủ rõ để đọc.", FeedbackTone.Warning)
            FeedbackSurface("Không thể tiếp tục", "Hãy kiểm tra kết nối với ứng dụng nhắn tin.", FeedbackTone.Error)
        }
    }
}
