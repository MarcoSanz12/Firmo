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

    override suspend fun getSignature(id: Long): Signature? = signatures.value.firstOrNull { it.id == id }

    override fun observeSignatureCount(): Flow<Int> = signatures.map { it.size }

    override suspend fun saveSignature(
        strokes: List<SignatureStroke>,
        createdAtMillis: Long,
        name: String?,
    ): Long {
        var newId = 0L
        signatures.update { current ->
            newId = (current.maxOfOrNull { it.id } ?: 0L) + 1
            current + Signature(
                id = newId,
                number = (current.maxOfOrNull { it.number } ?: 0) + 1,
                name = name,
                strokes = strokes,
                isFavorite = false,
                createdAtMillis = createdAtMillis,
                lastUsedAtMillis = null,
            )
        }
        return newId
    }

    override suspend fun updateSignature(id: Long, strokes: List<SignatureStroke>, name: String?) {
        signatures.update { current ->
            current.map { if (it.id == id) it.copy(strokes = strokes, name = name) else it }
        }
    }

    override suspend fun deleteSignatures(ids: Set<Long>) {
        signatures.update { current -> current.filterNot { it.id in ids } }
    }

    override suspend fun setFavorite(ids: Set<Long>, isFavorite: Boolean) {
        signatures.update { current ->
            current.map { if (it.id in ids) it.copy(isFavorite = isFavorite) else it }
        }
    }

    override suspend fun markAsUsed(id: Long, usedAtMillis: Long) {
        signatures.update { current ->
            current.map { if (it.id == id) it.copy(lastUsedAtMillis = usedAtMillis) else it }
        }
    }
}
