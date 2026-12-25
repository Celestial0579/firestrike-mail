package io.github.celestial0579.firestrikemail.feature.contacts.domain

import assertk.assertThat
import assertk.assertions.containsExactly
import assertk.assertions.isEmpty
import assertk.assertions.isEqualTo
import assertk.assertions.isFalse
import assertk.assertions.isTrue
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactSummary
import io.github.celestial0579.firestrikemail.feature.contacts.data.ContactValue
import kotlin.test.Test

class ContactGroupingTest {

    @Test
    fun `section key is the first letter without accents in upper case`() {
        assertThat(ContactGrouping.sectionKey("alice")).isEqualTo("A")
        assertThat(ContactGrouping.sectionKey("Émile")).isEqualTo("E")
        assertThat(ContactGrouping.sectionKey("  Øyvind")).isEqualTo("Ø")
        assertThat(ContactGrouping.sectionKey("Ünal")).isEqualTo("U")
    }

    @Test
    fun `names without a leading letter go to the other section`() {
        assertThat(ContactGrouping.sectionKey("+49 30 1234")).isEqualTo(ContactGrouping.OTHER_SECTION)
        assertThat(ContactGrouping.sectionKey("1st Floor")).isEqualTo(ContactGrouping.OTHER_SECTION)
        assertThat(ContactGrouping.sectionKey("")).isEqualTo(ContactGrouping.OTHER_SECTION)
        assertThat(ContactGrouping.sectionKey("   ")).isEqualTo(ContactGrouping.OTHER_SECTION)
    }

    @Test
    fun `sections keep the device order`() {
        val contacts = listOf(
            contact(1, "Anna Example"),
            contact(2, "Ärzte Praxis"),
            contact(3, "Bob Sample"),
            contact(4, "anton test"),
            contact(5, "123 Service"),
        )

        val sections = ContactGrouping.sections(contacts)

        assertThat(sections.map { it.key }).containsExactly("A", "B", "#")
        assertThat(sections[0].contacts.map { it.id }).containsExactly(1L, 2L, 4L)
        assertThat(sections[1].contacts.map { it.id }).containsExactly(3L)
        assertThat(sections[2].contacts.map { it.id }).containsExactly(5L)
        assertThat(ContactGrouping.sections(emptyList())).isEmpty()
    }

    @Test
    fun `search matches word starts, ignoring case and accents`() {
        assertThat(ContactGrouping.matches("John Smith", "jo")).isTrue()
        assertThat(ContactGrouping.matches("John Smith", "sm")).isTrue()
        assertThat(ContactGrouping.matches("John Smith", "jo sm")).isTrue()
        assertThat(ContactGrouping.matches("John Smith", "SMITH  john")).isTrue()
        assertThat(ContactGrouping.matches("Renée Müller", "renee mull")).isTrue()
        assertThat(ContactGrouping.matches("Renée Müller", "müll")).isTrue()
    }

    @Test
    fun `search does not match inside words or with extra words`() {
        assertThat(ContactGrouping.matches("John Smith", "mith")).isFalse()
        assertThat(ContactGrouping.matches("John Smith", "jo x")).isFalse()
        assertThat(ContactGrouping.matches("John Smith", "johnny")).isFalse()
    }

    @Test
    fun `blank search matches everything`() {
        val contacts = listOf(contact(1, "Anna"), contact(2, "Bob"))

        assertThat(ContactGrouping.filter(contacts, "")).isEqualTo(contacts)
        assertThat(ContactGrouping.filter(contacts, "   ")).isEqualTo(contacts)
        assertThat(ContactGrouping.filter(contacts, "bo").map { it.id }).containsExactly(2L)
    }

    @Test
    fun `initials of first and last word`() {
        assertThat(ContactGrouping.initials("anna maria example")).isEqualTo("AE")
        assertThat(ContactGrouping.initials("Bob")).isEqualTo("B")
        assertThat(ContactGrouping.initials("Bob (Work)")).isEqualTo("B")
        assertThat(ContactGrouping.initials("+49 30 1234")).isEqualTo("+")
        assertThat(ContactGrouping.initials("")).isEqualTo("")
    }

    @Test
    fun `duplicate phone numbers and email addresses are removed`() {
        val phones = listOf(
            ContactValue("+49 30 123456", "Mobile"),
            ContactValue("+4930123456", "Mobile"),
            ContactValue("030 123456", "Work"),
        )
        val emails = listOf(
            ContactValue("Someone@Example.org", "Home"),
            ContactValue("someone@example.org ", null),
            ContactValue("other@example.org", null),
        )

        assertThat(ContactGrouping.distinctValues(phones, ContactGrouping::phoneKey).map { it.value })
            .containsExactly("+49 30 123456", "030 123456")
        assertThat(ContactGrouping.distinctValues(emails, ContactGrouping::emailKey).map { it.value })
            .containsExactly("Someone@Example.org", "other@example.org")
    }

    private fun contact(id: Long, name: String) = ContactSummary(id = id, lookupKey = "key$id", displayName = name)
}
