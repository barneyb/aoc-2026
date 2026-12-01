#!/usr/bin/env bash
set -e

cd "$(dirname "$0")"

../intcodec inverse_captcha.ints ../bin/inverse_captcha.int

function test() {
    echo "$1" \
        | ../intcode --ascii ../bin/inverse_captcha.int \
        | grep -F "$2" \
        || (echo "Failure: expected '$2' for input '$1'"\
            ; echo "$1" \
                | ../intcode --ascii --dump ../bin/inverse_captcha.int\
            ; return 1)
}

test "1122" "A:  { 3, }"
test "1111" "A:  { 4, }"
test "1234" "A:  { 0, }"
test "91212129" $'A: \t' # "ANSI-C quote" so can use an escape

test "1212" "B:  { 6, }"
test "1221" "B:  { 0, }"
test "123425" "B:  { 4, }"
test "123123" "B:  { 12, }"
test "12131415" "B:  { 4, }"

test "52131415" "A:  { 5, }"
test "52151415" "B:  { 12, }"
