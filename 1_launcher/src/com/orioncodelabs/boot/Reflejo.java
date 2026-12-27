package com.orioncodelabs.boot;

import com.orioncodelabs.ia.Dicc;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Ordenes que no admiten dudas ("de nuevo", "anda al minuto 1:40", "omiti el anuncio", "pausa"): se cumplen en el acto,
 * sin gastar consultas y sin que la IA las pueda interpretar de otra manera.
 */
final class Reflejo {
    private static final String NOM = "(?:tema|temas|cancion|musica|video|pelicula|peli|serie|capitulo|trailer|clip|audio|esto|eso)";
    private static final String OTRA = "(?:de nuevo|otra vez|de vuelta|nuevamente|una vez mas|desde cero|de cero|desde el principio|desde el comienzo|desde el inicio)";
    private static final Pattern REP = Pattern.compile("^(?:(?:y )?(?:pone|poneme|ponelo|ponela|ponemelo|ponemela|pon|ponlo|pongalo|reproduci|reproducilo|reproducila|reproduce|toca|tocalo|tocala|quiero (?:escuchar|ver)|escuchar|ver|arranca|arrancalo|arrancala|empeza|empezalo|empezala|mandale|dale|volve a poner|volve a ponerlo|volve a ponerla|vuelve a poner|volver a poner|repeti|repetilo|repetila|repetime|repite|repitelo|repetir)(?:\\s+|$))?(?:" + OTRA + "\\s*)?(?:(?:el|la|ese|esa|este|esta|mismo|misma|al)\\s+)*(?:" + NOM + "\\s*)?(?:(?:que estaba|anterior|de recien|de antes)\\s*)?(?:" + OTRA + ")?$");
    private static final Pattern MARCA = Pattern.compile(OTRA + "|^(?:repeti|repite|repetir)|volve(?:r)? a poner|vuelve a poner");
    private static final Pattern AD = Pattern.compile("^(?:omiti|omitir|omitime|omite|omitilo|salta|saltar|saltea|saltear|saltealo|saltame|saltate|skipea|skipeame|skipealo|skip|saca|sacame|pasa|pasar|pasame|quita|quitame|elimina|cerra)\\s+(?:(?:el|la|los|las|ese|esa|este|esta|esos|estos|al)\\s+)?(?:anuncios?|publicidad(?:es)?|propagandas?|comercial(?:es)?|ads?|aviso|avisos)(?:\\s+de youtube)?$");
    private static final String VER = "(?:(?:anda|andate|ve|vamos|vayamos|ir|quiero ir|salta|saltea|pasa|pasalo|pasala|lleva|llevame|llevalo|pone|ponelo|ponela|poneme|ponemelo|adelanta|adelantalo|adelantala|adelantame|avanza|avanzalo|retrocede|retrocedelo|volve|volvelo|vuelve|arranca|arrancalo|empeza|empezalo|empezala|move|movelo|movete|deja|dejalo|reproduci|reproducilo|corre|correlo)\\s+)";
    private static final Pattern IR = Pattern.compile("^" + VER + "?(?:(?:el|la)\\s+" + NOM + "\\s+)?(?:(hasta|desde|en|al|a)\\s+)?(?:(?:el|la)\\s+)?((?:(?:minutos?|min|segundos?|seg|horas?)\\s+)?[a-z0-9: ]+?)(?:\\s+(?:del?|de la)\\s+" + NOM + ")?$");
    private static final Pattern ADE = Pattern.compile("^(?:adelanta|adelantalo|adelantala|adelantame|avanza|avanzalo|salta|saltea|corre|correlo)\\s+(?:unos |como )?([a-z0-9 ]+?)(?:\\s+(?:para |hacia )?adelante)?$");
    private static final Pattern ATR = Pattern.compile("^(?:retrocede|retrocedelo|volve|volvelo|vuelve|atrasa|atrasalo|rebobina|rebobinalo)\\s+(?:unos |como )?([a-z0-9 ]+?)(?:\\s+(?:para |hacia )?atras)?$");
    private static final Pattern PUNTA = Pattern.compile("^" + VER + "?(?:al|a la|del|desde el|en la)\\s+(principio|comienzo|final|fin|mitad|medio)(?:\\s+del?\\s+(?:la\\s+)?" + NOM + ")?$");
    private static final String UNID = "minutos?|min|segundos?|seg|horas?";

    // ---------------- "poneme X en YouTube": va directo, sin esperar a nadie ----------------
    private static final String YTN = "(?:youtube|you tube|yutub|yutube|yutu|iutub|llutub|yutuve)", PON = "(?:pone|poneme|poner|ponerme|pon|ponme|ponele|reproduci|reproducime|reproduce|reproducir|toca|tocame|busca|buscame|buscar|mostra|mostrame|quiero (?:ver|escuchar)|quisiera (?:ver|escuchar))";
    private static final Pattern YT1 = Pattern.compile("^(?:orion )?(?:(?:abri|abrime|abre|entra a|anda a|ve a) " + YTN + " y )?" + PON + "?(?: ?(?:en|por) " + YTN + ")?(?: y " + PON + ")? (.{2,}?)(?: (?:en|por) (?:el )?" + YTN + ")?$");
    private static final Pattern OTRAS = Pattern.compile("\\b(?:y|e|despues|luego|ademas|tambien) (?:subi|baja|activa|desactiva|apaga|prende|abri|crea|dibuja|deci|cerra|silencia|volve|avisa|recorda|cambia|saca|quita)");
    /** el pedido con sus mayusculas y acentos, tal como lo dijo */
    static String tal(String original, String q) {
        String[] w = original.trim().split("\\s+"); for (int i = 0; i < w.length; i++) { StringBuilder b = new StringBuilder(); for (int j = i; j < w.length; j++) { b.append(b.length() > 0 ? " " : "").append(w[j]); String x = b.toString().replaceAll("^[\"“'¿¡(]+|[\"”'?!.,;:)]+$", ""); if (Dicc.norm(x).equals(q)) return x; } } return q;
    }
    static String youtube(String n) {
        if (!Pattern.compile("\\b" + YTN + "\\b").matcher(n).find() || !Pattern.compile("\\b" + PON + "\\b").matcher(n).find() || OTRAS.matcher(n).find()) return null; Matcher m = YT1.matcher(n); if (!m.matches()) return null;
        String q = m.group(1).replaceAll("^(?:el |la |un |una )?(?:tema|cancion|video|videoclip|clip) (?:de |que se llama |llamad[oa] )?", "").replaceAll("^(?:algo|musica|temas|canciones|videos) (?:de |del )", "$0").trim(); return q.length() < 2 || Pattern.compile("\\b" + YTN + "\\b").matcher(q).find() || q.matches("(?:algo|musica|un video|videos|algo lindo|lo que quieras|cualquier cosa)") ? null : q;
    }
    // ---------------- charla de todos los dias: contesta con su voz en el momento ----------------
    private static final String[][] CHARLA = {
            {"(?:muchas |muchisimas |mil )?gracias(?: (?:orion|genio|crack|capo|che|por todo))*|(?:genial|perfecto|buenisimo|excelente|barbaro),? gracias(?: orion)?|te agradezco", "de_nada"},
            {"(?:hola |buenas )?(?:orion )?(?:como (?:estas|andas|va|te va|te sentis)|que tal|todo bien)(?: hoy)?(?: orion)?", "como_estas"},
            {"(?:quien|que) (?:sos|eres)(?: vos)?(?: orion)?|como te llamas|cual es tu nombre|presentate(?: orion)?", "quien_soy"},
            {"que (?:podes|sabes|puedes) hacer(?: orion)?|en que me (?:podes|puedes) ayudar|que (?:cosas )?haces|ayuda|para que servis", "que_puedo"},
            {"(?:contame|decime|tirame|haceme|cuentame|conta|deci|dale,? contame|quiero(?: escuchar)?)(?: un| otro| algun)? chiste(?: orion)?|otro chiste|hace(?:me)? reir", "chiste"},
            {"(?:sos|eres) (?:un |el |lo )?(?:genio|capo|crack|mejor|maximo|groso|increible|inteligente|excelente)(?: orion)?|buen trabajo(?: orion)?|te felicito|bien hecho(?: orion)?", "elogio"},
            {"te (?:amo|quiero)(?: mucho)?(?: orion)?", "te_quiero"}, {"(?:sos|eres) (?:humano|una persona|real|un robot|una maquina|una ia|una inteligencia artificial)", "humano"},
            {"(?:dormis|duermes|estas (?:dormido|durmiendo))(?: orion)?", "dormis"}, {"cuantos anos tenes|que edad tenes|cuando naciste", "edad"}, {"(?:perdon|perdona|disculpa|disculpame|perdoname)(?: orion)?", "perdon"},
            {"(?:estoy|ando) (?:re |muy )?aburrid[oa]|me aburro|que aburrimiento", "aburrido"}, {"(?:chau|chao|adios|hasta luego|nos vemos|hasta manana|hasta la proxima)(?: orion)?", "hasta_luego"}, {"feliz navidad(?: orion)?", "feliz_navidad"}, {"feliz ano(?: nuevo)?(?: orion)?", "feliz_anio"},
            {"(?:estas ahi|me (?:escuchas|oyes|oiste|escuchaste))(?: orion)?|(?:che |ey |hey |ok |oye |hola )?orion", "escucho"}, {"(?:sos|eres) mejor que (?:siri|alexa|google|chatgpt|gpt|cortana)(?: orion)?|quien es mejor.*(?:siri|alexa|google|chatgpt).*", "mejor_ia"},
            {"(?:sos|eres) (?:un |una |re )?(?:inutil|tont[oa]|pesad[oa]|malo|bobo|torpe)(?: orion)?|no servis(?: para nada)?", "insulto"}, {"(?:modo hacker|acceso total|hackea(?:me)? la nasa)", "hacker"}};
    static String charla(String n) {
        n = n.replaceAll("[¿?¡!.]", "").trim(); if (n.matches("(?:hola|holis|buenas|ey|hey)(?: orion)?|(?:hola,? )?(?:buen dia|buenos dias|buenas tardes|buenas noches)(?: orion)?")) { int h = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY); return h >= 5 && h < 13 ? "buen_dia" : h >= 13 && h < 20 ? "buenas_tardes" : "buenas_noches"; }
        for (String[] c : CHARLA) if (n.matches("(?:" + c[0] + ")")) return c[1]; return null;
    }

    /** null si no es una de estas ordenes */
    static List<Dicc.Orden> ver(String n, String original, Dicc dicc) {
        List<Dicc.Orden> l = new ArrayList<>(); String yt = youtube(n); if (yt != null) { l.add(new Dicc.Orden("youtube.poner", Orion.obj("busqueda", tal(original, yt)))); return l; } String ch = charla(n); if (ch != null && !Voz.texto(ch).isEmpty()) { l.add(new Dicc.Orden("charla", Orion.obj("voz", ch))); return l; } if (original.matches(".*\\d[.,]\\d{2}(?!\\d).*")) n = Dicc.norm(original.replaceAll("(\\d)[.,](\\d{2})(?!\\d)", "$1:$2"));
        if (n.matches("(?:orion )?(?:no me (?:digas|llames|trates de)|deja de (?:decirme|llamarme)|(?:trata(?:me|rme)?|hablame) sin)(?: decirme)?(?: mas)? senor")) { l.add(new Dicc.Orden("launcher.cambiar", Orion.obj("clave", "trato", "valor", "neutro"))); return l; }
        if (n.matches("(?:orion )?(?:decime|llamame|trata(?:me)? de|volve a (?:decirme|llamarme)) senor")) { l.add(new Dicc.Orden("launcher.cambiar", Orion.obj("clave", "trato", "valor", "senor"))); return l; }
        if (AD.matcher(n).matches()) { l.add(new Dicc.Orden("medios.omitir_anuncio", null)); return l; }
        if (MARCA.matcher(n).find() && REP.matcher(n).matches()) { l.add(new Dicc.Orden("medios.repetir", null)); return l; }
        Matcher m = PUNTA.matcher(n); if (m.matches()) { String q = m.group(1); l.add(new Dicc.Orden("medios.ir", Orion.obj("tiempo", q.startsWith("pri") || q.startsWith("com") ? "0:00" : q.startsWith("mi") || q.startsWith("me") ? "mitad" : "final"))); return l; }
        m = ADE.matcher(n); if (m.matches() && m.group(1).matches(".*\\b(?:" + UNID + ")\\b.*") && !m.group(1).matches("^(?:al|a|hasta|el)\\b.*")) { long s = tiempo(m.group(1)); if (s > 0) { l.add(new Dicc.Orden("medios.saltar", Orion.obj("segundos", s))); return l; } }
        m = ATR.matcher(n); if (m.matches() && m.group(1).matches(".*\\b(?:" + UNID + ")\\b.*") && !m.group(1).matches("^(?:al|a|hasta|el)\\b.*")) { long s = tiempo(m.group(1)); if (s > 0) { l.add(new Dicc.Orden("medios.saltar", Orion.obj("segundos", -s))); return l; } }
        m = IR.matcher(n); if (m.matches()) {
            String t = m.group(2).trim(); boolean verbo = Pattern.compile("^" + VER).matcher(n).find(), claro = t.matches("^(?:" + UNID + ")\\b.*") || t.matches("^\\d{1,3}:\\d{2}(?::\\d{2})?$") || m.group(1) != null && verbo && t.matches(".*\\b(?:" + UNID + ")\\b.*");
            if (claro && (verbo || m.group(1) != null || t.matches("^(?:minuto|segundo|hora)\\b.*"))) { long s = tiempo(t); if (s >= 0) { l.add(new Dicc.Orden("medios.ir", Orion.obj("tiempo", reloj(s)))); return l; } }
        }
        List<Dicc.Orden> d = dicc.resolver(original); if (d == null) return null;
        for (Dicc.Orden o : d) if (!o.id.matches("medios\\.(?:pausa|play|siguiente|anterior|adelantar|retroceder)|volumen\\..*|app\\.(?:atras|inicio)|pantalla\\.(?:prender|negro)|tecla|viaje\\.ver|tv\\.limpiar|ia\\.temperatura|hora\\.decir")) return null;
        return d;
    }

    private static final Pattern PONE = Pattern.compile("^(?:pone|poneme|pon|reproduci|toca|busca|buscame|quiero (?:escuchar|ver)|escuchar|ver)\\s+(?!.*\\b(?:fondo|modo|volumen|brillo|temporizador|timer|alarma|recordatorio|nota|notas|reloj|widget|hdmi|pantalla|letras?|color|esfera)\\b)(?:(?:el|la|un|una|algo de|musica de|el tema|la cancion|el video de)\\s+)?(.{3,})$");
    private static final Pattern SACA = Pattern.compile("^(?:saca|sacalo|sacala|borra|borralo|borrala|quita|quitalo|elimina|limpia|cerra)\\b.*(?:dibuj|pantalla|todo|cartel|letras|eso|nombre|robot|hiciste|creaste).*$");
    private static final Pattern ESCR = Pattern.compile("^(?:dibuja|dibujame|escribi|escribime|hace|haceme|mostra)\\s+(?:(?:el nombre|la palabra|la frase|un cartel que diga|un cartel con|en grande)\\s+)?(.{2,40})$");
    /** sin IA disponible: la interpretacion mas probable de lo que se pidio */
    static List<Dicc.Orden> aproximado(String n, String original, Dicc d) {
        List<Dicc.Orden> l = new ArrayList<>(); Matcher m; if (SACA.matcher(n).matches()) { l.add(new Dicc.Orden("crear.quitar", Orion.obj("nombre", ""))); return l; }
        if ((m = PONE.matcher(n)).matches()) { l.add(new Dicc.Orden("youtube.poner", Orion.obj("busqueda", m.group(1)))); return l; }
        if ((m = ESCR.matcher(n)).matches() && m.group(1).split(" ").length <= 4) { l.add(new Dicc.Orden("crear.texto", Orion.obj("texto", m.group(1).toUpperCase(new java.util.Locale("es"))))); return l; } return null;
    }
    static String reloj(long s) { return s >= 3600 ? String.format(java.util.Locale.US, "%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60) : String.format(java.util.Locale.US, "%d:%02d", s / 60, s % 60); }

    /** "1:40", "1 40", "uno cuarenta", "minuto 3", "minuto 1 con 20", "2 minutos y medio", "1 hora 20", "segundo 45" -> segundos; -1 si no se entiende */
    static long tiempo(String s) {
        s = Dicc.norm(s.replace(',', ' ').replace('.', ' ')); Matcher c = Pattern.compile("(\\d{1,3}):(\\d{2})(?::(\\d{2}))?").matcher(s);
        if (c.find()) { long a = Long.parseLong(c.group(1)), b = Long.parseLong(c.group(2)); return c.group(3) == null ? a * 60 + b : a * 3600 + b * 60 + Long.parseLong(c.group(3)); }
        List<Object> it = new ArrayList<>(); int dec = -1;
        for (String w : s.split(" ")) {
            if (w.isEmpty() || w.equals("con") || w.equals("de") || w.equals("el") || w.equals("la") || w.equals("los") || w.equals("al")) continue;
            if (w.equals("y")) { continue; }
            int u = w.startsWith("hora") ? 3600 : w.startsWith("min") ? 60 : w.startsWith("seg") ? 1 : 0; if (u > 0) { it.add("u" + u); dec = -1; continue; }
            if (w.equals("media") || w.equals("medio")) { it.add("medio"); dec = -1; continue; } if (w.equals("cuarto")) { it.add("cuarto"); dec = -1; continue; }
            int v = Dicc.numero(w); if (v < 0) return -1;
            if (dec >= 0 && v > 0 && v < 10 && !Character.isDigit(w.charAt(0))) { it.set(it.size() - 1, dec + v); dec = -1; } else { it.add(v); dec = v >= 30 && v % 10 == 0 && !Character.isDigit(w.charAt(0)) ? v : -1; }
        }
        long t = 0; int ult = 0, pend = 0; boolean algo = false;
        for (int i = 0; i < it.size(); i++) {
            Object o = it.get(i);
            if (o instanceof String && ((String) o).startsWith("u")) { pend = Integer.parseInt(((String) o).substring(1)); continue; }
            if ("medio".equals(o)) { if (ult > 0) t += ult / 2; else { int u = i + 1 < it.size() && String.valueOf(it.get(i + 1)).startsWith("u") ? Integer.parseInt(((String) it.get(i + 1)).substring(1)) : 60; t += u / 2; ult = u; i++; } algo = true; continue; }
            if ("cuarto".equals(o)) { t += (ult > 0 ? ult : 60) / 4; algo = true; continue; }
            int v = (Integer) o, u; String sig = i + 1 < it.size() ? String.valueOf(it.get(i + 1)) : "";
            if (pend > 0) { u = pend; pend = 0; } else if (sig.startsWith("u")) { u = Integer.parseInt(sig.substring(1)); i++; } else u = ult == 3600 ? 60 : ult == 60 ? 1 : ult == 1 ? 0 : 60;
            t += (long) v * u; ult = u; algo = true;
        }
        return algo ? t : -1;
    }
}
