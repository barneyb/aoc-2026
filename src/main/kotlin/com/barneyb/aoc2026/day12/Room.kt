package com.barneyb.aoc2026.day12

import com.barneyb.aoc2026.daFuq

data class Room(
    val name: Char,
    val width: Int,
    val recursive: String,
    val mundane: String,
) {
    val height = recursive.length / width
    val topToRight: Long
    val bottomToRight: Long
    val topToBottom: Long
    val leftToTop: Long
    val leftToRight: Long
    val leftToBottom: Long

    val top: Boolean
    val right: Boolean
    val bottom: Boolean
    val left: Boolean

    init {
        if (height != width)
            daFuq("Room is not square?!")

        if (recursive.length != mundane.length)
            daFuq("Recursive and mundane expansions are different size?!")

        if (height * width != recursive.length)
            daFuq("Expansion isn't a rectangle at $width and ${recursive.length} area?!")

        val mid = width.toLong() / 2
        val top = Pt(0, mid)
        val left = Pt(mid, 0)
        val bottom = Pt(height - 1L, mid)
        val right = Pt(mid, width - 1L)
        flood(left).let { map ->
            leftToTop = if (top in map) map[top]!! else -1
            leftToBottom = if (bottom in map) map[bottom]!! else -1
            leftToRight = if (right in map) map[right]!! else -1
        }
        flood(right).let { map ->
            topToRight = if (top in map) map[top]!! else -1
            bottomToRight = if (bottom in map) map[bottom]!! else -1
        }
        flood(bottom).let { map ->
            topToBottom = if (top in map) map[top]!! else -1
        }
        this.top = leftToTop > 0
                || topToBottom > 0
                || topToRight > 0
        this.right = leftToRight > 0
                || topToRight > 0
                || bottomToRight > 0
        this.bottom = leftToBottom > 0
                || bottomToRight > 0
                || topToBottom > 0
        this.left = leftToRight > 0
                || leftToTop > 0
                || leftToBottom > 0
    }

    fun recAt(p: Pt): Char {
        val r = p.row.toInt()
        if (r >= height)
            daFuq("Ain't no $p in a $width x $height room?!")
        val c = p.col.toInt()
        if (c >= width)
            daFuq("Ain't no $p in a $width x $height room?!")
        return recursive[r * width + c]
    }

    fun recursiveLines() = lines(recursive)
    fun mundaneLines() = lines(mundane)
    private fun lines(grid: String) =
        (grid.indices step width).map { grid.substring(it, it + width) }

    private fun flood(from: Pt): Map<Pt, Long> {
        data class State(val at: Pt, val steps: Long)

        val result = mutableMapOf<Pt, Long>()
        val queue = ArrayDeque<State>()
        fun enqueue(at: Pt, steps: Long) {
            val i = at.row * width + at.col
            if (mundane[i.toInt()] == '.') queue += State(at, steps + 1)
        }
        queue += State(from, 0)
        while (queue.isNotEmpty()) {
            val (at, steps) = queue.removeFirst()
            if (at in result) continue
            result[at] = steps
            if (at.row > 0) enqueue(at.north(), steps)
            if (at.col < width - 1) enqueue(at.east(), steps)
            if (at.row < height - 1) enqueue(at.south(), steps)
            if (at.col > 0) enqueue(at.west(), steps)
        }
        return result
    }
}
