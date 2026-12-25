package io.github.celestial0579.firestrikemail.feature.dav.ui

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import com.fsck.k9.ui.base.BaseActivity
import net.thunderbird.core.ui.theme.api.FeatureThemeProvider
import org.koin.android.ext.android.inject

/**
 * Screen "Set up calendar and contacts": finds the DAV server of a mail account and opens DAVx5.
 */
class DavSetupActivity : BaseActivity() {
    private val themeProvider: FeatureThemeProvider by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val accountUuid = intent.getStringExtra(EXTRA_ACCOUNT_UUID)
        setContent {
            themeProvider.WithTheme {
                DavSetupScreen(
                    accountUuid = accountUuid,
                    onClose = ::finish,
                )
            }
        }
    }

    companion object {
        private const val EXTRA_ACCOUNT_UUID = "accountUuid"

        /**
         * @param accountUuid The account to set up; `null` lets the user choose when there is more than one.
         */
        fun createIntent(context: Context, accountUuid: String?): Intent {
            return Intent(context, DavSetupActivity::class.java).apply {
                if (accountUuid != null) putExtra(EXTRA_ACCOUNT_UUID, accountUuid)
            }
        }
    }
}
