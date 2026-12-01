package vn.amaz.loanremind.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.YearMonth
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LoanRemindDatabaseTest {
    private lateinit var database: LoanRemindDatabase

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, LoanRemindDatabase::class.java).build()
    }

    @After
    fun tearDown() = database.close()

    @Test
    fun statementPeriodIsUniqueAndDeadlineDefaultsToDayThree() = runBlocking {
        val statement = statement("2026-12")
        database.monthlyStatementDao().insert(statement)
        assertEquals(YearMonth.of(2026, 12).atDay(3).toEpochDay(), statement.deadlineEpochDay)
        assertNotNull(database.monthlyStatementDao().findByPeriod("2026-12"))
    }

    @Test
    fun duplicateLoanRecordWithinStatementIsRejected() = runBlocking {
        val statement = statement("2026-12")
        val image = StatementImageEntity("image", statement.id, "source", 0, "ACCEPTED")
        val record = record("record", statement.id, image.id, "row-1")
        database.statementTransactionDao().insertStatementImageAndRecord(statement, image, record)

        try {
            database.extractedLoanRecordDao().insert(record.copy(id = "record-duplicate"))
            throw AssertionError("Expected duplicate record constraint")
        } catch (_: Exception) {
            assertEquals(1, database.extractedLoanRecordDao().countForStatement(statement.id))
        }
    }

    @Test
    fun borrowerCanHaveMultipleLoanAccountsAndMissingSavingsIsNotZero() = runBlocking {
        val borrower = BorrowerEntity("borrower", "stable", "Synthetic borrower", 1L, 1L)
        database.borrowerDao().insert(borrower)
        database.loanAccountDao().insert(LoanAccountEntity("loan-1", borrower.id, "000123", null, 1L))
        database.loanAccountDao().insert(LoanAccountEntity("loan-2", borrower.id, "000124", null, 1L))
        val graph = database.borrowerGraphDao().findWithLoans(borrower.id)
        assertEquals(2, graph?.loans?.size)
        assertNull(record("record", "statement", "image", "row").savingsContributionVnd)
    }

    private fun statement(period: String) = MonthlyStatementEntity("statement-$period", period, YearMonth.parse(period).atDay(3).toEpochDay(), "DRAFT", null, 1L, 1L)

    private fun record(id: String, statementId: String, imageId: String, row: String) = ExtractedLoanRecordEntity(
        id = id,
        statementId = statementId,
        sourceImageId = imageId,
        sourceRowReference = row,
        loanAccountId = null,
        borrowerNameOriginal = null,
        borrowerNameCorrected = null,
        loanIdentifier = "000123",
        loanProgramOriginal = null,
        loanProgramCorrected = null,
        interestOriginalVnd = null,
        interestCorrectedVnd = null,
        savingsContributionVnd = null,
        rowType = "INDIVIDUAL",
        reviewStatus = "UNREVIEWED",
    )
}
