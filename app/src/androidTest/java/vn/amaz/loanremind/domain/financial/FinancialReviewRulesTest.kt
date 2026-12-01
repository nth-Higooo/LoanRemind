package vn.amaz.loanremind.domain.financial

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FinancialReviewRulesTest {
    @Test fun preservesZeroAndMissingAsDifferentValues() {
        assertEquals(0L, FinancialReviewRules.parseVnd("0"))
        assertNull(FinancialReviewRules.parseVnd(""))
    }

    @Test fun rejectsInvalidCharacters() {
        assertNull(FinancialReviewRules.parseVnd("-100"))
        assertEquals(1250000L, FinancialReviewRules.parseVnd("1.250.000"))
    }
}
