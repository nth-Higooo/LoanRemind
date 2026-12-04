package vn.amaz.loanremind.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "borrowers", indices = [Index(value = ["stableKey"], unique = true)])
data class BorrowerEntity(
    @PrimaryKey val id: String,
    val stableKey: String,
    val displayName: String,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "loan_accounts",
    foreignKeys = [androidx.room.ForeignKey(entity = BorrowerEntity::class, parentColumns = ["id"], childColumns = ["borrowerId"], onDelete = androidx.room.ForeignKey.RESTRICT)],
    indices = [Index("borrowerId"), Index(value = ["loanIdentifier"], unique = true)],
)
data class LoanAccountEntity(
    @PrimaryKey val id: String,
    val borrowerId: String,
    val loanIdentifier: String,
    val loanProgram: String?,
    val createdAtEpochMs: Long,
)

@Entity(
    tableName = "contact_mappings",
    foreignKeys = [androidx.room.ForeignKey(entity = BorrowerEntity::class, parentColumns = ["id"], childColumns = ["borrowerId"], onDelete = androidx.room.ForeignKey.CASCADE)],
    indices = [Index(value = ["borrowerId"], unique = true)],
)
data class ContactMappingEntity(
    @PrimaryKey val id: String,
    val borrowerId: String,
    val smsAddress: String?,
    val recognizableZaloReference: String?,
    val confirmedAtEpochMs: Long?,
)

@Entity(tableName = "monthly_statements", indices = [Index(value = ["period"], unique = true)])
data class MonthlyStatementEntity(
    @PrimaryKey val id: String,
    val period: String,
    val deadlineEpochDay: Long,
    val status: String,
    val confirmedMessageSnapshotId: String?,
    val createdAtEpochMs: Long,
    val updatedAtEpochMs: Long,
)

@Entity(
    tableName = "statement_images",
    foreignKeys = [androidx.room.ForeignKey(entity = MonthlyStatementEntity::class, parentColumns = ["id"], childColumns = ["statementId"], onDelete = androidx.room.ForeignKey.CASCADE)],
    indices = [Index("statementId"), Index("contentHash"), Index(value = ["statementId", "sourceReference"], unique = true)],
)
data class StatementImageEntity(
    @PrimaryKey val id: String,
    val statementId: String,
    val sourceReference: String,
    val orientationDegrees: Int,
    val qualityStatus: String = "ADDED",
    val qualityMessage: String? = null,
    val contentHash: String? = null,
)

@Entity(
    tableName = "extracted_loan_records",
    foreignKeys = [
        androidx.room.ForeignKey(entity = MonthlyStatementEntity::class, parentColumns = ["id"], childColumns = ["statementId"], onDelete = androidx.room.ForeignKey.CASCADE),
        androidx.room.ForeignKey(entity = StatementImageEntity::class, parentColumns = ["id"], childColumns = ["sourceImageId"], onDelete = androidx.room.ForeignKey.RESTRICT),
        androidx.room.ForeignKey(entity = LoanAccountEntity::class, parentColumns = ["id"], childColumns = ["loanAccountId"], onDelete = androidx.room.ForeignKey.SET_NULL),
    ],
    indices = [Index("statementId"), Index("sourceImageId"), Index("loanAccountId"), Index(value = ["statementId", "loanIdentifier", "sourceRowReference"], unique = true)],
)
data class ExtractedLoanRecordEntity(
    @PrimaryKey val id: String,
    val statementId: String,
    val sourceImageId: String,
    val sourceRowReference: String,
    val loanAccountId: String?,
    val borrowerNameOriginal: String?,
    val borrowerNameCorrected: String?,
    val loanIdentifier: String,
    val loanProgramOriginal: String?,
    val loanProgramCorrected: String?,
    val interestOriginalVnd: Long?,
    val interestCorrectedVnd: Long?,
    val arrearsInterestVnd: Long? = null,
    val monthlyInterestVnd: Long? = null,
    val totalVnd: Long? = null,
    val savingsContributionVnd: Long?,
    val rowType: String,
    val reviewStatus: String,
)

@Entity(tableName = "message_templates", indices = [Index(value = ["name"], unique = true)])
data class MessageTemplateEntity(
    @PrimaryKey val id: String,
    val name: String,
    val body: String,
    val isDefault: Boolean,
)

@Entity(
    tableName = "notifications",
    foreignKeys = [androidx.room.ForeignKey(entity = MonthlyStatementEntity::class, parentColumns = ["id"], childColumns = ["statementId"], onDelete = androidx.room.ForeignKey.CASCADE)],
    indices = [Index("statementId"), Index(value = ["statementId", "borrowerId", "loanGroupKey"], unique = true)],
)
data class NotificationEntity(
    @PrimaryKey val id: String,
    val statementId: String,
    val borrowerId: String,
    val loanGroupKey: String,
    val recipientSnapshot: String,
    val messageSnapshot: String,
    val amountSnapshotVnd: Long?,
    val channel: String = "SMS",
    val status: String,
    val confirmedAtEpochMs: Long?,
)

@Entity(
    tableName = "send_attempts",
    foreignKeys = [androidx.room.ForeignKey(entity = NotificationEntity::class, parentColumns = ["id"], childColumns = ["notificationId"], onDelete = androidx.room.ForeignKey.CASCADE)],
    indices = [Index("notificationId"), Index(value = ["notificationId", "attemptKey"], unique = true)],
)
data class SendAttemptEntity(
    @PrimaryKey val id: String,
    val notificationId: String,
    val attemptKey: String,
    val channel: String,
    val status: String,
    val attemptedAtEpochMs: Long,
    val providerReference: String?,
)
