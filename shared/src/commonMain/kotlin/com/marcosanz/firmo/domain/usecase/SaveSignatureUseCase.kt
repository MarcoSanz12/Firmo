package com.marcosanz.firmo.domain.usecase

import com.marcosanz.firmo.core.time.TimeProvider
import com.marcosanz.firmo.domain.model.SignatureStroke
import com.marcosanz.firmo.domain.repository.SignatureRepository

/** Saves a newly drawn signature, or the new strokes and name of an edited one. */
class SaveSignatureUseCase(
    private val signatureRepository: SignatureRepository,
    private val timeProvider: TimeProvider,
) {
    /**
     * @param name name typed by the user; it is trimmed and cut to [MAX_NAME_LENGTH]. A blank
     *   name is stored as `null`, so the default "Signature N" is shown.
     * @param signatureId id of the signature being edited, or `null` to create a new one.
     * @return the id of the saved signature.
     * @throws IllegalArgumentException if [strokes] is empty.
     */
    suspend operator fun invoke(
        strokes: List<SignatureStroke>,
        name: String? = null,
        signatureId: Long? = null,
    ): Long {
        require(strokes.isNotEmpty()) { "A signature needs at least one stroke" }
        val cleanName = name?.trim()?.take(MAX_NAME_LENGTH)?.takeIf { it.isNotEmpty() }
        if (signatureId != null) {
            signatureRepository.updateSignature(signatureId, strokes, cleanName)
            return signatureId
        }
        return signatureRepository.saveSignature(
            strokes = strokes,
            createdAtMillis = timeProvider.nowEpochMillis(),
            name = cleanName,
        )
    }

    companion object {
        /** Maximum length of a signature name. */
        const val MAX_NAME_LENGTH = 40
    }
}
