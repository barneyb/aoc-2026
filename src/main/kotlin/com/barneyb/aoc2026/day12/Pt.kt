package com.barneyb.aoc2026.day12

data class Pt(val row: Long, val col: Long) {
    fun north() = Pt(row - 1, col)
    fun east() = Pt(row, col + 1)
    fun south() = Pt(row + 1, col)
    fun west() = Pt(row, col - 1)
    operator fun rem(n: Long) = Pt(row % n, col % n)
    operator fun times(n: Long) = Pt(row * n, col * n)
    operator fun div(n: Long) = Pt(row / n, col / n)
    fun move(thru: Door) = when (thru) {
        Door.TOP    -> north()
        Door.RIGHT  -> east()
        Door.BOTTOM -> south()
        Door.LEFT   -> west()
    }
}
