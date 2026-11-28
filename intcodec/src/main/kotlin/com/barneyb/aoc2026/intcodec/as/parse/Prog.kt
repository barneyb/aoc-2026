package com.barneyb.aoc2026.intcodec.`as`.parse

import com.barneyb.aoc2026.intcodec.`as`.lex.TOp
import com.barneyb.aoc2026.intcodec.`as`.lex.Token
import kotlin.reflect.KClass

sealed interface PAtom {
    val labels: List<String>
}

sealed interface PValue

data class Prog(val atoms: List<PAtom>)

data class PIns(
    override val labels: List<String>,
    val opcode: Int,
    val params: List<PParam>,
) : PAtom

data class PParam(
    override val labels: List<String>,
    val mode: Int,
    val value: PValue,
) : PAtom

data class PData(
    override val labels: List<String>,
    val values: List<PValue>,
) : PAtom

data class PDatum(
    override val labels: List<String>,
    val value: PValue,
) : PAtom

data class PLit(
    val value: Long,
) : PValue

data class PRef(
    val id: String,
) : PValue

open class ParseException(line: Int, pos: Int, msg: String) : RuntimeException("$msg at $line:$pos") {
    constructor(token: Token, msg: String) : this(token.line, token.pos, msg)
}

data class MissingToken(
    val token: Token,
    val klass: KClass<out Token>,
) : ParseException(token, "Expected ${klass.simpleName} after ${token::class.simpleName}")

data class UnknownOpCode(
    val op: TOp,
) : ParseException(op, "Unsupported opcode ${op.code}")

data class NoImmediateWrite(
    val token: Token,
) : ParseException(token, "Immediate mode is not supported for writes")
