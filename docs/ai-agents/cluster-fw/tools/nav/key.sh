#!/bin/bash
# usage: key.sh KEY [hold_s] [pause_s] — нажать и отпустить кнопку приборки на тестовом сервере 8766
KEY="$1"; H="${2:-0.15}"; P="${3:-0.6}"
curl -s -m 3 -X POST -H "Content-Type: application/json" -d "{\"key\": \"$KEY\", \"down\": true}" http://127.0.0.1:${STAND_PORT:-8765}/api/cmd >/dev/null
perl -e 'select(undef,undef,undef,'"$H"')'
curl -s -m 3 -X POST -H "Content-Type: application/json" -d "{\"key\": \"$KEY\", \"down\": false}" http://127.0.0.1:${STAND_PORT:-8765}/api/cmd >/dev/null
perl -e 'select(undef,undef,undef,'"$P"')'
