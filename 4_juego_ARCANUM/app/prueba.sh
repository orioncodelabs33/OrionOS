#!/bin/bash
cd /orion/juego/app; LIBGL_ALWAYS_SOFTWARE=1 java -cp ../pc/bin "$@" 2>&1 | grep -v Picked | head -${LIN:-20}; python3 -c "
import cv2,os
if os.path.exists('/tmp/f.ppm'): cv2.imwrite('/tmp/f.jpg',cv2.imread('/tmp/f.ppm'),[1,90])"
