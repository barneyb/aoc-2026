package com.barneyb.aoc2026.day10

import com.barneyb.aoc2026.AStarWeightInt
import com.barneyb.aoc2026.Graph
import com.barneyb.aoc2026.GridStringReader
import com.barneyb.aoc2026.ShortestPathWeightsInt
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
        fun manhattan(p: Pt) = abs(x - p.x) + abs(y - p.y)
    }

    typealias Model = List<Region>

    data class Region(
        val grid: String,
        val width: Int,
        val height: Int,
        val robots: List<Pt>,
        val shelters: List<Pt>,
    ) {
        val graph by lazy {
            object : GridStringReader<Pt, Int>() {
                override fun node(row: Int, col: Int, ch: Char) =
                    if (ch != '.') null
                    else Pt(col, row)

                override fun weight(u: Pt, v: Pt) = 1
            }.read(grid.replace("\n", ""), width)
        }

        operator fun get(x: Int, y: Int) = grid[y * width + y + x]
        operator fun get(p: Pt) = get(p.x, p.y)

        companion object {
            fun from(sb: StringBuilder): Region {
                val w = sb.indexOf('\n') + 1 // include the newline during parse
                val h = sb.length / w
                val robots = mutableListOf<Pt>()
                val shelters = mutableListOf<Pt>()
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
            .zip(region.shelters)
            .sumOf { (b, s) -> solveARobot(region, b, s).toLong() }
    }

    // for part A, BFS is only marginally slower
    fun solveARobot_bfs(region: Region, bot: Pt, shelter: Pt) =
        ShortestPathWeightsInt<Pt>(region.graph, bot)[shelter]

    fun solveARobot(region: Region, bot: Pt, shelter: Pt) =
        object : AStarWeightInt<Pt>(region.graph, bot, shelter) {
            override fun heuristic(u: Pt) = u.manhattan(shelter)
        }.distance

    fun solveB(model: Model): Long {
        return model
            .map(::solveBRegion_astar)
//            .mapIndexed { i, it ->
//                var steps = -1L
//                val dur = kotlin.time.measureTime {
//                    steps = solveBRegion_astar(it)
//                }
//                println("Region $i (${it.robots.size} bots): $steps in $dur")
//                steps
//            }
            .reduce(Long::times)
    }

    fun solveBRegion_astar(region: Region): Long {
        val grid = region.grid.replace("\n", "")
        val w = region.width
        fun p2i(pt: Pt): Int = pt.y * w + pt.x

        val graph = object : Graph<List<Int>, Int> {
            override fun adjacent(u: List<Int>): Iterable<List<Int>> = listOf(
                u.map { if (grid[it - w] == PATH) it - w else it },
                u.map { if (grid[it + 1] == PATH) it + 1 else it },
                u.map { if (grid[it + w] == PATH) it + w else it },
                u.map { if (grid[it - 1] == PATH) it - 1 else it },
            )

            override fun weight(u: List<Int>, v: List<Int>) = 1
        }

        val bots = region.robots.map(::p2i)
        val shelters = region.shelters.map(::p2i)
        // Pre-compute costs, making the "heuristic" perfect
        val costs = region.shelters.map {
            val weights = ShortestPathWeightsInt(region.graph, it)
            weights.reachable.associate { p2i(it) to weights[it] }
        }

        return object : AStarWeightInt<List<Int>>(graph, bots, shelters) {
            override fun heuristic(u: List<Int>) = u.zip(costs)
                .maxOf { (b, costs) -> costs[b] ?: daFuq("Unknown cost from $b?!") }
        }.distance.toLong()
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
