package com.example.laba3_b

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class Token(context: Context) {
    private val prefs = context.getSharedPreferences("secure_prefs", Context.MODE_PRIVATE)
    private val keyAlias = "token_encryption_key"
    private val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    init {
        if (!keyStore.containsAlias(keyAlias)) {
            val keyGen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
            keyGen.init(
                KeyGenParameterSpec.Builder(
                    keyAlias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .build()
            )
            keyGen.generateKey()
        }
    }

    private fun getSecretKey(): SecretKey {
        return keyStore.getKey(keyAlias, null) as SecretKey
    }

    fun saveToken(token: String) {
        try {
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
            val iv = cipher.iv
            val encrypted = cipher.doFinal(token.toByteArray())
            val encryptedWithIv = iv + encrypted
            val encryptedString = Base64.encodeToString(encryptedWithIv, Base64.DEFAULT)
            prefs.edit().putString("encrypted_token", encryptedString).apply()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun getToken(): String? {
        return try {
            val encryptedString = prefs.getString("encrypted_token", null) ?: return null
            val raw = Base64.decode(encryptedString, Base64.DEFAULT)
            val iv = raw.sliceArray(0 until 12)
            val encrypted = raw.sliceArray(12 until raw.size)
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), GCMParameterSpec(128, iv))
            String(cipher.doFinal(encrypted))
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun getEncryptedToken(): String? {
        return prefs.getString("encrypted_token", null)
    }
}