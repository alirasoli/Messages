package org.fossify.messages.models

import androidx.room.ColumnInfo

data class BlockedConversationSummary(
    @ColumnInfo(name = "address") val address: String,
    @ColumnInfo(name = "snippet") val snippet: String,
    @ColumnInfo(name = "date") val date: Long,
    @ColumnInfo(name = "message_count") val messageCount: Int,
    @ColumnInfo(name = "unseen_count") val unseenCount: Int,
)
