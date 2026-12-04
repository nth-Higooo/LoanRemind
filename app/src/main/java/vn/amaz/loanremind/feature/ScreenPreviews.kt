package vn.amaz.loanremind.feature

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.runtime.Composable
import vn.amaz.loanremind.core.ui.theme.LoanRemindTheme
import vn.amaz.loanremind.feature.contacts.ContactsScreen
import vn.amaz.loanremind.feature.history.HistoryScreen
import vn.amaz.loanremind.feature.home.HomeScreen
import vn.amaz.loanremind.feature.home.HomeUiState
import vn.amaz.loanremind.feature.settings.SettingsScreen
import vn.amaz.loanremind.feature.workflow.WorkflowScreen

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun HomeScreenPreview() {
    LoanRemindTheme { HomeScreen({}, {}, Modifier.padding(24.dp), HomeUiState.emptyNow()) }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 860)
@Composable
private fun HomeScreenDraftPreview() {
    LoanRemindTheme {
        HomeScreen(
            onStartWorkflow = {},
            onOpenSettings = {},
            modifier = Modifier.padding(24.dp),
            state = HomeUiState("Tháng 12, 2026", "03/12/2026", statementExists = true, statementStatus = "DRAFT"),
        )
    }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun WorkflowScreenPreview() {
    LoanRemindTheme { WorkflowScreen(2, {}, {}, Modifier.padding(24.dp)) }
}

@Preview(showBackground = true, widthDp = 390)
@Composable
private fun SecondaryScreensPreview() {
    LoanRemindTheme {
        Column {
            ContactsScreen({})
            HistoryScreen({})
            SettingsScreen({})
        }
    }
}
