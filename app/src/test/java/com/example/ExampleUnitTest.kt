package com.example

import com.example.security.InputValidator
import com.example.security.PasswordHasher
import com.example.security.RateLimiter
import com.example.util.DocumentIdGenerator
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun passwordHasher_hashesAndVerifiesSecurely() {
        val hash1 = PasswordHasher.hash("DevTIQ2026!")
        val hash2 = PasswordHasher.hash("DevTIQ2026!")
        assertTrue(hash1 != hash2) // Unique random salt per hash
        assertTrue(PasswordHasher.verify("DevTIQ2026!", hash1))
        assertFalse(PasswordHasher.verify("WrongPass1!", hash1))
    }

    @Test
    fun rateLimiter_locksAfterThresholdAndRecovers() {
        val limiter = RateLimiter(maxAttempts = 3, windowMillis = 60_000L)
        assertTrue(limiter.checkAllowed("founder@devtiq.com", 1_000L).isSuccess)
        limiter.recordFailure("founder@devtiq.com", 1_000L)
        limiter.recordFailure("founder@devtiq.com", 2_000L)
        assertTrue(limiter.checkAllowed("founder@devtiq.com", 2_500L).isSuccess)
        limiter.recordFailure("founder@devtiq.com", 3_000L)
        assertTrue(limiter.checkAllowed("founder@devtiq.com", 4_000L).isFailure)
        limiter.recordSuccess("founder@devtiq.com")
        assertTrue(limiter.checkAllowed("founder@devtiq.com", 4_500L).isSuccess)
    }

    @Test
    fun inputValidator_validatesEmailsAndStrongPasswords() {
        assertTrue(InputValidator.isValidEmail("intern@university.edu"))
        assertFalse(InputValidator.isValidEmail("not-an-email"))
        assertTrue(InputValidator.isStrongPassword("Secure2026"))
        assertFalse(InputValidator.isStrongPassword("weakpass"))
        assertFalse(InputValidator.isStrongPassword("12345678"))
    }

    @Test
    fun documentIdGenerator_formatsOfferAndCertIds() {
        assertEquals("DTIQ-OFFER-2026-001", DocumentIdGenerator.formatDocumentId("DTIQ-OFFER", 2026, 1))
        assertEquals("DTIQ-CERT-2026-042", DocumentIdGenerator.formatDocumentId("DTIQ-CERT", 2026, 42))
        assertEquals("DTIQ-INT-2026-007", DocumentIdGenerator.formatInternshipCode(2026, 7))
    }

    @Test
    fun zxingQrCodeWriter_encodesVerificationUrl() {
        val matrix = QRCodeWriter().encode(
            "https://devtiq.com/verify.php?id=DTIQ-CERT-2026-001",
            BarcodeFormat.QR_CODE,
            128,
            128
        )
        assertEquals(128, matrix.width)
        assertEquals(128, matrix.height)
    }
}
