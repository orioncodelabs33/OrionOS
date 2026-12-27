#!/bin/bash
# todo.sh lista... : hornea las arenas pedidas, una atras de otra
cd /orion/juego/horno; for n in $@; do python3 horno2.py $n 2>&1 | grep -v "Warning\|^  " | tail -1; done
