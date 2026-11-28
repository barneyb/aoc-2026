package com.barneyb.aoc2026.intcodec.`as`.emit

import com.barneyb.aoc2026.intcodec.`as`.parse.Prog
import java.io.PrintWriter

class Emit(private val writer: PrintWriter) {
    fun emit(program: Prog) {
        program.atoms.forEach { writer.println(it) }
    }
}
