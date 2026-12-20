#!/bin/sh
# Every version and loader on its dedicated server, three at a time, each on its own port.
cd "$(dirname "$0")" || exit 1
port=25600
for v in 1.20.1 1.21.1 1.21.4 1.21.8 1.21.11 26.1.2 26.2 26.3 26.4.1; do
    for l in fabric neoforge forge; do
        [ "$v-$l" = 1.20.1-neoforge ] && continue
        port=$((port + 1))
        echo "$v $l --port $port"
    done
done | xargs -P "${1:-3}" -L 1 timeout 500 python3 -I server.py
