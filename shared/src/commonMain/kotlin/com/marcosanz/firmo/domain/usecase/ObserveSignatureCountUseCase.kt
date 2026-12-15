package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.repository.SignatureRepository
import kotlinx.coroutines.flow.Flow

/** Observes how many signatures the user has saved. */
class ObserveSignatureCountUseCase(
    private val signatureRepository: SignatureRepository,
) {
    operator fun invoke(): Flow<Int> = signatureRepository.observeSignatureCount()
}
