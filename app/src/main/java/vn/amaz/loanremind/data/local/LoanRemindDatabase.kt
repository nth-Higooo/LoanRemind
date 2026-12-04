package vn.amaz.loanremind.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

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
    version = 4,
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

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE statement_images ADD COLUMN qualityMessage TEXT")
        database.execSQL("ALTER TABLE statement_images ADD COLUMN contentHash TEXT")
        database.execSQL("CREATE INDEX IF NOT EXISTS index_statement_images_contentHash ON statement_images(contentHash)")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE notifications ADD COLUMN channel TEXT NOT NULL DEFAULT 'SMS'")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL("ALTER TABLE extracted_loan_records ADD COLUMN arrearsInterestVnd INTEGER")
        database.execSQL("ALTER TABLE extracted_loan_records ADD COLUMN monthlyInterestVnd INTEGER")
        database.execSQL("ALTER TABLE extracted_loan_records ADD COLUMN totalVnd INTEGER")
    }
}
