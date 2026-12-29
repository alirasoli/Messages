package org.fossify.messages.interfaces

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import org.fossify.messages.models.BlockedConversationSummary
import org.fossify.messages.models.BlockedMessage

@Suppress("TooManyFunctions")
@Dao
interface BlockedMessagesDao {
    @Insert
    fun insert(message: BlockedMessage): Long

    @Query("SELECT * FROM blocked_messages ORDER BY date DESC, id DESC")
    fun getAll(): List<BlockedMessage>

    @Query(
        """
        SELECT address AS address,
               body AS snippet,
               MAX(date) AS date,
               COUNT(*) AS message_count,
               SUM(CASE WHEN seen = 0 THEN 1 ELSE 0 END) AS unseen_count
        FROM blocked_messages
        GROUP BY address
        ORDER BY date DESC
        """
    )
    fun getConversationSummaries(): List<BlockedConversationSummary>

    @Query("SELECT DISTINCT address FROM blocked_messages WHERE body LIKE :query OR address LIKE :query")
    fun getAddressesMatching(query: String): List<String>

    @Query("SELECT * FROM blocked_messages WHERE address = :address ORDER BY date ASC, id ASC")
    fun getForAddress(address: String): List<BlockedMessage>

    @Query("SELECT * FROM blocked_messages WHERE address = :address ORDER BY date DESC, id DESC LIMIT :limit")
    fun getLatestForAddress(address: String, limit: Int): List<BlockedMessage>

    @Query(
        """
        SELECT * FROM blocked_messages
        WHERE address = :address
          AND (date < :beforeDate OR (date = :beforeDate AND id < :beforeId))
        ORDER BY date DESC, id DESC
        LIMIT :limit
        """
    )
    fun getForAddressBefore(address: String, beforeDate: Long, beforeId: Long, limit: Int): List<BlockedMessage>

    @Query("SELECT * FROM blocked_messages WHERE address IN (:addresses)")
    fun getForAddresses(addresses: List<String>): List<BlockedMessage>

    @Query("UPDATE blocked_messages SET seen = 1 WHERE address = :address")
    fun markSeen(address: String)

    @Query("UPDATE blocked_messages SET seen = 1 WHERE seen = 0")
    fun markAllSeen()

    @Query("DELETE FROM blocked_messages WHERE id IN (:ids)")
    fun deleteByIds(ids: List<Long>)

    @Query("DELETE FROM blocked_messages WHERE address IN (:addresses)")
    fun deleteByAddresses(addresses: List<String>)

    @Query("DELETE FROM blocked_messages WHERE date < :timestamp")
    fun deleteOlderThan(timestamp: Long)

    @Query("DELETE FROM blocked_messages")
    fun deleteAll()
}
