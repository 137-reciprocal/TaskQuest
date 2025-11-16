package com.user.taskquest.security

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import java.security.SecureRandom
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CryptoManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey: MasterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    val prefs: SharedPreferences = EncryptedSharedPreferences.create(
        context,
        "taskquest_encrypted_prefs",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun getOrCreateDatabasePassphrase(): ByteArray {
        val passphraseString = prefs.getString("db_passphrase", null)

        return if (passphraseString != null) {
            // Decode existing passphrase
            Base64.decode(passphraseString, Base64.DEFAULT)
        } else {
            // Generate new 32-byte passphrase
            val passphrase = ByteArray(32)
            SecureRandom().nextBytes(passphrase)

            // Store as Base64
            val encoded = Base64.encodeToString(passphrase, Base64.DEFAULT)
            prefs.edit().putString("db_passphrase", encoded).apply()

            passphrase
        }
    }
}
