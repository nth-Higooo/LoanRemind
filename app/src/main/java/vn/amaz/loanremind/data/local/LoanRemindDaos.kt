package vn.amaz.loanremind.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface BorrowerDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(borrower: BorrowerEntity)
    @Query("SELECT * FROM borrowers ORDER BY displayName") fun observeAll(): Flow<List<BorrowerEntity>>
    @Query("SELECT * FROM borrowers WHERE id = :id") suspend fun findById(id: String): BorrowerEntity?
}

@Dao
interface LoanAccountDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(account: LoanAccountEntity)
    @Query("SELECT * FROM loan_accounts WHERE borrowerId = :borrowerId ORDER BY loanIdentifier") fun observeForBorrower(borrowerId: String): Flow<List<LoanAccountEntity>>
    @Query("SELECT * FROM loan_accounts WHERE loanIdentifier = :loanIdentifier") suspend fun findByIdentifier(loanIdentifier: String): LoanAccountEntity?
}

data class BorrowerWithLoans(
    @Embedded val borrower: BorrowerEntity,
    @Relation(parentColumn = "id", entityColumn = "borrowerId") val loans: List<LoanAccountEntity>,
)

@Dao
abstract class BorrowerGraphDao {
    @Transaction
    @Query("SELECT * FROM borrowers WHERE id = :borrowerId")
    abstract suspend fun findWithLoans(borrowerId: String): BorrowerWithLoans?
}

@Dao
interface ContactMappingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(mapping: ContactMappingEntity)
    @Query("SELECT * FROM contact_mappings WHERE borrowerId = :borrowerId") fun observeForBorrower(borrowerId: String): Flow<ContactMappingEntity?>
    @Query("SELECT * FROM contact_mappings ORDER BY borrowerId") fun observeAll(): Flow<List<ContactMappingEntity>>
}

@Dao
interface MonthlyStatementDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(statement: MonthlyStatementEntity)
    @Query("SELECT * FROM monthly_statements WHERE period = :period") suspend fun findByPeriod(period: String): MonthlyStatementEntity?
    @Query("SELECT * FROM monthly_statements ORDER BY period DESC") fun observeAll(): Flow<List<MonthlyStatementEntity>>
    @Query("UPDATE monthly_statements SET deadlineEpochDay = :deadlineEpochDay, updatedAtEpochMs = :updatedAtEpochMs WHERE id = :id") suspend fun updateDeadline(id: String, deadlineEpochDay: Long, updatedAtEpochMs: Long)
    @Query("UPDATE monthly_statements SET period = :period, deadlineEpochDay = :deadlineEpochDay, updatedAtEpochMs = :updatedAtEpochMs WHERE id = :id") suspend fun updatePeriodAndDeadline(id: String, period: String, deadlineEpochDay: Long, updatedAtEpochMs: Long)
}

@Dao
interface StatementImageDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(image: StatementImageEntity)
    @Query("SELECT * FROM statement_images WHERE id = :id") suspend fun findById(id: String): StatementImageEntity?
    @Query("SELECT * FROM statement_images WHERE statementId = :statementId ORDER BY sourceReference") suspend fun findForStatement(statementId: String): List<StatementImageEntity>
    @Query("SELECT * FROM statement_images WHERE statementId = :statementId ORDER BY sourceReference") fun observeForStatement(statementId: String): Flow<List<StatementImageEntity>>
    @Query("DELETE FROM statement_images WHERE id = :id") suspend fun deleteById(id: String)
    @Query("SELECT * FROM statement_images WHERE statementId = :statementId AND contentHash = :contentHash LIMIT 1") suspend fun findByContentHash(statementId: String, contentHash: String): StatementImageEntity?
    @Query("UPDATE statement_images SET qualityStatus = 'ADDED', qualityMessage = 'Ảnh cần kiểm tra lại.' WHERE qualityStatus = 'PROCESSING'") suspend fun resetInterruptedProcessing()
    @Query("UPDATE statement_images SET sourceReference = :sourceReference, orientationDegrees = :orientationDegrees, qualityStatus = :qualityStatus, qualityMessage = NULL, contentHash = NULL WHERE id = :id") suspend fun updateSource(id: String, sourceReference: String, orientationDegrees: Int, qualityStatus: String)
    @Query("UPDATE statement_images SET qualityStatus = :qualityStatus, qualityMessage = :qualityMessage, contentHash = :contentHash, orientationDegrees = :orientationDegrees WHERE id = :id") suspend fun updateQuality(id: String, qualityStatus: String, qualityMessage: String?, contentHash: String?, orientationDegrees: Int)
}

@Dao
interface ExtractedLoanRecordDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(record: ExtractedLoanRecordEntity)
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertAll(records: List<ExtractedLoanRecordEntity>)
    @Query("SELECT * FROM extracted_loan_records WHERE statementId = :statementId ORDER BY sourceRowReference") fun observeForStatement(statementId: String): Flow<List<ExtractedLoanRecordEntity>>
    @Query("SELECT COUNT(*) FROM extracted_loan_records WHERE statementId = :statementId") suspend fun countForStatement(statementId: String): Int
    @Query("DELETE FROM extracted_loan_records WHERE statementId = :statementId") suspend fun deleteForStatement(statementId: String)
    @androidx.room.Transaction
    suspend fun replaceForStatement(statementId: String, records: List<ExtractedLoanRecordEntity>) {
        deleteForStatement(statementId)
        insertAll(records)
    }
    @Query("UPDATE extracted_loan_records SET borrowerNameCorrected = :borrowerName, loanProgramCorrected = :loanProgram, interestCorrectedVnd = :interestVnd, savingsContributionVnd = :savingsVnd, reviewStatus = :reviewStatus WHERE id = :id") suspend fun updateReviewValues(id: String, borrowerName: String?, loanProgram: String?, interestVnd: Long?, savingsVnd: Long?, reviewStatus: String)
}

@Dao
interface MessageTemplateDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(template: MessageTemplateEntity)
    @Query("SELECT * FROM message_templates WHERE isDefault = 1 LIMIT 1") fun observeDefault(): Flow<MessageTemplateEntity?>
    @Query("SELECT * FROM message_templates WHERE isDefault = 1 LIMIT 1") suspend fun findDefault(): MessageTemplateEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun upsert(template: MessageTemplateEntity)
}

@Dao
interface NotificationDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(notification: NotificationEntity)
    @Query("SELECT * FROM notifications WHERE statementId = :statementId ORDER BY borrowerId") fun observeForStatement(statementId: String): Flow<List<NotificationEntity>>
    @Query("UPDATE notifications SET status = :status, confirmedAtEpochMs = :confirmedAtEpochMs WHERE id = :id") suspend fun updateStatus(id: String, status: String, confirmedAtEpochMs: Long?)
    @Query("SELECT * FROM notifications WHERE statementId = :statementId AND channel = 'ZALO' AND status = 'CONFIRMED' ORDER BY borrowerId") fun observePendingZalo(statementId: String): Flow<List<NotificationEntity>>
    @Query("UPDATE notifications SET status = 'MANUALLY_CONFIRMED', confirmedAtEpochMs = :confirmedAtEpochMs WHERE id = :id AND status = 'CONFIRMED'") suspend fun confirmManual(id: String, confirmedAtEpochMs: Long?): Int
}

@Dao
interface SendAttemptDao {
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insert(attempt: SendAttemptEntity)
    @Query("SELECT * FROM send_attempts WHERE notificationId = :notificationId ORDER BY attemptedAtEpochMs") fun observeForNotification(notificationId: String): Flow<List<SendAttemptEntity>>
    @Query("SELECT * FROM send_attempts WHERE notificationId = :notificationId AND attemptKey = :attemptKey LIMIT 1") suspend fun findByAttemptKey(notificationId: String, attemptKey: String): SendAttemptEntity?
    @Query("UPDATE send_attempts SET status = :status WHERE id = :id") suspend fun updateStatus(id: String, status: String)
    @Query("UPDATE send_attempts SET status = :status WHERE notificationId = :notificationId AND channel = 'SMS'") suspend fun updateSmsStatus(notificationId: String, status: String)
}

@Dao
abstract class StatementTransactionDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertStatement(statement: MonthlyStatementEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertImage(image: StatementImageEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract suspend fun insertRecord(record: ExtractedLoanRecordEntity)

    @Transaction
    open suspend fun insertStatementImageAndRecord(statement: MonthlyStatementEntity, image: StatementImageEntity, record: ExtractedLoanRecordEntity) {
        insertStatement(statement)
        insertImage(image)
        insertRecord(record)
    }
}
