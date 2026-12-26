package com.barneyb.aoc2026.day09

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TextualSimplifierTest {

    @Test
    fun docs() {
        assertEquals("""
            % -----J %
            %        %
        """.trimIndent(),
                     TextualSimplifier("""
                         % 7#F7#| %
                         % L-JL-J %
                     """.trimIndent(), 10)
                         .simplified)
    }
}
