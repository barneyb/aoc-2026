# Intcodec

Intcode is a Turing complete joke language created for Advent of Code 2019. It's deliberately nutso. If you want to
_run_ a program, you need [an interpreter](../intcode/README.md). If you want to _write_ a program, you're in luck -
this module houses an assembler to help us humans. It may eventually house a compiler. We'll see.

To build, you need Gradle w/ Java 21:

```
% ../gradlew standalone
% ./build/bin/intcodec -h
```

There is one example program, naturally the requisite `hello_world.ints`.

```
% ./build/bin/intcodes hello_world.ints
```

## Opcodes

Intcode supports 10 opcodes, each of which combines with zero to three parameters for form an instruction. Each opcode
and parameter is a separate integer, and thus occupies an address. This makes labeling a little fussy, but "ISA" first.

### `ADD` (`01`)

Takes three parameters: two operands and a destination. The values of the operands are added and the result written
to the destination.

### `MUL` (`02`)

Takes three parameters: two operands and a destination. The values of the operands are multiplied and the result
written to the destination.

### `IN` (`03`)

Takes one parameter: a destination. The next integer on STDIN is written to the destination.

### `OUT` (`04`)

Takes one parameter: an operand. The value of the operand is sent to STDOUT.

### `JNZ` (`05`)

Takes two parameters: two operands. If the value of the first operand is not zero, set the instruction pointer to the
value of the second operand.

### `JZ` (`06`)

Takes two parameters: two operands. If the value of the first operand is zero, set the instruction pointer to the
value of the second operand.

### `LT` (`07`)

Takes three parameters: two operands and a destination. If the value of the first operand is less than the value of the
second, write a `1` to the destination, otherwise write a `0` to the destination.

### `EQ` (`08`)

Takes three parameters: two operands and a destination. If the value of the first operand is equal to the value of the
second, write a `1` to the destination, otherwise write a `0` to the destination.

### `RB` (`09`)

Takes one parameter: an operand. Adds the value of the operand to the current relative base.

### `HLT` (`99`)

Takes zero parameters. Terminates execution.

## Parameter Modes

There are three parameter modes: position mode (`0`), immediate mode (`1`), and relative mode (`2`). Operands can use
any of the three. Destinations can only use position and relative modes.

Note that parameter modes are a property of the _opcode_, not a property of the _parameter_. When a "parameter" address
is written, the opcode's mode for handling that parameter is not changed. Conversely, when an opcode is overwritten, it
may change the modes the new opcode reads parameters with.

### Position (`0`, no prefix)

Unprefixed. The value of the parameter is treated as an _absolute_ memory address. Can be read from or written to.

### Immediate (`1`, prefix `#`)

The value of the parameter is treated literally. Can only be read.

### Relative (`2`, prefix `%`)

The value of the parameter is treated as a memory address _relative to the current relative base_. Can be read from or
written to. If the relative base is zero, equivalent to position mode (`0`).

## Syntax

Assembly must be printable ASCII only. No codepoints beyond 127, even in comments. No control characters except tab
(`9`), newline (`10`), and carriage return (`13`). Other "normal" assembly conventions apply:

* Whitespace delimits tokens.
* Runs of spaces and/or tabs are treated as a single space.
    * Indentation is ignored.
    * Blank lines are ignored.
* Line comments start with `;` and extend to the end of the line, but do not include the trailing newline.
* Labels start with a letter or underscore, may also contain digits, and are terminated with a `:`.

A few departures from normal assembly:

* To get the address of a label, use an `@`. Assembly languages usually lets you place a bare label anywhere an address
  is needed. Since Intcode mixes the address space and the value space, it creates an ambiguity in the lexer if label
  dereferences aren't prefixed.
* Commas are optional noise, accepted (and ignored) anywhere.
* There is no support for macros, declarations, or sections.

The intcode machine has two registers (the instruction pointer and the relative base), but they cannot be referred to by
programs, only overwritten with a new value. The entire address space, on the other hand, is directly accessible. Labels
dereferences appear where you'd expect register names to.

Parameters may either be literals or label dereferences, optionally with a mode prefix. A label is substituted with the
address it labels (not the value at that address), and a mode prefix goes before the `@`.

Literals come in two forms:

1. a decimal integer (e.g., `42`), optionally with "garbage" underscores (e.g., `1_234_567`).
1. a single-quoted character (e.g., `'e'`), equivalent to its ASCII code.
1. a double-quoted string (e.g., `"hi"`), equivalent to a series of individual characters, plus a trailing `NUL` / `0`.

No escapes - write the codes yourself.
