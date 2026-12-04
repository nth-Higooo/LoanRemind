package vn.amaz.loanremind.feature.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.data.local.DatabaseProvider
import vn.amaz.loanremind.data.local.MessageTemplateEntity
import vn.amaz.loanremind.domain.messaging.MessageTemplateEngine
import java.util.UUID

@Composable
fun SettingsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val database = DatabaseProvider.get(LocalContext.current)
    val scope = rememberCoroutineScope()
    var template by remember { mutableStateOf(MessageTemplateEngine.DEFAULT_TEMPLATE) }
    var error by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) { template = database.messageTemplateDao().findDefault()?.body ?: MessageTemplateEngine.DEFAULT_TEMPLATE }
    Column(modifier.fillMaxWidth().padding(24.dp)) {
        ScreenHeader("Cài đặt", onNavigationClick = onBack)
        Text("Mẫu tin nhắn dùng lại cho các tháng sau.", modifier = Modifier.padding(top = 24.dp))
        OutlinedTextField(template, { template = it; error = null }, label = { Text("Mẫu tin nhắn") }, modifier = Modifier.fillMaxWidth().padding(top = 12.dp), minLines = 4)
        error?.let { Text(it, modifier = Modifier.padding(top = 8.dp)) }
        PrimaryActionButton("Lưu mẫu", onClick = {
            val invalid = MessageTemplateEngine().validate(template)
            if (invalid.isNotEmpty()) error = "Placeholder không hỗ trợ: ${invalid.joinToString()}" else scope.launch { database.messageTemplateDao().upsert(MessageTemplateEntity(UUID.randomUUID().toString(), "Mặc định", template, true)) }
        }, modifier = Modifier.fillMaxWidth().padding(top = 16.dp))
    }
}
