#!/usr/bin/env bash
# 首次构建前先运行 bash scripts/fetch-deps.sh，或设置 ANTLR_JAR 和 LLVMJARS。
set -euo pipefail
cd "$(dirname "$0")/.."

source scripts/dev-env.sh
JAVAC="${JAVAC:-javac}"

mkdir -p compiler-core/build/classes
"$JAVAC" -encoding UTF-8 -nowarn -d compiler-core/build/classes -cp "$COMPILER_CP" compiler-core/src/antlr/*.java
echo "编译完成: compiler-core/build/classes"
