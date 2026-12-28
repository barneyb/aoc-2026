package com.barneyb.aoc2026.day10

import com.barneyb.aoc2026.AStarWeightInt
import com.barneyb.aoc2026.Graph
import com.barneyb.aoc2026.ShortestPathWeightsInt
import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader

private const val PATH = '.'
private const val ROBOT = '@'
private const val SHELTER = 'S'

class IcyExpanse : Solver<Any, Any>() {

    typealias Model = List<Region>

    data class Subregion(
        val robot: Int,
        val shelter: Int,
        val fromShelter: ShortestPathWeightsInt<Int>,
    )

    data class Region(
        val grid: String,
        val width: Int,
        val subregions: List<Subregion>,
    ) {
        companion object {
            fun from(sb: StringBuilder, width: Int): Region {
                val robots = mutableListOf<Int>()
                val shelters = mutableListOf<Int>()
                sb.forEachIndexed { i, c ->
                    if (c == ROBOT) {
                        robots += i
                        sb.setCharAt(i, PATH)
                    }
                    if (c == SHELTER) {
                        shelters += i
                        sb.setCharAt(i, PATH)
                    }
                }

                val grid = sb.toString()
                val graph = object : Graph<Int, Int> {
                    private val w = width
                    override fun adjacent(u: Int): Iterable<Int> {
                        val adj = mutableListOf<Int>()
                        (u - w).let { if (grid[it] == PATH) adj += it }
                        (u + 1).let { if (grid[it] == PATH) adj += it }
                        (u + w).let { if (grid[it] == PATH) adj += it }
                        (u - 1).let { if (grid[it] == PATH) adj += it }
                        return adj
                    }

                    override fun weight(u: Int, v: Int) = 1
                }

                return Region(grid,
                              width,
                              robots.zip(shelters).map { (b, s) ->
                                  Subregion(b,
                                            s,
                                            ShortestPathWeightsInt(graph, s))
                              })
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
        var width: Int = -1
        reader.lines().forEach {
            if (it.isBlank()) {
                regions += Region.from(sb, width)
                sb.clear()
            } else {
                sb.append(it)
                width = it.length
            }
        }
        if (sb.isNotBlank()) regions += Region.from(sb, width)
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
        return region.subregions
            .sumOf { it.fromShelter[it.robot].toLong() }
    }

    fun solveB(model: Model): Long {
        return model
            .map(::solveBRegion)
//            .mapIndexed { i, it ->
//                var steps = -1L
//                val dur = kotlin.time.measureTime {
//                    steps = solveBRegion(it)
//                }
//                println("Region $i (${it.subregions.size} bots): $steps in $dur")
//                steps
//            }
            .reduce(Long::times)
    }

    fun solveBRegion(region: Region): Long {
        val graph = object : Graph<List<Int>, Int> {
            private val grid = region.grid
            private val w = region.width
            override fun adjacent(u: List<Int>) = listOf(
                u.map { val n = it - w; if (grid[n] == PATH) n else it },
                u.map { val n = it + 1; if (grid[n] == PATH) n else it },
                u.map { val n = it + w; if (grid[n] == PATH) n else it },
                u.map { val n = it - 1; if (grid[n] == PATH) n else it },
            )

            override fun weight(u: List<Int>, v: List<Int>) = 1
        }

        val bots = region.subregions.map { it.robot }
        val shelters = region.subregions.map { it.shelter }
        // Pre-compute costs, making the "heuristic" perfect
        val costs = region.subregions.map { sub ->
            val weights = sub.fromShelter
            weights.reachable.associateWith { weights[it] }
        }

        return object : AStarWeightInt<List<Int>>(graph, bots, shelters) {
            override fun heuristic(u: List<Int>) = u.zip(costs)
                .maxOf { (b, costs) -> costs[b] ?: daFuq("Unknown cost from $b?!") }
        }.distance.toLong()
    }
}

fun main() {
    IcyExpanse().solveAocd()
}
