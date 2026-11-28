package com.barneyb.aoc2026.intcodec.`as`

class Emit(
    program: Prog,
    val symbols: Map<String, Symbol>,
    private val emitter: Emitter,
) {
    init {
        program.atoms.forEach { emit(it) }
    }

    private fun emit(atom: PAtom) {
        when (atom) {
            is PData  -> {
                atom.values.forEach { emit(it) }
                emitter.emitln()
            }
            is PDatum -> {
                emit(atom.value)
                emitter.emitln()
            }
            is PIns   -> {
                emitter.emit(atom.mode * 100 + atom.opcode)
                atom.params.forEach { emit(it) }
                emitter.emitln();
            }
            is PParam -> emit(atom.value)
        }
    }

    private fun emit(v: PValue) {
        when (v) {
            is PLit -> emitter.emit(v.value)
            is PRef -> {
                emitter.emit(symbols[v.id]!!.atom.offset)
            }
        }
    }
}
