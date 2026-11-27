package com.barneyb.aoc2026.util

import java.io.BufferedReader
import java.io.IOException

val DEFAULT_RETRY_DELAYS = listOf<Long>(200, 200, 200, 200, 200)

fun <T> BufferedReader.whenReady(
    work: (BufferedReader) -> T,
    noInputMessage: String = "No input found on STDIN?!",
    retryDelays: List<Long> = DEFAULT_RETRY_DELAYS,
): T {
    if (ready()) return work(this)

    // give it a moment
    retryDelays.forEach {
        Thread.sleep(it)
        if (ready()) return work(this)
    }

    throw IOException(noInputMessage)
}
