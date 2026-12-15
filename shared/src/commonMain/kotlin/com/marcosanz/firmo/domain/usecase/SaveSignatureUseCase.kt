package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.core.time.TimeProvider
import com.marcosanz.firmo.domain.model.SignatureStroke
import com.marcosanz.firmo.domain.repository.SignatureRepository

/** Saves a newly drawn signature. */
class SaveSignatureUseCase(
    private val signatureRepository: SignatureRepository,
    private val timeProvider: TimeProvider,
) {
    /**
     * @return the id of the saved signature.
     * @throws IllegalArgumentException if [strokes] is empty.
     */
    suspend operator fun invoke(strokes: List<SignatureStroke>): Long {
        require(strokes.isNotEmpty()) { "A signature needs at least one stroke" }
        return signatureRepository.saveSignature(
            strokes = strokes,
            createdAtMillis = timeProvider.nowEpochMillis(),
        )
    }
}
