package com.marcosanz.firmo.core.time

import kotlin.time.Clock

/** Abstraction over the system clock so time-dependent logic can be tested. */
fun interface TimeProvider {
    fun nowEpochMillis(): Long
}

/** [TimeProvider] backed by the system clock. */
class SystemTimeProvider : TimeProvider {
    override fun nowEpochMillis(): Long = Clock.System.now().toEpochMilliseconds()
}
