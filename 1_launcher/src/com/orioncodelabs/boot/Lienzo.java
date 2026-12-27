package com.orioncodelabs.boot;

import android.content.Context;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.webkit.ConsoleMessage;
import android.webkit.RenderProcessGoneDetail;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.webkit.WebViewRenderProcess;
import android.webkit.WebViewRenderProcessClient;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Dibujo libre. La IA escribe el dibujo como codigo y se ejecuta en una hoja transparente que, en el inicio, vive adentro de la
 * pantalla: detras de los widgets y delante del cielo. Sobre otra app flota sin fondo. Nunca tapa la pantalla.
 * La hoja esta aislada: sin internet, sin archivos y sin ningun acceso a OrionOS; solo puede dibujar.
 */
final class Lienzo {
    static final class Obra { String nombre, codigo; double escala = 1; int x, y; boolean frente, fija; long nacio = android.os.SystemClock.elapsedRealtime(); Obra(String n, String c) { nombre = n; codigo = c; frente = !c.contains("escena(") && TODA.matcher(com.orioncodelabs.ia.Dicc.norm(Cerebro.frase)).find(); } }
    /** pidieron usar toda la pantalla: va delante de los widgets, siempre transparente */
    private static final java.util.regex.Pattern TODA = java.util.regex.Pattern.compile("\\b(?:toda la (?:pantalla|tele|tv)|pantalla completa|por toda|todos lados|todas partes|repartid[oa]s?|gigantes?|enormes?|encima de todo)\\b");
    static final Map<String, Obra> obras = new LinkedHashMap<>();
    private static WebView web; private static boolean lista; private static final ArrayList<String> cola = new ArrayList<>();
    private static volatile String resultado; private static final Object espera = new Object();

static final String GUIA = "Sos un artista digital senior. Dibujás en una TV escribiendo JavaScript para una hoja transparente de 1280x720 (0,0 arriba a la izquierda). El dibujo se integra a la pantalla que ya está: nunca la tapa.\n"
            + "Respondé SOLO el código, sin explicaciones ni markdown. Empezá con una línea: // nombre: dos o tres palabras\n"
            + "Z es la zona libre: Z.x, Z.y, Z.w, Z.h, Z.cx, Z.cy (centro), Z.izq, Z.der, Z.arriba, Z.abajo, Z.piso (altura del suelo). TODAS las figuras y textos van adentro de Z, grandes: calculá posiciones y tamaños siempre a partir de Z, nunca con números fijos de pantalla.\n"
            + "Funciones disponibles (no hay nada más: ni imágenes externas, ni librerías, ni DOM):\n"
            + "figura(nombre, {x,y,piso,ancho,alto,color,corona,entrada,anim,brillo,demora}) → ilustraciones profesionales ya hechas y animadas. USALAS SIEMPRE que exista: personas: hombre, mujer, nino, nina, abuelo, abuela, bebe (color = ropa; piel, pelo = colores); animales: gato, perro, oso, conejo, leon, tigre, zorro, panda, raton, dragon, pulpo, pez, mariposa; cosas: robot, cohete, auto, avion, barco, ovni, casa, mesa (servida), parrilla (asado), fogata, torta, globos, regalo, arbol, palmera, navidad (arbolito), flor, sol, luna, planeta, nube, corazon, estrella, fantasma, calavera, corona, trofeo, pelota, astronauta. corona:true le pone una corona en la cabeza. piso:Z.piso la para sobre el suelo (usalo en vez de y para personas, animales y muebles). Si piden personas usá personas, nunca animales.\n"
            + "fila([nombres o {nombre,color,tam}], {x,ancho,piso,anim}) → varias figuras paradas una al lado de la otra, del tamaño justo. repartir(nombre o [nombres], cantidad, {colores:[…],anim}) → muchas copias bien distribuidas.\n"
            + "escena(nombre) → paisaje que nace abajo y se funde con el cielo de la pantalla: ciudad, atardecer, dia, montanas, mar, playa, fondomar, bosque, nieve, patio, living, cancha. Para espacio o noche no hace falta: el fondo ya es un cielo estrellado.\n"
            + "texto(cadena, {x,y,ancho,alto,estilo,color,color2,entrada,anim,giro,demora}) → letras profesionales que se agrandan solas hasta llenar ancho×alto (centradas en x,y). estilo: neon, cromo, oro, fuego, hielo, holo, glitch, tres_d, graffiti, deportivo, galaxia, elegante, pixel. entrada: zoom, caer, letras, barrido, izquierda, derecha, aparecer. anim: brillo, latido, flotar, onda, mecer, glitch, ninguna. cadena puede ser una función: ()=>dato('hora').\n"
            + "svg(`<svg viewBox=\"0 0 400 400\">…</svg>`, {x,y,ancho,alto,entrada,anim,duracion,brillo,demora}) → ilustraciones tuyas, solo para lo que no esté en figura(). anim: flotar, latido, girar, mecer, saltar, temblor, cruzar, ninguna. Podés usar <animate>, <animateTransform> y degradados adentro. Sin rectángulo de fondo: el dibujo va recortado.\n"
            + "particulas({tipo,x,y,ancho,alto,cantidad,color}) → tipo: chispas, fuego, nieve, lluvia, confeti, estrellas, burbujas, corazones, humo, explosion, polvo, luciernagas, hojas, datos.\n"
            + "cada((t,dt,g)=>{…}) → dibujo libre por cuadro con canvas 2D (g), t en segundos. Reusá objetos, sin shadowBlur dentro del bucle. No pintes el fondo.\n"
            + "dato('hora'|'fecha'|'clima'|'musica'|'volumen'|'memoria') → texto en vivo. mezcla(color1,color2,0..1) → color.\n"
            + "Calidad: cada figura tuya en su propio svg, con 12 a 40 formas, degradados, luces, sombras, contornos coherentes y detalles que la hagan reconocible; silueta clara; proporciones correctas. Colores ricos y contraste. Una composición, no un ícono suelto.\n"
            + "Personas reales, personajes de películas, juegos o series, escudos y logos: hacé una versión original inspirada en la idea, sin copiarlos.\n"
            + "Ejemplo (dragón sobre la ciudad): // nombre: dragón nocturno\nescena('ciudad');figura('dragon',{x:Z.cx,y:Z.cy,ancho:Z.h*.9,alto:Z.h*.9,brillo:'#5cf2a0'});particulas({tipo:'fuego',x:Z.cx,y:Z.cy+Z.h*.2,ancho:90,alto:60,cantidad:40});\n"
            + "Ejemplo (familia en un asado): escena('patio');fila(['hombre','mujer','nino','perro'],{x:Z.izq+Z.w*.36,ancho:Z.w*.72});figura('parrilla',{x:Z.der-Z.w*.15,piso:Z.piso,ancho:Z.w*.36});\n"
            + "Ejemplo (cinco gatos): repartir('gato',5,{colores:['#f59e42','#9aa3b8','#2f2f3d','#f4f1ea','#c98a52']});\n"
            + "Máximo 150 líneas.";
    /** donde va a quedar este dibujo, para que la IA componga en ese espacio */
    static String contexto() { int[] z = zona(TODA.matcher(com.orioncodelabs.ia.Dicc.norm(Cerebro.frase)).find()); return (casa != null ? "\nDÓNDE: pantalla de inicio de OrionOS." : "\nDÓNDE: flotando sobre " + Cerebro.nombreApp(Orion.fgPkg) + ", sin escena(): que se siga viendo la app.") + " Z mide " + z[2] + "x" + z[3] + " y su centro es " + (z[0] + z[2] / 2) + "," + (z[1] + z[3] / 2) + "."; }

    private static Context ctx() { return OrionAccessService.self != null ? OrionAccessService.self : Orion.app; }
    private static WindowManager wm() { return (WindowManager) ctx().getSystemService(Context.WINDOW_SERVICE); }

    @SuppressWarnings("SetJavaScriptEnabled")
    private static void abrir() {
        if (web != null) return; lista = false;
        final WebView w = new WebView(ctx()); w.setBackgroundColor(Color.TRANSPARENT); w.setFocusable(false); w.setVerticalScrollBarEnabled(false); w.setHorizontalScrollBarEnabled(false);
        WebSettings s = w.getSettings(); s.setJavaScriptEnabled(true); s.setUseWideViewPort(true); s.setLoadWithOverviewMode(true); s.setAllowContentAccess(false); s.setBlockNetworkLoads(true); s.setDomStorageEnabled(false); s.setGeolocationEnabled(false); s.setTextZoom(100); s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        w.setWebChromeClient(new WebChromeClient() { @Override public boolean onConsoleMessage(ConsoleMessage m) {
            String t = m.message(); if (t.equals("LISTO")) { lista = true; for (String c : new ArrayList<>(cola)) w.evaluateJavascript(c, null); cola.clear(); datos(); }
            else if (t.startsWith("OK:") || t.startsWith("ERR:")) { if (t.startsWith("ERR:")) Orion.log("lienzo: " + Ojos.corto(t, 160)); synchronized (espera) { if (resultado == null || t.startsWith("ERR:")) resultado = t; espera.notifyAll(); } } else if (m.messageLevel() == ConsoleMessage.MessageLevel.ERROR) Orion.log("lienzo: " + Ojos.corto(t, 160)); return true; } });
        w.setWebViewClient(new WebViewClient() {
            @Override public boolean shouldOverrideUrlLoading(WebView v, android.webkit.WebResourceRequest r) { return true; }
            @Override public boolean onRenderProcessGone(WebView v, RenderProcessGoneDetail d) { Orion.log("lienzo: la hoja se cerró" + (Comp.V < 26 || d.didCrash() ? " por un error" : " por memoria")); obras.clear(); if (v == web) cerrar(); synchronized (espera) { resultado = "ERR:hoja: cerrada"; espera.notifyAll(); } Orion.emit("ia_dibujos", null); return true; }
        });
        if (android.os.Build.VERSION.SDK_INT >= 29) w.setWebViewRenderProcessClient(new WebViewRenderProcessClient() {
            @Override public void onRenderProcessUnresponsive(WebView v, WebViewRenderProcess r) { Orion.log("lienzo: el dibujo se colgó, lo cierro"); if (r != null) r.terminate(); }
            @Override public void onRenderProcessResponsive(WebView v, WebViewRenderProcess r) { }
        });
        web = w; if (!colgar()) { w.destroy(); web = null; return; } w.loadUrl("file:///android_asset/ia/lienzo.html");
    }
    /** el inicio, mientras se ve */
    static LauncherActivity casa; private static boolean flotando;
    /** pone la hoja donde corresponde: en el inicio, entre el cielo y los widgets; en otra app, flotando */
    private static boolean colgar() {
        final WebView w = web; if (w == null) return false; Obra u = ultima(); boolean frente = u != null && u.frente;
        try {
            if (casa != null && casa.root != null && casa.stage != null && casa.stage.getParent() == casa.root) {
                int quiero = casa.root.indexOfChild(casa.stage) + (frente ? 1 : 0), esta = w.getParent() == casa.root ? casa.root.indexOfChild(w) : -1; if (esta >= 0 && (frente ? esta > casa.root.indexOfChild(casa.stage) : esta < casa.root.indexOfChild(casa.stage))) { mostrar(); return true; }
                descolgar(); casa.root.addView(w, casa.root.indexOfChild(casa.stage) + (frente ? 1 : 0), new android.widget.FrameLayout.LayoutParams(-1, -1)); flotando = false; mostrar(); return true;
            }
            if (flotando) return true; descolgar();
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(-1, -1, OrionAccessService.self != null ? WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY : Comp.ENCIMA, WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS | WindowManager.LayoutParams.FLAG_HARDWARE_ACCELERATED, android.graphics.PixelFormat.TRANSLUCENT); p.gravity = Gravity.TOP | Gravity.START;
            wm().addView(w, p); flotando = true; w.setVisibility(View.VISIBLE); return true;
        } catch (Exception e) { Orion.log("lienzo: " + e.getMessage()); return false; }
    }
    private static void descolgar() { final WebView w = web; if (w == null) return; try { if (flotando) wm().removeViewImmediate(w); else if (w.getParent() instanceof android.view.ViewGroup) ((android.view.ViewGroup) w.getParent()).removeView(w); } catch (Exception ignored) { } flotando = false; }
    /** en el inicio se ve solo en el primer escritorio; el nombre y la constelacion le hacen lugar */
    private static void mostrar() { if (web == null || casa == null) return; boolean ver = casa.current <= 0; web.setVisibility(ver ? View.VISIBLE : View.INVISIBLE); js("O.corre(" + ver + ")"); casa.dibujado(ver && !obras.isEmpty()); }
    /** el inicio se muestra (o se rehizo), cambia de escritorio o se va */
    static void enCasa(LauncherActivity a) { casa = a; if (obras.isEmpty() || Telon.actual != null) return; if (web != null) colgar(); else { final ArrayList<Obra> l = new ArrayList<>(obras.values()); new Thread(new Runnable() { public void run() { Cerebro.esperar(900); if (web == null && casa != null) for (Obra o : l) poner(o, false); } }, "lienzo").start(); } }
    /** el inicio libera memoria: la hoja tambien. El dibujo vuelve cuando vuelve el inicio */
    static void dormir() { if (web != null && !flotando) cerrar(); }
    static void fueraDeCasa(LauncherActivity a) { if (casa != a) return; casa = null; if (web != null && !flotando) js("O.corre(false)"); }
    static void escritorio() { mostrar(); }
    /** zona libre {x, y, ancho, alto} en una pantalla de 1280x720 */
    static int[] zona(boolean toda) {
        if (casa == null) return toda ? new int[]{20, 20, 1240, 680} : new int[]{800, 300, 460, 400};
        int[] z = null; try { Desk d = casa.desks[0]; if (d instanceof DeskHome) z = ((DeskHome) d).libre(); } catch (Exception ignored) { } if (z == null) z = new int[]{724, 40, 540, 556}; return toda ? new int[]{92, 24, 1176, z[1] + z[3] - 24} : z;
    }
    private static void cerrar() { final WebView w = web; if (w != null) descolgar(); web = null; lista = false; cola.clear(); if (casa != null) casa.dibujado(false); if (w == null) return; try { w.destroy(); } catch (Exception ignored) { } }
    private static void js(String c) { if (web == null) return; if (lista) web.evaluateJavascript(c, null); else cola.add(c); }
    private static String q(String s) { return JSONObject.quote(s).replace("\u2028", " ").replace("\u2029", " "); }

    private static final String[] FIG = {"gato", "perro", "oso", "conejo", "leon", "tigre", "zorro", "panda", "raton", "dragon", "robot", "cohete", "corazon", "estrella", "fantasma", "pulpo", "pez", "mariposa", "auto", "ovni", "arbol", "navidad", "flor", "sol", "luna", "planeta", "nube", "calavera", "corona", "trofeo", "pelota", "astronauta", "hombre", "mujer", "nino", "nina", "abuelo", "abuela", "bebe", "casa", "parrilla", "mesa", "torta", "globos", "regalo", "fogata", "palmera", "avion", "barco"};
    private static final String[][] SIN = {{"(?:mi |una |la )?familia", "un hombre y una mujer y un nino y una nina"}, {"mujeres", "mujer"}, {"aviones", "avion"}, {"nenas?|chicas?|ninas", "nina"}, {"nenes?|pibes?|ninos", "nino"}, {"senor(?:es)?|papa|personas?", "hombre"}, {"senoras?|mama", "mujer"}, {"bebes", "bebe"}, {"pastel(?:es)?|tortas?(?: de cumpleanos)?", "torta"}, {"globos?", "globos"}, {"asados?|parrillada", "parrilla"}, {"fogon", "fogata"}, {"veleros?|botes?", "barco"}, {"corazones", "corazon"}, {"leones", "leon"}, {"ratones", "raton"}, {"dragones", "dragon"}, {"arboles", "arbol"}, {"peces", "pez"}, {"flores", "flor"}, {"soles", "sol"}, {"gatitos?", "gato"}, {"perritos?", "perro"}, {"conejitos?", "conejo"}, {"ositos?", "oso"}, {"pulpitos?", "pulpo"}, {"robotitos?|robotcitos?", "robot"}, {"coches?|carros?|autos deportivos?", "auto"}, {"naves?(?: espacial(?:es)?)?", "cohete"}, {"alien(?:s|igenas?)?|extraterrestres?|platos? voladores?", "ovni"}, {"arbolitos?(?: de navidad)?|arboles? de navidad", "navidad"}, {"balon(?:es)?|pelotas? de futbol", "pelota"}, {"saturno", "planeta"}, {"copas?", "trofeo"}};
    private static final String[][] LUGARES = {{"(?:el )?fondo del mar|bajo el (?:mar|agua)|submarino", "fondomar"}, {"ciudad(?: de noche| nocturna)?", "ciudad"}, {"el espacio|espacio|galaxia|universo", "espacio"}, {"atardecer|puesta de sol", "atardecer"}, {"playa", "playa"}, {"mar|oceano", "mar"}, {"patio|jardin|parque", "patio"}, {"living|comedor|sala", "living"}, {"bosque|selva", "bosque"}, {"nieve|nevando", "nieve"}, {"montanas?", "montanas"}, {"cancha|estadio", "cancha"}, {"de noche|noche|cielo nocturno", "noche"}, {"de dia|cielo", "dia"}};
    /** arma el dibujo con las figuras propias, sin IA. estricto: solo si se entiende el pedido completo */
    static String componer(String que, boolean estricto) {
        String n = " " + com.orioncodelabs.ia.Dicc.norm(que) + " "; for (String[] x : SIN) n = n.replaceAll("\\b(?:" + x[0] + ")\\b", x[1]); String esc = null; for (String[] l : LUGARES) { String m = n.replaceAll("\\b(?:sobre |en |con |bajo )?(?:un |una |el |la )?(?:fondo (?:de |del )?)?(?:" + l[0] + ")(?: de fondo)?\\b", " "); if (!m.equals(n)) { esc = l[1]; n = m; break; } }
        boolean corona = n.matches(".*\\bcon (?:una )?coronas?\\b.*"); if (corona) n = n.replaceAll("\\bcon (?:una )?coronas?\\b", " ");
        java.util.List<String> fs = new ArrayList<>(); java.util.List<Integer> cs = new ArrayList<>(); int tot = 0;
        for (String f : FIG) { java.util.regex.Matcher m = java.util.regex.Pattern.compile("\\b(?:([a-z0-9]+) )?" + f + "(?:s|es)?\\b").matcher(n); if (!m.find()) continue; String w = m.group(1); int c = w == null ? 1 : com.orioncodelabs.ia.Dicc.numero(w); if (c < 1) c = w != null && w.matches("muchos|muchas|varios|varias|unos|unas") ? 8 : m.group().endsWith("s") && !f.endsWith("s") ? 6 : 1; c = Math.min(c, 40); fs.add(f); cs.add(c); tot += c; n = n.replaceFirst("\\b(?:(?:un|una|unos|unas|muchos|muchas|varios|varias|el|la|los|las|\\d+|" + (w != null && com.orioncodelabs.ia.Dicc.numero(w) > 0 ? w : "un") + ") )?" + f + "(?:s|es)?\\b", " "); }
        if (fs.isEmpty()) return null; boolean varios = n.matches(".*\\bcolor(?:es)?\\b.*") || tot > 2; String color = null; for (String w : n.trim().split(" ")) { String h = w.length() > 3 ? Cerebro.color(w.replaceAll("(?:es|s)$", "").replaceAll("a$", "o")) : null; if (h == null && w.length() > 3) h = Cerebro.color(w); if (h != null) { color = h; n = n.replace(" " + w + " ", " "); } }
        String an = n.contains("saltando") ? "saltar" : n.matches(".*(?:cruzando|pasando|corriendo|manejando).*") ? "cruzar" : n.matches(".*(?:bailando|bailen|moviendose).*") ? "mecer" : null; int tam = n.matches(".*\\b(?:chic|pequen)\\w*.*") ? 62 : n.matches(".*(?:grande|gigante|enorme).*") ? 112 : 94;
        String resto = n.replaceAll("\\b(?:dibuja\\w*|dibujo|hace\\w*|haceme|pone\\w*|crea\\w*|quiero|mostra\\w*|un|una|unos|unas|el|la|los|las|de|del|con|en|por|a|y|al|que|esten?|toda|todo|todas|pantalla|tele|tv|repartid[oa]s?|separad[oa]s?|distribuid[oa]s?|distint[oa]s?|diferentes?|variad[oa]s?|colores?|cada|uno|grandes?|gigantes?|enormes?|chic\\w+|pequen\\w+|volando|flotando|saltando|cruzando|pasando|corriendo|bailando|bailen|manejando|moviendose|animad[oa]s?|lind[oa]s?|bonit[oa]s?|tierno?a?s?|muy|bien|sobre|uniformemente|aleatoriamente|fondo|centro|medio)\\b", " ").trim(); if (estricto && !resto.isEmpty()) return null;
        StringBuilder b = new StringBuilder("// nombre: " + Ojos.corto(que.replaceAll("[\\r\\n]", " "), 30) + "\n"); if (esc != null) b.append("escena('").append(esc).append("');\n"); String[] pal = {"#f59e42", "#4f8dff", "#ff5fa2", "#2fae6b", "#a65bf0", "#e5484d", "#22c3c8", "#f5b82e", "#8a94b8", "#ff7a45"}; String t = String.format(Locale.US, "%.2f", tam / 100.0), a2 = an == null ? "" : ",anim:'" + an + "'", c1 = (color == null ? "" : ",color:'" + color + "'") + (corona ? ",corona:1" : "");
        boolean suelo = esc != null && esc.matches("ciudad|patio|living|playa|bosque|nieve|cancha|montanas");
        if (tot == 1) { String f = fs.get(0); boolean cae = f.matches("dragon|avion|nube|sol|luna|globos|ovni|mariposa|estrella|planeta|corazon|cohete|fantasma|pez|pulpo"), au = f.matches("auto|mesa|avion"); b.append("figura('").append(f).append("',{x:Z.cx,").append(suelo && !cae ? "piso:Z.piso" : "y:Z.cy").append(",ancho:Math.min(Z.w,Z.h)*").append(au ? "1" : t).append(c1).append(an != null ? a2 : suelo && !cae ? ",anim:'mecer'" : "").append("});\n"); }
        else if (tot <= 5 && (fs.size() > 1 || suelo) && !TODA.matcher(n).find()) { b.append("fila(["); int i = 0; for (int k = 0; k < fs.size(); k++) for (int j = 0; j < cs.get(k); j++, i++) b.append(i > 0 ? "," : "").append(varios && cs.get(k) > 1 && color == null ? "{nombre:'" + fs.get(k) + "',color:'" + pal[i % pal.length] + "'}" : "'" + fs.get(k) + "'"); b.append("],{tam:").append(t).append(c1).append(a2).append("});\n"); }
        else { b.append("repartir(["); boolean uno = fs.size() == 1; int i = 0; if (uno) b.append("'").append(fs.get(0)).append("'"); else for (int j = 0; i < tot; j++) for (int k = 0; k < fs.size(); k++) if (j < cs.get(k)) b.append(i++ > 0 ? "," : "").append("'").append(fs.get(k)).append("'"); b.append("],").append(tot).append(",{tam:").append(t).append(a2); if (color != null) b.append(c1); else if (uno && varios) { b.append(",colores:["); for (int k = 0; k < Math.min(tot, pal.length); k++) b.append(k > 0 ? "," : "").append("'").append(pal[k]).append("'"); b.append("]"); } b.append("});\n"); }
        return b.toString();
    }
    static String limpio(String s) { s = s.trim(); int i = s.indexOf("```"); if (i >= 0) { int j = s.indexOf('\n', i), k = s.indexOf("```", i + 3); if (j > 0) s = s.substring(j + 1, k > j ? k : s.length()); } return s.trim(); }
    static String nombre(String c, String def) { java.util.regex.Matcher m = java.util.regex.Pattern.compile("^\\s*//\\s*nombre:\\s*(.+)").matcher(c); String n = m.find() ? m.group(1).trim() : def; n = n.replaceAll("[\"'<>|]", ""); return n.isEmpty() ? "dibujo" : n.length() > 34 ? n.substring(0, 34) : n; }

    /** pone el dibujo y espera el resultado: null si salio bien, o el error para que la IA lo corrija. No llamar desde el hilo principal */
    static String poner(final Obra o, final boolean guardar) {
        synchronized (espera) { resultado = null; }
        Orion.main.post(new Runnable() { public void run() {
            if (casa != null && casa.current > 0) casa.showDesk(0, true); abrir(); if (web == null) { synchronized (espera) { resultado = "ERR:hoja: no se pudo abrir"; espera.notifyAll(); } return; }
            boolean suma = com.orioncodelabs.ia.Dicc.norm(Cerebro.frase).matches(".*\\b(?:agrega|agregale|suma|sumale|ademas|tambien|al lado|sin sacar)\\b.*") || !guardar; obras.remove(o.nombre); while (obras.size() >= (suma ? 3 : 1)) { String k = obras.keySet().iterator().next(); obras.remove(k); js("O.quitar(" + q(k) + ")"); }
            obras.put(o.nombre, o); colgar(); int[] z = zona(o.frente); js("O.zona({casa:" + (casa != null ? 1 : 0) + ",x:" + z[0] + ",y:" + z[1] + ",w:" + z[2] + ",h:" + z[3] + "})"); js("O.crear(" + q(o.nombre) + "," + q(o.codigo) + ")"); mover(o); Orion.main.removeCallbacks(latir); Orion.main.postDelayed(latir, 1000);
        } });
        long fin = System.currentTimeMillis() + 14000; String r; synchronized (espera) { while (resultado == null && System.currentTimeMillis() < fin) try { espera.wait(400); } catch (Exception ignored) { } r = resultado; }
        if (r != null && r.startsWith("OK:")) { Cerebro.esperar(700); synchronized (espera) { r = resultado; } }
        final boolean mal = r == null || r.startsWith("ERR:") && !r.startsWith("ERR:svg");
        if (mal && !Boolean.TRUE.equals(obras.containsKey(o.nombre) && r == null)) { obras.remove(o.nombre); Orion.main.post(new Runnable() { public void run() { js("O.quitar(" + q(o.nombre) + ",1)"); if (obras.isEmpty()) cerrar(); } }); }
        if (!mal && guardar) persistir(); Orion.emit("ia_dibujos", null); return mal ? r == null ? "no respondió" : r.substring(4) : null;
    }
    private static void mover(Obra o) { if (o.escala != 1 || o.x != 0 || o.y != 0) js("O.mover(" + q(o.nombre) + ",{escala:" + o.escala + ",x:" + o.x + ",y:" + o.y + "})"); }
    static Obra ultima() { Obra u = null; for (Obra o : obras.values()) u = o; return u; }
    static boolean ajustar(final double factor, final String lugar) { final Obra o = ultima(); if (o == null) return false; o.nacio = android.os.SystemClock.elapsedRealtime(); o.escala = Math.max(.25, Math.min(2.2, o.escala * factor));
        if (lugar != null) { double m = (1 - Math.min(1, o.escala)) / 2; if (o.escala > .62 && !lugar.contains("centro")) { o.escala = .5; m = .25; } o.x = lugar.contains("izq") ? (int) (-1280 * m) : lugar.contains("der") ? (int) (1280 * m) : 0; o.y = lugar.contains("arr") ? (int) (-720 * m) : lugar.contains("aba") ? (int) (720 * m) : 0; if (lugar.contains("centro")) { o.x = 0; o.y = 0; } }
        Orion.main.post(new Runnable() { public void run() { js("O.mover(" + q(o.nombre) + ",{escala:" + o.escala + ",x:" + o.x + ",y:" + o.y + "})"); } }); persistir(); return true; }
    static boolean quitar(final String n) {
        final ArrayList<String> l = new ArrayList<>(); for (String k : obras.keySet()) if (n == null || Cerebro.parecido(k, n) || n.matches("dibujo|cartel|texto|nombre|eso|imagen")) l.add(k); if (l.isEmpty()) return false; for (String k : l) obras.remove(k);
        Orion.main.post(new Runnable() { public void run() { for (String k : l) js("O.quitar(" + q(k) + ")"); if (obras.isEmpty() && casa != null) casa.dibujado(false); Orion.main.postDelayed(new Runnable() { public void run() { if (obras.isEmpty()) cerrar(); } }, 700); } }); persistir(); return true;
    }
    static void corre(final boolean on) { Orion.main.post(new Runnable() { public void run() { if (web == null) return; if (!flotando) { if (on) mostrar(); else js("O.corre(false)"); return; } web.setVisibility(on ? View.VISIBLE : View.GONE); js("O.corre(" + on + ")"); } }); }
    private static final Runnable latir = new Runnable() { public void run() { if (web == null) return; datos(); Orion.main.postDelayed(this, 1000); } };
    private static void datos() {
        Date d = new Date(); Locale es = new Locale("es", "AR"); boolean usa = false; for (Obra o : obras.values()) usa |= o.codigo.contains("dato("); if (!usa) return;
        js("O.datos(" + Orion.obj("hora", new SimpleDateFormat("HH:mm", es).format(d), "segundos", new SimpleDateFormat("ss", es).format(d), "fecha", new SimpleDateFormat("EEEE d 'de' MMMM", es).format(d), "clima", DeskHome.wTemp.startsWith("-") ? "" : DeskHome.wTemp, "musica", Media.title, "volumen", Sys.audio(Orion.app).optInt("volumen"), "memoria", Sys.mem(Orion.app).optLong("libre") / 1048576 + " MB") + ")");
    }

    // ---------------- guardar entre encendidos ----------------
    /** entre encendidos solo quedan los que la persona pidio dejar fijos */
    static void persistir() { JSONArray a = new JSONArray(); for (Obra o : obras.values()) if (o.fija) a.put(json(o)); Orion.prefs.edit().putString("ia_lienzo", a.toString()).apply(); }
    private static JSONObject json(Obra o) { return Orion.obj("nombre", o.nombre, "codigo", o.codigo, "escala", o.escala, "x", o.x, "y", o.y, "frente", o.frente, "fija", o.fija); }
    private static Obra de(JSONObject j) { Obra o = new Obra(j.optString("nombre"), j.optString("codigo")); o.escala = j.optDouble("escala", 1); o.x = j.optInt("x"); o.y = j.optInt("y"); o.frente = j.optBoolean("frente"); o.fija = j.optBoolean("fija"); return o; }
    /** deja fijo un dibujo: la limpieza automatica no lo toca */
    static boolean fijar(String n) { boolean hay = false; for (Obra o : obras.values()) if (n == null || n.isEmpty() || Cerebro.parecido(o.nombre, n) || n.matches("dibujo|cartel|texto|nombre|eso|imagen")) { o.fija = true; hay = true; } if (hay) persistir(); return hay; }
    /** un dibujo animado mantiene prendido un navegador entero: a los cinco minutos se va solo. Hilo principal */
    static void vencer(long ahora) {
        ArrayList<Obra> l = new ArrayList<>(); for (Obra o : obras.values()) if (!o.fija && ahora - o.nacio > Limpieza.VIDA) l.add(o); for (Obra o : l) { alCajon(o); obras.remove(o.nombre); final String k = o.nombre; js("O.quitar(" + q(k) + ")"); Orion.log("limpieza automática: se fue \"" + k + "\""); } if (l.isEmpty()) return;
        if (obras.isEmpty() && casa != null) casa.dibujado(false); Orion.main.postDelayed(new Runnable() { public void run() { if (obras.isEmpty()) cerrar(); } }, 900); persistir(); Orion.emit("ia_dibujos", null);
    }
    // los ultimos seis quedan como texto, sin gastar nada, por si se los quiere de vuelta
    private static java.io.File cajon() { return new java.io.File(Orion.app.getFilesDir(), "dibujos.json"); }
    private static JSONArray enCajon() { try { return new JSONArray(Orion.read(new java.io.FileInputStream(cajon()))); } catch (Exception e) { return new JSONArray(); } }
    private static void alCajon(final Obra o) { new Thread(new Runnable() { public void run() { synchronized (espera) { try { JSONArray v = enCajon(), a = new JSONArray(); for (int i = 0; i < v.length(); i++) if (!v.getJSONObject(i).optString("nombre").equals(o.nombre)) a.put(v.get(i)); a.put(json(o)); while (a.length() > 6) a.remove(0); try (java.io.FileOutputStream f = new java.io.FileOutputStream(cajon())) { f.write(a.toString().getBytes("UTF-8")); } } catch (Exception e) { Orion.log("dibujos: " + e.getMessage()); } } } }, "cajon").start(); }
    /** vuelve a poner uno de los que se fueron solos: el que se parezca o, sin nombre, el ultimo */
    static String volver(String n) { JSONArray a = enCajon(); JSONObject j = null; for (int i = a.length() - 1; i >= 0 && j == null; i--) { JSONObject x = a.optJSONObject(i); if (x != null && (n == null || n.isEmpty() || n.matches("dibujo|cartel|texto|nombre|imagen") || Cerebro.parecido(x.optString("nombre"), n))) j = x; } if (j == null) return null; Obra o = de(j); o.fija = false; return poner(o, true) == null ? o.nombre : ""; }
    static void restaurar() { Orion.main.post(new Runnable() { public void run() { cerrar(); obras.clear(); } }); final JSONArray a; try { a = new JSONArray(Orion.str("ia_lienzo", "[]")); } catch (Exception e) { return; } if (a.length() == 0) return;
        new Thread(new Runnable() { public void run() { Cerebro.esperar(5000); for (int i = 0; i < a.length(); i++) { JSONObject j = a.optJSONObject(i); if (j == null) continue; Obra o = de(j); poner(o, false); } } }, "lienzo").start(); }

    /** letras gigantes sin pasar por la IA: salen al instante y siempre bien */
    static String letras(String t, String estilo, String color, String lugar) {
        String e = com.orioncodelabs.ia.Dicc.norm(estilo == null ? "" : estilo); String[][] m = {{"neon", "neon"}, {"crom", "cromo"}, {"metal", "cromo"}, {"plat", "cromo"}, {"oro", "oro"}, {"dorad", "oro"}, {"fueg", "fuego"}, {"llam", "fuego"}, {"hiel", "hielo"}, {"congel", "hielo"}, {"holo", "holo"}, {"glit", "glitch"}, {"hack", "glitch"}, {"3d", "tres_d"}, {"tres", "tres_d"}, {"graf", "graffiti"}, {"depor", "deportivo"}, {"futbol", "deportivo"}, {"galax", "galaxia"}, {"espac", "galaxia"}, {"eleg", "elegante"}, {"pixel", "pixel"}, {"retro", "pixel"}};
        String es = null; for (String[] x : m) if (e.contains(x[0])) { es = x[1]; break; } if (es == null) { String[] az = {"cromo", "neon", "tres_d", "galaxia", "oro", "deportivo"}; es = az[(int) (Math.random() * az.length)]; }
        String c = color == null || color.isEmpty() ? null : Cerebro.color(color); StringBuilder b = new StringBuilder("// nombre: " + t.replaceAll("[\\r\\n]", " ") + "\ntexto(" + q(t) + ",{estilo:'" + es + "',alto:Z.h,ancho:Z.w"); if (c != null) b.append(",color:'").append(c).append('\''); b.append(",entrada:'").append(es.equals("neon") ? "aparecer" : es.equals("holo") || es.equals("glitch") ? "barrido" : es.equals("tres_d") || es.equals("deportivo") ? "caer" : "zoom").append("'});");
        if (es.matches("cromo|oro|deportivo|tres_d")) b.append("\nparticulas({tipo:'chispas',cantidad:46});"); if (es.equals("holo") || es.equals("glitch")) b.append("\nparticulas({tipo:'datos',cantidad:40,color:'#2b7bff'});"); return b.toString();
    }
}
