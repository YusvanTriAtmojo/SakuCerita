
package com.yusvan.sakucerita.data.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.KeyGenerator

private val Context.pinDataStore by preferencesDataStore(
    name = "pin_storage"
)

class PinManager(
    private val context: Context
) {

    companion object {
        private const val KEY_ALIAS = "sakucerita_pin_key"
        private const val SALT_LENGTH = 16
        private const val HASH_LENGTH = 32
        private const val ITERATIONS = 310_000
        private const val IV_LENGTH = 12
        private const val GCM_TAG_LENGTH = 128
        private val PIN_DATA = stringPreferencesKey("encrypted_pin_data")
    }

    // cek PIN sudah dibuat
    val hasPin: Flow<Boolean> = context.pinDataStore.data.map 
    { 
        preferences -> !preferences[PIN_DATA].isNullOrEmpty()
    }

    suspend fun createPin(pin: String) = withContext(Dispatchers.IO) {
        require(isValidPin(pin)) 
        {
            "PIN harus terdiri dari 6 angka."
        }

        val salt = ByteArray(SALT_LENGTH)
        SecureRandom().nextBytes(salt)

        val hash = generatePinHash(pin, salt)
        val payload = salt + hash
        val encryptedData = encrypt(payload)

        context.pinDataStore.edit 
        { 
            preferences -> preferences[PIN_DATA] = Base64.encodeToString
            (
                encryptedData,
                Base64.NO_WRAP
            )
        }
    }

    // verifikasi PIN
    suspend fun verifyPin(pin: String): Boolean =
        withContext(Dispatchers.IO) {
            if (!isValidPin(pin)) return@withContext false
            val storedData = context.pinDataStore.data.first()[PIN_DATA]
                ?: return@withContext false
            try {
                val encryptedData = Base64.decode
                (
                    storedData,
                    Base64.NO_WRAP
                )
                val payload = decrypt(encryptedData)
                if (payload.size != SALT_LENGTH + HASH_LENGTH) 
                {
                    return@withContext false
                }
                val salt = payload.copyOfRange(0, SALT_LENGTH)
                val storedHash = payload.copyOfRange
                (
                    SALT_LENGTH,
                    payload.size
                )
                val enteredHash = generatePinHash(pin, salt)
                MessageDigest.isEqual(storedHash, enteredHash)
            } catch (_: Exception) {
                false
            }
        }

    suspend fun changePin(
        oldPin: String,
        newPin: String
    ): Boolean {

        if (!verifyPin(oldPin)) return false
        if (!isValidPin(newPin)) {
            throw IllegalArgumentException
            (
                "PIN baru harus terdiri dari 6 angka."
            )
        }
        createPin(newPin)
        return true
    }

    suspend fun deletePin() = withContext(Dispatchers.IO) {
        context.pinDataStore.edit 
        { 
            preferences -> preferences.remove(PIN_DATA)
        }
    }

    private fun isValidPin(pin: String): Boolean {
        return pin.matches(Regex("^\\d{6}$"))
    }

    private fun generatePinHash(
        pin: String,
        salt: ByteArray
    ): ByteArray {

        val spec = PBEKeySpec
        (
            pin.toCharArray(),
            salt,
            ITERATIONS,
            HASH_LENGTH * 8
        )

        return try {
            SecretKeyFactory
                .getInstance("PBKDF2WithHmacSHA256")
                .generateSecret(spec)
                .encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply 
        {
            load(null)
        }
        val existingKey = keyStore.getKey(KEY_ALIAS, null)
        if (existingKey is SecretKey) 
        {
            return existingKey
        }

        val keyGenerator = KeyGenerator.getInstance
        (
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )

        val keySpec = KeyGenParameterSpec.Builder
        (
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build()

        keyGenerator.init(keySpec)
        return keyGenerator.generateKey()
    }

    private fun encrypt(data: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init
        (
            Cipher.ENCRYPT_MODE,
            getOrCreateSecretKey()
        )

        val encryptedBytes = cipher.doFinal(data)
        return cipher.iv + encryptedBytes
    }

    private fun decrypt(encryptedData: ByteArray): ByteArray {
        require(encryptedData.size > IV_LENGTH) 
        {
            "Data PIN tidak valid."
        }
        val iv = encryptedData.copyOfRange(0, IV_LENGTH)
        val ciphertext = encryptedData.copyOfRange
        (
            IV_LENGTH,
            encryptedData.size
        )

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init
        (
            Cipher.DECRYPT_MODE,
            getOrCreateSecretKey(),
            GCMParameterSpec(GCM_TAG_LENGTH, iv)
        )
        return cipher.doFinal(ciphertext)
    }
}
