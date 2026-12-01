package vn.amaz.loanremind.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens

@Composable
fun SettingsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(24.dp)) {
        ScreenHeader("Cài đặt", onNavigationClick = onBack)
        Text("Cài đặt sẽ được bổ sung ở phase sau.", modifier = Modifier.padding(top = 24.dp), style = androidx.compose.material3.MaterialTheme.typography.bodyLarge, color = LoanRemindTokens.SecondaryText)
    }
}
