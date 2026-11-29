package com.barneyb.aoc2026.intcodec.`as`

import java.io.BufferedReader
import java.io.PrintWriter

class Assemble(private val compact: Boolean) {
    fun assemble(
        reader: BufferedReader,
        writer: PrintWriter,
    ) {
        val p = Parse(Lex(reader))
        Layout(p.program)

        val emitter = if (compact) CompactEmitter(writer)
        else SpacedEmitter(writer)

        Emit(p.program, p.symbols, emitter)
    }
}
