package org.delcom.scorelog.data.preferences

import android.content.Context
import androidx.core.content.edit
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserPreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs = context.getSharedPreferences("scorelog_prefs", Context.MODE_PRIVATE)

    fun saveAuthToken(token: String) = prefs.edit { putString(KEY_AUTH_TOKEN, token) }
    fun getAuthToken(): String = prefs.getString(KEY_AUTH_TOKEN, "") ?: ""

    fun saveRefreshToken(token: String) = prefs.edit { putString(KEY_REFRESH_TOKEN, token) }
    fun getRefreshToken(): String = prefs.getString(KEY_REFRESH_TOKEN, "") ?: ""

    fun saveUserId(id: String) = prefs.edit { putString(KEY_USER_ID, id) }
    fun getUserId(): String = prefs.getString(KEY_USER_ID, "") ?: ""

    fun saveName(name: String) = prefs.edit { putString(KEY_NAME, name) }
    fun getName(): String = prefs.getString(KEY_NAME, "") ?: ""

    fun isLoggedIn(): Boolean = getAuthToken().isNotEmpty()

    fun clearAll() = prefs.edit { clear() }

    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NAME = "name"
    }
}
