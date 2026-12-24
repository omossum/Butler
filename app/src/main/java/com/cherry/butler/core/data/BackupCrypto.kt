package com.cherry.butler.core.data

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** AES-GCM with a key stretched from the password. */
object BackupCrypto {
    private const val HEAD = "BUTLER1:"

    fun isLocked(text: String) = text.startsWith(HEAD)

    private fun cipher(mode: Int, password: String, salt: ByteArray, iv: ByteArray): Cipher {
        val key = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
            .generateSecret(PBEKeySpec(password.toCharArray(), salt, 120_000, 256)).encoded
        return Cipher.getInstance("AES/GCM/NoPadding").apply { init(mode, SecretKeySpec(key, "AES"), GCMParameterSpec(128, iv)) }
    }

    fun lock(text: String, password: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val iv = ByteArray(12).also { SecureRandom().nextBytes(it) }
        val data = cipher(Cipher.ENCRYPT_MODE, password, salt, iv).doFinal(text.toByteArray())
        return HEAD + Base64.getEncoder().encodeToString(salt + iv + data)
    }

    fun open(text: String, password: String): String {
        val all = Base64.getDecoder().decode(text.removePrefix(HEAD).trim())
        val plain = cipher(Cipher.DECRYPT_MODE, password, all.copyOfRange(0, 16), all.copyOfRange(16, 28))
            .doFinal(all.copyOfRange(28, all.size))
        return plain.decodeToString()
    }
}
