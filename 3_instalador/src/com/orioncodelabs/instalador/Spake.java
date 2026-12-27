package com.orioncodelabs.instalador;

import java.math.BigInteger;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;

/** Acuerdo de clave con el codigo de seis numeros (SPAKE2 sobre edwards25519): los dos lados prueban que saben el codigo sin mandarlo. */
final class Spake {
    private static final BigInteger P = BigInteger.ONE.shiftLeft(255).subtract(BigInteger.valueOf(19)), L = BigInteger.ONE.shiftLeft(252).add(new BigInteger("27742317777372353535851937790883648493")), DOS = BigInteger.valueOf(2);
    private static final BigInteger D = BigInteger.valueOf(-121665).multiply(BigInteger.valueOf(121666).modInverse(P)).mod(P), RAIZ = DOS.modPow(P.subtract(BigInteger.ONE).shiftRight(2), P);
    private static final BigInteger[] B = punto(hex("5866666666666666666666666666666666666666666666666666666666666666")), M = punto(hex("5ada7e4bf6ddd9adb6626d32131c6b5c51a1e347a3478f53cfcf441b88eed12e")), N = punto(hex("10e3df0ae37d8e7a99b5fe74b44672103dbddcbd06af680d71329a11693bc778"));
    private final BigInteger x, w; private final byte[] clave, yo, otro; final byte[] mensaje; private final boolean soyA;

    Spake(boolean alice, byte[] miNombre, byte[] suNombre, byte[] secreto) throws Exception {
        soyA = alice; yo = miNombre; otro = suNombre; byte[] r = new byte[64]; new SecureRandom().nextBytes(r); x = num(r).mod(L).shiftLeft(3);
        clave = MessageDigest.getInstance("SHA-512").digest(secreto); BigInteger k = num(clave).mod(L), o = L; for (int i = 0; i < 3; i++) { if (k.testBit(i)) k = k.add(o); o = o.shiftLeft(1); } w = k;   // multiplo de ocho
        mensaje = bytes(suma(por(B, x), por(alice ? M : N, w)));
    }
    /** clave comun de 64 bytes, o null si el mensaje del otro no es un punto valido */
    byte[] acuerda(byte[] suyo) throws Exception {
        BigInteger[] q = punto(suyo); if (q == null) return null; byte[] z = bytes(por(suma(q, menos(por(soyA ? N : M, w))), x)); MessageDigest h = MessageDigest.getInstance("SHA-512");
        for (byte[] b : soyA ? new byte[][]{yo, otro, mensaje, suyo, z, clave} : new byte[][]{otro, yo, suyo, mensaje, z, clave}) { byte[] l = new byte[8]; for (int i = 0; i < 8; i++) l[i] = (byte) ((long) b.length >> 8 * i); h.update(l); h.update(b); } return h.digest();
    }
    // ---- la curva, en coordenadas extendidas (X, Y, Z, T) ----
    private static BigInteger m(BigInteger a, BigInteger b) { return a.multiply(b).mod(P); }
    private static BigInteger[] suma(BigInteger[] p, BigInteger[] q) {
        BigInteger a = m(p[1].subtract(p[0]), q[1].subtract(q[0])), b = m(p[1].add(p[0]), q[1].add(q[0])), c = m(m(p[3], q[3]), D.shiftLeft(1)), d = m(p[2], q[2]).shiftLeft(1), e = b.subtract(a), f = d.subtract(c), g = d.add(c), h = b.add(a); return new BigInteger[]{m(e, f), m(g, h), m(f, g), m(e, h)};
    }
    private static BigInteger[] menos(BigInteger[] p) { return new BigInteger[]{P.subtract(p[0]).mod(P), p[1], p[2], P.subtract(p[3]).mod(P)}; }
    private static BigInteger[] por(BigInteger[] p, BigInteger k) { BigInteger[] r = {BigInteger.ZERO, BigInteger.ONE, BigInteger.ONE, BigInteger.ZERO}; for (int i = k.bitLength() - 1; i >= 0; i--) { r = suma(r, r); BigInteger[] s = suma(r, p); if (k.testBit(i)) r = s; } return r; }
    private static byte[] bytes(BigInteger[] p) { BigInteger z = p[2].modInverse(P), a = m(p[0], z), b = m(p[1], z); byte[] o = Llave.alReves(b, 32); if (a.testBit(0)) o[31] |= (byte) 0x80; return o; }
    private static BigInteger[] punto(byte[] b) {
        if (b == null || b.length != 32) return null; byte[] c = b.clone(); boolean s = (c[31] & 0x80) != 0; c[31] &= 0x7f; BigInteger y = num(c), y2 = m(y, y), u = y2.subtract(BigInteger.ONE).mod(P), v = D.multiply(y2).add(BigInteger.ONE).mod(P), t = m(u, v.modInverse(P)), r = t.modPow(P.add(BigInteger.valueOf(3)).shiftRight(3), P);
        if (!m(r, r).equals(t)) r = m(r, RAIZ); if (!m(r, r).equals(t)) return null; if (r.testBit(0) != s) r = P.subtract(r).mod(P); return new BigInteger[]{r, y.mod(P), BigInteger.ONE, m(r, y)};
    }
    private static BigInteger num(byte[] le) { byte[] a = new byte[le.length]; for (int i = 0; i < a.length; i++) a[i] = le[a.length - 1 - i]; return new BigInteger(1, a); }
    static byte[] hex(String s) { byte[] b = new byte[s.length() / 2]; for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16); return b; }
    /** prueba interna: los dos lados llegan a la misma clave solo si el codigo coincide */
    static boolean anda() throws Exception { byte[] a = "uno".getBytes(), b = "dos".getBytes(); Spake p = new Spake(true, a, b, "482915".getBytes()), q = new Spake(false, b, a, "482915".getBytes()), m = new Spake(false, b, a, "482916".getBytes()); return Arrays.equals(p.acuerda(q.mensaje), q.acuerda(p.mensaje)) && !Arrays.equals(p.acuerda(m.mensaje), m.acuerda(p.mensaje)); }
}
