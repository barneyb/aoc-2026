package com.barneyb.aoc2026.day12

import com.barneyb.aoc2026.ShortestPathWeightsLong
import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.UndiGraph
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader
import java.io.PrintWriter
import java.io.StringWriter

const val START_ROOM = 'T'

class UnfathomableWorkshop : Solver<Any, Any>() {

    typealias Schematic = Map<Char, Room>

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)

    enum class ParseMode { SCAN, RECURSIVE, MUNDANE }

    fun parse(reader: BufferedReader): Schematic {
        val schematic = mutableMapOf<Char, Room>()
        var mode = ParseMode.SCAN
        var name = '\n' // semaphore
        var width = -1
        val rec = StringBuilder()
        val mund = StringBuilder()
        reader.lines().forEach { line ->
            when (mode) {
                ParseMode.SCAN      -> {
                    if (line.startsWith("Room \"")) {
                        name = line[6]
                        rec.clear()
                        mund.clear()
                        mode = ParseMode.RECURSIVE
                    } else if (line.isNotBlank()) {
                        daFuq("Unexpected line '$line'")
                    }
                }
                ParseMode.RECURSIVE -> {
                    if (line.isBlank()) {
                        if (rec.isNotEmpty()) {
                            mode = ParseMode.MUNDANE
                        }
                    } else {
                        if (rec.isEmpty()) {
                            width = line.length
                        }
                        if (line.length != width) daFuq("Line '$line' is ${line.length} chars, but should be $width")
                        rec.append(line)
                    }
                }
                ParseMode.MUNDANE   -> {
                    if (line.isBlank()) {
                        if (mund.isNotEmpty()) {
                            schematic[name] = Room(name,
                                                   width,
                                                   rec.toString(),
                                                   mund.toString())
                            name = '\n'
                            width = -1
                            mode = ParseMode.SCAN
                        }
                    } else {
                        if (line.length != width) daFuq("Line '$line' is ${line.length} chars, but should be $width")
                        mund.append(line)
                    }
                }
            }
        }
        if (name != '\n') {
            schematic[name] = Room(name,
                                   width,
                                   rec.toString(),
                                   mund.toString())
        }
        validate(schematic)
        return schematic
    }

    private fun validate(schematic: Schematic) {
        val aRoom = schematic.values.first()
        schematic.values.forEach { r ->
            // every root must be the same size
            if (r.width != aRoom.width)
                daFuq("All rooms must have width ${aRoom.width}, but Room '${r.name}' is ${r.width} wide?!")
            if (r.height != aRoom.height)
                daFuq("All rooms must have height ${aRoom.height}, but Room '${r.name}' is ${r.height} tall?!")

            // every room must have a door at the midpoint of every wall
            fun ensurePathAt(row: Int, col: Int) {
                if (r.mundane[row * r.width + col] != '.')
                    daFuq("Room '${r.name}' doesn't have a door at row $row col $col?!")
            }

            val mid = r.width / 2
            ensurePathAt(0, mid)
            ensurePathAt(mid, 0)
            ensurePathAt(r.height - 1, mid)
            ensurePathAt(mid, r.width - 1)
        }
    }

    fun solveA(schematic: Schematic, expansionCount: Int = 8): Long {
        val T = schematic[START_ROOM]!!
        var right = T.width.toLong()
        repeat(expansionCount + 1) { right *= T.width.toLong() }
        right -= 1 // zero indexing
        println("expanded $expansionCount times to $right")
        val g = collapseWorkshop(schematic, expansionCount)
//        println(graphviz(g, right))
//        println(graphviz(reduceToBorderGraph(right + 1, g), right))
        val station = g.nodes().filter { it.col == 0L }
        println("station: $station")
        val receiving = g.nodes().filter { it.col == right }
        println("receiving: $receiving")
        var best = Long.MAX_VALUE
        for (start in station) {
            val paths = ShortestPathWeightsLong(g, start)
            for (r in receiving) {
                if (r !in paths) continue
                val len = paths[r]
                println("len $len from $start to $r")
                if (len < best) best = len
            }
        }
        return best
    }

    fun graphviz(g: UndiGraph<Pt, Long>, right: Long) = StringWriter().use { sw ->
        fun name(p: Pt) = "_${p.row}_${p.col}"
        PrintWriter(sw).use { out ->
            out.println("graph {")
            g.nodes().forEach { u ->
                val n = name(u)
                var attrs = ""
                if (u.col == 0L) attrs += " style=filled fillcolor=pink"
                if (u.col == right) attrs += " style=filled fillcolor=lime"
                out.println("$n [label=\"(${u.row}, ${u.col})\"$attrs]")
                g.adjacent(u).forEach { v ->
                    if (u.row < v.row || (u.row == v.row && u.col < v.col))
                        out.println("$n -- ${name(v)} [label=${g.weight(u, v)}]")
                }
            }
            out.println("}")
        }
        sw.toString()
    }
}

fun main() {
    UnfathomableWorkshop().solveAocd()
}
