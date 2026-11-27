package com.barneyb.aoc2026.intcode.io

import java.io.BufferedReader
import java.io.PrintStream

interface IO {
    fun read(reader: BufferedReader): List<Long>
    fun write(writer: PrintStream, values: List<Long>)
}
