package vn.amaz.loanremind.domain.repository

import java.time.YearMonth
import kotlinx.coroutines.flow.Flow
import vn.amaz.loanremind.domain.model.MonthlyStatement

interface MonthlyStatementRepository {
    fun observeStatements(): Flow<List<MonthlyStatement>>
    suspend fun getOrCreate(period: YearMonth): MonthlyStatement
    suspend fun updateDeadline(statementId: String, deadlineEpochDay: Long)
}
