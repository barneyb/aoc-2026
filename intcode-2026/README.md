# Intcode 2026

Here's hoping to write some AoC solutions in Intcode. Terrible idea? Yes! First, install [
`intcode`](../intcode/README.md) (and [`intcodec`](../intcodec/README.md)) via the script. You'll need Java 21 on your
`$PATH`:

```
% ./install.sh
```

Confirm all is well by showing each command's help:

```
% ./intcodec -h
% ./intcode -h
```

With the `intcode` VM available, [Sensor Boost](https://adventofcode.com/2019/day/9) can be solved directly. Save your
input in `BOOST.int`, and simply run it with the designated inputs for each part:

```
% echo 1 | ./intcode BOOST.int
3456789012,
% echo 2 | ./intcode BOOST.int
76543,
```

The first day (i.e, [1202 Program Alarm](https://adventofcode.com/2019/day/2)) required patching the code before running
the program. I will assume that is trivially accomplished with your favorite text editor. You can use `--dump` to view
arbitrary values in the program space after execution. Dumps to go to STDERR, not STDOUT; you're welcome.

This is merely _running_ Intcode, however. The goal is to _solve_ with Intcode...

# Hello, World!

The normal "gimme" of [Not Quite Lisp](https://adventofcode.com/2015/day/1) is _far_ too difficult with Intcode, so a
proper `Hello, world!` first. Don't forget the `--ascii` (unless you enjoy reading the raw codes).

```
% ./intcodec src/hello_world.ints bin/hello_world.int
% ./intcode --ascii bin/hello_world.int
Hello, world!
```

I have found other Intcode implementations of `Hello, world!` on the interwebs. You can decide whether this is a good
one or not.

The assembled Intcode program, wrapped for "readability":

```
109,12,204,0,109,1,1205,0,2,104,10,99,
72,101,108,108,111,44,32,119,111,114,108,100,33,0
```

# Not Quite Lisp?

Fine. It's not a gimme, but it's not out of reach either. Save your input in `not_quite_lisp.input.txt`, assemble, and
run. Don't miss the `--ascii` in there.

```
% ./intcodec src/not_quite_lisp.ints bin/not_quite_lisp.int
% ./intcode --ascii bin/not_quite_lisp.int < not_quite_lisp.input.txt
 { 321, 1234, }
```

Because it's in ASCII mode, if one of your answers is valid ASCII code, you'll get the character, not a brace-wrapped
int. For the input below, the answers are `36` (ASCII `$`) and `43` (ASCII `+`):

```
%  echo '()()()()()()()()()()()()()()()()()()()()())(((((((((((((((((((((((((((((((((((((' \
   | ./intcode --ascii bin/not_quite_lisp.int
$+
```

The assembled Intcode program, wrapped for "readability":

```
3,77,1008,77,10,78,1005,78,69,1007,77,0,78,1005,78,69,1001,76,1,76,
1008,77,40,81,1005,81,37,1008,77,41,81,1005,81,44,1106,0,0,1001,79,1,79,
1106,0,48,1001,79,-1,79,1007,79,0,81,1006,81,0,1007,80,1,81,1006,81,0,
1,80,76,80,1106,0,0,4,79,4,80,104,10,99
```
