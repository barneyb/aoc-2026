package com.barneyb.aoc2026.day09

import com.barneyb.aoc2026.DiGraph
import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import java.io.BufferedReader

class PeacefulParlor : Solver<Any, Any>() {

    enum class Dir {
        ABOVE,
        BELOW,
        LEFT,
        RIGHT,
        ;

        val reverse
            get() = when (this) {
                ABOVE -> BELOW
                BELOW -> ABOVE
                LEFT  -> RIGHT
                RIGHT -> LEFT
            }
    }

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
        .solveB(::solveB)

    fun parse(reader: BufferedReader): Mainboard {
        val board = DiGraph<Int, Dir>()
        fun addEdges(u: Int, v: Int, d: Dir) {
            board.addEdge(u, v, d)
            board.addEdge(v, u, d.reverse)
        }

        var prev = ""
        var line = reader.readLine()
        val width = line.length
        var row = 0
        while (line != null) {
            for ((col, ch) in line.withIndex()) {
                if (ch == '#') continue
                val u = row * width + col
                if (ch in "-7J") addEdges(u, u - 1, Dir.LEFT)
                if (ch in "|LJ") addEdges(u, u - width, Dir.ABOVE)
                if (ch == '.') {
                    if (row > 0 && prev[col] in ".|F7") addEdges(u, u - width, Dir.ABOVE)
                    if (col > 0 && line[col - 1] in ".-FL") addEdges(u, u - 1, Dir.LEFT)
                }
            }
            prev = line
            line = reader.readLine()
            row += 1
        }
        return Mainboard(board, width, row)
    }

    fun solveA(mainboard: Mainboard): Long {
        solveIt(mainboard, false)
        return mainboard.printCost()
    }

    fun solveB(mainboard: Mainboard): Long {
        solveIt(mainboard, true)

        // This is a little silly, but since traces are implicit, can't always
        // queue neighbors of newly "placed" traces.
        while (mainboard.damagedTraces().any()) {
            solveIt(mainboard, true)
        }

//        val simplifier = TextualSimplifier(mainboard.toString(), mainboard.width)
//        println(simplifier.simplified)
//        println(simplifier.stats)

        return mainboard.printCost()
    }

    fun solveIt(mainboard: Mainboard, checkLoops: Boolean) {
        val queue = ArrayDeque<Int>()
        queue += mainboard.damagedTraces()
        while (queue.isNotEmpty()) {
            val u = queue.removeFirst()
            if (mainboard.isKnown(u)) continue
            val neighbors = mainboard.neighbors(u)
            val ends = neighbors.filter(mainboard::isKnown)
            if (ends.size == 2) {
                (neighbors - ends.toSet()).forEach { v ->
                    mainboard.block(u, v)
                    queue += neighbors
                    queue += mainboard.neighbors(v)
                }
                continue
            }
            if (!checkLoops) continue
            for (e in ends) {
                val f = mainboard.otherEnd(u, e)
                if (f in neighbors) {
                    mainboard.block(u, f)
                    queue += u
                    queue += f
                }
            }
        }
    }
}

fun main() {
    PeacefulParlor().solveAocd()
}
