package com.orioncodelabs.boot;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Arma frases con numeros a partir de piezas grabadas, asi la hora, el volumen o un temporizador nunca gastan voz en vivo. */
final class Numeros {
    private static final String DIAS = "lunes|martes|mi[eé]rcoles|jueves|viernes|s[aá]bado|domingo", MES = "enero|febrero|marzo|abril|mayo|junio|julio|agosto|septiembre|octubre|noviembre|diciembre";
    static List<String> armar(String t) {
        List<String> l = new ArrayList<>(); String s = t.trim().replaceAll("[.!]+$", ""); Matcher m;
        if ((m = Pattern.compile("(?i)^(?:son las|es la) (\\d{1,2}):(\\d{2})$").matcher(s)).matches()) { int h = Integer.parseInt(m.group(1)) % 12, n = Integer.parseInt(m.group(2)); if (h == 0) h = 12; l.add(h == 1 ? "p_es_la" : "p_son_las"); l.add(h == 1 ? "p_una" : "n_" + h); if (n == 0) l.add("p_en_punto"); else if (n == 15) l.add("p_y_cuarto"); else if (n == 30) l.add("p_y_media"); else { l.add("p_y"); num(l, n); } }
        else if ((m = Pattern.compile("(?i)^(volumen|brillo) al (\\d{1,3}) por ciento$").matcher(s)).matches()) { l.add("p_" + m.group(1).toLowerCase() + "_al"); num(l, Integer.parseInt(m.group(2))); l.add("p_por_ciento"); }
        else if ((m = Pattern.compile("(?i)^hoy es (" + DIAS + ") (\\d{1,2}) de (" + MES + ")$").matcher(s)).matches()) { l.add("p_hoy_es"); l.add("p_" + com.orioncodelabs.ia.Dicc.norm(m.group(1))); num(l, Integer.parseInt(m.group(2))); l.add("p_de"); l.add("p_" + m.group(3).toLowerCase()); }
        else if ((m = Pattern.compile("(?i)^voy al minuto (\\d{1,2}):(\\d{2})$").matcher(s)).matches()) { l.add("p_voy_minuto"); num(l, Integer.parseInt(m.group(1))); if (!m.group(2).equals("00")) { l.add("p_y"); num(l, Integer.parseInt(m.group(2))); } }
        else if ((m = Pattern.compile("(?i)^(temporizador de|la tv se apaga en|quedan|adelanto|retrocedo) (.+)$").matcher(s)).matches()) { String q = m.group(1).toLowerCase(); l.add(q.startsWith("t") ? "p_temporizador" : q.startsWith("la") ? "p_apaga_en" : "p_" + q); if (!dura(m.group(2), l)) return null; }
        else return null;
        for (String x : l) if (Voz.clip(x) == null) return null; return l;
    }
    /** un numero de 0 a 100: entero si esta grabado, o en dos piezas ("treinta y" + "cinco") */
    private static void num(List<String> l, int n) { if (n > 30 && n < 100 && n % 10 > 0 && Voz.clip("n_" + n / 10 * 10 + "y") != null) { l.add("n_" + n / 10 * 10 + "y"); l.add("n_" + n % 10); } else l.add("n_" + n); }
    private static boolean dura(String s, List<String> l) {
        Matcher m = Pattern.compile("(\\d{1,3}|una?) (horas?|minutos?|segundos?)").matcher(s); int n = 0; while (m.find()) { boolean u = m.group(1).startsWith("un"); if (!u && Integer.parseInt(m.group(1)) > 100) return false; if (n++ > 0) l.add("p_y"); String q = m.group(2); if (u) l.add(q.startsWith("h") ? "p_una" : "p_un"); else num(l, Integer.parseInt(m.group(1))); l.add(q.startsWith("h") ? u ? "p_hora_u" : "p_horas" : q.startsWith("m") ? u ? "p_minuto" : "p_minutos" : "p_segundos"); } return n > 0;
    }
}
