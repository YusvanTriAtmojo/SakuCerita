
package com.yusvan.sakucerita.data.security

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.securityDataStore by preferencesDataStore(
    name = "security_preferences"
)

class SecurityPreferences(
    private val context: Context
) {

    companion object {
        private val APP_LOCK_ENABLED =
            booleanPreferencesKey("app_lock_enabled")

        private val FINGERPRINT_ENABLED =
            booleanPreferencesKey("fingerprint_enabled")

        private val AUTO_LOCK_MODE =
            stringPreferencesKey("auto_lock_mode")
    }

    val appLockEnabled: Flow<Boolean> = context.securityDataStore.data.map 
    { 
        preferences -> preferences[APP_LOCK_ENABLED] ?: false
    }

    val fingerprintEnabled: Flow<Boolean> = context.securityDataStore.data.map 
    { 
        preferences -> preferences[FINGERPRINT_ENABLED] ?: false
    }

    val autoLockMode: Flow<String> = context.securityDataStore.data.map 
    { 
        preferences -> preferences[AUTO_LOCK_MODE] ?: "immediately"
    }

    suspend fun setAppLockEnabled(enabled: Boolean) {
        context.securityDataStore.edit 
        {
            preferences -> preferences[APP_LOCK_ENABLED] = enabled

            if (!enabled) {
                preferences[FINGERPRINT_ENABLED] = false
            }
        }
    }

    suspend fun setFingerprintEnabled(enabled: Boolean) {
        context.securityDataStore.edit 
        { 
            preferences -> preferences[FINGERPRINT_ENABLED] = enabled
        }
    }

    suspend fun setAutoLockMode(mode: String) {
        context.securityDataStore.edit 
        { 
            preferences -> preferences[AUTO_LOCK_MODE] = mode
        }
    }
}
