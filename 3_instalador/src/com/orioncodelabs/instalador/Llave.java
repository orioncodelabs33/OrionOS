package com.orioncodelabs.instalador;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.KeyFactory;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.SecureRandom;
import java.security.Signature;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.RSAPublicKeySpec;
import javax.crypto.Cipher;

/** La identidad de este celular frente a la tele. Se crea una sola vez y nunca sale del equipo. */
final class Llave {
    final PrivateKey priv; final RSAPublicKey pub; final X509Certificate cert;
    private Llave(PrivateKey p, RSAPublicKey u, X509Certificate c) { priv = p; pub = u; cert = c; }

    static Llave nueva() throws Exception { KeyPairGenerator g = KeyPairGenerator.getInstance("RSA"); g.initialize(2048, new SecureRandom()); return de(g.generateKeyPair().getPrivate().getEncoded()); }
    static Llave de(byte[] pkcs8) throws Exception {
        KeyFactory f = KeyFactory.getInstance("RSA"); PrivateKey p = f.generatePrivate(new PKCS8EncodedKeySpec(pkcs8)); int[] i = {0}; abre(pkcs8, i, 0x30); entero(pkcs8, i); salta(pkcs8, i); abre(pkcs8, i, 0x04); abre(pkcs8, i, 0x30); entero(pkcs8, i); BigInteger n = entero(pkcs8, i), e = entero(pkcs8, i);
        RSAPublicKey u = (RSAPublicKey) f.generatePublic(new RSAPublicKeySpec(n, e)); return new Llave(p, u, certificado(p, u));
    }
    // el modulo se lee del propio archivo de la llave: segun la version de Android, la clase que lo entrega cambia
    private static int largo(byte[] d, int[] i) { int l = d[i[0]++] & 255; if (l < 128) return l; int k = l & 127; l = 0; while (k-- > 0) l = l << 8 | d[i[0]++] & 255; return l; }
    private static int abre(byte[] d, int[] i, int t) { if ((d[i[0]++] & 255) != t) throw new IllegalArgumentException("la llave guardada no se entiende"); return largo(d, i); }
    private static void salta(byte[] d, int[] i) { i[0]++; int l = largo(d, i); i[0] += l; }
    private static BigInteger entero(byte[] d, int[] i) { int l = abre(d, i, 0x02); BigInteger v = new BigInteger(java.util.Arrays.copyOfRange(d, i[0], i[0] + l)); i[0] += l; return v; }
    byte[] guarda() { return priv.getEncoded(); }

    // ---- firma del desafio (la tele manda 20 bytes al azar) ----
    private static final byte[] PRE = {0x30, 0x21, 0x30, 0x09, 0x06, 0x05, 0x2b, 0x0e, 0x03, 0x02, 0x1a, 0x05, 0x00, 0x04, 0x14};
    byte[] firma(byte[] token) throws Exception {
        byte[] b = new byte[256]; java.util.Arrays.fill(b, (byte) 0xff); b[0] = 0; b[1] = 1; int i = 256 - PRE.length - token.length; b[i - 1] = 0;
        System.arraycopy(PRE, 0, b, i, PRE.length); System.arraycopy(token, 0, b, i + PRE.length, token.length);
        Cipher c = Cipher.getInstance("RSA/ECB/NoPadding"); c.init(Cipher.ENCRYPT_MODE, priv); return c.doFinal(b);
    }
    // ---- llave publica en el formato de Android ----
    byte[] publica(String nombre) {
        BigInteger n = pub.getModulus(), r32 = BigInteger.ONE.shiftLeft(32), rr = BigInteger.ONE.shiftLeft(4096).mod(n); ByteBuffer b = ByteBuffer.allocate(524).order(ByteOrder.LITTLE_ENDIAN);
        b.putInt(64); b.putInt(r32.subtract(n.mod(r32).modInverse(r32)).intValue()); b.put(alReves(n, 256)); b.put(alReves(rr, 256)); b.putInt(pub.getPublicExponent().intValue());
        try { return (base64(b.array()) + " " + nombre + "\0").getBytes("UTF-8"); } catch (Exception e) { throw new RuntimeException(e); }
    }
    static byte[] alReves(BigInteger v, int l) { byte[] a = v.toByteArray(), o = new byte[l]; for (int i = 0; i < l && i < a.length; i++) o[i] = a[a.length - 1 - i]; return o; }
    private static final String B64 = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/";
    static String base64(byte[] d) {
        StringBuilder s = new StringBuilder(); for (int i = 0; i < d.length; i += 3) { int v = (d[i] & 255) << 16 | (i + 1 < d.length ? (d[i + 1] & 255) << 8 : 0) | (i + 2 < d.length ? d[i + 2] & 255 : 0); s.append(B64.charAt(v >> 18 & 63)).append(B64.charAt(v >> 12 & 63)).append(i + 1 < d.length ? B64.charAt(v >> 6 & 63) : '=').append(i + 2 < d.length ? B64.charAt(v & 63) : '='); } return s.toString();
    }
    // ---- certificado propio: lo minimo que pide la conexion cifrada ----
    private static byte[] der(int t, byte[]... p) {
        ByteArrayOutputStream c = new ByteArrayOutputStream(); for (byte[] x : p) c.write(x, 0, x.length); byte[] d = c.toByteArray(); ByteArrayOutputStream o = new ByteArrayOutputStream(); o.write(t);
        if (d.length < 128) o.write(d.length); else if (d.length < 256) { o.write(0x81); o.write(d.length); } else { o.write(0x82); o.write(d.length >> 8); o.write(d.length & 255); } o.write(d, 0, d.length); return o.toByteArray();
    }
    private static X509Certificate certificado(PrivateKey p, RSAPublicKey u) throws Exception {
        byte[] alg = der(0x30, new byte[]{0x06, 0x09, 0x2a, (byte) 0x86, 0x48, (byte) 0x86, (byte) 0xf7, 0x0d, 0x01, 0x01, 0x0b, 0x05, 0x00});
        byte[] nom = der(0x30, der(0x31, der(0x30, new byte[]{0x06, 0x03, 0x55, 0x04, 0x03}, der(0x0c, "OrionOS Instalador".getBytes("UTF-8")))));
        byte[] fec = der(0x30, der(0x17, "200101000000Z".getBytes("US-ASCII")), der(0x17, "490101000000Z".getBytes("US-ASCII")));
        byte[] tbs = der(0x30, der(0xa0, der(0x02, new byte[]{2})), der(0x02, new BigInteger(1, java.util.Arrays.copyOf(java.security.MessageDigest.getInstance("SHA-256").digest(u.getEncoded()), 8)).toByteArray()), alg, nom, fec, nom, u.getEncoded());
        Signature s = Signature.getInstance("SHA256withRSA"); s.initSign(p); s.update(tbs); byte[] f = s.sign(), bits = new byte[f.length + 1]; System.arraycopy(f, 0, bits, 1, f.length);
        return (X509Certificate) CertificateFactory.getInstance("X.509").generateCertificate(new ByteArrayInputStream(der(0x30, tbs, alg, der(0x03, bits))));
    }
}
