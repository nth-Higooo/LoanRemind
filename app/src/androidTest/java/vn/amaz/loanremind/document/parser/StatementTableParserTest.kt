package vn.amaz.loanremind.document.parser

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import vn.amaz.loanremind.document.ocr.OcrTextBlock

class StatementTableParserTest {
    private val parser = StatementTableParser(
        TableColumnRanges(0.05f..0.25f, 0.25f..0.40f, 0.40f..0.62f, 0.72f..0.88f),
    )

    @Test
    fun keepsIndividualRowsAndDoesNotTreatAggregateAsLoan() {
        val blocks = listOf(
            OcrTextBlock("Tháng 12, năm 2026", 10, 10, 300, 40),
            OcrTextBlock("Nguyễn An", 50, 200, 220, 230), OcrTextBlock("NH", 260, 200, 320, 230),
            OcrTextBlock("0012", 420, 200, 500, 230), OcrTextBlock("1.250", 740, 200, 820, 230),
            OcrTextBlock("Tổng cộng", 50, 260, 220, 290), OcrTextBlock("1.250", 740, 260, 820, 290),
        )
        val result = parser.parse(blocks, 1000, 1000)

        assertEquals("12/2026", result.period)
        assertEquals(2, result.rows.size)
        assertEquals("0012", result.rows.first().loanIdentifier)
        assertEquals(1250L, result.rows.first().interestVnd)
        assertTrue(result.rows.last().isAggregate)
    }

    @Test
    fun reportsMissingRequiredFieldsAndDuplicateIdentifiers() {
        val blocks = listOf(
            OcrTextBlock("Lan", 50, 200, 120, 230), OcrTextBlock("0007", 420, 200, 500, 230),
            OcrTextBlock("Lan", 50, 260, 120, 290), OcrTextBlock("0007", 420, 260, 500, 290),
        )
        val result = parser.parse(blocks, 1000, 1000)

        assertTrue(result.errors.any { it.contains("tiền lãi") })
        assertTrue(result.errors.any { it.contains("Trùng") })
    }
}
