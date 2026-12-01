package vn.amaz.loanremind.domain.model

data class Borrower(val id: String, val stableKey: String, val displayName: String)
data class LoanAccount(val id: String, val borrowerId: String, val loanIdentifier: String, val loanProgram: String?)
data class MonthlyStatement(val id: String, val period: String, val deadlineEpochDay: Long, val status: String)
data class ExtractedLoanRecord(
    val id: String,
    val statementId: String,
    val sourceImageId: String,
    val sourceRowReference: String,
    val loanIdentifier: String,
    val interestOriginalVnd: Long?,
    val interestCorrectedVnd: Long?,
    val savingsContributionVnd: Long?,
    val rowType: String,
    val reviewStatus: String,
)
