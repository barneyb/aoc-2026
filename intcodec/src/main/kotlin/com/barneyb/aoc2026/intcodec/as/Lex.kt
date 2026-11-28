package com.barneyb.aoc2026.intcodec.`as`

import java.io.Reader

class Lex(private val reader: Reader) : Iterator<Token> {

    private var line = 1
    private var pos = 0
    private var peek: Int? = null
    private var next: Token? = null

    override fun next(): Token {
        hasNext()
        next.let {
            if (it != null) {
                next = null
                return it
            }
        }
        throw NoSuchElementException()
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
            '@'             -> At(line, pos)
            ':'             -> Colon(line, pos)
            '%'             -> Percent(line, pos)
            '#'             -> Hash(line, pos)
            ','             -> Comma(line, pos)
            ';'             -> comment()
            '\''            -> character()
            '"'             -> string()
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

    private fun comment(): Comment {
        return Comment(line, pos, readStringWhile { it != '\n' })
    }

    private fun integer(c: Char): Integer {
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
        return Integer(line, start, i)
    }

    private fun character(): Chr {
        val start = pos
        val c = read()
        read().let {
            val c = it.toChar()
            if (c != '\'') throw MalformedCharacterLiteral(line, start, c)
        }
        return Chr(line, start, c.toChar())
    }

    private fun string(): Str {
        val start = pos
        val s = readStringWhile { it != '"' }
        read().let {
            val c = it.toChar()
            if (c != '"') throw MalformedStringLiteral(line, start, s)
        }
        return Str(line, start, s)
    }

    private fun id(c: Char): Id {
        val start = pos
        val sb = StringBuilder()
        sb.append(c)
        readWhile({ it == '_' || it in 'a'..'z' || it in 'A'..'Z' }, sb::append)
        return Id(line, start, sb.toString())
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
