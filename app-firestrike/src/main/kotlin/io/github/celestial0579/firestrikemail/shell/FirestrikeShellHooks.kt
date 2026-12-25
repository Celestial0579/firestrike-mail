package io.github.celestial0579.firestrikemail.shell

import android.app.Activity
import android.app.Application
import android.content.Context
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.content.ContextCompat
import androidx.core.content.withStyledAttributes
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.FragmentManager
import androidx.preference.Preference
import com.fsck.k9.activity.MessageHomeActivity
import com.fsck.k9.ui.settings.account.AccountSettingsFragment
import io.github.celestial0579.firestrikemail.R
import io.github.celestial0579.firestrikemail.feature.dav.ui.DavSetupActivity
import net.thunderbird.core.android.account.LegacyAccountManager
import net.thunderbird.core.ui.theme.api.FeatureThemeProvider
import androidx.appcompat.R as AppCompatR
import com.fsck.k9.ui.base.R as BaseR
import io.github.celestial0579.firestrikemail.feature.common.R as CommonR

/**
 * Connects the calendar and contacts features to the shared mail screens without changing their code
 * (see FIRESTRIKE.md, "Changes to shared modules"):
 *
 * - adds the bottom bar Mail / Calendar / Contacts to the mail screen ([MessageHomeActivity]),
 * - opens the calendar and contacts setup once after a mail account was added,
 * - adds the entry "Set up calendar and contacts" to the main page of the account settings.
 */
internal class FirestrikeShellHooks(
    private val accountManager: LegacyAccountManager,
    private val newAccountTracker: NewAccountTracker,
    private val themeProvider: FeatureThemeProvider,
) : Application.ActivityLifecycleCallbacks {

    private var isTrackerInitialized = false
    private val accountSettingsHook = AccountSettingsHook()

    fun register(application: Application) {
        application.registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
        if (!isTrackerInitialized) {
            // The first screen of a new installation opens before any account exists, so every account set up
            // later counts as new. After an update, the accounts that are already there do not.
            isTrackerInitialized = true
            newAccountTracker.initializeIfNeeded(accountUuids())
        }

        if (activity is FragmentActivity) {
            activity.supportFragmentManager.registerFragmentLifecycleCallbacks(accountSettingsHook, true)
        }
    }

    override fun onActivityStarted(activity: Activity) {
        if (activity is MessageHomeActivity) {
            attachBottomBar(activity)
            offerSetupForNewAccounts(activity)
        }
    }

    override fun onActivityResumed(activity: Activity) = Unit

    override fun onActivityPaused(activity: Activity) = Unit

    override fun onActivityStopped(activity: Activity) = Unit

    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit

    override fun onActivityDestroyed(activity: Activity) = Unit

    private fun accountUuids(): List<String> = accountManager.findAll().map { it.id.toString() }

    private fun offerSetupForNewAccounts(activity: Activity) {
        val newAccounts = newAccountTracker.takeNewAccounts(accountUuids())
        if (newAccounts.isEmpty()) return

        // With more than one new account (for example after a settings import) the user picks the account.
        val accountUuid = newAccounts.singleOrNull()
        activity.startActivity(DavSetupActivity.createIntent(activity, accountUuid))
    }

    /**
     * Puts the bottom bar at the bottom of the content area of the mail screen and moves the mail content up by
     * its height. The bar hides while the keyboard is open.
     */
    private fun attachBottomBar(activity: MessageHomeActivity) {
        val container = activity.findViewById<View>(BaseR.id.content_container) as? FrameLayout ?: return
        if (container.findViewWithTag<View>(BOTTOM_BAR_TAG) != null) return

        val barHeight = activity.resources.getDimensionPixelSize(R.dimen.firestrike_shell_bottom_bar_height)
        val contentViews = (0 until container.childCount).map(container::getChildAt)

        val bar = ComposeView(activity).apply {
            tag = BOTTOM_BAR_TAG
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                themeProvider.WithTheme {
                    FirestrikeBottomBar(
                        selected = FirestrikeTab.Mail,
                        onSelect = { tab ->
                            if (tab != FirestrikeTab.Mail) FirestrikeHomeActivity.start(activity, tab)
                        },
                    )
                }
            }
        }
        container.addView(
            bar,
            FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, barHeight, Gravity.BOTTOM),
        )

        fun showBar(isShown: Boolean) {
            bar.isVisible = isShown
            contentViews.forEach { view ->
                view.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                    bottomMargin = if (isShown) barHeight else 0
                }
            }
        }
        showBar(isShown = true)

        container.viewTreeObserver.addOnGlobalLayoutListener {
            val isKeyboardOpen = ViewCompat.getRootWindowInsets(container)
                ?.isVisible(WindowInsetsCompat.Type.ime()) == true
            if (bar.isVisible == isKeyboardOpen) {
                showBar(isShown = !isKeyboardOpen)
            }
        }
    }

    private inner class AccountSettingsHook : FragmentManager.FragmentLifecycleCallbacks() {
        override fun onFragmentCreated(
            fragmentManager: FragmentManager,
            fragment: Fragment,
            savedInstanceState: Bundle?,
        ) {
            if (fragment !is AccountSettingsFragment) return

            val accountUuid = fragment.arguments?.getString(ARG_ACCOUNT_UUID) ?: return
            val screen = fragment.preferenceScreen ?: return
            if (screen.key != MAIN_SCREEN_KEY || screen.findPreference<Preference>(DAV_SETUP_KEY) != null) return

            val context = fragment.requireContext()
            val preference = Preference(context).apply {
                key = DAV_SETUP_KEY
                isPersistent = false
                title = context.getString(R.string.firestrike_shell_dav_setup_title)
                summary = context.getString(R.string.firestrike_shell_dav_setup_summary)
                icon = calendarIcon(context)
                setOnPreferenceClickListener { clicked ->
                    clicked.context.startActivity(DavSetupActivity.createIntent(clicked.context, accountUuid))
                    true
                }
            }
            screen.addPreference(preference)
        }
    }

    private fun calendarIcon(context: Context): Drawable? {
        val icon = ContextCompat.getDrawable(context, CommonR.drawable.firestrike_common_ic_calendar)?.mutate()
            ?: return null

        // Tinted like the other icons of the settings page.
        context.withStyledAttributes(attrs = intArrayOf(AppCompatR.attr.colorControlNormal)) {
            getColorStateList(0)?.let(icon::setTintList)
        }

        return icon
    }

    private companion object {
        const val BOTTOM_BAR_TAG = "firestrike_bottom_bar"

        /** Argument of [AccountSettingsFragment] with the account UUID (see AccountSettingsFragment.create()). */
        const val ARG_ACCOUNT_UUID = "accountUuid"

        /** Key of the main page in the account settings XML. */
        const val MAIN_SCREEN_KEY = "main"

        const val DAV_SETUP_KEY = "firestrike_dav_setup"
    }
}
