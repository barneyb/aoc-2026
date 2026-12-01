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
                | ../intcode --ascii ../bin/inverse_captcha.int\
            ; return 1)
}

test "1122" "A:  { 3, }"
test "1111" "A:  { 4, }"
test "1234" "A:  { 0, }"
test "91212129" $'A: \t' # "ANSI-C quote" so can use an escape
