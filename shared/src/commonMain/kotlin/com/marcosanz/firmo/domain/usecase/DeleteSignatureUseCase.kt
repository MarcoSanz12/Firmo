package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.repository.SignatureRepository

/** Permanently deletes a saved signature. */
class DeleteSignatureUseCase(
    private val signatureRepository: SignatureRepository,
) {
    suspend operator fun invoke(signatureId: Long) {
        signatureRepository.deleteSignature(signatureId)
    }
}
