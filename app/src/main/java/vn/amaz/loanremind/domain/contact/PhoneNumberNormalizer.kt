package vn.amaz.loanremind.domain.contact

object PhoneNumberNormalizer {
    fun normalizeVietnamese(raw: String): String? {
        val compact = raw.trim().replace(Regex("[\\s().-]"), "")
        if (compact.startsWith("+84")) return "+84" + compact.removePrefix("+84").trimStart('0')
        if (compact.startsWith("0084")) return normalizeVietnamese("+" + compact.removePrefix("00"))
        if (compact.matches(Regex("0\\d{9,10}"))) return compact
        return null
    }
}
