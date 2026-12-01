package vn.amaz.loanremind.domain.messaging

import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageTemplateEngineTest {
    @Test fun rendersVietnameseCurrencyAndDeadline() {
        val result = MessageTemplateEngine().render("{name} {interest} {deposit} {deadline}", MessageValues("An", 12, 2026, 1250000, 0, LocalDate.of(2026, 12, 3), null))
        assertEquals("An 1.250.000 0 3/12", result.getOrThrow())
    }

    @Test fun rejectsUnsupportedPlaceholderAndMissingAmount() {
        val engine = MessageTemplateEngine()
        assertTrue(engine.render("{bad}", MessageValues(null, 1, 2026, 1, 0, LocalDate.now(), null)).isFailure)
        assertTrue(engine.render("{interest}", MessageValues(null, 1, 2026, null, 0, LocalDate.now(), null)).isFailure)
    }
}
