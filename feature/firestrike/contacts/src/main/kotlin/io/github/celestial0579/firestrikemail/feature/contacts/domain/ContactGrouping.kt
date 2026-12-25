package io.github.celestial0579.firestrikemail.feature.contacts.domain

import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactSummary
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactValue
import java.text.Normalizer
import java.util.Locale

/**
 * Contacts under one letter of the list.
 */
data class ContactSection(
    val key: String,
    val contacts: List<ContactSummary>,
)

/**
 * List, search and detail logic of the contacts tab, free of Android types so it can be tested.
 */
object ContactGrouping {
    /** Section key for names that do not start with a letter. */
    const val OTHER_SECTION = "#"

    private val COMBINING_MARKS = Regex("\\p{Mn}+")
    private val WHITESPACE = Regex("\\s+")

    /**
     * Folds case and removes accents, so "Émile" matches "emile".
     */
    fun normalize(text: String): String {
        return Normalizer.normalize(text, Normalizer.Form.NFD)
            .replace(COMBINING_MARKS, "")
            .lowercase(Locale.ROOT)
    }

    /**
     * The letter a name is listed under: its first letter without accents in upper case, else [OTHER_SECTION].
     */
    fun sectionKey(displayName: String): String {
        val first = normalize(displayName.trim()).firstOrNull() ?: return OTHER_SECTION
        return if (first.isLetter()) first.uppercase(Locale.ROOT) else OTHER_SECTION
    }

    /**
     * Groups contacts by [sectionKey], keeping the order of [contacts] (the device sort order) for both the
     * sections and the contacts within them.
     */
    fun sections(contacts: List<ContactSummary>): List<ContactSection> {
        val byKey = linkedMapOf<String, MutableList<ContactSummary>>()
        for (contact in contacts) {
            byKey.getOrPut(sectionKey(contact.displayName)) { mutableListOf() }.add(contact)
        }
        return byKey.map { (key, sectionContacts) -> ContactSection(key = key, contacts = sectionContacts) }
    }

    /**
     * True if every word of [query] is the start of a word of the name (case and accents ignored), or the query
     * is blank. "jo sm" matches "John Smith".
     */
    fun matches(displayName: String, query: String): Boolean {
        val queryWords = words(query)
        if (queryWords.isEmpty()) return true

        val nameWords = words(displayName)
        return queryWords.all { queryWord -> nameWords.any { it.startsWith(queryWord) } }
    }

    fun filter(contacts: List<ContactSummary>, query: String): List<ContactSummary> {
        return contacts.filter { matches(it.displayName, query) }
    }

    /**
     * Two letters for the square name badge: first letters of the first and last word, or the first letter.
     */
    fun initials(displayName: String): String {
        val nameWords = displayName.trim().split(WHITESPACE).filter { word -> word.firstOrNull()?.isLetter() == true }
        return when {
            nameWords.isEmpty() -> displayName.trim().take(1).uppercase(Locale.getDefault())
            nameWords.size == 1 -> nameWords.first().take(1).uppercase(Locale.getDefault())
            else -> (nameWords.first().take(1) + nameWords.last().take(1)).uppercase(Locale.getDefault())
        }
    }

    /**
     * Removes entries that are the same after [keyOf] (a contact merged from several accounts often has the same
     * number twice), keeping the first one.
     */
    fun distinctValues(values: List<ContactValue>, keyOf: (String) -> String): List<ContactValue> {
        return values.distinctBy { keyOf(it.value) }
    }

    /** Phone numbers compare by digits and a leading plus only. */
    fun phoneKey(number: String): String {
        val trimmed = number.trim()
        val digits = trimmed.filter { it.isDigit() }
        return if (trimmed.startsWith("+")) "+$digits" else digits
    }

    fun emailKey(address: String): String = address.trim().lowercase(Locale.ROOT)

    private fun words(text: String): List<String> {
        return normalize(text).split(WHITESPACE).filter { it.isNotEmpty() }
    }
}
