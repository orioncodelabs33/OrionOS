#!/bin/bash
# celu.sh segundos : el juego real en la PC + dos celulares de Chrome; estados del jugador 1 al final
cd /orion/juego/app; pkill -f "pc.Banco red" ; sleep .5; rm -f /tmp/pedido /tmp/orden; (LIBGL_ALWAYS_SOFTWARE=1 java -cp ../pc/bin pc.Banco red ${1:-70} > /tmp/red.txt 2>&1 &); for i in $(seq 40); do grep -q listo /tmp/red.txt && break; sleep .25; done; timeout 95 python3 ${2:-prueba_mando.py} | tee /tmp/celu.txt; grep ESTADOS /tmp/red.txt | cut -c1-260 > /tmp/est.txt; paste -d'\n' <(grep '\^' /tmp/celu.txt) /tmp/est.txt; pkill -f "pc.Banco red"
