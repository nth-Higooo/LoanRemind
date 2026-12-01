package vn.amaz.loanremind.feature.history

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.amaz.loanremind.core.ui.EmptyState
import vn.amaz.loanremind.core.ui.ScreenHeader

@Composable
fun HistoryScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(24.dp)) {
        ScreenHeader("Lịch sử", onNavigationClick = onBack)
        EmptyState("Chưa có lịch sử", "Các kỳ thu đã xác nhận sẽ được lưu tại đây khi tính năng dữ liệu sẵn sàng.", modifier = Modifier.padding(top = 20.dp))
    }
}
