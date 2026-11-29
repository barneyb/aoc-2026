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
39...96,
% echo 2 | ./intcode BOOST.int
79...92,
```

The first day (i.e, [1202 Program Alarm](https://adventofcode.com/2019/day/2)) required patching the code before running
the program. I will assume that is trivially accomplished with your favorite text editor. You can use `--dump` to view
arbitrary values in the program space after execution. Dumps to go to STDERR, not STDOUT; you're welcome.

This is merely _running_ Intcode, however. The goal is to _solve_ with Intcode...

# `Hello, World`

The normal "gimme" of [Not Quite Lisp](https://adventofcode.com/2015/day/1) is _far_ too difficult with Intcode, so a
proper `Hello, world!` first (don't forget the `--ascii`, unless you enjoy reading the raw codes):

```
% ./intcodec src/hello_world.ints bin/hello_world.int
% ./intcode --ascii bin/hello_world.int
Hello, world!
```

I have found other `Hello, world!` Intcode implementations on the interwebs. You can decide whether this is a good one
or not.
