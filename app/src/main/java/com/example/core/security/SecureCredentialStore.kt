package com.example.core.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Hardware-backed (where available) AES-256-GCM credential vault using AndroidKeyStore.
 * Never logs or exposes plaintext API keys outside active request headers.
 */
class SecureCredentialStore(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
        val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existing != null) return existing

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        generator.init(spec)
        return generator.generateKey()
    }

    fun saveApiKey(alias: String, plainKey: String) {
        val trimmed = plainKey.trim()
        if (trimmed.isEmpty()) {
            deleteApiKey(alias)
            return
        }
        try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(trimmed.toByteArray(Charsets.UTF_8))
            val payload = Base64.encodeToString(iv, Base64.NO_WRAP) + ":" +
                Base64.encodeToString(encrypted, Base64.NO_WRAP)
            prefs.edit().putString(keyFor(alias), payload).apply()
        } catch (e: Exception) {
            Log.e(TAG, "Failed to encrypt credential", e)
        }
    }

    fun readApiKey(alias: String): String {
        val payload = prefs.getString(keyFor(alias), null) ?: return ""
        val parts = payload.split(":")
        if (parts.size != 2) return ""
        return try {
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val encrypted = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted), Charsets.UTF_8)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decrypt credential", e)
            ""
        }
    }

    fun hasApiKey(alias: String): Boolean = !prefs.getString(keyFor(alias), null).isNullOrEmpty()

    fun deleteApiKey(alias: String) {
        prefs.edit().remove(keyFor(alias)).apply()
    }

    fun maskedPreview(alias: String): String {
        val key = readApiKey(alias)
        if (key.isEmpty()) return "Not configured"
        return if (key.length <= 8) "••••" else "${key.take(4)}••••${key.takeLast(4)}"
    }

    private fun keyFor(alias: String) = "enc_api_key_$alias"

    companion object {
        private const val TAG = "SecureCredentialStore"
        private const val PREFS_NAME = "raphael_secure_vault"
        private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
        private const val KEY_ALIAS = "raphael_master_aes_key"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val CUSTOM_PROVIDER_ALIAS = "custom_openai_compatible"
    }
}
