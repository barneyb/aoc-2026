package com.barneyb.aoc2026.intcode.io

import com.barneyb.aoc2026.intcode.UnsupportedCharacter
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.FieldSource
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class AsciiIOTest {

    private val io = AsciiIO()

    companion object {

        private val readParams = listOf(
            Arguments.of("abc",
                         listOf(97L, 98, 99, -1)),
            Arguments.of("1, 2, 34",
                         listOf(49L, 44, 32, 50, 44, 32, 51, 52, -1)),
        )

        private val writeParams = listOf(
            Arguments.of(listOf(72L, 105),
                         "Hi"),
            Arguments.of(listOf(72L, 105, 10),
                         "Hi\n"),
            Arguments.of(listOf(72L, 9999, 9999, 9999, 105, 9999),
                         "H { 9999, 9999, 9999, } i { 9999, }\n"),
        )
    }

    @ParameterizedTest
    @FieldSource("readParams")
    fun read(text: String, ints: List<Long>) {
        assertEquals(ints,
                     io.read(text.reader().buffered()))
    }

    fun readIllegals() {
        assertThrows(UnsupportedCharacter::class.java) {
            io.read("\u0007".reader().buffered())
        }
        assertThrows(UnsupportedCharacter::class.java) {
            io.read("é".reader().buffered())
        }
    }

    @ParameterizedTest
    @FieldSource("writeParams")
    fun write(ints: List<Long>, text: String) {
        val baos = ByteArrayOutputStream()
        PrintStream(baos).use {
            io.write(it, ints)
        }
        assertEquals(text, baos.toString())
    }
}
