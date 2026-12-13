#!/usr/bin/env bash

set -e

if ! git diff --quiet; then
    echo "Working copy is dirty. Refusing to proceed."
    exit 1
fi

BRANCH="$(git branch --show-current)"
if [ "$BRANCH" = "master" ]; then
    echo "Already on master - you can't finish that?!"
    exit 1
fi

if ! git log --exit-code -E --grep '^[a-z]+!' --grep '^Revert' --grep '^WIP' HEAD ^master; then
    echo "There are temp commits (above). Refusing to proceed."
    exit 1
fi

./gradlew test
git checkout master
git merge --no-edit "$BRANCH"
git branch -d "$BRANCH"
./gradlew test
git push
