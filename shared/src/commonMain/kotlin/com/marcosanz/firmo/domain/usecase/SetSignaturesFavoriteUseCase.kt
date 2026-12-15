package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.repository.SignatureRepository

/**
 * Toggles the favorite mark of a group of signatures as a whole: if every signature in the group
 * is already a favorite, all of them are un-marked; otherwise all of them are marked.
 */
class SetSignaturesFavoriteUseCase(
    private val signatureRepository: SignatureRepository,
) {
    suspend operator fun invoke(signatures: Collection<Signature>) {
        if (signatures.isEmpty()) return
        val markAsFavorite = !signatures.all { it.isFavorite }
        signatureRepository.setFavorite(
            ids = signatures.mapTo(mutableSetOf()) { it.id },
            isFavorite = markAsFavorite,
        )
    }
}
