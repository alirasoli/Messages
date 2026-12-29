package org.fossify.messages.helpers

import org.fossify.commons.extensions.trimToComparableNumber
import org.fossify.commons.models.SimpleContact

object TelegramContacts {
    private const val ENTRY_SEPARATOR = ":"

    fun isContactSelected(entries: Set<String>, contact: SimpleContact): Boolean {
        return entries.any { it.startsWith(contactPrefix(contact)) }
    }

    fun setContactSelected(entries: Set<String>, contact: SimpleContact, selected: Boolean): Set<String> {
        val prefix = contactPrefix(contact)
        val withoutContact = entries.filterNot { it.startsWith(prefix) }.toSet()
        if (!selected) {
            return withoutContact
        }
        val numbers = contact.phoneNumbers
            .map { comparableNumber(it.normalizedNumber.ifBlank { it.value }) }
            .filter { it.isNotEmpty() }
            .distinct()
        return withoutContact + numbers.map { "$prefix$it" }
    }

    fun matchesAddress(entries: Set<String>, address: String): Boolean {
        val comparableAddress = comparableNumber(address)
        return entries.any { it.substringAfter(ENTRY_SEPARATOR) == comparableAddress }
    }

    fun selectedContactCount(entries: Set<String>): Int {
        return entries.map { it.substringBefore(ENTRY_SEPARATOR) }.distinct().size
    }

    fun comparableNumber(number: String): String = number.trimToComparableNumber()

    private fun contactPrefix(contact: SimpleContact): String {
        return "${contact.rawId}$ENTRY_SEPARATOR"
    }
}
