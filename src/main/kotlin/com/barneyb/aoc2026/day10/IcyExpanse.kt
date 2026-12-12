package com.barneyb.aoc2026.day10

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader
import kotlin.time.measureTime

private const val PATH = '.'
private const val ROBOT = '@'
private const val SHELTER = 'S'

class IcyExpanse : Solver<Any, Any>() {

    data class Pt(val x: Int, val y: Int) {
        fun north() = Pt(x, y - 1)
        fun east() = Pt(x + 1, y)
        fun south() = Pt(x, y + 1)
        fun west() = Pt(x - 1, y)
    }

    typealias Model = List<Region>

    data class Region(
        private val grid: String,
        private val width: Int,
        private val height: Int,
        val robots: Set<Pt>,
        val shelters: Set<Pt>,
    ) {
        operator fun get(x: Int, y: Int) = grid[y * width + y + x]
        operator fun get(p: Pt) = get(p.x, p.y)

        companion object {
            fun from(sb: StringBuilder): Region {
                val w = sb.indexOf('\n') + 1 // include the newline during parse
                val h = sb.length / w
                val robots = mutableSetOf<Pt>()
                val shelters = mutableSetOf<Pt>()
                sb.forEachIndexed { i, c ->
                    if (c == ROBOT) {
                        robots += Pt(i % w, i / w)
                        sb.setCharAt(i, PATH)
                    }
                    if (c == SHELTER) {
                        shelters += Pt(i % w, i / w)
                        sb.setCharAt(i, PATH)
                    }
                }
                return Region(sb.toString(),
                              w - 1, // "hide" the newline from the region
                              h,
                              robots,
                              shelters)
            }
        }
    }

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
        .solveB(::solveB)

    fun parse(reader: BufferedReader): List<Region> {
        val regions = mutableListOf<Region>()
        val sb = StringBuilder()
        reader.lines().forEach {
            if (it.isBlank()) {
                regions += Region.from(sb)
                sb.clear()
            } else {
                sb.append(it).append('\n')
            }
        }
        if (sb.isNotBlank()) regions += Region.from(sb)
        return regions
    }

    fun solveA(model: Model): Long {
        return model.map { solveARegion(it) }
            .reduce(Long::times)
    }

    /**
     * I solve a region, depending on the observation that every robot can only
     * reach a single shelter, and every robot has their own. They all happen to
     * be at opposite corners (NW / SE) corners of their subregions too. Hmmm.
     */
    fun solveARegion(region: Region): Long {
        return region.robots
            .sumOf { solveARobot(region, it) }
    }

    fun solveARobot(region: Region, bot: Pt): Long {
        data class State(val at: Pt, val steps: Long)

        val queue = ArrayDeque<State>()
        queue += State(bot, 0)
        val visited = mutableSetOf<Pt>()
        while (queue.isNotEmpty()) {
            val (at, steps) = queue.removeFirst()
            if (!visited.add(at)) continue
            val nextSteps = steps + 1
            for (p in listOf(at.north(), at.east(), at.south(), at.west())) {
                if (p in region.shelters) return nextSteps
                if (region[p] == PATH) queue += State(p, nextSteps)
            }
        }
        daFuq("Couldn't find a shelter?!")
    }

    fun solveB(model: Model): Long {
        // My second region (12 bots) runs the naive implementation out of heap,
        // while the other regions take a total of ~16 seconds. The third region
        // (5 bots) takes over 13 seconds of it.
        return model.mapIndexed { i, it ->
            if (it.robots.size > 5) {
                println("skip region $i (${it.robots.size} robots is too many)")
                return@mapIndexed 1
            }
            var steps = -1L
            val dur = measureTime {
                steps = solveBRegion(it)
            }
            println("Region $i: $steps in $dur")
            steps
        }
            .reduce(Long::times)
    }

    fun solveBRegion(region: Region): Long {
        data class State(val at: List<Pt>, val steps: Long)

        val queue = ArrayDeque<State>()
        queue += State(region.robots.toList(), 0)
        val visited = mutableSetOf<List<Pt>>()
        while (queue.isNotEmpty()) {
            val (at, steps) = queue.removeFirst()
            if (!visited.add(at)) continue
            val nextSteps = steps + 1
            for (raw in listOf(at.map(Pt::north),
                               at.map(Pt::east),
                               at.map(Pt::south),
                               at.map(Pt::west))) {
                // undo any move where the bot left the path
                val ps = raw.mapIndexed { i, it -> if (region[it] == PATH) it else at[i] }
                if (ps == at) continue
                if (region.shelters.containsAll(ps)) return nextSteps
                queue += State(ps, nextSteps)
            }
        }
        daFuq("Couldn't find simultaneous shelters?!")
    }
}

fun main() {
    IcyExpanse().solveAocd()
}
