package io.github.celestial0579.firestrikemail.feature.contacts.data

/**
 * A contact in the list.
 */
data class ContactSummary(
    val id: Long,
    val lookupKey: String,
    val displayName: String,
)

/**
 * A phone number, email address or postal address with its type label (for example "Mobile").
 */
data class ContactValue(
    val value: String,
    val label: String?,
)

/**
 * The details of one contact.
 */
data class ContactDetail(
    val id: Long,
    val lookupKey: String,
    val displayName: String,
    val organization: String? = null,
    val phones: List<ContactValue> = emptyList(),
    val emails: List<ContactValue> = emptyList(),
    val addresses: List<ContactValue> = emptyList(),
)
