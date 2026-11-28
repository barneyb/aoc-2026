package com.barneyb.aoc2026.intcode.io

import com.barneyb.aoc2026.intcode.vm.VM
import java.io.BufferedReader
import java.io.PrintStream

class IntegersIO : IO {
    override fun read(reader: BufferedReader) = VM.parse(reader)

    override fun write(writer: PrintStream, values: List<Long>) {
        writer.apply {
            // ten numbers per line
            values.forEachIndexed { i, it ->
                print("$it, ")
                if (i % 10 == 9) println()
            }
            if (values.size % 10 != 0) println()
        }
    }
}
