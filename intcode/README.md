# Intcode

Intcode is a Turing complete joke language created for Advent of Code 2019. Across
days [2](https://adventofcode.com/2019/day/2), [5](https://adventofcode.com/2019/day/5), [7](https://adventofcode.com/2019/day/7),
and [9](https://adventofcode.com/2019/day/9), the problems had you build a virtual machine for it, and then running
provided programs to get your answers.

This module houses a working interpreter, which you build via Gradle w/ Java 21:

```
% ../gradlew standalone
% ./build/bin/intcode -h
```

There are two sample programs, the requisite `hello_world.int` of course, and `factorial.int` which reads a non-negative
integer from STDIN and ... wait for it ... prints its factorial. Note that `10` is a single integer, not two characters.

```
% ./build/bin/intcode hello_world.int
72, 101, 108, 108, 111, 44, 32, 119, 111, 114,
108, 100, 33, 10,

% echo 5 | ./build/bin/intcode factorial.int
120,

% echo 10 | ./build/bin/intcode factorial.int
3628800,
```

By default, the interpreter treats STDIN and STDOUT as streams of integers, just like a program. This _is_
Intcode after all. But that's not always convenient, so `--ascii` is available:

* STDIN will be converted to the corresponding ASCII codes with an extra `-1` (for `EOF`) at the end, and
* STDOUT will be converted to the corresponding ASCII character.

In both cases, only tab (`9`), newline (`10`), carriage return (`13`), and space (`32`) through tilde (`126`) are
supported. Any other _input character_ raise an exception. Any other _output code_ will be stringified and printed
within braces. Note that '5' is ASCII code `53`, and `53!` _far_ exceeds the capacity of a 64-bit integer.

```
% ./build/bin/intcode --ascii hello_world.int
Hello, world!

% echo 5 | ./build/bin/intcode --ascii factorial.int
 { -5270900413883744256, }

% echo '\t' | ./build/bin/intcode --ascii factorial.int
 { 362880, }
```

There's no way to control input and output separately - it's either all integers or all character data. Nor is there any
way to deal with binary data.

### Humorous Anecdote

Understanding what layer of abstraction you're operating at is important. Here's the output from an example Intcode
program I found on the web, which claimed to count from one to ten:

```
1, 32, 2, 32, 3, 32, 4, 32, 5, 32,
6, 32, 7, 32, 8, 32, 9, 32, 10, 32,
```

The claim isn't _wrong_, but they put a 32 between each number; that's the ASCII code for space. The integers, however,
were output literally. Running with `--ascii` the output's even less sensical:

```
 { 1, }   { 2, }   { 3, }   { 4, }   { 5, }   { 6, }   { 7, }   { 8, }
 %
```

Nine and ten _are_ present, they just happen to be tab and newline. Since they're on the "interpret literally" list,
while the other control characters are not, they disappear into the whitespaces. That final `32` means the output ended
without a newline, as indicated by the `%` (after the space after the newline). The first line has a leading space due
to the braces surrounding the `1`.

Computers are tricky!

## Extensions

Intcode programs are basically impossible to read (by design). This interpreter supports two extensions when reaading
`.int` files: comments and delimiters. Well-commented and -formatted programs are still difficult to follow, but it
makes it a lot better.

1. Line comments start with either `//` or `#`, and extend to the end of the line, but do not include the trailing
   newline.
1. Integers may be separated by any number of commas and/or whitespaces.

All five programs below are exactly equivalent:

* `104,99999,99`
* `104, 99999, 99`
* `104 99999 99`
* `  , , 104   ,,,, 99999  ,,,,  99  ,   `

```
// OUT
104, 99999
// HALT
99
```

Both `hello_world.int` and `factorial.int` leverage these extensions, and with some conventions for labels, are nearly
readable! Of course, they're no longer valid Intcode programs, and won't run on any interpreter without these
extensions. :/ Perhaps you'd care for [an assembler](../intcodec/README.md), to get the best of both worlds?

## Limitations

Nominally, Intcode supports arbitrary signed integers. It also equates the language's value space to the machine's
address space, excepting that addresses must be non-negative. The Advent of Code puzzles require values larger than
32-bits can hold, but did not exceed the limit of 64-bit values. The puzzles require heap space, but fit in (the
non-negative half of) a 32-bit address space.

This implementation carries both these limitations:

1. values must fit in a 64-bit signed integer, and
1. addresses must be non-negative 32-bit integers.

It's likely that filling a 32-bit address space will run your hardware out of memory: each addressable memory slot is a
64-bit value, so there's 16 gigabytes of storage available to a program, not counting the interpreter itself, your OS,
and whatever other programs are running. You'll also need to configure the JVM's heap limitations to get even close. 

Trying to address memory outside the 32-bit range will raise an exception. Values, on the other hand, overflow (or
underflow) at the 64-bit boundary.
