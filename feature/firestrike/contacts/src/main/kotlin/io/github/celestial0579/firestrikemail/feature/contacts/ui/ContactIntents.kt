package io.github.celestial0579.firestrikemail.feature.contacts.ui

import android.content.Intent
import android.net.Uri
import android.provider.ContactsContract
import androidx.core.net.toUri
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactDetail

/**
 * Intents to other apps: contacts are created and changed in the contacts app of the device, never in this app.
 */
internal object ContactIntents {
    fun insert(): Intent {
        return Intent(Intent.ACTION_INSERT, ContactsContract.Contacts.CONTENT_URI)
    }

    fun edit(contact: ContactDetail): Intent {
        return Intent(Intent.ACTION_EDIT, ContactsContract.Contacts.getLookupUri(contact.id, contact.lookupKey))
            .putExtra(EXTRA_FINISH_ACTIVITY_ON_SAVE, true)
    }

    fun dial(number: String): Intent {
        return Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", number, null))
    }

    fun email(address: String): Intent {
        return Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", address, null))
    }

    fun map(address: String): Intent {
        return Intent(Intent.ACTION_VIEW, ("geo:0,0?q=" + Uri.encode(address)).toUri())
    }

    /** Asks the contacts app to return here after saving instead of showing the contact. */
    private const val EXTRA_FINISH_ACTIVITY_ON_SAVE = "finishActivityOnSaveCompleted"
}
