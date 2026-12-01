package vn.amaz.loanremind.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        BorrowerEntity::class,
        LoanAccountEntity::class,
        ContactMappingEntity::class,
        MonthlyStatementEntity::class,
        StatementImageEntity::class,
        ExtractedLoanRecordEntity::class,
        MessageTemplateEntity::class,
        NotificationEntity::class,
        SendAttemptEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class LoanRemindDatabase : RoomDatabase() {
    abstract fun borrowerDao(): BorrowerDao
    abstract fun loanAccountDao(): LoanAccountDao
    abstract fun contactMappingDao(): ContactMappingDao
    abstract fun monthlyStatementDao(): MonthlyStatementDao
    abstract fun statementImageDao(): StatementImageDao
    abstract fun extractedLoanRecordDao(): ExtractedLoanRecordDao
    abstract fun messageTemplateDao(): MessageTemplateDao
    abstract fun notificationDao(): NotificationDao
    abstract fun sendAttemptDao(): SendAttemptDao
    abstract fun borrowerGraphDao(): BorrowerGraphDao
    abstract fun statementTransactionDao(): StatementTransactionDao
}
