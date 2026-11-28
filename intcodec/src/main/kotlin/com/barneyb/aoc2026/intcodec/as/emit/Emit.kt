package com.barneyb.aoc2026.intcodec.`as`.emit

import com.barneyb.aoc2026.intcodec.`as`.parse.Parse
import java.io.PrintWriter

class Emit(private val writer: PrintWriter) {
    fun emit(parse: Parse) {
        parse.program.atoms.forEach { writer.println(it) }
        parse.symbols.values.forEach { writer.println(it) }
    }
}
