package com.barneyb.aoc2026.day12

import com.barneyb.aoc2026.daFuq

class Workshop(
    val schematic: UnfathomableWorkshop.Schematic,
    start: Char,
) {
    constructor(schematic: UnfathomableWorkshop.Schematic) : this(schematic, 'T')

    private val base: Room
    private val roomWidth: Long
    private var expansionCount = 0
    private var dimension: Long
    val width get() = dimension
    val height get() = dimension

    init {
        base = room(start)
        roomWidth = base.width.toLong()
        dimension = roomWidth
    }

    fun roomAt(p: Pt): Room {
        val name = roomAt(p, expansionCount)
        return schematic[name] ?: daFuq("Found unknown room '$name'?!")
    }

    private fun roomAt(p: Pt, level: Int): Char {
        if (level == 0) return base.recAt(p)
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
        dimension = (0..<expansionCount).fold(roomWidth) { n, _ -> n * base.width }
    }

    override fun toString(): String {
        val sb = StringBuilder()
        for (row in 0..<height) {
            for (col in 0..<width)
                sb.append(roomAt(Pt(row, col)).name)
            sb.append('\n')
        }
        return sb.toString()
    }

    private fun room(name: Char) = schematic[name] ?: daFuq("No room '$name' found?!")
}
