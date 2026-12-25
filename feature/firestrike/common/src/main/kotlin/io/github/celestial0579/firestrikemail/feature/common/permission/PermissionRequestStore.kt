package io.github.celestial0579.firestrikemail.feature.common.permission

import android.content.Context
import androidx.core.content.edit

/**
 * Remembers which runtime permissions the app has requested before, so a screen asks only on its first open.
 */
interface PermissionRequestStore {
    fun wasRequested(permission: String): Boolean

    fun markRequested(permission: String)
}

internal class SharedPreferencesPermissionRequestStore(
    context: Context,
) : PermissionRequestStore {
    private val preferences = context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun wasRequested(permission: String): Boolean {
        return preferences.getBoolean(permission, false)
    }

    override fun markRequested(permission: String) {
        preferences.edit { putBoolean(permission, true) }
    }

    private companion object {
        const val PREFERENCES_NAME = "firestrike_permission_requests"
    }
}
