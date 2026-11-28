package com.barneyb.aoc2026.intcodec.`as`

class Layout(program: Prog) {

    companion object {
        private val SHIFTS = intArrayOf(1, 10, 100)
    }

    var offset = 0

    init {
        program.atoms.forEach(::layout)
    }

    private fun layout(atom: PAtom) {
        when (atom) {
            is PData  -> {
                atom._offset = offset
                offset += atom.values.size
            }
            is PDatum -> {
                atom._offset = offset
                offset += 1
            }
            is PIns   -> {
                atom._offset = offset
                offset += 1
                var mode = 0
                atom.params.forEachIndexed { i, it ->
                    layout(it)
                    if (it.mode != 0) {
                        mode += it.mode * SHIFTS[i] // "shift left"
                    }
                }
                atom._mode = mode
            }
            is PParam -> {
                atom._offset = offset
                offset += 1
            }
        }
    }
}
