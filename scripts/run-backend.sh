#!/usr/bin/env bash
# 本地启动后端（热重载）。需先执行 scripts/build-core.sh 编译 Java 核心。
set -euo pipefail
cd "$(dirname "$0")/.."
source scripts/dev-env.sh
cd backend
python_bin=.venv/bin/python
if [[ -f .venv/Scripts/python.exe ]]; then python_bin=.venv/Scripts/python.exe; fi
exec "$python_bin" -m uvicorn app.main:app --reload --host 127.0.0.1 --port 8000
