package com.barneyb.aoc2026.day10

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader
import kotlin.math.abs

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
        val grid: String,
        val width: Int,
        val height: Int,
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

    // The A* heuristic can be made perfect, by pre-computing a shortest-path
    // length from the tile to the shelter. A perfect "min cost". It's unclear
    // if there's enough waste to compensate for this extra pre-check. It only
    // matters on tiny-but-many-bots regions.

    fun solveB(model: Model): Long {
        return model
            .map(::solveBRegion_astar)
//            .mapIndexed { i, it ->
//                var steps = -1L
//                val dur = kotlin.time.measureTime {
//                    steps = solveBRegion_astar(it)
//                }
//                println("Region $i: $steps in $dur")
//                steps
//            }
            .reduce(Long::times)
    }

    fun solveBRegion_astar(region: Region): Long {
        val grid = region.grid.replace("\n", "")
        val w = region.width

        val bots = region.robots.map { it.y * w + it.x }.sorted()
        val shelters = region.shelters.map { it.y * w + it.x }.sorted()

        data class State(val at: List<Int>, val fscr: Long) : Comparable<State> {
            override fun compareTo(other: State) = (fscr - other.fscr).toInt()
        }

        // max of manhattan distance to shelter
        fun heuristic(at: List<Int>) = at.withIndex()
            .maxOf { (i, b) ->
                val a = shelters[i]
                (abs(a / w - b / w) + abs(a % w - b % w))
            }
            .toLong()

        val openSet = java.util.PriorityQueue<State>()
        val start = State(bots, heuristic(bots))
        openSet += start
        val gScore = mutableMapOf(bots to 0L)
        val fScore = mutableMapOf(bots to start.fscr)

        fun ifBetter(score: Long, next: List<Int>) {
            if (score < gScore.getOrDefault(next, Long.MAX_VALUE)) {
                gScore[next] = score
                val scr = score + heuristic(next)
                fScore[next] = scr
                openSet += State(next, scr)
            }
        }

        while (openSet.isNotEmpty()) {
            val (at) = openSet.remove()
            if (at == shelters) return gScore[shelters]!!

            val score = 1 + gScore.getOrDefault(at, Long.MAX_VALUE)
            ifBetter(score, at.map { if (grid[it - w] == PATH) it - w else it })
            ifBetter(score, at.map { if (grid[it + 1] == PATH) it + 1 else it })
            ifBetter(score, at.map { if (grid[it + w] == PATH) it + w else it })
            ifBetter(score, at.map { if (grid[it - 1] == PATH) it - 1 else it })
        }

        daFuq("Couldn't find simultaneous shelters?!")
    }

    fun solveBRegion_naive(region: Region): Long {
        // My second region (12 bots) runs the naive implementation out of heap,
        // while the other regions take a total of ~7.5 seconds. The third
        // region alone (5 bots) takes ~5.5 seconds.
        data class State(val at: List<Int>, val steps: Int)

        val grid = region.grid.replace("\n", "")
        val w = region.width
        val queue = ArrayDeque<State>()
        val shelters = region.shelters.map { it.y * w + it.x }.sorted()
        queue += State(region.robots.map { it.y * w + it.x }.sorted(), 0)
        val visited = mutableSetOf<List<Int>>()
        while (queue.isNotEmpty()) {
            val (at, steps) = queue.removeFirst()
            if (!visited.add(at)) continue
            if (at == shelters) return steps.toLong()
            var next = at.map { if (grid[it + 1] == PATH) it + 1 else it }
            if (next != at) queue += State(next, steps + 1)
            next = at.map { if (grid[it + w] == PATH) it + w else it }
            if (next != at) queue += State(next, steps + 1)
            next = at.map { if (grid[it - 1] == PATH) it - 1 else it }
            if (next != at) queue += State(next, steps + 1)
            next = at.map { if (grid[it - w] == PATH) it - w else it }
            if (next != at) queue += State(next, steps + 1)
        }
        daFuq("Couldn't find simultaneous shelters?!")
    }
}

fun main() {
    IcyExpanse().solveAocd()
}
