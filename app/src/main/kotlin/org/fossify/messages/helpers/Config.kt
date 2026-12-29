package org.fossify.messages.helpers

import android.content.Context
import org.fossify.commons.helpers.BaseConfig
import org.fossify.messages.extensions.getDefaultKeyboardHeight
import org.fossify.messages.models.Conversation

class Config(context: Context) : BaseConfig(context) {
    companion object {
        fun newInstance(context: Context) = Config(context)
    }

    fun saveUseSIMIdAtNumber(number: String, SIMId: Int) {
        prefs.edit().putInt(USE_SIM_ID_PREFIX + number, SIMId).apply()
    }

    fun getUseSIMIdAtNumber(number: String) = prefs.getInt(USE_SIM_ID_PREFIX + number, 0)

    var showCharacterCounter: Boolean
        get() = prefs.getBoolean(SHOW_CHARACTER_COUNTER, false)
        set(showCharacterCounter) = prefs.edit()
            .putBoolean(SHOW_CHARACTER_COUNTER, showCharacterCounter).apply()

    var useSimpleCharacters: Boolean
        get() = prefs.getBoolean(USE_SIMPLE_CHARACTERS, false)
        set(useSimpleCharacters) = prefs.edit()
            .putBoolean(USE_SIMPLE_CHARACTERS, useSimpleCharacters).apply()

    var sendOnEnter: Boolean
        get() = prefs.getBoolean(SEND_ON_ENTER, false)
        set(sendOnEnter) = prefs.edit().putBoolean(SEND_ON_ENTER, sendOnEnter).apply()

    var enableDeliveryReports: Boolean
        get() = prefs.getBoolean(ENABLE_DELIVERY_REPORTS, false)
        set(enableDeliveryReports) = prefs.edit()
            .putBoolean(ENABLE_DELIVERY_REPORTS, enableDeliveryReports).apply()

    var sendLongMessageMMS: Boolean
        get() = prefs.getBoolean(SEND_LONG_MESSAGE_MMS, false)
        set(sendLongMessageMMS) = prefs.edit().putBoolean(SEND_LONG_MESSAGE_MMS, sendLongMessageMMS)
            .apply()

    var sendGroupMessageMMS: Boolean
        get() = prefs.getBoolean(SEND_GROUP_MESSAGE_MMS, false)
        set(sendGroupMessageMMS) = prefs.edit()
            .putBoolean(SEND_GROUP_MESSAGE_MMS, sendGroupMessageMMS).apply()

    val isGroupMessageMmsPreferenceResolved: Boolean
        get() = prefs.contains(SEND_GROUP_MESSAGE_MMS)

    var lockScreenVisibilitySetting: Int
        get() = prefs.getInt(LOCK_SCREEN_VISIBILITY, LOCK_SCREEN_SENDER_MESSAGE)
        set(lockScreenVisibilitySetting) = prefs.edit()
            .putInt(LOCK_SCREEN_VISIBILITY, lockScreenVisibilitySetting).apply()

    var mmsFileSizeLimit: Long
        get() = prefs.getLong(MMS_FILE_SIZE_LIMIT, FILE_SIZE_200_KB)
        set(mmsFileSizeLimit) = prefs.edit().putLong(MMS_FILE_SIZE_LIMIT, mmsFileSizeLimit).apply()

    var pinnedConversations: Set<String>
        get() = prefs.getStringSet(PINNED_CONVERSATIONS, HashSet<String>())!!
        set(pinnedConversations) = prefs.edit()
            .putStringSet(PINNED_CONVERSATIONS, pinnedConversations).apply()

    fun addPinnedConversationByThreadId(threadId: Long) {
        pinnedConversations = pinnedConversations.plus(threadId.toString())
    }

    fun addPinnedConversations(conversations: List<Conversation>) {
        pinnedConversations = pinnedConversations.plus(conversations.map { it.threadId.toString() })
    }

    fun removePinnedConversationByThreadId(threadId: Long) {
        pinnedConversations = pinnedConversations.minus(threadId.toString())
    }

    fun removePinnedConversations(conversations: List<Conversation>) {
        pinnedConversations =
            pinnedConversations.minus(conversations.map { it.threadId.toString() })
    }

    var blockedKeywords: Set<String>
        get() = prefs.getStringSet(BLOCKED_KEYWORDS, HashSet<String>())!!
        set(blockedKeywords) = prefs.edit().putStringSet(BLOCKED_KEYWORDS, blockedKeywords).apply()

    fun addBlockedKeyword(keyword: String) {
        blockedKeywords = blockedKeywords.plus(keyword)
    }

    fun removeBlockedKeyword(keyword: String) {
        blockedKeywords = blockedKeywords.minus(keyword)
    }

    var keywordExceptions: Set<String>
        get() = prefs.getStringSet(KEYWORD_EXCEPTIONS, HashSet<String>())!!
        set(keywordExceptions) = prefs.edit().putStringSet(KEYWORD_EXCEPTIONS, keywordExceptions).apply()

    fun addKeywordException(keyword: String) {
        keywordExceptions = keywordExceptions.plus(keyword)
    }

    fun removeKeywordException(keyword: String) {
        keywordExceptions = keywordExceptions.minus(keyword)
    }

    var allowKeywordsFromContacts: Boolean
        get() = prefs.getBoolean(ALLOW_KEYWORDS_FROM_CONTACTS, false)
        set(allowKeywordsFromContacts) = prefs.edit()
            .putBoolean(ALLOW_KEYWORDS_FROM_CONTACTS, allowKeywordsFromContacts).apply()

    var keepBlockedMessages: Boolean
        get() = prefs.getBoolean(KEEP_BLOCKED_MESSAGES, true)
        set(keepBlockedMessages) = prefs.edit().putBoolean(KEEP_BLOCKED_MESSAGES, keepBlockedMessages).apply()

    var blockedMessagesRetentionDays: Int
        get() = prefs.getInt(BLOCKED_MESSAGES_RETENTION_DAYS, 0)
        set(blockedMessagesRetentionDays) = prefs.edit()
            .putInt(BLOCKED_MESSAGES_RETENTION_DAYS, blockedMessagesRetentionDays).apply()

    var codeRegex: String
        get() = prefs.getString(CODE_REGEX, DEFAULT_CODE_REGEX) ?: DEFAULT_CODE_REGEX
        set(codeRegex) = prefs.edit().putString(CODE_REGEX, codeRegex).apply()

    /** The configured code regex, falling back to the default one if it is blank or invalid. */
    fun getCodeRegex(): Regex {
        return try {
            Regex(codeRegex.ifBlank { DEFAULT_CODE_REGEX })
        } catch (_: Exception) {
            Regex(DEFAULT_CODE_REGEX)
        }
    }

    var autoCopyCode: Boolean
        get() = prefs.getBoolean(AUTO_COPY_CODE, true)
        set(autoCopyCode) = prefs.edit().putBoolean(AUTO_COPY_CODE, autoCopyCode).apply()

    var telegramForwardingEnabled: Boolean
        get() = prefs.getBoolean(TELEGRAM_FORWARDING_ENABLED, false)
        set(telegramForwardingEnabled) = prefs.edit()
            .putBoolean(TELEGRAM_FORWARDING_ENABLED, telegramForwardingEnabled).apply()

    var telegramBotToken: String
        get() = prefs.getString(TELEGRAM_BOT_TOKEN, "")!!
        set(telegramBotToken) = prefs.edit().putString(TELEGRAM_BOT_TOKEN, telegramBotToken).apply()

    var telegramChatId: String
        get() = prefs.getString(TELEGRAM_CHAT_ID, "")!!
        set(telegramChatId) = prefs.edit().putString(TELEGRAM_CHAT_ID, telegramChatId).apply()

    var telegramOnlyCodes: Boolean
        get() = prefs.getBoolean(TELEGRAM_ONLY_CODES, false)
        set(telegramOnlyCodes) = prefs.edit().putBoolean(TELEGRAM_ONLY_CODES, telegramOnlyCodes).apply()

    var telegramOnlySelectedContacts: Boolean
        get() = prefs.getBoolean(TELEGRAM_ONLY_SELECTED_CONTACTS, false)
        set(telegramOnlySelectedContacts) = prefs.edit()
            .putBoolean(TELEGRAM_ONLY_SELECTED_CONTACTS, telegramOnlySelectedContacts).apply()

    var telegramSelectedContacts: Set<String>
        get() = prefs.getStringSet(TELEGRAM_SELECTED_CONTACTS, HashSet<String>())!!
        set(telegramSelectedContacts) = prefs.edit()
            .putStringSet(TELEGRAM_SELECTED_CONTACTS, telegramSelectedContacts).apply()

    var exportSms: Boolean
        get() = prefs.getBoolean(EXPORT_SMS, true)
        set(exportSms) = prefs.edit().putBoolean(EXPORT_SMS, exportSms).apply()

    var exportMms: Boolean
        get() = prefs.getBoolean(EXPORT_MMS, true)
        set(exportMms) = prefs.edit().putBoolean(EXPORT_MMS, exportMms).apply()

    var importSms: Boolean
        get() = prefs.getBoolean(IMPORT_SMS, true)
        set(importSms) = prefs.edit().putBoolean(IMPORT_SMS, importSms).apply()

    var importMms: Boolean
        get() = prefs.getBoolean(IMPORT_MMS, true)
        set(importMms) = prefs.edit().putBoolean(IMPORT_MMS, importMms).apply()

    var wasDbCleared: Boolean
        get() = prefs.getBoolean(WAS_DB_CLEARED, false)
        set(wasDbCleared) = prefs.edit().putBoolean(WAS_DB_CLEARED, wasDbCleared).apply()

    var keyboardHeight: Int
        get() = prefs.getInt(SOFT_KEYBOARD_HEIGHT, context.getDefaultKeyboardHeight())
        set(keyboardHeight) = prefs.edit().putInt(SOFT_KEYBOARD_HEIGHT, keyboardHeight).apply()

    var useRecycleBin: Boolean
        get() = prefs.getBoolean(USE_RECYCLE_BIN, false)
        set(useRecycleBin) = prefs.edit().putBoolean(USE_RECYCLE_BIN, useRecycleBin).apply()

    var lastRecycleBinCheck: Long
        get() = prefs.getLong(LAST_RECYCLE_BIN_CHECK, 0L)
        set(lastRecycleBinCheck) = prefs.edit().putLong(LAST_RECYCLE_BIN_CHECK, lastRecycleBinCheck)
            .apply()

    var isArchiveAvailable: Boolean
        get() = prefs.getBoolean(IS_ARCHIVE_AVAILABLE, true)
        set(isArchiveAvailable) = prefs.edit().putBoolean(IS_ARCHIVE_AVAILABLE, isArchiveAvailable)
            .apply()

    var customNotifications: Set<String>
        get() = prefs.getStringSet(CUSTOM_NOTIFICATIONS, HashSet<String>())!!
        set(customNotifications) = prefs.edit()
            .putStringSet(CUSTOM_NOTIFICATIONS, customNotifications).apply()

    fun addCustomNotificationsByThreadId(threadId: Long) {
        customNotifications = customNotifications.plus(threadId.toString())
    }

    fun removeCustomNotificationsByThreadId(threadId: Long) {
        customNotifications = customNotifications.minus(threadId.toString())
    }

    var lastBlockedKeywordExportPath: String
        get() = prefs.getString(LAST_BLOCKED_KEYWORD_EXPORT_PATH, "")!!
        set(lastBlockedNumbersExportPath) = prefs.edit()
            .putString(LAST_BLOCKED_KEYWORD_EXPORT_PATH, lastBlockedNumbersExportPath).apply()

    var keepConversationsArchived: Boolean
        get() = prefs.getBoolean(KEEP_CONVERSATIONS_ARCHIVED, false)
        set(keepConversationsArchived) = prefs.edit()
            .putBoolean(KEEP_CONVERSATIONS_ARCHIVED, keepConversationsArchived).apply()
}
