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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.LiquidGlass
import vn.amaz.loanremind.core.ui.GlassVariant
import vn.amaz.loanremind.core.ui.SearchField
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.SecondaryActionButton
import vn.amaz.loanremind.core.ui.StatusIndicator
import vn.amaz.loanremind.core.ui.StatusTone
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
        SearchField(search, { search = it }, placeholder = "Tìm người vay")
        Text("Chỉ người nhận bạn xác nhận mới được dùng cho các kỳ sau.", color = LoanRemindTokens.SecondaryText, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(visible, key = { it.id }) { borrower ->
                val mapping = mappings.firstOrNull { it.borrowerId == borrower.id }
                LiquidGlass(Modifier.fillMaxWidth(), GlassVariant.Frosted) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(borrower.displayName, style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
                                Text("Người nhận của kỳ thu", color = LoanRemindTokens.SecondaryText, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                            }
                            StatusIndicator(if (mapping?.smsAddress != null || mapping?.recognizableZaloReference != null) "Đã lưu" else "Cần chọn", if (mapping?.smsAddress != null || mapping?.recognizableZaloReference != null) StatusTone.Success else StatusTone.Warning)
                        }
                        Text(mapping?.smsAddress?.let { "Điện thoại: $it" } ?: "Chưa chọn số điện thoại", color = LoanRemindTokens.SecondaryText, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                        Text(mapping?.recognizableZaloReference?.let { "Zalo: $it" } ?: "Chưa lưu tham chiếu Zalo", color = LoanRemindTokens.SecondaryText, style = androidx.compose.material3.MaterialTheme.typography.bodyMedium)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            PrimaryActionButton("Chọn số điện thoại", { selectedBorrowerId = borrower.id; picker.launch(null) }, modifier = Modifier.fillMaxWidth())
                            SecondaryActionButton("Lưu tham chiếu Zalo", { zaloBorrower = borrower; zaloReference = mapping?.recognizableZaloReference.orEmpty() }, modifier = Modifier.fillMaxWidth())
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
            confirmButton = { PrimaryActionButton("Lưu", onClick = { scope.launch { val previous = mappings.firstOrNull { it.borrowerId == borrower.id }; database.contactMappingDao().upsert(ContactMappingEntity(previous?.id ?: UUID.randomUUID().toString(), borrower.id, previous?.smsAddress, zaloReference.trim().ifBlank { null }, System.currentTimeMillis())); zaloBorrower = null } }) },
            dismissButton = { SecondaryActionButton("Hủy", onClick = { zaloBorrower = null }) },
        )
    }
}
