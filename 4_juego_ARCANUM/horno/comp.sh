#!/bin/bash
cd /orion/juego/horno; ISPC=/orion/dl/ispc/ispc-v1.28.2-linux/bin/ispc; LE=$(ls /usr/local/lib/python3.13/site-packages/embreex.libs/libembree4*.so.4)
for N in ${@:-horno}; do python3 /orion/juego/motor/pre.py $N.ispc /tmp/$N.p.ispc && cp -r inc /tmp/ && $ISPC /tmp/$N.p.ispc -o /tmp/$N.o --target=avx512skx-x16 -O3 --opt=fast-math --pic --wno-perf -I/tmp 2>&1 | grep -E "Error|error" -A3 | cut -c1-240 | head -30; [ -f /tmp/$N.o ] && gcc -shared -o lib$N.so /tmp/$N.o $LE -Wl,-rpath,$(dirname $LE) -lm && ls -la lib$N.so | cut -c20-80; rm -f /tmp/$N.o; done
