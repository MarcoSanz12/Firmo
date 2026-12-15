package com.marcosanz.firmo.data.repository

import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.model.SignatureStroke
import com.marcosanz.firmo.domain.repository.SignatureRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

/**
 * Non-persistent [SignatureRepository] with the same ordering rules as the Room one.
 * Used by previews and tests; the app uses [RoomSignatureRepository].
 */
class InMemorySignatureRepository(
    initialSignatures: List<Signature> = emptyList(),
) : SignatureRepository {

    private val signatures = MutableStateFlow(initialSignatures)

    override fun observeSignatures(): Flow<List<Signature>> =
        signatures.map { it.sortedWith(Signature.DisplayOrder) }

    override fun observeSignatureCount(): Flow<Int> = signatures.map { it.size }

    override suspend fun saveSignature(strokes: List<SignatureStroke>, createdAtMillis: Long): Long {
        var newId = 0L
        signatures.update { current ->
            newId = (current.maxOfOrNull { it.id } ?: 0L) + 1
            current + Signature(
                id = newId,
                number = (current.maxOfOrNull { it.number } ?: 0) + 1,
                name = null,
                strokes = strokes,
                isFavorite = false,
                createdAtMillis = createdAtMillis,
                lastUsedAtMillis = null,
            )
        }
        return newId
    }

    override suspend fun deleteSignature(id: Long) {
        signatures.update { current -> current.filterNot { it.id == id } }
    }

    override suspend fun setFavorite(id: Long) {
        signatures.update { current -> current.map { it.copy(isFavorite = it.id == id) } }
    }

    override suspend fun clearFavorite(id: Long) {
        signatures.update { current ->
            current.map { if (it.id == id) it.copy(isFavorite = false) else it }
        }
    }

    override suspend fun markAsUsed(id: Long, usedAtMillis: Long) {
        signatures.update { current ->
            current.map { if (it.id == id) it.copy(lastUsedAtMillis = usedAtMillis) else it }
        }
    }
}
