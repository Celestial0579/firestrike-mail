package io.github.celestial0579.firestrikemail.feature.contacts.data

import android.content.ContentUris
import android.content.Context
import android.database.ContentObserver
import android.database.Cursor
import android.os.Handler
import android.os.Looper
import android.provider.ContactsContract
import android.provider.ContactsContract.CommonDataKinds.Email
import android.provider.ContactsContract.CommonDataKinds.Organization
import android.provider.ContactsContract.CommonDataKinds.Phone
import android.provider.ContactsContract.CommonDataKinds.StructuredPostal
import android.provider.ContactsContract.Contacts
import android.provider.ContactsContract.Data
import io.github.celestial0579.firestrikemail.feature.contacts.domain.ContactGrouping
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.withContext

/**
 * Read access to the contacts on the device.
 */
interface ContactsRepository {
    /**
     * All contacts with a name, in the sort order of the device.
     */
    suspend fun loadContacts(): List<ContactSummary>

    suspend fun loadContact(id: Long): ContactDetail?

    /**
     * Emits whenever contact data on the device changes (for example after a sync).
     */
    fun observeChanges(): Flow<Unit>
}

internal class ContentResolverContactsRepository(
    context: Context,
) : ContactsRepository {
    private val contentResolver = context.contentResolver
    private val resources = context.resources

    override suspend fun loadContacts(): List<ContactSummary> = withContext(Dispatchers.IO) {
        try {
            contentResolver.query(
                Contacts.CONTENT_URI,
                arrayOf(Contacts._ID, Contacts.LOOKUP_KEY, Contacts.DISPLAY_NAME_PRIMARY),
                "${Contacts.DISPLAY_NAME_PRIMARY} IS NOT NULL",
                null,
                "${Contacts.SORT_KEY_PRIMARY} ASC",
            )?.use { cursor ->
                buildList {
                    while (cursor.moveToNext()) {
                        add(
                            ContactSummary(
                                id = cursor.getLong(0),
                                lookupKey = cursor.getString(1).orEmpty(),
                                displayName = cursor.getString(2).orEmpty(),
                            ),
                        )
                    }
                }
            }.orEmpty()
        } catch (_: SecurityException) {
            emptyList()
        }
    }

    override suspend fun loadContact(id: Long): ContactDetail? = withContext(Dispatchers.IO) {
        try {
            val contact = contentResolver.query(
                ContentUris.withAppendedId(Contacts.CONTENT_URI, id),
                arrayOf(Contacts._ID, Contacts.LOOKUP_KEY, Contacts.DISPLAY_NAME_PRIMARY),
                null,
                null,
                null,
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    ContactDetail(
                        id = cursor.getLong(0),
                        lookupKey = cursor.getString(1).orEmpty(),
                        displayName = cursor.getString(2).orEmpty(),
                    )
                } else {
                    null
                }
            } ?: return@withContext null

            loadData(contact)
        } catch (_: SecurityException) {
            null
        }
    }

    override fun observeChanges(): Flow<Unit> = callbackFlow {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                trySend(Unit)
            }
        }
        try {
            contentResolver.registerContentObserver(ContactsContract.AUTHORITY_URI, true, observer)
        } catch (_: SecurityException) {
            close()
            return@callbackFlow
        }
        awaitClose { contentResolver.unregisterContentObserver(observer) }
    }

    private fun loadData(contact: ContactDetail): ContactDetail {
        val phones = mutableListOf<ContactValue>()
        val emails = mutableListOf<ContactValue>()
        val addresses = mutableListOf<ContactValue>()
        var organization: String? = null

        contentResolver.query(
            Data.CONTENT_URI,
            arrayOf(Data.MIMETYPE, Data.DATA1, Data.DATA2, Data.DATA3, Data.DATA4),
            "${Data.CONTACT_ID} = ? AND ${Data.MIMETYPE} IN (?, ?, ?, ?)",
            arrayOf(
                contact.id.toString(),
                Phone.CONTENT_ITEM_TYPE,
                Email.CONTENT_ITEM_TYPE,
                StructuredPostal.CONTENT_ITEM_TYPE,
                Organization.CONTENT_ITEM_TYPE,
            ),
            null,
        )?.use { cursor ->
            while (cursor.moveToNext()) {
                val value = cursor.getString(COLUMN_VALUE)?.trim()
                if (value.isNullOrEmpty()) continue

                when (cursor.getString(COLUMN_MIMETYPE)) {
                    Phone.CONTENT_ITEM_TYPE -> phones += ContactValue(
                        value = value,
                        label = cursor.typeLabel { type, label -> Phone.getTypeLabel(resources, type, label) },
                    )

                    Email.CONTENT_ITEM_TYPE -> emails += ContactValue(
                        value = value,
                        label = cursor.typeLabel { type, label -> Email.getTypeLabel(resources, type, label) },
                    )

                    StructuredPostal.CONTENT_ITEM_TYPE -> addresses += ContactValue(
                        value = value,
                        label = cursor.typeLabel { type, label ->
                            StructuredPostal.getTypeLabel(resources, type, label)
                        },
                    )

                    Organization.CONTENT_ITEM_TYPE -> if (organization == null) {
                        val title = cursor.getString(COLUMN_ORGANIZATION_TITLE)?.trim()
                        organization = listOfNotNull(value, title?.takeIf { it.isNotEmpty() }).joinToString(", ")
                    }
                }
            }
        }

        return contact.copy(
            organization = organization,
            phones = ContactGrouping.distinctValues(phones, ContactGrouping::phoneKey),
            emails = ContactGrouping.distinctValues(emails, ContactGrouping::emailKey),
            addresses = ContactGrouping.distinctValues(addresses) { it.trim().lowercase() },
        )
    }

    private inline fun Cursor.typeLabel(label: (Int, String?) -> CharSequence?): String? {
        if (isNull(COLUMN_TYPE)) return null
        return label(getInt(COLUMN_TYPE), getString(COLUMN_LABEL))?.toString()?.takeIf { it.isNotBlank() }
    }

    private companion object {
        const val COLUMN_MIMETYPE = 0
        const val COLUMN_VALUE = 1
        const val COLUMN_TYPE = 2
        const val COLUMN_LABEL = 3
        const val COLUMN_ORGANIZATION_TITLE = 4
    }
}
