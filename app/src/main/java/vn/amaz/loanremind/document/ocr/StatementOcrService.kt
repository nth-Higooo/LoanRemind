package vn.amaz.loanremind.document.ocr

import android.content.Context
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import vn.amaz.loanremind.data.local.ExtractedLoanRecordEntity
import vn.amaz.loanremind.data.local.LoanRemindDatabase
import vn.amaz.loanremind.document.parser.StatementTableParser
import vn.amaz.loanremind.document.parser.TableColumnRanges
import java.util.UUID

data class OcrProcessingResult(val recordCount: Int, val warnings: List<String>)

/** Runs local OCR and persists only structurally valid, human-reviewable rows. */
class StatementOcrService(
    private val context: Context,
    private val database: LoanRemindDatabase,
    private val engine: MlKitOcrEngine = MlKitOcrEngine(),
    private val parser: StatementTableParser = StatementTableParser(DEFAULT_COLUMNS),
) {
    suspend fun process(statementId: String): Result<OcrProcessingResult> = withContext(Dispatchers.IO) {
        runCatching {
            val images = database.statementImageDao().findForStatement(statementId)
                .filter { it.qualityStatus == "QUALITY_PASSED" }
            require(images.isNotEmpty()) { "Chưa có ảnh đạt yêu cầu để đọc OCR." }

            val parsedRecords = buildList {
                images.forEach { image ->
                    val dimensions = BitmapFactory.Options().also { it.inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(image.sourceReference, dimensions)
                    require(dimensions.outWidth > 0 && dimensions.outHeight > 0) { "Không đọc được kích thước ảnh ${image.id.take(6)}." }
                    val ocr = engine.recognize(context, android.net.Uri.fromFile(java.io.File(image.sourceReference)))
                    val rotated = image.orientationDegrees == 90 || image.orientationDegrees == 270
                    val imageWidth = if (rotated) dimensions.outHeight else dimensions.outWidth
                    val imageHeight = if (rotated) dimensions.outWidth else dimensions.outHeight
                    val parsed = parser.parse(ocr.blocks, imageWidth, imageHeight)
                    require(parsed.errors.isEmpty()) { parsed.errors.joinToString(" ") }
                    parsed.rows.filterNot { it.isAggregate }.take(1).forEach { row ->
                        add(
                            ExtractedLoanRecordEntity(
                                id = UUID.randomUUID().toString(), statementId = statementId,
                                sourceImageId = image.id, sourceRowReference = "${image.id}: ${row.rowReference}",
                                loanAccountId = null, borrowerNameOriginal = row.borrowerName,
                                borrowerNameCorrected = row.borrowerName, loanIdentifier = row.loanIdentifier ?: "",
                                loanProgramOriginal = row.loanProgram, loanProgramCorrected = row.loanProgram,
                                interestOriginalVnd = row.totalVnd, interestCorrectedVnd = row.totalVnd,
                                arrearsInterestVnd = row.arrearsInterestVnd,
                                monthlyInterestVnd = row.monthlyInterestVnd,
                                totalVnd = row.totalVnd,
                                savingsContributionVnd = null, rowType = "INDIVIDUAL", reviewStatus = "OCR_PENDING",
                            ),
                        )
                    }
                }
            }
            require(parsedRecords.isNotEmpty()) { "OCR không tìm thấy dòng khoản vay hợp lệ." }
            database.extractedLoanRecordDao().replaceForStatement(statementId, parsedRecords)
            OcrProcessingResult(parsedRecords.size, emptyList())
        }
    }

    private companion object {
        // Initial template from the statement layout; validate and calibrate with anonymized device samples.
        val DEFAULT_COLUMNS = TableColumnRanges(
            borrower = 0.05f..0.27f,
            program = 0.27f..0.42f,
            loanIdentifier = 0.42f..0.55f,
            interest = 0.80f..0.94f,
            arrearsInterest = 0.55f..0.68f,
            monthlyInterest = 0.68f..0.80f,
            total = 0.80f..0.94f,
        )
    }
}
