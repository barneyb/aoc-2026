package com.barneyb.aoc2026.intcodec.`as`

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.io.ByteArrayOutputStream
import java.io.PrintWriter

/**
 * These are really integration tests.
 */
class AssembleTest {
    @Test
    fun assemble() {
        val assembly = "ADD @c #72 @c OUT @c HLT c: 0"
        val codes = "1001,7,72,7,4,7,99,0"
        val output = ByteArrayOutputStream().also { baos ->
            assembly.reader().buffered().use { reader ->
                PrintWriter(baos).use { writer ->
                    Assemble(true).assemble(reader, writer)
                }
            }
        }.toString()
        assertEquals(codes, output)
    }
}
