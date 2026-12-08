package com.example.data

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

data class PasswordHash(
  val salt: String,
  val hash: String,
)

object PasswordHasher {
  private const val ITERATIONS = 120_000
  private const val KEY_LENGTH_BITS = 256
  private const val SALT_LENGTH_BYTES = 16

  fun create(password: String): PasswordHash {
    val salt = ByteArray(SALT_LENGTH_BYTES).also(SecureRandom()::nextBytes)
    return PasswordHash(
      salt = Base64.encodeToString(salt, Base64.NO_WRAP),
      hash = Base64.encodeToString(derive(password, salt), Base64.NO_WRAP),
    )
  }

  fun verify(password: String, salt: String, expectedHash: String): Boolean {
    val decodedSalt = Base64.decode(salt, Base64.NO_WRAP)
    val expected = Base64.decode(expectedHash, Base64.NO_WRAP)
    return MessageDigest.isEqual(derive(password, decodedSalt), expected)
  }

  private fun derive(password: String, salt: ByteArray): ByteArray {
    val spec = PBEKeySpec(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH_BITS)
    return try {
      SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        .generateSecret(spec)
        .encoded
    } finally {
      spec.clearPassword()
    }
  }
}