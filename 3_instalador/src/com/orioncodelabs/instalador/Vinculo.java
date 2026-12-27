package com.orioncodelabs.instalador;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import javax.crypto.Cipher;
import javax.crypto.Mac;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import javax.net.ssl.KeyManager;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509ExtendedKeyManager;
import javax.net.ssl.X509TrustManager;

/** Vincula el celular con la tele usando el codigo de seis numeros que muestra "Vincular dispositivo con código". */
final class Vinculo {
    static final class CodigoMal extends IOException { CodigoMal() { super("el codigo no coincide"); } }
    private static SSLContext ctx(final Llave k) throws Exception {
        SSLContext c = SSLContext.getInstance("TLSv1.3", org.conscrypt.Conscrypt.newProvider());
        KeyManager km = new X509ExtendedKeyManager() {
            public String[] getClientAliases(String t, java.security.Principal[] i) { return new String[]{"k"}; } public String chooseClientAlias(String[] t, java.security.Principal[] i, Socket s) { return "k"; } public String chooseEngineClientAlias(String[] t, java.security.Principal[] i, javax.net.ssl.SSLEngine e) { return "k"; }
            public String[] getServerAliases(String t, java.security.Principal[] i) { return null; } public String chooseServerAlias(String t, java.security.Principal[] i, Socket s) { return null; }
            public X509Certificate[] getCertificateChain(String a) { return new X509Certificate[]{k.cert}; } public java.security.PrivateKey getPrivateKey(String a) { return k.priv; }
        };
        // la tele se presenta con un certificado suyo: lo que prueba quien es son los seis numeros, no una autoridad
        TrustManager tm = new X509TrustManager() { public void checkClientTrusted(X509Certificate[] c, String a) {} public void checkServerTrusted(X509Certificate[] c, String a) {} public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; } };
        c.init(new KeyManager[]{km}, new TrustManager[]{tm}, new SecureRandom()); return c;
    }
    static SSLSocket cifra(Socket s, String host, int port, Llave k) throws Exception { SSLSocket t = (SSLSocket) ctx(k).getSocketFactory().createSocket(s, host, port, true); t.setUseClientMode(true); t.setEnabledProtocols(new String[]{"TLSv1.3"}); t.startHandshake(); return t; }

    static void vincula(String host, int port, String codigo, Llave k, String nombre) throws Exception {
        Socket s = new Socket(); s.connect(new InetSocketAddress(host, port), 6000); s.setSoTimeout(25000); s.setTcpNoDelay(true); SSLSocket t = null;
        try {
            t = cifra(s, host, port, k); DataInputStream in = new DataInputStream(t.getInputStream()); DataOutputStream out = new DataOutputStream(t.getOutputStream());
            byte[] mat = org.conscrypt.Conscrypt.exportKeyingMaterial(t, "adb-label\0", null, 64), cod = codigo.getBytes("US-ASCII"), pw = new byte[cod.length + mat.length]; System.arraycopy(cod, 0, pw, 0, cod.length); System.arraycopy(mat, 0, pw, cod.length, mat.length);
            Spake sp = new Spake(true, "adb pair client\0".getBytes("US-ASCII"), "adb pair server\0".getBytes("US-ASCII"), pw); manda(out, 0, sp.mensaje); byte[] z = sp.acuerda(lee(in, 0)); if (z == null) throw new CodigoMal();
            byte[] kk = hkdf(z, "adb pairing_auth aes-128-gcm key".getBytes("US-ASCII"), 16); byte[] info = new byte[8192], pb = k.publica(nombre); System.arraycopy(pb, 0, info, 1, Math.min(pb.length, 8191));
            manda(out, 1, gcm(Cipher.ENCRYPT_MODE, kk, info)); byte[] r; try { r = lee(in, 1); } catch (IOException e) { throw new CodigoMal(); }   // si el codigo esta mal, la tele corta sin contestar
            try { gcm(Cipher.DECRYPT_MODE, kk, r); } catch (Exception e) { throw new CodigoMal(); }
        } finally { try { if (t != null) t.close(); } catch (Exception e) {} try { s.close(); } catch (Exception e) {} }
    }
    private static void manda(DataOutputStream o, int tipo, byte[] d) throws IOException { byte[] b = new byte[6 + d.length]; b[0] = 1; b[1] = (byte) tipo; ByteBuffer.wrap(b).order(ByteOrder.BIG_ENDIAN).putInt(2, d.length); System.arraycopy(d, 0, b, 6, d.length); o.write(b); o.flush(); }
    private static byte[] lee(DataInputStream i, int tipo) throws IOException { int v = i.readUnsignedByte(), t = i.readUnsignedByte(), n = i.readInt(); if (v != 1 || t != tipo || n <= 0 || n > 16384) throw new IOException("respuesta rara al vincular"); byte[] b = new byte[n]; i.readFully(b); return b; }
    private static byte[] hkdf(byte[] z, byte[] info, int n) throws Exception { Mac m = Mac.getInstance("HmacSHA256"); m.init(new SecretKeySpec(new byte[32], "HmacSHA256")); byte[] p = m.doFinal(z); m.init(new SecretKeySpec(p, "HmacSHA256")); m.update(info); m.update((byte) 1); return java.util.Arrays.copyOf(m.doFinal(), n); }
    private static byte[] gcm(int modo, byte[] k, byte[] d) throws Exception { Cipher c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(modo, new SecretKeySpec(k, "AES"), new GCMParameterSpec(128, new byte[12])); return c.doFinal(d); }   // un solo mensaje por lado: el contador es cero
}
