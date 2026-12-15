package com.marcosanz.firmo.data.repository

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.marcosanz.firmo.data.local.FirmoDatabase
import com.marcosanz.firmo.data.local.SignatureStrokesCodec
import com.marcosanz.firmo.domain.model.SignatureInk
import com.marcosanz.firmo.domain.model.SignaturePoint
import com.marcosanz.firmo.domain.model.SignatureStroke
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals

/** Runs the real Room queries (in-memory SQLite) to check ordering, favorites and numbering. */
class RoomSignatureRepositoryTest {

    private val database = Room.inMemoryDatabaseBuilder<FirmoDatabase>()
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()

    private val repository = RoomSignatureRepository(database.signatureDao(), SignatureStrokesCodec())

    private val strokes = listOf(
        SignatureStroke(
            points = listOf(SignaturePoint(0.1f, 0.2f), SignaturePoint(0.5f, 0.25f)),
            ink = SignatureInk.Blue,
            widthFraction = 0.008f,
        ),
    )

    @AfterTest
    fun tearDown() {
        database.close()
    }

    private suspend fun orderedIds() = repository.observeSignatures().first().map { it.id }

    @Test
    fun neverUsedSignaturesAreSortedNewestFirst() = runTest {
        val old = repository.saveSignature(strokes, createdAtMillis = 100)
        val new = repository.saveSignature(strokes, createdAtMillis = 300)
        val middle = repository.saveSignature(strokes, createdAtMillis = 200)

        assertEquals(listOf(new, middle, old), orderedIds())
    }

    @Test
    fun lastUseWinsOverCreationDate() = runTest {
        val usedLongAgo = repository.saveSignature(strokes, createdAtMillis = 100)
        val newest = repository.saveSignature(strokes, createdAtMillis = 300)
        val recentlyUsed = repository.saveSignature(strokes, createdAtMillis = 50)
        repository.markAsUsed(usedLongAgo, usedAtMillis = 150)
        repository.markAsUsed(recentlyUsed, usedAtMillis = 500)

        assertEquals(listOf(recentlyUsed, newest, usedLongAgo), orderedIds())
    }

    @Test
    fun favoritesAreFirstAndSeveralAreAllowed() = runTest {
        val first = repository.saveSignature(strokes, createdAtMillis = 100)
        val second = repository.saveSignature(strokes, createdAtMillis = 200)
        val third = repository.saveSignature(strokes, createdAtMillis = 300)

        repository.setFavorite(setOf(first), isFavorite = true)
        assertEquals(listOf(first, third, second), orderedIds())

        repository.setFavorite(setOf(second), isFavorite = true)
        val signatures = repository.observeSignatures().first()
        assertEquals(listOf(second, first, third), signatures.map { it.id })
        assertEquals(listOf(true, true, false), signatures.map { it.isFavorite })

        repository.setFavorite(setOf(first, second), isFavorite = false)
        assertEquals(listOf(third, second, first), orderedIds())
    }

    @Test
    fun deleteSignaturesRemovesAllGivenIds() = runTest {
        val first = repository.saveSignature(strokes, createdAtMillis = 100)
        val second = repository.saveSignature(strokes, createdAtMillis = 200)
        val third = repository.saveSignature(strokes, createdAtMillis = 300)

        repository.deleteSignatures(setOf(first, third))

        assertEquals(listOf(second), orderedIds())
    }

    @Test
    fun updateSignatureReplacesStrokesAndNameButKeepsNumberAndDates() = runTest {
        val id = repository.saveSignature(strokes, createdAtMillis = 100, name = "Old")
        val newStrokes = strokes + strokes.map { it.copy(ink = SignatureInk.Red) }

        repository.updateSignature(id, newStrokes, name = "New")

        val updated = repository.getSignature(id)!!
        assertEquals(newStrokes, updated.strokes)
        assertEquals("New", updated.name)
        assertEquals(1, updated.number)
        assertEquals(100, updated.createdAtMillis)

        repository.updateSignature(id, newStrokes, name = null)
        assertEquals(null, repository.getSignature(id)!!.name)
    }

    @Test
    fun nameIsStoredOnCreation() = runTest {
        val id = repository.saveSignature(strokes, createdAtMillis = 100, name = "Mi rúbrica")

        assertEquals("Mi rúbrica", repository.getSignature(id)!!.name)
    }

    @Test
    fun numbersAreSequentialAndNotReused() = runTest {
        val first = repository.saveSignature(strokes, createdAtMillis = 100)
        repository.saveSignature(strokes, createdAtMillis = 200)
        repository.deleteSignatures(setOf(first))
        repository.saveSignature(strokes, createdAtMillis = 300)

        val numbers = repository.observeSignatures().first().map { it.number }
        assertEquals(listOf(3, 2), numbers)
        assertEquals(2, repository.observeSignatureCount().first())
    }

    @Test
    fun strokesSurviveTheRoundTrip() = runTest {
        val id = repository.saveSignature(strokes, createdAtMillis = 100)

        val saved = repository.observeSignatures().first().single { it.id == id }
        assertEquals(strokes, saved.strokes)
    }
}
