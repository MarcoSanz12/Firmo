package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.core.time.TimeProvider
import com.marcosanz.firmo.domain.repository.SignatureRepository

/**
 * Records that signatures were placed on a document now, so they move up in "My signatures"
 * (most recently used first).
 */
class MarkSignaturesUsedUseCase(
    private val signatureRepository: SignatureRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(signatureIds: Set<Long>) {
        if (signatureIds.isEmpty()) return
        val now = timeProvider.nowEpochMillis()
        signatureIds.forEach { signatureRepository.markAsUsed(it, now) }
    }
}
