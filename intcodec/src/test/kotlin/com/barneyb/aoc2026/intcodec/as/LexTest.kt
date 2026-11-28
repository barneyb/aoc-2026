package com.barneyb.aoc2026.intcodec.`as`

import com.barneyb.aoc2026.intcodec.`as`.lex.Lex
import com.barneyb.aoc2026.intcodec.`as`.lex.TAt
import com.barneyb.aoc2026.intcodec.`as`.lex.TChar
import com.barneyb.aoc2026.intcodec.`as`.lex.TColon
import com.barneyb.aoc2026.intcodec.`as`.lex.TComment
import com.barneyb.aoc2026.intcodec.`as`.lex.THash
import com.barneyb.aoc2026.intcodec.`as`.lex.TId
import com.barneyb.aoc2026.intcodec.`as`.lex.TInt
import com.barneyb.aoc2026.intcodec.`as`.lex.TPercent
import com.barneyb.aoc2026.intcodec.`as`.lex.TString
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

class LexTest {

    @Test
    fun comment() {
        val code = "ID 2_34 ; a comment\n" +
                "@:%#'q'-_5_2id_z\t\t_id\"goat\""
        val lex = Lex(code.reader(), true)
        assertEquals(TId(1, 1, "ID"),
                     lex.next())
        assertEquals(TInt(1, 4, 234),
                     lex.next())
        assertEquals(TComment(1, 9, " a comment"),
                     lex.next())
        assertEquals(TAt(2, 1),
                     lex.next())
        assertEquals(TColon(2, 2),
                     lex.next())
        assertEquals(TPercent(2, 3),
                     lex.next())
        assertEquals(THash(2, 4),
                     lex.next())
        assertEquals(TChar(2, 5, 'q'),
                     lex.next())
        assertEquals(TInt(2, 8, -52),
                     lex.next())
        assertEquals(TId(2, 13, "id_z"),
                     lex.next())
        assertEquals(TId(2, 19, "_id"),
                     lex.next())
        assertEquals(TString(2, 22, "goat"),
                     lex.next())
        assertFalse(lex.hasNext(),
                    "expected no more tokens")
    }
}
