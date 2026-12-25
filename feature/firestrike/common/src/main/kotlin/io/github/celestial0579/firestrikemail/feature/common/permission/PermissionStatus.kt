package io.github.celestial0579.firestrikemail.feature.common.permission

/**
 * State of a runtime permission as the Firestrike screens show it.
 */
enum class PermissionStatus {
    /** The permission is granted; the screen shows its content. */
    Granted,

    /** The permission was never requested; the screen asks for it right away (first open). */
    RequestNeeded,

    /** The user declined; the system dialog can be shown again. */
    Denied,

    /** The user declined and the system no longer shows its dialog; only the app settings help. */
    DeniedPermanently,
}

/**
 * Decides the [PermissionStatus] from what Android reports. Kept free of Android types so it can be tested.
 */
object PermissionStatusResolver {

    /**
     * Status when a screen opens or comes back to the foreground.
     *
     * @param isGranted the permission is granted.
     * @param wasRequestedBefore the app has asked for the permission before (stored by the app).
     * @param shouldShowRationale Android's `shouldShowRequestPermissionRationale()` for the permission.
     */
    fun onOpen(
        isGranted: Boolean,
        wasRequestedBefore: Boolean,
        shouldShowRationale: Boolean,
    ): PermissionStatus = when {
        isGranted -> PermissionStatus.Granted
        !wasRequestedBefore -> PermissionStatus.RequestNeeded
        shouldShowRationale -> PermissionStatus.Denied
        else -> PermissionStatus.DeniedPermanently
    }

    /**
     * Status after the system permission dialog returned.
     *
     * @param isGranted the user allowed the permission.
     * @param shouldShowRationale Android's `shouldShowRequestPermissionRationale()` after the dialog.
     */
    fun onResult(
        isGranted: Boolean,
        shouldShowRationale: Boolean,
    ): PermissionStatus = when {
        isGranted -> PermissionStatus.Granted
        shouldShowRationale -> PermissionStatus.Denied
        else -> PermissionStatus.DeniedPermanently
    }
}
