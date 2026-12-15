package com.marcosanz.firmo.domain.repository

import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.model.SignatureStroke
import kotlinx.coroutines.flow.Flow

/** Source of truth for the user's saved signatures. */
interface SignatureRepository {

    /** Saved signatures sorted by [Signature.DisplayOrder]; emits again on every change. */
    fun observeSignatures(): Flow<List<Signature>>

    /** The signature with [id], or `null` if it doesn't exist. */
    suspend fun getSignature(id: Long): Signature?

    /** Number of saved signatures; emits again whenever a signature is added or deleted. */
    fun observeSignatureCount(): Flow<Int>

    /**
     * Saves a new signature with the next sequential number.
     *
     * @param name custom name, or `null` to use the default "Signature N".
     * @return the id of the new signature.
     */
    suspend fun saveSignature(
        strokes: List<SignatureStroke>,
        createdAtMillis: Long,
        name: String? = null,
    ): Long

    /**
     * Replaces the strokes and name of an existing signature, keeping its number and dates.
     *
     * @param name custom name, or `null` to go back to the default "Signature N".
     */
    suspend fun updateSignature(id: Long, strokes: List<SignatureStroke>, name: String?)

    suspend fun deleteSignatures(ids: Set<Long>)

    /** Marks or un-marks every signature in [ids] as favorite. Several favorites are allowed. */
    suspend fun setFavorite(ids: Set<Long>, isFavorite: Boolean)

    /** Records that [id] was placed on a document at [usedAtMillis]. */
    suspend fun markAsUsed(id: Long, usedAtMillis: Long)
}
