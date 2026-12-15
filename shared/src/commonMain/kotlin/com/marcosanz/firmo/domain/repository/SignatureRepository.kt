package com.marcosanz.firmo.domain.repository

import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.model.SignatureStroke
import kotlinx.coroutines.flow.Flow

/** Source of truth for the user's saved signatures. */
interface SignatureRepository {

    /** Saved signatures sorted by [Signature.DisplayOrder]; emits again on every change. */
    fun observeSignatures(): Flow<List<Signature>>

    /** Number of saved signatures; emits again whenever a signature is added or deleted. */
    fun observeSignatureCount(): Flow<Int>

    /**
     * Saves a new signature with the next sequential number.
     *
     * @return the id of the new signature.
     */
    suspend fun saveSignature(strokes: List<SignatureStroke>, createdAtMillis: Long): Long

    suspend fun deleteSignature(id: Long)

    /** Makes [id] the only favorite signature. */
    suspend fun setFavorite(id: Long)

    /** Removes the favorite mark from [id]. */
    suspend fun clearFavorite(id: Long)

    /** Records that [id] was placed on a document at [usedAtMillis]. */
    suspend fun markAsUsed(id: Long, usedAtMillis: Long)
}
