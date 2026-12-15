package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.domain.model.Signature
import com.marcosanz.firmo.domain.repository.SignatureRepository

/** Loads a single saved signature, e.g. to edit it. */
class GetSignatureUseCase(
    private val signatureRepository: SignatureRepository,
) {
    /** @return the signature, or `null` if it no longer exists. */
    suspend operator fun invoke(signatureId: Long): Signature? =
        signatureRepository.getSignature(signatureId)
}
