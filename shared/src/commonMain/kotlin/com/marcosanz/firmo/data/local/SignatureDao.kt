package com.marcosanz.firmo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface SignatureDao {

    /**
     * All signatures in display order: favorite first, then by last use (or creation date
     * if never used), most recent first. Keep in sync with `Signature.DisplayOrder`.
     */
    @Query(
        """
        SELECT * FROM signatures
        ORDER BY isFavorite DESC, COALESCE(lastUsedAt, createdAt) DESC, id DESC
        """,
    )
    fun observeAll(): Flow<List<SignatureEntity>>

    @Query("SELECT COUNT(*) FROM signatures")
    fun observeCount(): Flow<Int>

    @Query("SELECT COALESCE(MAX(number), 0) FROM signatures")
    suspend fun maxNumber(): Int

    @Insert
    suspend fun insert(entity: SignatureEntity): Long

    /** Inserts [entity] with the next sequential number, atomically. */
    @Transaction
    suspend fun insertWithNextNumber(entity: SignatureEntity): Long =
        insert(entity.copy(number = maxNumber() + 1))

    @Query("DELETE FROM signatures WHERE id = :id")
    suspend fun deleteById(id: Long)

    /** Marks [id] as favorite and un-marks every other signature in a single statement. */
    @Query("UPDATE signatures SET isFavorite = (id = :id)")
    suspend fun setOnlyFavorite(id: Long)

    @Query("UPDATE signatures SET isFavorite = 0 WHERE id = :id")
    suspend fun clearFavorite(id: Long)

    @Query("UPDATE signatures SET lastUsedAt = :usedAt WHERE id = :id")
    suspend fun markAsUsed(id: Long, usedAt: Long)
}
