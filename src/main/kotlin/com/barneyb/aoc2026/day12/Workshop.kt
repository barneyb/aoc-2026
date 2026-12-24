package com.barneyb.aoc2026.day12

import com.barneyb.aoc2026.daFuq

class Workshop(val schematic: UnfathomableWorkshop.Schematic) {

    private val T = room('T')
    private val roomWidth = T.width.toLong()
    private var expansionCount = 0
    private var dimension = roomWidth
    val width get() = dimension
    val height get() = dimension

    fun roomAt(p: Pt): Room {
        val name = roomAt(p, expansionCount)
        return schematic[name] ?: daFuq("Found unknown room '$name'?!")
    }

    private fun roomAt(p: Pt, level: Int): Char {
        if (level == 0) return T.recAt(p)
        val div = p / roomWidth
        val mod = p % roomWidth
        val prev = roomAt(div, level - 1)
        val room = schematic[prev]!!
        return room.recAt(mod)
    }

    /**
     * Recursively expand each room.
     */
    fun expand() {
        expansionCount += 1
        dimension = (0..<expansionCount).fold(roomWidth) { n, _ -> n * T.width }
    }

    private fun room(name: Char) = schematic[name] ?: daFuq("No room '$name' found?!")
}
