package io.github.celestial0579.firestrikemail.feature.dav.handoff

import android.content.Context
import android.content.Intent
import androidx.core.net.toUri
import io.github.celestial0579.firestrikemail.feature.common.ui.startActivityOrFalse

/**
 * Hand-off to DAVx5, the open-source CalDAV/CardDAV sync app. Only its public login intent is used
 * (documented in its source, `LoginActivity`): extras `url` and `username`. DAVx5 itself is not part of this app.
 */
object Davx5 {
    const val PACKAGE_NAME = "at.bitfire.davdroid"
    private const val LOGIN_ACTIVITY = "at.bitfire.davdroid.ui.setup.LoginActivity"
    private const val EXTRA_URL = "url"
    private const val EXTRA_USERNAME = "username"

    const val F_DROID_URL = "https://f-droid.org/packages/at.bitfire.davdroid/"
    const val GOOGLE_PLAY_URL = "https://play.google.com/store/apps/details?id=at.bitfire.davdroid"

    fun isInstalled(context: Context): Boolean {
        return context.packageManager.getLaunchIntentForPackage(PACKAGE_NAME) != null
    }

    /**
     * Opens the DAVx5 login screen for [request]. Falls back to the DAVx5 start screen if the login screen
     * cannot be opened directly.
     *
     * @return `false` if DAVx5 could not be opened at all.
     */
    fun openLogin(context: Context, request: DavLoginRequest): Boolean {
        val loginIntent = Intent(Intent.ACTION_MAIN)
            .setClassName(PACKAGE_NAME, LOGIN_ACTIVITY)
            .putExtra(EXTRA_USERNAME, request.username)
        request.url?.let { loginIntent.putExtra(EXTRA_URL, it) }

        if (context.startActivityOrFalse(loginIntent)) return true

        val launchIntent = context.packageManager.getLaunchIntentForPackage(PACKAGE_NAME) ?: return false
        return context.startActivityOrFalse(launchIntent)
    }

    fun openStorePage(context: Context, storeUrl: String): Boolean {
        return context.startActivityOrFalse(Intent(Intent.ACTION_VIEW, storeUrl.toUri()))
    }
}
