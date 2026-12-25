package io.github.celestial0579.firestrikemail.feature.common.permission

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.celestial0579.firestrikemail.feature.common.R
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeFilledButton
import io.github.celestial0579.firestrikemail.feature.common.ui.FirestrikeOutlinedButton
import io.github.celestial0579.firestrikemail.feature.common.ui.StatusMessage
import io.github.celestial0579.firestrikemail.feature.common.ui.startActivityOrFalse
import org.koin.compose.koinInject

/**
 * Shows [content] only while [permission] is granted.
 *
 * On the first open the system permission dialog appears right away. When the user declines, a clear text
 * ([deniedTitle], [deniedText]) explains what is missing, with a button to ask again and, once Android no longer
 * shows its dialog, a button to the app settings. The state is checked again whenever the screen resumes, for
 * example after the user changed the permission in the system settings.
 */
@Composable
fun PermissionGate(
    permission: String,
    deniedTitle: String,
    deniedText: String,
    modifier: Modifier = Modifier,
    requestStore: PermissionRequestStore = koinInject(),
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current
    var status by remember(permission) {
        mutableStateOf(currentStatus(context, activity, permission, requestStore))
    }

    val launcher = rememberLauncherForActivityResult(RequestPermission()) { isGranted ->
        status = PermissionStatusResolver.onResult(
            isGranted = isGranted,
            shouldShowRationale = activity.shouldShowRationale(permission),
        )
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        status = currentStatus(context, activity, permission, requestStore)
    }

    LaunchedEffect(status) {
        if (status == PermissionStatus.RequestNeeded) {
            requestStore.markRequested(permission)
            launcher.launch(permission)
        }
    }

    when (status) {
        PermissionStatus.Granted -> content()
        PermissionStatus.RequestNeeded -> Unit
        PermissionStatus.Denied,
        PermissionStatus.DeniedPermanently,
        -> PermissionDeniedMessage(
            title = deniedTitle,
            text = deniedText,
            showSettingsButton = status == PermissionStatus.DeniedPermanently,
            onAllowClick = { launcher.launch(permission) },
            onSettingsClick = { context.startActivityOrFalse(appSettingsIntent(context)) },
            modifier = modifier,
        )
    }
}

@Composable
private fun PermissionDeniedMessage(
    title: String,
    text: String,
    showSettingsButton: Boolean,
    onAllowClick: () -> Unit,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    StatusMessage(
        title = title,
        text = text,
        modifier = modifier,
    ) {
        FirestrikeFilledButton(
            text = stringResource(R.string.firestrike_common_permission_allow),
            onClick = onAllowClick,
            modifier = Modifier.fillMaxWidth(),
        )
        if (showSettingsButton) {
            FirestrikeOutlinedButton(
                text = stringResource(R.string.firestrike_common_permission_open_settings),
                onClick = onSettingsClick,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

private fun currentStatus(
    context: Context,
    activity: Activity?,
    permission: String,
    requestStore: PermissionRequestStore,
): PermissionStatus {
    return PermissionStatusResolver.onOpen(
        isGranted = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED,
        wasRequestedBefore = requestStore.wasRequested(permission),
        shouldShowRationale = activity.shouldShowRationale(permission),
    )
}

private fun Activity?.shouldShowRationale(permission: String): Boolean {
    return this != null && ActivityCompat.shouldShowRequestPermissionRationale(this, permission)
}

private fun appSettingsIntent(context: Context): Intent {
    return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        .setData(Uri.fromParts("package", context.packageName, null))
        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
}
