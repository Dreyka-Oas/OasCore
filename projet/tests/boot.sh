#!/bin/sh
# Startup check of every Fabric version, three at a time, each on its own port.
cd "$(dirname "$0")" || exit 1
port=25630
for v in 1.20.1 1.21.1 1.21.4 1.21.8 1.21.11 26.1.2 26.2 26.3 26.4.1; do
    port=$((port + 1))
    echo "$v --port $port"
done | xargs -P "${1:-3}" -L 1 timeout 900 python3 -I boot.py
