package com.barneyb.aoc2026.intcode

import com.barneyb.aoc2026.intcode.vm.VM
import java.io.BufferedReader
import java.io.PrintStream
import kotlin.streams.toList

interface IO {
    fun read(reader: BufferedReader): List<Long>
    fun write(writer: PrintStream, values: List<Long>)
}

class Integers : IO {
    override fun read(reader: BufferedReader) = VM.parse(reader)

    override fun write(writer: PrintStream, values: List<Long>) {
        writer.apply {
            // ten numbers per line
            values.forEachIndexed { i, it ->
                print("$it, ")
                if (i % 10 == 9) println()
            }
            if (values.size % 10 != 0) println()
        }
    }
}

class Ascii : IO {
    override fun read(reader: BufferedReader): List<Long> = reader.readText()
        .chars()
        .mapToLong { it.toLong() }
        .peek { if (!permitted(it)) throw UnsupportedCharacter(it) }
        .toList()

    override fun write(writer: PrintStream, values: List<Long>) {
        writer.apply {
            var textMode = true
            values.forEach {
                if (permitted(it)) {
                    if (!textMode) {
                        textMode = true
                        kotlin.io.print("} ")
                    }
                    kotlin.io.print(it.toInt().toChar())
                } else {
                    if (textMode) {
                        textMode = false
                        kotlin.io.print(" { ")
                    }
                    kotlin.io.print("$it, ")
                }
            }
            if (!textMode) {
                kotlin.io.println("}")
            }
        }
    }

    private fun permitted(code: Long) =
        when (code) {
            9L, 10L, 13L, // tab, newline, carriage return
            in 32L..126, // printable glyphs
                 -> true
            else -> false
        }
}
