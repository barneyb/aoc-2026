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
AB:  { 321, 1234, }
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
3,85,1008,85,10,86,1005,86,69,1007,85,0,86,1005,86,69,1001,84,1,84,
1008,85,40,89,1005,89,37,1008,85,41,89,1005,89,44,1106,0,0,1001,87,1,87,
1106,0,48,1001,87,-1,87,1007,87,0,89,1006,89,0,1007,88,1,89,1006,89,0,
1,88,84,88,1106,0,0,104,65,104,66,104,58,104,32,4,87,4,88,104,10,99
```

# Inverse Captcha!

Also solved, in `src/inverse_captcha.ints`! I piped directly from `aocd` below:

```
% ./intcodec src/inverse_captcha.ints bin/inverse_captcha.int
% aocd 2017 1 | ./intcode --ascii bin/inverse_captcha.int
A:  { 1098, }
B:  { 1234, }
```

The assembled Intcode program:

```
3,173,1008,173,10,172,1005,172,27,1007,173,0,172,1005,172,27,1001,173,-48,176,
1001,19,1,19,1106,0,0,1001,19,-1,55,1101,176,0,54,1106,0,53,1001,54,0,55,
1001,54,1,54,8,54,19,172,1005,172,71,8,0,0,172,1006,172,38,1001,54,0,65,
1,65,171,171,1106,0,38,104,65,104,58,104,32,4,171,104,10,1101,176,0,175,
1101,176,0,174,1001,175,2,175,1001,174,1,174,7,175,19,172,1005,172,89,
1101,0,0,171,1101,176,0,135,1001,174,0,136,1106,0,134,1001,135,1,135,
1001,136,1,136,8,136,19,172,1005,172,160,8,0,0,172,1006,172,119,1001,135,0,146,
1,146,171,171,1001,135,0,154,1,154,171,171,1106,0,119,104,66,104,58,104,32,
4,171,104,10,99
```
