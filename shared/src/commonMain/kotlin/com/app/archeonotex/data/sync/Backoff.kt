package com.app.archeonotex.data.sync

import kotlin.random.Random
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toDuration

class Backoff(
    private val base: Duration = 5.seconds,
    private val cap: Duration = 15.minutes,
    private val random: Random = Random.Default)
{
    fun delay(attempt: Int): Duration {
        val exponent = (attempt - 1).coerceIn(0, 30)
        val ceiling = minOf(cap, base * (1L shl exponent).toDouble())
        val half = ceiling / 2.0
        return half + half * random.nextDouble()
    }


}