package com.marcosanz.firmo.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room row of a saved signature.
 *
 * @param strokesJson strokes serialized by [SignatureStrokesCodec].
 * @param createdAt creation time (epoch millis).
 * @param lastUsedAt last time placed on a document (epoch millis), `null` if never used.
 */
@Entity(tableName = "signatures")
data class SignatureEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: Int,
    val name: String?,
    val strokesJson: String,
    val isFavorite: Boolean,
    val createdAt: Long,
    val lastUsedAt: Long?,
)
