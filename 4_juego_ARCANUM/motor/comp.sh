#!/bin/bash
cd /orion/juego/motor; ISPC=/orion/dl/ispc/ispc-v1.28.2-linux/bin/ispc; N=${1:-nucleo}
python3 pre.py $N.ispc /tmp/$N.p.ispc && $ISPC /tmp/$N.p.ispc -o /tmp/$N.o --target=avx512skx-x16 -O3 --opt=fast-math --pic --wno-perf 2>&1 | grep -E "Error" -A2 | cut -c1-200 | head -${2:-30}; [ -f /tmp/$N.o ] && gcc -shared -o $N.so /tmp/$N.o -lm && ls -la $N.so | cut -c20-80; rm -f /tmp/$N.o
