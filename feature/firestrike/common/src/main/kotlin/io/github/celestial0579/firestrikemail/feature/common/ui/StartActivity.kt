package io.github.celestial0579.firestrikemail.feature.common.ui

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import io.github.celestial0579.firestrikemail.feature.common.R

/**
 * Starts [intent] and returns `false` instead of crashing when no app on the device handles it.
 */
fun Context.startActivityOrFalse(intent: Intent): Boolean {
    return try {
        startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}

/**
 * Starts [intent]; when no app on the device handles it, a short message says so.
 */
fun Context.startActivityOrShowMessage(intent: Intent) {
    if (!startActivityOrFalse(intent)) {
        Toast.makeText(this, R.string.firestrike_common_no_app, Toast.LENGTH_SHORT).show()
    }
}
