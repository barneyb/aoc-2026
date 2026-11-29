#!/usr/bin/env bash
set -e

cd "$(dirname "$0")"
cd ..
./gradlew \
    :intcodec:standalone \
    :intcode:standalone
cd -
cp ../intcodec/build/bin/intcodec .
cp ../intcode/build/bin/intcode .
