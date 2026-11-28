package com.barneyb.aoc2026.intcodec.`as`.lex

sealed interface Token {
    val line: Int
    val pos: Int
}

data class TAt(
    override val line: Int,
    override val pos: Int,
) : Token

data class TColon(
    override val line: Int,
    override val pos: Int,
) : Token

data class TPercent(
    override val line: Int,
    override val pos: Int,
) : Token

data class THash(
    override val line: Int,
    override val pos: Int,
) : Token

data class TComma(
    override val line: Int,
    override val pos: Int,
) : Token

data class TComment(
    override val line: Int,
    override val pos: Int,
    val text: String,
) : Token

data class TOp(
    override val line: Int,
    override val pos: Int,
    val code: Int,
) : Token

data class TId(
    override val line: Int,
    override val pos: Int,
    val id: String,
) : Token

data class TInt(
    override val line: Int,
    override val pos: Int,
    val value: Long,
) : Token

data class TChar(
    override val line: Int,
    override val pos: Int,
    val c: Char,
) : Token

data class TString(
    override val line: Int,
    override val pos: Int,
    val s: String,
) : Token

open class LexException(
    line: Int,
    pos: Int,
    msg: String,
) : RuntimeException("$msg at $line:$pos")

class MalformedCharacterLiteral(
    line: Int,
    pos: Int,
    c: Char,
) : LexException(line, pos, "Malformed character literal; found '$c'")

class MalformedStringLiteral(
    line: Int,
    pos: Int,
    s: String,
) : LexException(line, pos, "Malformed String literal; found \"$s\"")

class NonAsciiCodePoint(line: Int, pos: Int, cp: Int) : LexException(line, pos, "Non-ASCII codepoint $cp")

class UnknownCharacter(line: Int, pos: Int, c: Char) : LexException(line, pos, "Unknown character '$c'")
