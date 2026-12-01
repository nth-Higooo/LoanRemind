package vn.amaz.loanremind.feature.contacts

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.amaz.loanremind.core.ui.EmptyState
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens

@Composable
fun ContactsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        ScreenHeader("Danh bạ", modifier = Modifier, onNavigationClick = onBack)
        EmptyState("Chưa có danh bạ", "Danh sách người vay sẽ xuất hiện sau khi tính năng dữ liệu được triển khai.")
        Text("Dữ liệu mẫu không được hiển thị như hồ sơ tài chính thật.", color = LoanRemindTokens.SecondaryText)
    }
}
