package vn.amaz.loanremind.feature.workflow

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import vn.amaz.loanremind.core.ui.PrimaryActionButton
import vn.amaz.loanremind.core.ui.GlassVariant
import vn.amaz.loanremind.core.ui.LiquidGlass
import vn.amaz.loanremind.core.ui.ScreenHeader
import vn.amaz.loanremind.core.ui.StepIndicator
import vn.amaz.loanremind.core.ui.theme.LoanRemindTokens
import vn.amaz.loanremind.data.local.DatabaseProvider
import vn.amaz.loanremind.data.local.ExtractedLoanRecordEntity
import vn.amaz.loanremind.domain.financial.FinancialReviewRules
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun FinancialReviewScreen(onBack: () -> Unit, onNext: () -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val database = remember { DatabaseProvider.get(context) }
    var statement by remember { mutableStateOf<vn.amaz.loanremind.data.local.MonthlyStatementEntity?>(null) }
    var records by remember { mutableStateOf<List<ExtractedLoanRecordEntity>>(emptyList()) }
    var period by remember { mutableStateOf(YearMonth.now().toString()) }
    var deadline by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        statement = database.monthlyStatementDao().observeAll().first().firstOrNull()
        statement?.let {
            period = it.period
            deadline = LocalDate.ofEpochDay(it.deadlineEpochDay).toString()
            records = database.extractedLoanRecordDao().observeForStatement(it.id).first()
        }
    }
    val incomplete = records.any { (it.interestCorrectedVnd ?: it.interestOriginalVnd) == null || it.savingsContributionVnd == null }
    Column(modifier.fillMaxWidth().padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        ScreenHeader("Kiểm tra tiền thu", onNavigationClick = onBack)
        StepIndicator(2, 4)
        OutlinedTextField(period, { value -> if (value.matches(Regex("\\d{0,4}(-\\d{0,2})?"))) { period = value; savePeriod(database, statement?.id, value, deadline) } }, label = { Text("Kỳ sao kê (YYYY-MM)") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(deadline, { value -> if (value.all(Char::isDigit) && value.length <= 10) { deadline = value; savePeriod(database, statement?.id, period, value) } }, label = { Text("Hạn chót dùng chung (YYYY-MM-DD)") }, modifier = Modifier.fillMaxWidth())
        Text(if (records.isEmpty()) "Chưa có bản ghi OCR đã xác minh. Không thể tiếp tục." else "${records.size} khoản vay cần kiểm tra", color = LoanRemindTokens.SecondaryText)
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f, fill = false)) {
            items(records, key = { it.id }) { record -> RecordCard(database, record) { records = records.map { current -> if (current.id == it.id) it else current } } }
        }
        if (incomplete) Text("Cần bổ sung đầy đủ tiền lãi và khoản gửi (có thể nhập 0) trước khi tiếp tục.", color = LoanRemindTokens.Error)
        PrimaryActionButton("Tiếp tục", onNext, Modifier.fillMaxWidth(), enabled = records.isNotEmpty() && !incomplete)
    }
}

@Composable
private fun RecordCard(database: vn.amaz.loanremind.data.local.LoanRemindDatabase, record: ExtractedLoanRecordEntity, onSaved: (ExtractedLoanRecordEntity) -> Unit) {
    var interest by remember(record.id) { mutableStateOf((record.interestCorrectedVnd ?: record.interestOriginalVnd)?.toString() ?: "") }
    var savings by remember(record.id) { mutableStateOf(record.savingsContributionVnd?.toString() ?: "") }
    val name = record.borrowerNameCorrected ?: record.borrowerNameOriginal ?: "Chưa có tên người vay"
    LiquidGlass(Modifier.fillMaxWidth(), GlassVariant.Frosted) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(name, style = MaterialTheme.typography.titleLarge)
            if (record.loanIdentifier.isNotBlank()) Text("Mã khoản vay: ${record.loanIdentifier}", style = MaterialTheme.typography.bodyLarge)
            Text("Lãi tồn: ${record.arrearsInterestVnd?.let { "$it VND" } ?: "Không có"} • Lãi tháng này: ${record.monthlyInterestVnd?.let { "$it VND" } ?: "Chưa đọc"} • Tổng số: ${record.totalVnd?.let { "$it VND" } ?: "Chưa đọc"}", style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(interest, { value -> if (value.all(Char::isDigit)) { interest = value; saveRecord(database, record, interest, savings, onSaved) } }, label = { Text("Tiền lãi (VND)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                OutlinedTextField(savings, { value -> if (value.all(Char::isDigit)) { savings = value; saveRecord(database, record, interest, savings, onSaved) } }, label = { Text("Khoản gửi (VND)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
            }
            if (record.interestOriginalVnd != record.interestCorrectedVnd && record.interestCorrectedVnd != null) Text("Giá trị OCR gốc được giữ lại: ${record.interestOriginalVnd} VND", color = LoanRemindTokens.SecondaryText)
            Text("Nguồn: ${record.sourceRowReference}", color = LoanRemindTokens.SecondaryText)
        }
    }
}

private fun savePeriod(database: vn.amaz.loanremind.data.local.LoanRemindDatabase, id: String?, period: String, deadline: String) {
    if (id == null) return
    val date = runCatching { LocalDate.parse(deadline) }.getOrNull() ?: runCatching { YearMonth.parse(period).atDay(3) }.getOrNull() ?: return
    kotlinx.coroutines.MainScope().launch { database.monthlyStatementDao().updatePeriodAndDeadline(id, period, date.toEpochDay(), System.currentTimeMillis()) }
}

private fun saveRecord(database: vn.amaz.loanremind.data.local.LoanRemindDatabase, record: ExtractedLoanRecordEntity, interest: String, savings: String, onSaved: (ExtractedLoanRecordEntity) -> Unit) {
    val interestValue = FinancialReviewRules.parseVnd(interest)
    val savingsValue = FinancialReviewRules.parseVnd(savings)
    kotlinx.coroutines.MainScope().launch { database.extractedLoanRecordDao().updateReviewValues(record.id, record.borrowerNameCorrected, record.loanProgramCorrected, interestValue, savingsValue, if (interestValue != null && savingsValue != null) "REVIEWED" else "INCOMPLETE"); onSaved(record.copy(interestCorrectedVnd = interestValue, savingsContributionVnd = savingsValue, reviewStatus = if (interestValue != null && savingsValue != null) "REVIEWED" else "INCOMPLETE")) }
}
