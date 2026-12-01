package vn.amaz.loanremind.domain.messaging

import java.text.NumberFormat
import java.time.LocalDate
import java.util.Locale

data class MessageValues(
    val name: String?, val month: Int, val year: Int, val interestVnd: Long?,
    val depositVnd: Long?, val deadline: LocalDate, val loanProgram: String?,
)

class MessageTemplateEngine {
    companion object {
        const val DEFAULT_TEMPLATE = "Tb thu tiền lãi vay t{month} là {interest} + {deposit} gửi. Hạn chót {deadline} cảm ơn."
        val SUPPORTED = setOf("name", "month", "year", "interest", "deposit", "deadline", "loanProgram")
    }

    fun validate(template: String): List<String> = Regex("\\{([^}]+)}").findAll(template).map { it.groupValues[1] }.filter { it !in SUPPORTED }.distinct().toList()

    fun render(template: String, values: MessageValues): Result<String> {
        val unsupported = validate(template)
        if (unsupported.isNotEmpty()) return Result.failure(IllegalArgumentException("Placeholder không hỗ trợ: ${unsupported.joinToString()}"))
        if (values.interestVnd == null || values.depositVnd == null) return Result.failure(IllegalStateException("Thiếu giá trị tài chính."))
        val currency = NumberFormat.getIntegerInstance(Locale("vi", "VN"))
        val replacements = mapOf(
            "name" to values.name.orEmpty(), "month" to values.month.toString(), "year" to values.year.toString(),
            "interest" to currency.format(values.interestVnd), "deposit" to currency.format(values.depositVnd),
            "deadline" to "${values.deadline.dayOfMonth}/${values.deadline.monthValue}", "loanProgram" to values.loanProgram.orEmpty(),
        )
        return Result.success(Regex("\\{([^}]+)}").replace(template) { replacements[it.groupValues[1]].orEmpty() })
    }
}
