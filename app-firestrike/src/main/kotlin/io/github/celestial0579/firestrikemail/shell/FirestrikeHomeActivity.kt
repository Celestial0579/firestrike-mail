package io.github.celestial0579.firestrikemail.shell

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.app.ActivityOptionsCompat
import com.fsck.k9.activity.MessageHomeActivity
import com.fsck.k9.ui.base.BaseActivity
import io.github.celestial0579.firestrikemail.feature.calendar.ui.CalendarScreen
import io.github.celestial0579.firestrikemail.feature.contacts.ui.ContactsScreen
import io.github.celestial0579.firestrikemail.feature.dav.ui.DavSetupActivity
import net.thunderbird.core.ui.theme.api.FeatureThemeProvider
import org.koin.android.ext.android.inject

/**
 * Calendar and contacts tabs. The mail tab is the existing mail screen; this activity sits on top of it and goes
 * back to it when Mail is selected.
 */
class FirestrikeHomeActivity : BaseActivity() {
    private val themeProvider: FeatureThemeProvider by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val initialTab = intent.getStringExtra(EXTRA_TAB)
            ?.let { name -> FirestrikeTab.entries.firstOrNull { it.name == name } }
            ?.takeIf { it != FirestrikeTab.Mail }
            ?: FirestrikeTab.Calendar

        setContent {
            themeProvider.WithTheme {
                FirestrikeHome(
                    initialTab = initialTab,
                    onMailClick = ::openMail,
                    onSetupSyncClick = { startActivity(DavSetupActivity.createIntent(this, accountUuid = null)) },
                )
            }
        }
    }

    private fun openMail() {
        if (isTaskRoot) {
            // Started without the mail screen below it, for example after the system restored only this screen.
            MessageHomeActivity.launch(this)
        }
        finish()
    }

    companion object {
        private const val EXTRA_TAB = "tab"

        /**
         * Opens the calendar or contacts tab without a transition, so it feels like switching tabs.
         */
        fun start(context: Context, tab: FirestrikeTab) {
            val intent = Intent(context, FirestrikeHomeActivity::class.java).putExtra(EXTRA_TAB, tab.name)
            val options = ActivityOptionsCompat.makeCustomAnimation(context, 0, 0)
            context.startActivity(intent, options.toBundle())
        }
    }
}

@Composable
private fun FirestrikeHome(
    initialTab: FirestrikeTab,
    onMailClick: () -> Unit,
    onSetupSyncClick: () -> Unit,
) {
    var tab by rememberSaveable { mutableStateOf(initialTab) }

    Column(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                // The bottom bar below takes care of the navigation bar.
                .consumeWindowInsets(WindowInsets.navigationBars),
        ) {
            when (tab) {
                FirestrikeTab.Calendar -> CalendarScreen(onSetupSyncClick = onSetupSyncClick)
                FirestrikeTab.Contacts -> ContactsScreen(onSetupSyncClick = onSetupSyncClick)
                FirestrikeTab.Mail -> Unit
            }
        }

        FirestrikeBottomBar(
            selected = tab,
            onSelect = { selected ->
                if (selected == FirestrikeTab.Mail) onMailClick() else tab = selected
            },
            windowInsets = WindowInsets.navigationBars,
        )
    }
}
