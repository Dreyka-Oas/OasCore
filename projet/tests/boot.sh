#!/bin/sh
# Startup check of every Fabric version, on the newest loader then on the oldest accepted, three at a time, each on its
# own port.
cd "$(dirname "$0")" || exit 1
port=25630
for v in 1.20.1 1.21.1 1.21.4 1.21.8 1.21.11 26.1.2 26.2 26.3 26.4.1; do
    port=$((port + 2))
    echo "$v --port $port"
    echo "$v --port $((port + 1)) --oldest"
done | xargs -P "${1:-3}" -L 1 timeout 900 python3 -I boot.py
