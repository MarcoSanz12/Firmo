package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.repository.SignatureRepository
import kotlinx.coroutines.flow.Flow

/** Observes the saved signatures in [Signature.DisplayOrder]. */
class ObserveSignaturesUseCase(
    private val signatureRepository: SignatureRepository,
) {
    operator fun invoke(): Flow<List<Signature>> = signatureRepository.observeSignatures()
}
