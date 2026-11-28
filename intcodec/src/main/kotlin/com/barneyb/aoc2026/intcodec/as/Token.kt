package com.barneyb.aoc2026.intcodec.`as`

sealed interface Token {
    val line: Int
    val pos: Int
}

data class At(
    override val line: Int,
    override val pos: Int,
) : Token

data class Colon(
    override val line: Int,
    override val pos: Int,
) : Token

data class Percent(
    override val line: Int,
    override val pos: Int,
) : Token

data class Hash(
    override val line: Int,
    override val pos: Int,
) : Token

data class Comma(
    override val line: Int,
    override val pos: Int,
) : Token

data class Comment(
    override val line: Int,
    override val pos: Int,
    val text: String,
) : Token

data class Id(
    override val line: Int,
    override val pos: Int,
    val id: String,
) : Token

data class Integer(
    override val line: Int,
    override val pos: Int,
    val value: Long,
) : Token

data class Chr(
    override val line: Int,
    override val pos: Int,
    val c: Char,
) : Token

data class Str(
    override val line: Int,
    override val pos: Int,
    val s: String,
) : Token

class MalformedCharacterLiteral(
    line: Int,
    pos: Int,
    c: Char,
) : RuntimeException("Malformed character literal; found '$c' at $line:$pos")

class MalformedStringLiteral(
    line: Int,
    pos: Int,
    s: String,
) : RuntimeException("Malformed String literal; found \"$s\" at $line:$pos")

class NonAsciiCodePoint(line: Int, pos: Int, cp: Int) : RuntimeException("Non-ASCII codepoint $cp at $line:$pos")

class UnknownCharacter(line: Int, pos: Int, c: Char) : RuntimeException("Unknown character '$c' at $line:$pos")
