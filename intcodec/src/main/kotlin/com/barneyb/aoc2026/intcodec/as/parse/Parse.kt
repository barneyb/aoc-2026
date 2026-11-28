package com.barneyb.aoc2026.intcodec.`as`.parse

import com.barneyb.aoc2026.intcodec.`as`.lex.Lex
import com.barneyb.aoc2026.intcodec.`as`.lex.TAt
import com.barneyb.aoc2026.intcodec.`as`.lex.TChar
import com.barneyb.aoc2026.intcodec.`as`.lex.TColon
import com.barneyb.aoc2026.intcodec.`as`.lex.THash
import com.barneyb.aoc2026.intcodec.`as`.lex.TId
import com.barneyb.aoc2026.intcodec.`as`.lex.TInt
import com.barneyb.aoc2026.intcodec.`as`.lex.TOp
import com.barneyb.aoc2026.intcodec.`as`.lex.TPercent
import com.barneyb.aoc2026.intcodec.`as`.lex.TString
import com.barneyb.aoc2026.intcodec.`as`.lex.Token
import java.util.stream.Stream
import kotlin.reflect.KClass
import kotlin.reflect.cast

private const val MODE_POSITION = 0
private const val MODE_IMMEDIATE = 1
private const val MODE_RELATIVE = 2

class Parse(private val lex: Lex) {

    private val _symbols = mutableMapOf<String, Symbol>()
    private val _refs = mutableMapOf<String, MutableList<TId>>()

    val program: Prog by lazy { program() }
    val symbols: Map<String, Symbol> = _symbols

    private fun program(): Prog {
        val atoms = mutableListOf<PAtom>()
        while (lex.hasNext()) atoms += atom()
        _refs.forEach { name, refs ->
            if (name !in _symbols)
                throw UnknownLabel(refs.first())
        }
        return Prog(atoms)
    }

    private fun atom(): PAtom {
        val labels = labels()
        return when (peek()) {
            is TOp     -> instruction(labels)
            is TAt,
            is TInt,
            is TChar,
                       -> valueDatum(labels)
            is TString -> data(labels)
            else       -> expected("instruction or value")
        }
    }

    private fun labels(): List<String> {
        val labels = mutableListOf<String>()
        while (lex.hasNext()) {
            val id = nextIf(TId::class) ?: break
            next(TColon::class)
            val name = id.id
            _symbols.put(name, Symbol(id)).also { sym ->
                sym == null || throw DuplicateLabel(sym.token, id)
            }
            labels += name
        }
        return labels
    }

    private fun instruction(labels: List<String>): PIns {
        val op = next(TOp::class)
        val params = when (op.code) {
            1, 2, 7, 8 -> listOf(rvalue(), rvalue(), lvalue())
            3          -> listOf(lvalue())
            4, 9       -> listOf(rvalue())
            5, 6       -> listOf(rvalue(), rvalue())
            99         -> emptyList()
            else       -> throw UnknownOpCode(op)
        }
        return PIns(labels, op.code, params)
    }

    private fun rvalue() = param(true)

    private fun lvalue() = param(false)

    private fun param(immediate: Boolean): PParam {
        val labels = labels()
        val mode = when (val t = peek()) {
            is THash    -> {
                next(THash::class)
                MODE_IMMEDIATE
            }
            is TPercent -> if (immediate) {
                next(TPercent::class)
                MODE_RELATIVE
            } else throw NoImmediateWrite(t)
            else        -> MODE_POSITION
        }
        return PParam(labels, mode, value())
            .associateLabels()
    }

    private fun valueDatum(labels: List<String>): PDatum {
        return PDatum(labels, value())
            .associateLabels()
    }

    private fun data(labels: List<String>): PData {
        val t = next(TString::class)
        return PData(labels,
                     Stream.concat(
                         t.s.chars()
                             .mapToObj { it.toLong() },
                         Stream.of(0)
                     )
                         .map { PLit(it) }
                         .toList())
            .associateLabels()
    }

    private fun value(): PValue {
        return when (val t = next()) {
            is TInt  -> PLit(t.value)
            is TChar -> PLit(t.c.code.toLong())
            is TAt   -> {
                val id = next(TId::class)
                _refs.computeIfAbsent(id.id) { mutableListOf() }
                    .add(id)
                PRef(id.id)
            }
            null     -> expected("value")
            else     -> expected("value", t)
        }
    }

    /*
    prog    ::= { element } ;
    atom    ::= [ ins | data | datum ] ;
    ins     ::= { Id ':' } op { param } ;
    param   ::= { Id ':' } [ '#' | '%' ] value ;
    data    ::= { Id ':' } { value }
    datum   ::= { Id ':' } value
    value   ::= '@' Id | Integer ;
    */

    private fun <T : PAtom> T.associateLabels(): T {
        labels.forEach {
            symbols[it]!!._atom = this
        }
        return this
    }

    private fun peek(): Token? = if (lex.hasNext()) lex.peek() else null

    private fun next(): Token? = if (lex.hasNext()) lex.next() else null

    private fun <T : Token> next(klass: KClass<out T>): T {
        if (lex.hasNext() && klass.isInstance(lex.peek())) {
            return klass.cast(lex.next())
        }
        expected(klass.simpleName ?: "$klass", lex.peek())
    }

    private fun <T : Token> nextIf(klass: KClass<out T>): T? {
        if (lex.hasNext() && klass.isInstance(lex.peek())) {
            return klass.cast(lex.next())
        }
        return null
    }

    private fun expected(what: String, t: Token): Nothing {
        throw ParseException(t, "Expected $what, but got ${t::class.simpleName}")
    }

    private fun expected(what: String): Nothing {
        throw ParseException(lex.line, lex.pos, "Expected $what")
    }

    private fun Token.then(klass: KClass<out Token>) {
        nextIf(klass) ?: throw MissingToken(this, klass)
    }
}
