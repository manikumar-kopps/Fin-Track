#!/usr/bin/env bash
# ====================================================================
# Expense Tracker – Data Structures & Algorithms Based Management System
# Build & Run Script
# ====================================================================

set -e

PORT=${1:-8080}
echo "======================================================================"
echo "  Building Expense Tracker – DSA Based Financial Management System"
echo "======================================================================"

mkdir -p bin

echo "Compiling Java source files..."
javac -d bin $(find src/main/java -name "*.java")

echo "Compilation successful!"
echo "Starting Application Server on port $PORT..."
java -cp bin com.expensetracker.Main "$PORT"
