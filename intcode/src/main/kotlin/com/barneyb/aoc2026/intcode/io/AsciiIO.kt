package com.barneyb.aoc2026.intcode.io

import com.barneyb.aoc2026.intcode.UnsupportedCharacter
import java.io.BufferedReader
import java.io.PrintStream
import java.util.stream.Stream

class AsciiIO : IO {
    override fun read(reader: BufferedReader): List<Long> = Stream.concat(
        reader.readText()
            .chars()
            .mapToObj { it.toLong() }
            .peek { if (!permitted(it)) throw UnsupportedCharacter(it) },
        Stream.of(-1L)
    )
        .toList()

    override fun write(writer: PrintStream, values: List<Long>) {
        writer.apply {
            var textMode = true
            values.forEach {
                if (permitted(it)) {
                    if (!textMode) {
                        textMode = true
                        print("} ")
                    }
                    print(it.toInt().toChar())
                } else {
                    if (textMode) {
                        textMode = false
                        print(" { ")
                    }
                    print("$it, ")
                }
            }
            if (!textMode) {
                println("}")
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
