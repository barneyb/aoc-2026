package com.barneyb.aoc2026

import com.barneyb.aoc2026.util.whenReady
import java.io.BufferedReader

fun <T> withAocdInput(year: Int, day: Int, work: (BufferedReader) -> T): T =
    ProcessBuilder("aocd", year.toString(), day.toString())
        .start()
        .inputReader()
        .use { it.whenReady(work, "No input from `aocd` - is your token set up correctly?") }

data class Example(
    val num: Int,
    val input: String,
    val a: String?,
    val b: String?,
    val extra: String?,
) {
    val reader get() = input.reader().buffered()
}

private enum class Mode {
    SKIP,
    INPUT,
    ANSWERS
}

private const val EXAMPLE_START = "---------------------- Example "

private const val SEPARATOR = "--------------------------------------------"

fun loadAocdExamples(year: Int, day: Int): List<Example> =
    ProcessBuilder("aocd", year.toString(), day.toString(), "--example")
        .start()
        .inputReader()
        .use {
            it.whenReady({ reader ->
                             var num = 1
                             val examples = mutableListOf<Example>()
                             var mode = Mode.SKIP
                             val sb: StringBuilder = StringBuilder()
                             var a: String? = null
                             var b: String? = null
                             var extra: String? = null
                             reader.lines()
                                 .forEach { line ->
                                     when (mode) {
                                         Mode.SKIP    -> {
                                             if (line.contains(EXAMPLE_START)) {
                                                 sb.clear()
                                                 mode = Mode.INPUT
                                             }
                                         }
                                         Mode.INPUT   -> {
                                             if (line.startsWith(SEPARATOR)) {
                                                 mode = Mode.ANSWERS
                                             } else {
                                                 sb.append(line).append('\n')
                                             }
                                         }
                                         Mode.ANSWERS -> {
                                             if (line.startsWith(SEPARATOR)) {
                                                 examples += Example(num++, sb.toString(), a, b, extra)
                                                 a = null
                                                 b = null
                                                 extra = null
                                                 mode = Mode.SKIP
                                             } else if (line.startsWith("answer_a:")) {
                                                 a = line.substring(9).trim()
                                                 if (a == "-") a = null
                                             } else if (line.startsWith("answer_b:")) {
                                                 b = line.substring(9).trim()
                                                 if (b == "-") b = null
                                             } else if (line.startsWith("extra:")) {
                                                 extra = line.substring(6).trim()
                                             } else {
                                                 throw IllegalArgumentException("Unrecognized answer line: '$line'")
                                             }
                                         }
                                     }
                                 }
                             if (examples.isEmpty()) throw IllegalStateException("No examples found - maybe the parser is broken?")
                             examples
                         }, "No input from `aocd` - maybe the example parser is broken?")
        }
