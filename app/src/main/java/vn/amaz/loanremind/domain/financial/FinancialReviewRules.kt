package vn.amaz.loanremind.domain.financial

object FinancialReviewRules {
    fun parseVnd(input: String): Long? {
        if (input.isBlank()) return null
        if (input.any { !it.isDigit() && it != '.' && it != ',' && !it.isWhitespace() }) return null
        return input.filter(Char::isDigit).takeIf { it.isNotEmpty() }?.toLongOrNull()
    }

    fun isValidVnd(value: Long?): Boolean = value == null || value >= 0L
}
