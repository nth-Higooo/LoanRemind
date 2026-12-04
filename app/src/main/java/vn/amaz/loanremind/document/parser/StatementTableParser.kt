package vn.amaz.loanremind.document.parser

import vn.amaz.loanremind.document.ocr.OcrTextBlock

data class TableColumnRanges(
    val borrower: ClosedFloatingPointRange<Float>,
    val program: ClosedFloatingPointRange<Float>,
    val loanIdentifier: ClosedFloatingPointRange<Float>,
    val interest: ClosedFloatingPointRange<Float>,
    val arrearsInterest: ClosedFloatingPointRange<Float> = interest,
    val monthlyInterest: ClosedFloatingPointRange<Float> = interest,
    val total: ClosedFloatingPointRange<Float> = interest,
)

data class ParsedStatementRow(
    val rowReference: String,
    val borrowerName: String?,
    val loanProgram: String?,
    val loanIdentifier: String?,
    val interestVnd: Long?,
    val arrearsInterestVnd: Long?,
    val monthlyInterestVnd: Long?,
    val totalVnd: Long?,
    val isAggregate: Boolean,
    val sourceBoxes: List<OcrTextBlock>,
)

data class StatementTableParseResult(
    val period: String?,
    val rows: List<ParsedStatementRow>,
    val errors: List<String>,
)

/** Coordinates are normalized to the OCR image width/height, so the template is not pixel-bound. */
class StatementTableParser(private val columns: TableColumnRanges) {
    fun parse(blocks: List<OcrTextBlock>, imageWidth: Int, imageHeight: Int): StatementTableParseResult {
        if (imageWidth <= 0 || imageHeight <= 0) return StatementTableParseResult(null, emptyList(), listOf("Kích thước ảnh không hợp lệ."))
        val normalized = blocks.map { block ->
            Triple(block, (block.left + block.right) / 2f / imageWidth, (block.top + block.bottom) / 2f / imageHeight)
        }
        val period = blocks.asSequence().mapNotNull { PERIOD.find(it.text)?.let { match -> "${match.groupValues[1]}/${match.groupValues[2]}" } }.firstOrNull()
        val rowGroups = normalized.filter { (_, _, y) -> y in 0.15f..0.98f }
            .sortedBy { (_, _, y) -> y }
            .fold(mutableListOf<MutableList<Pair<OcrTextBlock, Float>>>()) { groups, item ->
                val (block, _, y) = item
                val center = (block.top + block.bottom) / 2f / imageHeight
                val group = groups.lastOrNull()
                if (group == null || kotlin.math.abs(center - group.averageY(imageHeight)) > ROW_TOLERANCE) {
                    groups += mutableListOf(block to center)
                } else group += block to center
                groups
            }
        val rows = rowGroups.mapIndexed { index, group -> parseRow(index + 1, group.map { it.first }, imageWidth) }
        val errors = rows.flatMap { row ->
            buildList {
                if (!row.isAggregate && row.borrowerName.isNullOrBlank()) add("Thiếu tên người vay ở dòng ${row.rowReference}.")
                if (!row.isAggregate && row.monthlyInterestVnd == null) add("Thiếu lãi tháng này cột 8 ở dòng ${row.rowReference}.")
                if (!row.isAggregate && row.totalVnd == null) add("Thiếu tổng số cột 9 ở dòng ${row.rowReference}.")
            }
        }.toMutableList()
        val identifiers = rows.filterNot { it.isAggregate }.mapNotNull { it.loanIdentifier }
        if (identifiers.size != identifiers.toSet().size) errors += "Trùng mã khoản vay trong kỳ."
        return StatementTableParseResult(period, rows, errors)
    }

    private fun parseRow(index: Int, blocks: List<OcrTextBlock>, imageWidth: Int): ParsedStatementRow {
        fun textIn(range: ClosedFloatingPointRange<Float>): String? = blocks.filter { centerX(it, imageWidth) in range }.joinToString(" ") { it.text }.trim().ifBlank { null }
        val borrower = textIn(columns.borrower)
        val identifier = textIn(columns.loanIdentifier)?.filter { it.isLetterOrDigit() || it == '-' }
        val interestText = textIn(columns.interest)
        val arrearsText = textIn(columns.arrearsInterest)
        val monthlyText = textIn(columns.monthlyInterest)
        val totalText = textIn(columns.total)
        val numericValues = blocks.mapNotNull { block ->
            parseVnd(block.text)?.let { value -> centerX(block, imageWidth) to value }
        }.sortedBy { it.first }.map { it.second }
        val totalValue = numericValues.lastOrNull() ?: parseVnd(totalText ?: interestText)
        val monthlyValue = numericValues.getOrNull(numericValues.lastIndex - 1) ?: parseVnd(monthlyText ?: interestText)
        val arrearsValue = numericValues.getOrNull(numericValues.lastIndex - 2) ?: parseVnd(arrearsText)
        val aggregate = listOfNotNull(borrower, interestText, monthlyText, totalText).any { AGGREGATE.containsMatchIn(it) }
        return ParsedStatementRow("row-$index", borrower, textIn(columns.program), identifier,
            totalValue, arrearsValue, monthlyValue, totalValue, aggregate, blocks)
    }

    private fun centerX(block: OcrTextBlock, imageWidth: Int): Float = (block.left + block.right) / 2f / imageWidth

    private fun parseVnd(value: String?): Long? {
        val digits = value?.filter(Char::isDigit) ?: return null
        return digits.toLongOrNull()
    }

    private fun List<Pair<OcrTextBlock, Float>>.averageY(height: Int): Float = map { it.second }.average().toFloat()

    private companion object {
        const val ROW_TOLERANCE = 0.018f
        val PERIOD = Regex("(?i)(?:tháng|thang)\\s+(\\d{1,2})[^0-9]+(\\d{4})")
        val AGGREGATE = Regex("(?i)\\b(tổng|tong|cộng|cong|cộng cộng)\\b")
    }
}
