package org.fossify.messages.interfaces

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import org.fossify.messages.models.SoftBlockedNumber

@Dao
interface SoftBlockedNumbersDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    fun insert(number: SoftBlockedNumber): Long

    @Query("SELECT * FROM soft_blocked_numbers ORDER BY number_to_compare ASC")
    fun getAll(): List<SoftBlockedNumber>

    @Query("DELETE FROM soft_blocked_numbers WHERE id = :id")
    fun deleteById(id: Long)

    @Query("DELETE FROM soft_blocked_numbers WHERE number_to_compare = :numberToCompare")
    fun deleteByComparableNumber(numberToCompare: String)
}
