package com.barneyb.aoc2026.intcode

data class UnsupportedCharacter(val code: Long) : IllegalStateException("Code $code is not a supported ASCII character code.") {
}
