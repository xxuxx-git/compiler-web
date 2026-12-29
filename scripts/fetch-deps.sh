#!/usr/bin/env bash
# 只下载当前平台的运行库。可用 MAVEN_REPO 指定 Maven Central 镜像。
set -euo pipefail
cd "$(dirname "$0")/.."
case "$(uname -s)-$(uname -m)" in
  MINGW*-x86_64|MSYS*-x86_64) platform=windows-x86_64 ;;
  Linux-x86_64) platform=linux-x86_64 ;;
  *) echo "自动下载仅支持 Windows Git Bash 和 Linux x86_64" >&2; exit 1 ;;
esac
repo="${MAVEN_REPO:-https://repo.maven.apache.org/maven2}"
mkdir -p compiler-core/lib
fetch_jar() {
  local path="$1" dest="compiler-core/lib/${1##*/}"
  if [[ ! -s "$dest" ]]; then
    curl -fSL --retry 3 -o "$dest.part" "$repo/$path"
    mv "$dest.part" "$dest"
  fi
}
fetch_jar org/antlr/antlr4-runtime/4.13.2/antlr4-runtime-4.13.2.jar
for suffix in "" "-$platform"; do
  fetch_jar "org/bytedeco/javacpp/1.5.7/javacpp-1.5.7$suffix.jar"
  fetch_jar "org/bytedeco/llvm/13.0.1-1.5.7/llvm-13.0.1-1.5.7$suffix.jar"
done
