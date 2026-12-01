package vn.amaz.loanremind.domain.contact

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PhoneNumberNormalizerTest {
    @Test fun normalizesLocalAndFormattedNumbers() {
        assertEquals("0912345678", PhoneNumberNormalizer.normalizeVietnamese("0912 345 678"))
        assertEquals("+84912345678", PhoneNumberNormalizer.normalizeVietnamese("+84 912 345 678"))
    }

    @Test fun rejectsInvalidNumbers() {
        assertNull(PhoneNumberNormalizer.normalizeVietnamese("12345"))
    }
}
