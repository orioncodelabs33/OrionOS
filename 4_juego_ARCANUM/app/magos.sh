#!/bin/bash
# magos.sh n n n ... : arma de nuevo esos magos (malla, detalle medio, telas)
cd /orion/juego/app; python3 exporta_magos.py "$@" 2>&1 | grep -v "^$" | cut -c1-170 | tail -${LIN:-40}; L=$(for n in "$@"; do printf "m%02d " $n; done); SOLO=$(echo $L | tr ' ' ',') python3 lods.py | cut -c1-110 | tail -${LIN:-40}; python3 pieles.py $L | tail -${LIN:-40}
