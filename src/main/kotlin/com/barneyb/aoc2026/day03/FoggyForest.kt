package com.barneyb.aoc2026.day03

import com.barneyb.aoc2026.Solver
import com.barneyb.aoc2026.cmd.Context
import com.barneyb.aoc2026.daFuq
import java.io.BufferedReader

class FoggyForest : Solver<Any, Any>() {

    data class Tree(val x: Int, val y: Int)

    class Model(
        val height: Int,
        val width: Int,
        private val trees: Set<Int>,
    ) : Iterable<Tree> {
        companion object {
            fun from(reader: BufferedReader): Model {
                val trees = mutableSetOf<Int>()
                var line = reader.readLine()
                var y = 0
                val w = line.length
                do {
                    if (line.length != w)
                        daFuq("line $y is length ${line.length}, expected $w")
                    line.toCharArray().forEachIndexed { x, c ->
                        if (c == '#') trees += y * w + x
                    }
                    y += 1
                    line = reader.readLine()
                } while (line != null)
                return Model(y, w, trees)
            }
        }

        fun isTree(x: Int, y: Int): Boolean {
            if (x !in 0..<width) daFuq("$x is out of bounds for $width")
            if (y !in 0..<height) daFuq("$y is out of bounds for $height")
            return (y * width + x) in trees
        }

        override fun iterator(): Iterator<Tree> {
            return object : Iterator<Tree> {
                private val itr = trees.iterator()
                override fun next(): Tree {
                    val pos = itr.next()
                    return Tree(pos % width,
                                pos / width)
                }

                override fun hasNext() = itr.hasNext()
            }
        }
    }

    override fun solveInternal(ctx: Context) = ctx
        .parse { Model.from(it) }
        .solveA(::solveA)
//        .solveB(::solveB)

    fun solveA(model: Model): Int {
        var squares = 0
        for ((x, y) in model) {
            for (d in minOf(x, y) downTo 1)
                if (model.isTree(x, y - d) && model.isTree(x - d, y) && model.isTree(x - d, y - d)) {
//                    println("  square ($d) w/ ($x, ${y - d}), (${x - d}, $y), and (${x - d}, ${y - d})")
                    squares += 1
                }
        }
        return squares
    }

//    fun solveB(model: Model) = model.length

}

fun main() {
    FoggyForest().solveAocd()
}
