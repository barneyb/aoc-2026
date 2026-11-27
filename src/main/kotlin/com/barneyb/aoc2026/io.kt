package com.barneyb.aoc2026

import com.barneyb.aoc2026.util.whenReady
import java.io.BufferedReader

fun <T> withAocdInput(year: Int, day: Int, work: (BufferedReader) -> T): T =
    ProcessBuilder("aocd", year.toString(), day.toString())
        .start()
        .inputReader()
        .use { it.whenReady(work, "No input from `aocd` - is your token set up correctly?") }
