package com.techullurgy.notemyshow.feature.auth.domain

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class CredentialValidatorTest {
    private val validator = CredentialValidator()

    @Test
    fun acceptsWellFormedEmailsIncludingSurroundingSpaces() {
        listOf("a@b.co", "first.last+tag@mail.example.org", "  asha@example.com  ").forEach {
            assertNull(validator.email(it), it)
        }
    }

    @Test
    fun rejectsMalformedEmails() {
        listOf("", " ", "plain", "a@b", "a@b.c", "@example.com", "a b@example.com", "a@@example.com").forEach {
            assertEquals("Enter a valid e-mail address", validator.email(it), it)
        }
    }

    @Test
    fun acceptsIndianMobilesWithOrWithoutCountryCodeAndFormatting() {
        listOf("9876543210", "6000000000", "+919876543210", "98765 43210", "+91-98765-43210", "(987) 654-3210").forEach {
            assertNull(validator.phone(it), it)
        }
    }

    @Test
    fun rejectsInvalidMobiles() {
        listOf("", "5876543210", "987654321", "98765432101", "+9198765432", "+449876543210", "abcdefghij").forEach {
            assertEquals("Enter a valid 10 digit mobile number", validator.phone(it), it)
        }
    }

    @Test
    fun normalizeKeepsOnlyDigitsAndPlus() {
        assertEquals("+919876543210", validator.normalizePhone(" +91 (98765) 43-210 "))
        assertEquals("", validator.normalizePhone("call me"))
    }

    @Test
    fun passwordNeedsEightCharactersMixingLettersAndDigits() {
        assertEquals("Use at least 8 characters", validator.password(""))
        assertEquals("Use at least 8 characters", validator.password("abc1234"))
        assertEquals("Mix letters and numbers", validator.password("abcdefgh"))
        assertEquals("Mix letters and numbers", validator.password("12345678"))
        assertEquals("Mix letters and numbers", validator.password("!!!!!!!!"))
        assertNull(validator.password("abcdefg1"))
        assertNull(validator.password("Pa55 word with spaces"))
    }

    @Test
    fun nameNeedsTwoVisibleCharacters() {
        assertNotNull(validator.name(""))
        assertNotNull(validator.name("   "))
        assertNotNull(validator.name(" A "))
        assertNull(validator.name("Al"))
        assertNull(validator.name("  Asha Rao "))
    }
}
