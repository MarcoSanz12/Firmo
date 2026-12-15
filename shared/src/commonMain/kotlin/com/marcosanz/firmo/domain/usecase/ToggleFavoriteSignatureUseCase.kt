package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.repository.SignatureRepository

/**
 * Marks [Signature] as the only favorite, or removes the mark if it already was the favorite.
 */
class ToggleFavoriteSignatureUseCase(
    private val signatureRepository: SignatureRepository,
) {
    suspend operator fun invoke(signature: Signature) {
        if (signature.isFavorite) {
            signatureRepository.clearFavorite(signature.id)
        } else {
            signatureRepository.setFavorite(signature.id)
        }
    }
}
