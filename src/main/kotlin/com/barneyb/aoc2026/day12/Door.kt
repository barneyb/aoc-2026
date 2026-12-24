package com.barneyb.aoc2026.day12

enum class Door {
    TOP, RIGHT, BOTTOM, LEFT,
    ;

    val opposite
        get() = when (this) {
            TOP    -> BOTTOM
            RIGHT  -> LEFT
            BOTTOM -> TOP
            LEFT   -> RIGHT
        }
}
