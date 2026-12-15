package com.marcosanz.firmo.data.repository

import com.marcosanz.firmo.data.local.SignatureDao
import com.marcosanz.firmo.data.local.SignatureEntity
import com.marcosanz.firmo.data.local.SignatureStrokesCodec
import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.model.SignatureStroke
import com.marcosanz.firmo.domain.repository.SignatureRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** [SignatureRepository] persisted with Room. */
class RoomSignatureRepository(
    private val dao: SignatureDao,
    private val codec: SignatureStrokesCodec,
) : SignatureRepository {

    override fun observeSignatures(): Flow<List<Signature>> =
        dao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override fun observeSignatureCount(): Flow<Int> = dao.observeCount()

    override suspend fun saveSignature(strokes: List<SignatureStroke>, createdAtMillis: Long): Long =
        dao.insertWithNextNumber(
            SignatureEntity(
                number = 0, // Assigned by the DAO inside the transaction.
                name = null,
                strokesJson = codec.encode(strokes),
                isFavorite = false,
                createdAt = createdAtMillis,
                lastUsedAt = null,
            ),
        )

    override suspend fun deleteSignature(id: Long) = dao.deleteById(id)

    override suspend fun setFavorite(id: Long) = dao.setOnlyFavorite(id)

    override suspend fun clearFavorite(id: Long) = dao.clearFavorite(id)

    override suspend fun markAsUsed(id: Long, usedAtMillis: Long) = dao.markAsUsed(id, usedAtMillis)

    private fun SignatureEntity.toDomain() = Signature(
        id = id,
        number = number,
        name = name,
        strokes = codec.decode(strokesJson),
        isFavorite = isFavorite,
        createdAtMillis = createdAt,
        lastUsedAtMillis = lastUsedAt,
    )
}
