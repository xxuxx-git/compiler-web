# Git Bash / Linux。使用绝对路径，以便 Java 子进程在独立的任务目录中启动。
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
case "$(uname -s)" in
  MINGW*|MSYS*) ROOT="$(cygpath -m "$ROOT")"; sep=';'; platform=windows-x86_64 ;;
  *) sep=':'; platform=linux-x86_64 ;;
esac
lib="$ROOT/compiler-core/lib"
antlr="${ANTLR_JAR:-$lib/antlr4-runtime-4.13.2.jar}"
cpp="${LLVMJARS:+$LLVMJARS/javacpp}"
llvm="${LLVMJARS:+$LLVMJARS/llvm}"
cpp="${cpp:-$lib}/javacpp-1.5.7"
llvm="${llvm:-$lib}/llvm-13.0.1-1.5.7"
export COMPILER_CP="${COMPILER_CP:-$ROOT/compiler-core/build/classes$sep$antlr$sep$cpp.jar$sep$cpp-$platform.jar$sep$llvm.jar$sep$llvm-$platform.jar}"
export JAVA_BIN="${JAVA_BIN:-java}"
