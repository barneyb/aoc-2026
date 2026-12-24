package com.barneyb.aoc2026.day12

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader

private const val START_ROOM = 'T'

class UnfathomableWorkshop : Solver<Any, Any>() {

    typealias Schematic = Map<Char, Room>

    override fun solveInternal(ctx: Context) = ctx
        .parse(::parse)
        .solveA(::solveA)
//        .solveB(::solveB)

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

    fun solveA(schematic: Schematic, expansionCount: Int = 8) {
        val room = schematic['T']!!
    }

    fun solveA_brute(schematic: Schematic, expansionCount: Int = 8): Long {
        data class State(val room: Pt, val door: Door, val steps: Long)

        val w = Workshop(schematic)
        repeat(expansionCount) { w.expand() }
        var best = Long.MAX_VALUE
        starts@ for (row in 0..<w.height) {
            val queue = ArrayDeque<State>()
            val start = Pt(row, 0)
            queue += State(start, Door.LEFT, 0)
            while (queue.isNotEmpty()) {
                val (at, door, steps) = queue.removeFirst()
                fun enqueue(dist: Long, thru: Door) {
                    if (dist > 0)
                        queue += State(at.move(thru), thru.opposite, steps + dist + 1)
                }
                if (at.col == w.width) {
                    if (steps <= best) best = steps - 1
                    println("reach receiving from $start in $steps")
                    continue@starts
                }
                val room = w.roomAt(at)
                if (!when (door) {
                        Door.TOP    -> room.top
                        Door.RIGHT  -> room.right
                        Door.BOTTOM -> room.bottom
                        Door.LEFT   -> room.left
                    }
                ) continue
                when (door) {
                    Door.TOP    -> {
                        enqueue(room.topToBottom, Door.BOTTOM)
                        enqueue(room.topToRight, Door.RIGHT)
                        enqueue(room.leftToTop, Door.LEFT)
                    }
                    Door.RIGHT  -> {
                        enqueue(room.topToRight, Door.TOP)
                        enqueue(room.leftToRight, Door.LEFT)
                        enqueue(room.bottomToRight, Door.BOTTOM)
                    }
                    Door.BOTTOM -> {
                        enqueue(room.topToBottom, Door.TOP)
                        enqueue(room.leftToBottom, Door.LEFT)
                        enqueue(room.bottomToRight, Door.RIGHT)
                    }
                    Door.LEFT   -> {
                        enqueue(room.leftToTop, Door.TOP)
                        enqueue(room.leftToRight, Door.RIGHT)
                        enqueue(room.leftToBottom, Door.BOTTOM)
                    }
                }
            }
//            println("failed to reach receiving from $start")
        }
        return best
    }

    private fun roomStats(schematic: Schematic) {
        println("Rm  LR  LB  LT  TR  BR  TB")
        schematic.values
            .sortedBy { it.name }
            .sortedBy { it.name.lowercaseChar() }
            .forEach { room ->
                println(String.format(
                    "%2c  %2s  %2s  %2s  %2s  %2s  %2s  %4s",
                    room.name,
                    if (room.leftToRight < 0) '-' else room.leftToRight,
                    if (room.leftToBottom < 0) '-' else room.leftToBottom,
                    if (room.leftToTop < 0) '-' else room.leftToTop,
                    if (room.topToRight < 0) '-' else room.topToRight,
                    if (room.bottomToRight < 0) '-' else room.bottomToRight,
                    if (room.topToBottom < 0) '-' else room.topToBottom,
                    ((if (room.left) 8 else 0) + (if (room.top) 4 else 0) + (if (room.bottom) 2 else 0) + (if (room.right) 1 else 0)).toString(
                        2).padStart(4, '0')
                ))
            }
    }

//    fun solveB(model: Model) = model.length

}

fun main() {
    UnfathomableWorkshop().solveAocd()
}
