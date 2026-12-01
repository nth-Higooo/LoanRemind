package vn.amaz.loanremind.feature.contacts

import android.provider.ContactsContract
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens
import vn.amaz.loanremind.data.local.*
import vn.amaz.loanremind.domain.contact.PhoneNumberNormalizer
import java.util.UUID

@Composable
fun ContactsScreen(onBack: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    val scope = rememberCoroutineScope()
    var borrowers by remember { mutableStateOf<List<BorrowerEntity>>(emptyList()) }
    var mappings by remember { mutableStateOf<List<ContactMappingEntity>>(emptyList()) }
    var search by remember { mutableStateOf("") }
    var selectedBorrowerId by remember { mutableStateOf<String?>(null) }
    var zaloBorrower by remember { mutableStateOf<BorrowerEntity?>(null) }
    var zaloReference by remember { mutableStateOf("") }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickContact()) { uri ->
        val borrowerId = selectedBorrowerId ?: return@rememberLauncherForActivityResult
        val phone = uri?.let { contactUri ->
            context.contentResolver.query(contactUri, arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER), null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) cursor.getString(0) else null
            }
        }?.let(PhoneNumberNormalizer::normalizeVietnamese)
        if (phone != null) scope.launch {
            val previous = mappings.firstOrNull { it.borrowerId == borrowerId }
            database.contactMappingDao().upsert(ContactMappingEntity(previous?.id ?: UUID.randomUUID().toString(), borrowerId, phone, previous?.recognizableZaloReference, System.currentTimeMillis()))
        }
        selectedBorrowerId = null
    }
    LaunchedEffect(Unit) {
        launch { database.borrowerDao().observeAll().collect { borrowers = it } }
        launch { database.contactMappingDao().observeAll().collect { mappings = it } }
    }
    val visible = borrowers.filter { it.displayName.contains(search, ignoreCase = true) }
    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Danh bạ", onNavigationClick = onBack)
        OutlinedTextField(search, { search = it }, label = { Text("Tìm người vay") }, modifier = Modifier.fillMaxWidth())
        Text("Người nhận đã xác nhận sẽ được ghi nhớ cho các kỳ sau.", color = LoanRemindTokens.SecondaryText)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(visible, key = { it.id }) { borrower ->
                val mapping = mappings.firstOrNull { it.borrowerId == borrower.id }
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(borrower.displayName)
                        Text(mapping?.smsAddress?.let { "Tin nhắn điện thoại: $it" } ?: "Chưa chọn người nhận SMS", color = LoanRemindTokens.SecondaryText)
                        Text(mapping?.recognizableZaloReference?.let { "Zalo: $it" } ?: "Chưa lưu tham chiếu Zalo", color = LoanRemindTokens.SecondaryText)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { selectedBorrowerId = borrower.id; picker.launch(null) }) { Text("Tin nhắn điện thoại") }
                            OutlinedButton(onClick = { zaloBorrower = borrower; zaloReference = mapping?.recognizableZaloReference.orEmpty() }) { Text("Tin nhắn Zalo") }
                        }
                    }
                }
            }
        }
    }
    zaloBorrower?.let { borrower ->
        AlertDialog(
            onDismissRequest = { zaloBorrower = null },
            title = { Text("Lưu tham chiếu Zalo") },
            text = { OutlinedTextField(zaloReference, { zaloReference = it }, label = { Text("Tên hiển thị hoặc tham chiếu") }) },
            confirmButton = { Button(onClick = { scope.launch { val previous = mappings.firstOrNull { it.borrowerId == borrower.id }; database.contactMappingDao().upsert(ContactMappingEntity(previous?.id ?: UUID.randomUUID().toString(), borrower.id, previous?.smsAddress, zaloReference.trim().ifBlank { null }, System.currentTimeMillis())); zaloBorrower = null } }) { Text("Lưu") } },
            dismissButton = { OutlinedButton(onClick = { zaloBorrower = null }) { Text("Hủy") } },
        )
    }
}
