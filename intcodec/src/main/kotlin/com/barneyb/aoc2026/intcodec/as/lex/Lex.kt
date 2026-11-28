package com.barneyb.aoc2026.intcodec.`as`.lex

import java.io.Reader

class Lex(
    private val reader: Reader,
    val withNoise: Boolean = false,
) : Iterator<Token> {

    var line = 1
        private set
    var pos = 0
        private set
    private var peek: Int? = null
    private var next: Token? = null

    override fun next(): Token {
        if (!hasNext()) throw NoSuchElementException()
        next.let {
            next = null
            return it ?: throw NoSuchElementException()
        }
    }

    fun peek(): Token {
        if (!hasNext()) throw NoSuchElementException()
        return next ?: throw NoSuchElementException()
    }

    override tailrec fun hasNext(): Boolean {
        if (next != null) return true
        val cp = read()
        if (cp < 0) return false
        next = when (val c = cp.toChar()) {
            '\n'            -> {
                line += 1
                pos = 0
                return hasNext()
            }
            '\t', '\r', ' ' -> return hasNext()
            '@'             -> TAt(line, pos)
            ':'             -> TColon(line, pos)
            '%'             -> TPercent(line, pos)
            '#'             -> THash(line, pos)
            ','             -> if (withNoise) TComma(line, pos) else return hasNext()
            ';'             -> {
                val c = comment()
                if (withNoise) c
                else return hasNext()
            }
            '\''            -> character()
            '"'             -> {
                val s = string()
                if (s.s.isNotEmpty()) s
                else return hasNext()
            }
            '-',
            in '0'..'9',
                            -> integer(c)
            '_',
            in 'a'..'z',
            in 'A'..'Z',
                            -> id(c)
            else            -> throw UnknownCharacter(line, pos, c)
        }
        return true
    }

    private fun comment(): TComment {
        return TComment(line, pos, readStringWhile { it != '\n' })
    }

    private fun integer(c: Char): TInt {
        val start = pos
        var i = if (c == '-') 0 else c.digitToInt().toLong()
        readWhile({ c -> c.isDigit() || c == '_' },
                  { c ->
                      if (c.isDigit()) {
                          i *= 10
                          i += c.digitToInt()
                      }
                  })
        if (c == '-') i = -i
        return TInt(line, start, i)
    }

    private fun character(): TChar {
        val start = pos
        val c = read()
        read().let {
            val c = it.toChar()
            if (c != '\'') throw MalformedCharacterLiteral(line, start, c)
        }
        return TChar(line, start, c.toChar())
    }

    private fun string(): TString {
        val start = pos
        val s = readStringWhile { it != '"' }
        read().let {
            val c = it.toChar()
            if (c != '"') throw MalformedStringLiteral(line, start, s)
        }
        return TString(line, start, s)
    }

    private fun id(c: Char): Token {
        val start = pos
        val sb = StringBuilder()
        sb.append(c)
        readWhile({ it == '_' || it in 'a'..'z' || it in 'A'..'Z' }, sb::append)
        return when (val s = sb.toString()) {
            "ADD" -> TOp(line, start, 1)
            "MUL" -> TOp(line, start, 2)
            "IN"  -> TOp(line, start, 3)
            "OUT" -> TOp(line, start, 4)
            "JNZ" -> TOp(line, start, 5)
            "JZ"  -> TOp(line, start, 6)
            "LT"  -> TOp(line, start, 7)
            "EQ"  -> TOp(line, start, 8)
            "RB"  -> TOp(line, start, 9)
            "HLT" -> TOp(line, start, 99)
            else  -> TId(line, start, s)
        }
    }

    private fun readStringWhile(
        test: (Char) -> Boolean,
    ): String {
        val sb = StringBuilder()
        readWhile(test, sb::append)
        return sb.toString()
    }

    private fun readWhile(
        test: (Char) -> Boolean,
        sink: (Char) -> Unit,
    ) {
        while (true) {
            val cp = read()
            if (cp < 0) break
            val c = cp.toChar()
            if (!test(c)) {
                peek = cp
                break
            }
            sink(c)
        }
    }

    private fun read(): Int {
        peek.let {
            if (it != null) {
                peek = null
                return it
            }
        }
        val cp = reader.read()
        if (cp >= 127) throw NonAsciiCodePoint(line, pos, cp)
        pos += 1
        return cp
    }
}
