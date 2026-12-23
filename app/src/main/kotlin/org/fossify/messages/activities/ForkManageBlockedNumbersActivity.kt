package org.fossify.messages.activities

import org.fossify.commons.activities.ManageBlockedNumbersActivity
import org.fossify.commons.extensions.trimToComparableNumber
import org.fossify.commons.helpers.ensureBackgroundThread
import org.fossify.commons.models.ExtraBlockedNumberEntry
import org.fossify.commons.models.ExtraBlockedNumberSection
import org.fossify.messages.R
import org.fossify.messages.dialogs.AddSoftBlockedNumberDialog
import org.fossify.messages.extensions.blockedMessagesDB
import org.fossify.messages.extensions.getNameAndPhotoFromPhoneNumber
import org.fossify.messages.extensions.getSoftBlockedNumbers
import org.fossify.messages.extensions.removeSoftBlockedNumberById

class ForkManageBlockedNumbersActivity : ManageBlockedNumbersActivity() {
    private var messagesSection = ExtraBlockedNumberSection(
        id = MESSAGES_SECTION_ID,
        title = "",
        description = "",
        emptyText = ""
    )

    override fun onResume() {
        super.onResume()
        loadSoftBlockedNumbers()
    }

    override fun getExtraBlockedNumberSections(): List<ExtraBlockedNumberSection> {
        return listOf(messagesSection)
    }

    override fun getAndroidBlockedNumbersTitle(): String = getString(R.string.blocked_in_android_title)

    override fun getAndroidBlockedNumbersDescription(): String {
        return getString(R.string.blocked_in_android_description)
    }

    override fun openExtraBlockedNumberAddDialog(sectionId: String) {
        if (sectionId != MESSAGES_SECTION_ID) {
            return
        }
        AddSoftBlockedNumberDialog(this) {
            loadSoftBlockedNumbers()
        }
    }

    override fun onExtraBlockedNumberRemove(sectionId: String, entryId: Long) {
        if (sectionId != MESSAGES_SECTION_ID) {
            return
        }
        ensureBackgroundThread {
            removeSoftBlockedNumberById(entryId)
            loadSoftBlockedNumbers()
        }
    }

    private fun loadSoftBlockedNumbers() {
        ensureBackgroundThread {
            val numbers = getSoftBlockedNumbers()
            val blockedMessages = try {
                blockedMessagesDB.getAll()
            } catch (_: Exception) {
                emptyList()
            }
            val counts = blockedMessages.groupingBy { it.address.trimToComparableNumber() }.eachCount()
            val entries = numbers.map { number ->
                val name = getNameAndPhotoFromPhoneNumber(number.number).name
                val hasContactName = name.isNotEmpty() && name != number.number
                ExtraBlockedNumberEntry(
                    id = number.id,
                    title = if (hasContactName) name else number.number,
                    number = if (hasContactName) number.number else "",
                    supportingText = getString(
                        R.string.blocked_in_messages_supporting,
                        counts[number.numberToCompare] ?: 0
                    )
                )
            }
            messagesSection = ExtraBlockedNumberSection(
                id = MESSAGES_SECTION_ID,
                title = getString(R.string.blocked_in_messages_title),
                description = getString(R.string.blocked_in_messages_description),
                emptyText = getString(R.string.blocked_in_messages_empty),
                addLabel = getString(R.string.add_blocked_in_messages),
                entries = entries
            )
            runOnUiThread {
                refreshExtraBlockedNumberSections()
            }
        }
    }

    private companion object {
        const val MESSAGES_SECTION_ID = "messages"
    }
}
