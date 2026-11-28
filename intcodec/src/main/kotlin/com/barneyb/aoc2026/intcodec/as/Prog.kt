package com.barneyb.aoc2026.intcodec.`as`

import kotlin.reflect.KClass

sealed interface PAtom {
    val labels: List<String>
    val offset: Int
}

sealed interface PValue

data class Prog(val atoms: List<PAtom>)

data class PIns(
    override val labels: List<String>,
    val opcode: Int,
    val params: List<PParam>,
    var _offset: Int? = null,
    var _mode: Int? = null,
) : PAtom {
    override val offset get() = _offset ?: throw NullPointerException("Field 'offset' has not been initialized")
    val mode get() = _mode ?: throw NullPointerException("Field 'mode' has not been initialized")
}

data class PParam(
    override val labels: List<String>,
    val mode: Int,
    val value: PValue,
    var _offset: Int? = null,
) : PAtom {
    override val offset get() = _offset ?: throw NullPointerException("Field 'offset' has not been initialized")
}

data class PData(
    override val labels: List<String>,
    val values: List<PValue>,
    var _offset: Int? = null,
) : PAtom {
    override val offset get() = _offset ?: throw NullPointerException("Field 'offset' has not been initialized")
}

data class PDatum(
    override val labels: List<String>,
    val value: PValue,
    var _offset: Int? = null,
) : PAtom {
    override val offset get() = _offset ?: throw NullPointerException("Field 'offset' has not been initialized")
}

data class PLit(
    val value: Long,
) : PValue

data class PRef(
    val id: String,
) : PValue

data class Symbol(
    val name: String,
    val token: TId,
    var _atom: PAtom? = null,
) {
    constructor(
        token: TId,
    ) : this(token.id, token)

    val atom get() = _atom ?: throw NullPointerException("Field 'atom' has not been initialized")
}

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

data class DuplicateLabel(
    val first: TId,
    val dupe: Token,
) : ParseException(dupe, "Duplicate label '${first.id}' (defined on line ${first.line})")

data class UnknownLabel(
    val label: TId,
) : ParseException(label, "Unknown label '${label.id}'")
