package org.fossify.messages.models

sealed class BlockedThreadItem {
    data class MessageItem(val message: BlockedMessage) : BlockedThreadItem()
    data class DateHeader(val date: Int) : BlockedThreadItem()
}
