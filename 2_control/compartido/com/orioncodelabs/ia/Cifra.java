package com.orioncodelabs.ia;

import java.security.MessageDigest;
import java.security.SecureRandom;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;

/** Cifrado AES-GCM entre el celular vinculado y la TV: las claves de las IA no viajan a la vista por el Wi-Fi. */
public final class Cifra {
    static SecretKeySpec k(String token) throws Exception { return new SecretKeySpec(MessageDigest.getInstance("SHA-256").digest(("orion-claves|" + token).getBytes("UTF-8")), "AES"); }
    public static String cerrar(String token, String t) throws Exception {
        byte[] iv = new byte[12]; new SecureRandom().nextBytes(iv); Cipher c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.ENCRYPT_MODE, k(token), new GCMParameterSpec(128, iv));
        return hex(iv) + hex(c.doFinal(t.getBytes("UTF-8")));
    }
    public static String abrir(String token, String h) throws Exception {
        byte[] b = new byte[h.length() / 2]; for (int i = 0; i < b.length; i++) b[i] = (byte) Integer.parseInt(h.substring(2 * i, 2 * i + 2), 16);
        Cipher c = Cipher.getInstance("AES/GCM/NoPadding"); c.init(Cipher.DECRYPT_MODE, k(token), new GCMParameterSpec(128, b, 0, 12)); return new String(c.doFinal(b, 12, b.length - 12), "UTF-8");
    }
    static String hex(byte[] b) { StringBuilder s = new StringBuilder(); for (byte x : b) s.append(String.format("%02x", x)); return s.toString(); }
}
