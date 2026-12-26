#!/bin/bash
set -e
pnpm typecheck
pnpm build
cd android
./gradlew assembleDebug
