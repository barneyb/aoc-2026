package com.barneyb.aoc2026.intcodec.`as`

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class LexTest {

    @Test
    fun comment() {
        val code = "ID 2_34 ; a comment\n" +
                "@:%#'q'-_5_2id_z\t\t_id\"goat\""
        val lex = Lex(code.reader())
        assertEquals(Id(1, 1, "ID"),
                     lex.next())
        assertEquals(Integer(1, 4, 234),
                     lex.next())
        assertEquals(Comment(1, 9, " a comment"),
                     lex.next())
        assertEquals(At(2, 1),
                     lex.next())
        assertEquals(Colon(2, 2),
                     lex.next())
        assertEquals(Percent(2, 3),
                     lex.next())
        assertEquals(Hash(2, 4),
                     lex.next())
        assertEquals(Chr(2, 5, 'q'),
                     lex.next())
        assertEquals(Integer(2, 8, -52),
                     lex.next())
        assertEquals(Id(2, 13, "id_z"),
                     lex.next())
        assertEquals(Id(2, 19, "_id"),
                     lex.next())
        assertEquals(Str(2, 22, "goat"),
                     lex.next())
        assertFalse(lex.hasNext(),
                    "expected no more tokens")
    }
}
