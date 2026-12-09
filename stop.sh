#!/usr/bin/env bash
# ====================================================================
# FinTrack Server Stop Script
# ====================================================================

PORT=${1:-""}

echo "Stopping FinTrack application server..."

# 1. Kill by Java class name
pkill -f "com.expensetracker.Main" 2>/dev/null && echo "Stopped process by class name."

# 2. If a specific port was given or check default ports (8080, 8081)
if [ -n "$PORT" ]; then
  lsof -ti :"$PORT" | xargs kill -9 2>/dev/null && echo "Freed port $PORT."
else
  for p in 8080 8081; do
    PID=$(lsof -ti :"$p" 2>/dev/null || true)
    if [ -n "$PID" ]; then
      kill -9 $PID 2>/dev/null && echo "Freed port $p (PID $PID)."
    fi
  done
fi

echo "FinTrack server is stopped."
