package org.fossify.messages.helpers

import android.content.Context
import org.fossify.messages.R
import org.fossify.messages.extensions.config
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object TelegramForwarder {
    private const val TIME_FORMAT = "yyyy-MM-dd HH:mm"
    private const val BODY_SEPARATOR = "──────────────"

    fun forwardSms(
        context: Context,
        address: String,
        senderName: String,
        body: String,
        date: Long
    ) {
        val config = context.config
        if (!config.telegramForwardingEnabled) return
        val token = config.telegramBotToken.trim()
        val chatId = config.telegramChatId.trim()
        if (token.isEmpty() || chatId.isEmpty()) return
        val codeRegex = config.getCodeRegex()
        val hasCode = findCodeRange(body, codeRegex) != null
        if (!hasCode &&
            config.telegramOnlySelectedContacts &&
            !TelegramContacts.matchesAddress(config.telegramSelectedContacts, address)
        ) {
            return
        }
        val text = composeMessage(
            address = address,
            senderName = senderName,
            body = body,
            date = date,
            onlyCodes = config.telegramOnlyCodes,
            codeRegex = codeRegex
        ) ?: return
        runCatching { TelegramApi.sendMessage(token, chatId, text) }
    }

    fun composeMessage(
        address: String,
        senderName: String,
        body: String,
        date: Long,
        onlyCodes: Boolean,
        codeRegex: Regex
    ): String? {
        val codeRange = findCodeRange(body, codeRegex)
        if (onlyCodes) {
            return codeRange?.let { range ->
                "<code>${escapeHtml(body.substring(range.first, range.last + 1))}</code>"
            }
        }

        return buildString {
            val displayName = senderName.takeIf { it.isNotBlank() && it != address }
            if (displayName != null) {
                append("<b>${escapeHtml(displayName)}</b>\n")
            }
            append("<code>${escapeHtml(address)}</code>\n")
            append("<i>${escapeHtml(formatDate(date))}</i>\n")
            append("$BODY_SEPARATOR\n\n")
            if (codeRange == null) {
                append(escapeHtml(body))
            } else {
                append(escapeHtml(body.substring(0, codeRange.first)))
                append("<code>${escapeHtml(body.substring(codeRange.first, codeRange.last + 1))}</code>")
                append(escapeHtml(body.substring(codeRange.last + 1)))
            }
        }
    }

    fun composeTestMessage(context: Context, chatId: String): String = buildString {
        append("<b>${escapeHtml(context.getString(R.string.telegram_test_message_title))}</b>\n")
        append(
            context.getString(
                R.string.telegram_test_message_chat,
                "<code>${escapeHtml(chatId)}</code>"
            )
        )
        append('\n')
        append(
            context.getString(
                R.string.telegram_test_message_time,
                escapeHtml(formatDate(System.currentTimeMillis()))
            )
        )
    }

    private fun findCodeRange(body: String, codeRegex: Regex): IntRange? {
        val match = codeRegex.find(body) ?: return null
        val range = if (match.groups.size > 1) {
            match.groups[1]?.range
        } else {
            match.range
        }
        return range?.takeIf { it.last >= it.first }
    }

    private fun formatDate(date: Long): String {
        return SimpleDateFormat(TIME_FORMAT, Locale.getDefault()).format(Date(date))
    }

    fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
    }
}
