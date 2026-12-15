package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.repository.SignatureRepository

/** Permanently deletes one or more saved signatures. */
class DeleteSignatureUseCase(
    private val signatureRepository: SignatureRepository,
) {
    suspend operator fun invoke(signatureIds: Set<Long>) {
        signatureRepository.deleteSignatures(signatureIds)
    }
}
