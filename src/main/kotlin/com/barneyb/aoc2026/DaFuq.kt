package com.barneyb.aoc2026

class DaFuq(msg: String) : IllegalStateException(msg)

fun daFuq(msg: Any?): Nothing = throw DaFuq(msg.toString())
