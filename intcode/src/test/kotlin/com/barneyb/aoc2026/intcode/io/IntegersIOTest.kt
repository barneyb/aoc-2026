package com.barneyb.aoc2026.intcode.io

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.FieldSource
import java.io.ByteArrayOutputStream
import java.io.PrintStream

class IntegersIOTest {

    private val io = IntegersIO()

    companion object {

        private val readParams = listOf(
            Arguments.of("1 , 2,34\n5",
                         listOf(1L, 2, 34, 5)),
        )
        private val writeParams = listOf(
            Arguments.of(listOf(1L, 2, 34),
                         "1, 2, 34, \n"),
            Arguments.of((1..9).toList(),
                         "1, 2, 3, 4, 5, 6, 7, 8, 9, \n"),
            Arguments.of((1..10).toList(),
                         "1, 2, 3, 4, 5, 6, 7, 8, 9, 10, \n"),
            Arguments.of((1..11).toList(),
                         "1, 2, 3, 4, 5, 6, 7, 8, 9, 10, \n11, \n"),
        )
    }

    @ParameterizedTest
    @FieldSource("readParams")
    fun read(text: String, ints: List<Long>) {
        assertEquals(ints,
                     io.read(text.reader().buffered()))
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
