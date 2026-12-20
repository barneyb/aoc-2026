package com.barneyb.aoc2026

class DaFuq(msg: String) : IllegalStateException(msg) {
    constructor() : this("da fuq?!")
}

fun daFuq(msg: Any?): Nothing = throw DaFuq(msg.toString())
