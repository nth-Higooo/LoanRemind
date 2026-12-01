package vn.amaz.loanremind.data.repository

import java.time.LocalDate
import java.time.YearMonth
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import vn.amaz.loanremind.data.local.LoanRemindDatabase
import vn.amaz.loanremind.data.local.MonthlyStatementEntity
import vn.amaz.loanremind.domain.model.MonthlyStatement
import vn.amaz.loanremind.domain.repository.MonthlyStatementRepository

class LocalMonthlyStatementRepository(private val database: LoanRemindDatabase) : MonthlyStatementRepository {
    override fun observeStatements(): Flow<List<MonthlyStatement>> = database.monthlyStatementDao().observeAll().map { rows -> rows.map(MonthlyStatementEntity::toDomain) }

    override suspend fun getOrCreate(period: YearMonth): MonthlyStatement {
        val existing = database.monthlyStatementDao().findByPeriod(period.toString())
        if (existing != null) return existing.toDomain()
        val now = System.currentTimeMillis()
        val created = MonthlyStatementEntity(
            id = UUID.randomUUID().toString(),
            period = period.toString(),
            deadlineEpochDay = period.atDay(3).toEpochDay(),
            status = "DRAFT",
            confirmedMessageSnapshotId = null,
            createdAtEpochMs = now,
            updatedAtEpochMs = now,
        )
        database.monthlyStatementDao().insert(created)
        return created.toDomain()
    }

    override suspend fun updateDeadline(statementId: String, deadlineEpochDay: Long) {
        database.monthlyStatementDao().updateDeadline(statementId, deadlineEpochDay, System.currentTimeMillis())
    }
}

private fun MonthlyStatementEntity.toDomain() = MonthlyStatement(id, period, deadlineEpochDay, status)
