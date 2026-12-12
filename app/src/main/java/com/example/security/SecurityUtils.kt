package com.example.security

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64
import java.util.concurrent.ConcurrentHashMap
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256
    private const val SALT_BYTES = 16
    private val random = SecureRandom()

    fun hash(password: String): String {
        val salt = ByteArray(SALT_BYTES)
        random.nextBytes(salt)
        val derived = pbkdf2(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        val saltB64 = Base64.getEncoder().encodeToString(salt)
        val hashB64 = Base64.getEncoder().encodeToString(derived)
        return "pbkdf2_sha256$$ITERATIONS$$saltB64$$hashB64"
    }

    fun verify(password: String, storedHash: String): Boolean {
        val parts = storedHash.split("$")
        if (parts.size != 4 || parts[0] != "pbkdf2_sha256") return false
        val iterations = parts[1].toIntOrNull() ?: return false
        val salt = runCatching { Base64.getDecoder().decode(parts[2]) }.getOrNull() ?: return false
        val expected = runCatching { Base64.getDecoder().decode(parts[3]) }.getOrNull() ?: return false
        val actual = pbkdf2(password.toCharArray(), salt, iterations, expected.size * 8)
        return MessageDigest.isEqual(actual, expected)
    }

    private fun pbkdf2(chars: CharArray, salt: ByteArray, iterations: Int, bits: Int): ByteArray {
        val spec = PBEKeySpec(chars, salt, iterations, bits)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}

class RateLimiter(
    private val maxAttempts: Int = 5,
    private val windowMillis: Long = 5 * 60 * 1000L
) {
    private data class AttemptState(val count: Int, val lockedUntilMillis: Long, val firstAttemptMillis: Long)

    private val states = ConcurrentHashMap<String, AttemptState>()

    fun checkAllowed(key: String, nowMillis: Long = System.currentTimeMillis()): Result<Unit> {
        val current = states[key] ?: return Result.success(Unit)
        if (current.lockedUntilMillis > nowMillis) {
            val remainingSec = ((current.lockedUntilMillis - nowMillis) / 1000L).coerceAtLeast(1L)
            return Result.failure(IllegalStateException("Too many attempts. Try again in ${remainingSec}s."))
        }
        if (nowMillis - current.firstAttemptMillis > windowMillis) {
            states.remove(key)
        }
        return Result.success(Unit)
    }

    fun recordFailure(key: String, nowMillis: Long = System.currentTimeMillis()) {
        val prev = states[key]
        if (prev == null || nowMillis - prev.firstAttemptMillis > windowMillis) {
            val lockedUntil = if (maxAttempts <= 1) nowMillis + windowMillis else 0L
            states[key] = AttemptState(1, lockedUntil, nowMillis)
        } else {
            val nextCount = prev.count + 1
            val lockedUntil = if (nextCount >= maxAttempts) nowMillis + windowMillis else 0L
            states[key] = AttemptState(nextCount, lockedUntil, prev.firstAttemptMillis)
        }
    }

    fun recordSuccess(key: String) {
        states.remove(key)
    }
}

object InputValidator {
    private val emailRegex = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(email: String): Boolean = emailRegex.matches(email.trim())

    fun isStrongPassword(password: String): Boolean {
        if (password.length < 8) return false
        val hasUpper = password.any { it.isUpperCase() }
        val hasLower = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        return hasUpper && hasLower && hasDigit
    }

    fun sanitizeInput(value: String): String =
        value.trim().replace("<", "").replace(">", "")
}
