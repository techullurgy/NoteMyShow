package com.techullurgy.notemyshow.feature.auth.domain

/** Pure input rules; returns a field -> message map (empty when valid). */
class CredentialValidator {

    fun email(value: String): String? =
        if (EMAIL.matches(value.trim())) null else "Enter a valid e-mail address"

    fun phone(value: String): String? =
        if (PHONE.matches(normalizePhone(value))) null else "Enter a valid 10 digit mobile number"

    fun password(value: String): String? = when {
        value.length < 8 -> "Use at least 8 characters"
        value.none(Char::isDigit) || value.none(Char::isLetter) -> "Mix letters and numbers"
        else -> null
    }

    fun name(value: String): String? = if (value.trim().length >= 2) null else "Tell us your name"

    fun normalizePhone(value: String): String = value.filter { it.isDigit() || it == '+' }

    companion object {
        const val FIELD_NAME = "name"
        const val FIELD_EMAIL = "email"
        const val FIELD_PHONE = "phone"
        const val FIELD_PASSWORD = "password"
        private val EMAIL = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        private val PHONE = Regex("^(\\+91)?[6-9][0-9]{9}$")
    }
}
