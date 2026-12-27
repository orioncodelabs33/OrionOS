package com.orioncodelabs.boot;

import android.app.SearchManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.net.Uri;

import com.orioncodelabs.ia.Dicc;
import com.orioncodelabs.ia.Ia;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * El cerebro de Orion en la TV. Una orden pasa por tres caminos: diccionario local (sin internet), IA (primer nodo y, de respaldo, el segundo)
 * y creacion (la IA disena un dibujo, un panel o un fondo). Solo puede hacer las acciones del diccionario.
 */
final class Cerebro {
    interface Listo { void fin(JSONObject r); }
    static final class R { boolean ok = true; String di, voz, dato; R() { } static R dato(String s) { R r = new R(""); r.dato = s; return r; } R(String voz) { this.voz = voz; } static R di(String s) { R r = new R(); r.di = s; return r; } static R di2(String voz, String s) { R r = new R(voz); r.di = s; return r; } static R mal(String voz, String s) { R r = new R(voz); r.ok = false; r.di = s; return r; } }

    static Ia ia; static Dicc dicc;
    static volatile String estado = "reposo", texto = "";
    static final List<String[]> charla = new ArrayList<>();       // memoria corta {rol, texto}
    static final List<JSONObject> historial = new ArrayList<>();  // para mostrar en pantalla
    private static final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private static List<Dicc.Orden> pendiente; private static long pendienteHasta;

    static synchronized void init(Context c) {
        if (ia != null) return;
        Orion.init(c); Voz.init(c);
        ia = new Ia(new Ia.Almacen() {
            public String leer(String k, String d) { return Orion.app.getSharedPreferences("ia", Context.MODE_PRIVATE).getString(k, d); }
            public void guardar(String k, String v) { Orion.app.getSharedPreferences("ia", Context.MODE_PRIVATE).edit().putString(k, v).apply(); if (k.endsWith(".estado") || k.endsWith(".clave") || k.endsWith(".modelo")) Orion.emit("ia_claves", null); }
        });
        Ia.registro = new Ia.Registro() { public void anota(String s) { Orion.log("nodos: " + s); } };
        try { dicc = new Dicc(Orion.read(Orion.app.getAssets().open("ia/diccionario.json"))); } catch (Exception e) { Orion.log("diccionario: " + e.getMessage()); }
    }

    static void poner(String e, String t) { estado = e; texto = t == null ? "" : t; Orion.emit("ia", Orion.obj("t", "ia", "estado", e, "texto", texto)); }
    static JSONObject ver() { return Orion.obj("estado", estado, "texto", texto, "lista", ia.lista(), "confirma", pendiente != null && System.currentTimeMillis() < pendienteHasta); }

    /** aviso propio de Orion (temporizador, recordatorio) */
    static void avisar(String voz, String t) { String s = t == null ? Voz.texto(voz) : t; poner("hablando", s); Capa.hablar("hablando", s); if (t == null || Voz.raw(voz) != 0) Voz.frase(voz); else Voz.decir(t); luego(); anotar("orion", s, "aviso"); }
    private static void luego() { Orion.main.postDelayed(new Runnable() { public void run() { if (Voz.hablando) { Orion.main.postDelayed(this, 600); return; } if ("hablando".equals(estado)) poner("reposo", texto); } }, 1800); }
    private static void anotar(String quien, String t, String via) { hablado = android.os.SystemClock.elapsedRealtime(); synchronized (historial) { historial.add(Orion.obj("de", quien, "texto", t, "via", via, "ts", System.currentTimeMillis())); while (historial.size() > 24) historial.remove(0); } Orion.emit("ia_hist", null); }

    // ---------------- entrada de ordenes ----------------
    /** cuando se pidio lo ultimo */
    static volatile long ultima = -99999;
    static void orden(final String frase, final Listo cb) {
        ultima = android.os.SystemClock.elapsedRealtime();
        init(Orion.app); final String f = frase == null ? "" : frase.trim();
        if (f.isEmpty()) { if (cb != null) cb.fin(Orion.obj("texto", "")); return; }
        final int mia = ++vez; anotar("yo", f, ""); Oreja.suelta(); Voz.callar();
        // si la orden anterior todavia esta pensando, tiene un momento mas para terminar; despues se corta sola y sigue esta
        if (enCurso != 0) Orion.main.postDelayed(new Runnable() { public void run() { if (enCurso != 0 && enCurso < mia && vez == mia) ia.cortar(); } }, 1800);
        hilo.execute(new Runnable() { public void run() {
            JSONObject r; MIA.set(mia); enCurso = mia;
            Viaje.despertar(); Consola.empieza(f); try { r = resolver(f); } catch (Throwable e) { Orion.log("orion: " + e); r = responder(R.mal("fallo", Voz.texto("fallo")), new JSONArray(), "local", ""); }
            finally { enCurso = 0; MIA.remove(); }
            Consola.termina(r); if (cb != null) cb.fin(r);
        }});
    }
    private static final ThreadLocal<Integer> MIA = new ThreadLocal<>();
    /** llego una orden mas nueva que la que esta haciendo este hilo */
    private static boolean vieja() { Integer m = MIA.get(); return m != null && m != vez; }

    private static JSONObject resolver(String f) throws Exception {
        frase = f;
        String n = Dicc.norm(f);
        if (pendiente != null) {
            List<Dicc.Orden> p = pendiente; boolean vale = System.currentTimeMillis() < pendienteHasta; pendiente = null;
            if (vale && n.matches("^(si|dale|confirmo|confirmado|ok|obvio|hacelo|claro|afirmativo).*")) return ejecutar(p, null, "local", "", true);
            if (vale && n.matches("^(no|cancela|deja|negativo|mejor no).*")) return responder(new R("cancelado"), new JSONArray(), "local", "");
        }
        if (n.isEmpty()) return responder(new R("escucho"), new JSONArray(), "local", "");
        JSONArray ru = rutina(n); if (ru != null) return ejecutar(aOrdenes(ru), new R("rutina_on"), "local", "", false);
        List<Dicc.Orden> rf = Reflejo.ver(n, f, dicc); if (rf == null && Ajustes.reciente() && VOLVER.matcher(n).matches()) { rf = new ArrayList<>(); rf.add(new Dicc.Orden("tv.ajuste", Orion.obj("clave", "deshacer", "valor", ""))); }
        if (rf == null && (n.matches("^(?:dibuja|dibujame|dibujar|hace|haceme|crea|creame|quiero un dibujo de) .+") || n.matches("^(?:pone|poneme|mostra|mostrame|quiero(?: ver)?) .+ en (?:toda )?(?:la )?(?:pantalla|tele|tv)$")) && Lienzo.componer(f, true) != null) { rf = new ArrayList<>(); rf.add(new Dicc.Orden("crear.dibujo", Orion.obj("descripcion", f))); }
        if (rf != null) { recordar(f, "hecho: " + rf); return ejecutar(rf, null, "local", "", false); } // ordenes exactas: en el acto y sin gastar
        boolean conIa = ia.lista();
        if (!conIa || !Orion.flag("ia_siempre", true)) { List<Dicc.Orden> l = dicc.resolver(f); if (l != null) return ejecutar(l, null, "local", "", false); }
        if (!conIa) return responder(R.mal("clave_mal", "Para entender eso necesito una llave de inteligencia artificial. Se carga en Orión › Llaves o en la app del celular."), new JSONArray(), "local", "");
        return agente(f);
    }

    private static volatile long hablado = android.os.SystemClock.elapsedRealtime();
    /** la charla se olvida sola cuando pasa un rato sin hablar: el proximo pedido arranca liviano */
    static void descansar(long ms) { if (android.os.SystemClock.elapsedRealtime() - hablado < ms || !"reposo".equals(estado)) return; boolean habia; synchronized (historial) { habia = !historial.isEmpty(); historial.clear(); } synchronized (charla) { habia |= !charla.isEmpty(); charla.clear(); } if (habia) { Orion.log("limpieza automática: charla"); Orion.emit("ia_hist", null); } }
    static void olvidar() { vez++; if (ia != null) ia.cortar(); synchronized (historial) { historial.clear(); } synchronized (charla) { charla.clear(); } Orion.emit("ia_hist", null); }
    private static volatile int vez; private static volatile int enCurso;
    /** llego una orden mas nueva */
    static boolean cortada() { return vieja() || enCurso != 0 && enCurso != vez; }
    /**
     * La IA piensa, actua, mira el resultado y sigue hasta terminar (hasta 7 vueltas). Si no hay internet o cupo,
     * las ordenes comunes igual se cumplen con el diccionario propio.
     */
    private static JSONObject agente(String f) throws Exception {
        poner("pensando", ""); Capa.hablar("pensando", "");
        List<String[]> ms; synchronized (charla) { ms = new ArrayList<>(charla); } ms.add(new String[]{"user", f});
        JSONArray hechas = new JSONArray(); String di = "", prov = "", modelo = "", voz = null; R mala = null; long t0 = System.currentTimeMillis(); boolean huboDatos = false;
        for (int v = 0; v < 8 && System.currentTimeMillis() - t0 < 100000; v++) {
            if (v > 0 && vieja()) return Orion.obj("texto", di, "acciones", hechas, "ok", true, "prov", prov, "modelo", modelo, "cortada", true); // el primer paso siempre se cumple; los siguientes ceden ante una orden nueva
            Ia.Respuesta re;
            try { re = pensar(ms); }
            catch (java.io.IOException e) {
                if (e instanceof Ia.Cortada) { List<Dicc.Orden> l = Reflejo.aproximado(Dicc.norm(f), f, dicc); if (v == 0 && l != null) return ejecutar(l, null, "local", "", false); return Orion.obj("texto", di, "acciones", hechas, "ok", true, "prov", prov, "modelo", modelo, "cortada", true); }
                Orion.log("orion: sin IA (" + ia.ultimo + ")"); if (v > 0) { mala = R.mal("limite", "Me quedé a mitad de camino: " + ia.ultimo + "."); break; }
                List<Dicc.Orden> l = dicc.resolver(f); if (l == null) l = Reflejo.aproximado(Dicc.norm(f), f, dicc); if (l != null) return ejecutar(l, null, "local", "", false);
                int c = e instanceof Ia.Falla ? ((Ia.Falla) e).codigo : 0;
                return responder(c == 429 ? R.mal("limite", Voz.texto("limite")) : c == 401 || c == 403 ? R.mal("clave_mal", ia.ultimo) : c > 0 ? R.mal("fallo", ia.ultimo) : R.mal("sin_internet", Voz.texto("sin_internet")), new JSONArray(), "error", "");
            }
            prov = re.prov; modelo = re.modelo; Consola.vuelta(re); Orion.log("orion: vuelta " + (v + 1) + " " + re.modelo + " en " + re.ms + " ms, " + re.tokens + " tokens" + (re.intentos > 1 ? ", intento " + re.intentos : ""));
            JSONObject j; try { j = Ia.json(re.texto); } catch (Exception e) { j = Orion.obj("di", re.texto); }
            String d = j.optString("di").replaceAll("\\b(?i)(pon|abr|sub|hac|escrib|encend|reproduc)endo\\b", "$1iendo").replaceAll("(?:\\s*(?:…|\\.\\.\\.)\\s*){2,}", "… ").trim(); if (!d.isEmpty()) di = d; boolean seguir = j.optBoolean("seguir"); List<Dicc.Orden> os = aOrdenes(j.optJSONArray("acciones"));
            if (os.isEmpty()) break;
            for (Dicc.Orden o : os) if (dicc.acciones.get(o.id).confirma) { recordar(f, d); return ejecutar(os, null, prov, modelo, false); }
            if (seguir && !di.isEmpty()) { poner("pensando", di); Capa.hablar("pensando", di); }
            StringBuilder res = new StringBuilder("RESULTADOS:\n"); boolean datos = false; mala = null;
            for (int i = 0; i < os.size() && (v == 0 || !vieja()); i++) {
                Dicc.Orden o = os.get(i); R r; try { r = hacer(o); } catch (Throwable e) { Orion.log("orion " + o.id + ": " + e); r = R.mal("fallo", String.valueOf(e.getMessage())); }
                if (r == null) r = new R(); hechas.put(o.id); Orion.log("orion hace " + o.id + (o.p.length() > 0 ? " " + Ojos.corto(o.p.toString(), 90) : "") + (r.ok ? "" : " (falló)"));
                if (!r.ok) mala = r; if (r.dato != null) datos = true;
                if (r.ok && voz == null) voz = r.voz != null ? r.voz : dicc.acciones.get(o.id).voz;
                res.append("- ").append(o.id).append(": ").append(r.dato != null ? r.dato : !r.ok ? "FALLÓ. " + (r.di == null ? "" : r.di) : "hecho" + (r.di != null ? ". " + r.di : "")).append('\n');
                if (i + 1 < os.size() || (seguir || datos) && !vieja()) { boolean abre = o.id.startsWith("app.") && !o.id.equals("app.atras") || o.id.startsWith("entrada") || o.id.startsWith("ajustes") || o.id.startsWith("seccion") || o.id.equals("youtube.poner"); esperar(abre ? 2600 : o.id.startsWith("pantalla.tocar") || o.id.startsWith("texto") || o.id.equals("tecla") ? 1300 : 250); }
            }
            huboDatos |= datos; if (!seguir && !datos && mala == null) break;
            ms.add(new String[]{"assistant", re.texto}); ms.add(new String[]{"user", res + "Si el pedido ya está cumplido, respondé con acciones [] y en di la respuesta final para la persona. Si falta algo, seguí."});
        }
        recordar(f, di.isEmpty() ? hechas.toString() : di);
        R fin = new R(); fin.ok = mala == null || !di.isEmpty(); if (mala != null && di.isEmpty()) { fin.di = mala.di; fin.voz = mala.voz; fin.ok = false; } else { fin.di = di; fin.voz = hechas.length() > 0 && !huboDatos && mala == null ? voz : null; if (hechas.length() > 2 && fin.voz != null && !fin.voz.isEmpty()) fin.voz = "listo"; if (fin.voz != null && fin.voz.isEmpty() && !(hechas.length() == 1 && "entrada.pc".equals(hechas.optString(0)))) fin.voz = hechas.length() == 1 && di.length() > 60 ? null : "enseguida"; }
        return responder(fin, hechas, prov, modelo);
    }
    /** una respuesta sirve si es un JSON que dice algo o pide alguna accion que existe; si no, contesta otro modelo */
    private static final Ia.Filtro SIRVE = new Ia.Filtro() { public boolean sirve(String t) { try { JSONObject j = Ia.json(t); return !j.optString("di").trim().isEmpty() || !aOrdenes(j.optJSONArray("acciones")).isEmpty(); } catch (Exception e) { return false; } } };
    /** pregunta a los nodos. Si uno falla contesta el siguiente; si todos descansan unos segundos, espera en vez de rendirse */
    private static Ia.Respuesta pensar(List<String[]> ms) throws java.io.IOException {
        String s = sistema(); java.io.IOException u = null;
        for (int i = 0; i < 3; i++) {
            try { return ia.pedir(Ia.ORDEN, s, ms, true, 900, SIRVE); } catch (java.io.IOException e) { u = e; int c = e instanceof Ia.Falla ? ((Ia.Falla) e).codigo : 0; if (c == 401 || c == 0 && i > 0) throw e; }
            long w = ia.enfria(Ia.ORDEN); if (i == 2 || w > 16000) break; poner("pensando", "Un momento, señor…"); Capa.hablar("pensando", "Un momento, señor…"); esperar(Math.max(700, w + 250));
        }
        throw u;
    }
    static volatile String frase = "";
    private static final java.util.regex.Pattern VOLVER = java.util.regex.Pattern.compile("^(?:dejalo|dejala|deja|ponelo|ponela|volvelo|volvela|volve a dejarlo|volve a ponerlo|volvelo a poner|que quede|como) ?(?:todo |eso )?(?:como )?(?:estaba|antes)(?: antes)?$|^(?:deshace|deshacelo|deshacer|deshace eso|deshace el cambio|volve atras (?:el|ese) cambio|cancela (?:el|ese) cambio)$");
    private static void recordar(String yo, String el) { synchronized (charla) { charla.add(new String[]{"user", yo}); charla.add(new String[]{"assistant", el}); while (charla.size() > 12) charla.remove(0); } }

    static List<Dicc.Orden> aOrdenes(JSONArray a) {
        List<Dicc.Orden> l = new ArrayList<>();
        if (a != null) for (int i = 0; i < a.length() && l.size() < 10; i++) { JSONObject o = a.optJSONObject(i); if (o == null) continue; String id = o.optString("id").replaceAll("\\(.*", "").trim(); if (dicc.acciones.containsKey(id)) { JSONObject p = o.optJSONObject("p"); l.add(new Dicc.Orden(id, p == null ? o.optJSONObject("parametros") : p)); } else Orion.log("orion: la IA pidió una acción que no existe: " + id); }
        return l;
    }

    /** ejecuta la lista en orden; lo que apaga o borra pide un "si" antes */
    private static JSONObject ejecutar(List<Dicc.Orden> l, R base, String prov, String modelo, boolean confirmado) {
        if (!confirmado) for (Dicc.Orden o : l) if (dicc.acciones.get(o.id).confirma) { pendiente = l; pendienteHasta = System.currentTimeMillis() + 30000; R r = new R("confirmar"); r.di = "¿Confirma, señor? " + (o.id.equals("tv.apagar") ? "Voy a apagar el televisor." : "Voy a borrarlo."); JSONObject j = responder(r, new JSONArray(), prov, modelo); try { j.put("confirma", true); } catch (Exception ignored) { } return j; }
        JSONArray hechas = new JSONArray(); R ult = null, mala = null; String di = null, voz = null;
        for (int i = 0; i < l.size(); i++) {
            Dicc.Orden o = l.get(i); R r;
            try { r = hacer(o); } catch (Throwable e) { Orion.log("orion " + o.id + ": " + e); r = R.mal("fallo", Voz.texto("fallo")); }
            if (r == null) r = new R();
            if (r.voz == null && r.ok && r.di == null) r.voz = dicc.acciones.get(o.id).voz;
            hechas.put(o.id); if (!r.ok && mala == null) mala = r; if (voz == null && r.ok) voz = r.voz; if (r.dato != null && r.di == null) r.di = r.dato; if (r.di != null) di = di == null ? r.di : di + " " + r.di; ult = r;
            Orion.log("orion hace " + o.id + (r.ok ? "" : " (falló)"));
            if (i + 1 < l.size()) esperar(l.get(i).id.startsWith("app.") || l.get(i).id.startsWith("entrada") ? 1600 : 350);
        }
        R f = new R(); f.ok = mala == null; f.voz = mala != null ? mala.voz : base != null && base.voz != null ? base.voz : l.size() > 1 && voz != null ? (l.size() > 2 ? "listo" : voz) : voz; f.di = mala != null ? mala.di : di != null ? di : base != null && base.di != null && !base.di.isEmpty() ? base.di : null;
        // si la IA redacto algo pero hay una frase grabada para esa accion, suena la grabada (misma voz) y se muestra lo redactado
        return responder(f, hechas, prov, modelo);
    }

    private static JSONObject responder(R r, JSONArray hechas, String prov, String modelo) {
        if ((r.di == null || r.di.isEmpty()) && r.voz != null && !r.voz.isEmpty()) r.voz = Voz.variante(r.voz); // lo escrito y lo dicho son la misma frase
        String t = r.di != null && !r.di.isEmpty() ? r.di : Voz.texto(r.voz);
        if (t.isEmpty() && hechas.length() > 0) t = "Listo, señor.";
        boolean mudo = hechas.length() == 1 && ("tecla".equals(hechas.optString(0)) || "app.atras".equals(hechas.optString(0)));
        if (!mudo) { poner("hablando", t); Capa.hablar("hablando", t); if (r.voz != null && (r.voz.isEmpty() || Voz.raw(r.voz) != 0 || hechas.length() > 0 && r.ok)) Voz.frase(r.voz); else Voz.decir(t, !r.ok ? "accion_mal" : hechas.length() == 0 ? (t.length() > 70 ? "pregunta" : "charla_ok") : r.dato != null || t.length() > 60 ? "pantalla_lee" : "accion_ok"); luego(); }
        else poner("reposo", "");
        anotar("orion", t, prov.equals("local") ? "local" : prov);
        return Orion.obj("texto", t, "acciones", hechas, "ok", r.ok, "prov", prov, "modelo", modelo);
    }
    /** en el hilo de las ordenes, la espera se acorta si llego otra */
    static void esperar(long ms) { long f = android.os.SystemClock.uptimeMillis() + ms, q; boolean o = MIA.get() != null; try { while ((q = f - android.os.SystemClock.uptimeMillis()) > 0) { if (o && vieja() && q > 260) { Thread.sleep(260); return; } Thread.sleep(o ? Math.min(60, q) : q); } } catch (Exception ignored) { } }

    // ---------------- lo que sabe la IA ----------------
    static String sistema() {
        StringBuilder s = new StringBuilder("Sos Orión, la inteligencia artificial que maneja la TV y el sistema OrionOS" + (Orion.cfg.optString("operador").isEmpty() ? "" : " de " + Orion.cfg.optString("operador")) + ". Voz masculina, español rioplatense, seguro, cordial y breve; " + (Voz.neutro() ? "tratás a la persona de usted, sin decirle señor ni señora" : "lo tratás de \"señor\"") + ".\n"
                + "La persona te habla por voz o te escribe: puede haber errores de transcripción (ej. \"sinerril\" = CineReel, \"yutub\" = YouTube). Entendé la intención y cumplila usando tu criterio: tenés libertad total para manejar la TV y el inicio.\n"
                + "Respondé SOLO un objeto JSON: {\"di\":\"frase para la persona\",\"acciones\":[{\"id\":\"...\",\"p\":{...}}],\"seguir\":false}\n"
                + "- Usá solo las acciones de la lista, con esos parámetros, en el orden en que deben pasar. Podés encadenar todas las que hagan falta.\n"
                + "- Cumplí solo el último mensaje: lo anterior ya está hecho, no lo repitas.\n"
                + "- seguir:true cuando necesites ver el resultado para continuar; te van a llegar los RESULTADOS y seguís. Con datos (clima, noticias, pantalla, info) siempre te vuelven los resultados: contestá con ellos.\n"
                + "- Para manejar una app por dentro (entrar a algo, elegir, buscar): app.abrir, después pantalla.ver, y con lo que veas pantalla.tocar o texto.escribir. Si no deja leer, pantalla.mirar y tecla. Si algo falla, probá otro camino antes de rendirte.\n"
                + "- Música o videos NUEVOS: youtube.poner con canción y artista; ya reproduce solo. Si piden algo sin nombre (\"algo tranquilo\"), elegí vos.\n"
                + "- Lo que YA está sonando: \"de nuevo\", \"otra vez\", \"repetilo\" → medios.repetir (nunca busques eso como canción). \"andá al minuto 1:40\" → medios.ir {tiempo:\"1:40\"}. \"adelantá 30 segundos\" → medios.saltar {segundos:30}.\n"
                + "- Anuncios o publicidad: solo medios.omitir_anuncio. Nunca uses tecla ok ni pantalla.tocar para eso: pausan el video.\n"
                + "- Nombres, frases o carteles (\"dibujá LAUTARO 33\", \"escribí feliz cumple\"): crear.texto con el texto exacto y un estilo que combine. Cualquier otro dibujo, escena, animación, mascota o varios objetos: crear.dibujo con una descripción visual detallada (qué, cuántos, dónde, colores, movimiento). Se integran solos en la pantalla de inicio, sin taparla. Paneles con datos: crear.widget. Fondo del inicio: fondo.crear.\n"
                + "- Cambiar la propia TV: tv.ajuste. Si anda lenta o piden limpiar caché o memoria: tv.limpiar. Protector de pantalla o viaje por el espacio: viaje.ver.\n"
                + "- Todo lo del inicio (poner, sacar o volver a poner reloj, fecha, notas, música, sistema, red, esfera, íconos, apps, nombre): launcher.cambiar, una acción por cambio. crear.quitar es solo para lo que dibujaste vos.\n"
                + "- Ejemplos: \"llamame Neo\" → launcher.cambiar {clave:nombre, valor:Neo}. \"no me digas señor\" → launcher.cambiar {clave:trato, valor:neutro}. \"poné las notas de nuevo\" → launcher.cambiar {clave:widget_notas, valor:si}. \"poné X de Y\" → youtube.poner {busqueda:X Y}. \"sacá eso que dibujaste\" → crear.quitar. \"hacé 10 robots por toda la pantalla\" → crear.dibujo.\n"
                + "- di: máximo 18 palabras si es una orden; hasta 60 si te preguntan algo. Sin emojis, sin markdown, natural para decir en voz alta. No digas que hiciste algo que no está en acciones.\n"
                + "- Tu temperatura, tus consultas o cómo estás de cupo: ia.temperatura (nunca inventes ese dato).\n"
                + "- Datos de hoy: usá clima.decir, noticias.leer o info.buscar en vez de inventar. Si de verdad no existe forma de cumplir, pedido.anotar.\n");
        s.append("Ahora: ").append(new SimpleDateFormat("EEEE d 'de' MMMM yyyy, HH:mm", new Locale("es", "AR")).format(new Date())).append(". En pantalla: ").append(nombreApp(Orion.fgPkg)).append(".");
        if (Media.current != null && !Media.title.isEmpty()) s.append(" Suena: ").append(Ojos.corto(Media.title, 60)).append(" (").append(Media.appName).append(Media.playing ? ")" : ", en pausa)").append('.'); s.append(" Volumen: ").append(Sys.audio(Orion.app).optInt("volumen")).append(".\n");
        s.append("Apps: "); int k = 0; for (String[] a : apps()) { if (k++ > 0) s.append(", "); s.append(a[1]); if (k > 26) break; } s.append(".\n");
        JSONObject ru = rutinas(); if (ru.length() > 0) { s.append("Rutinas: "); for (Iterator<String> it = ru.keys(); it.hasNext(); ) s.append(it.next()).append(it.hasNext() ? ", " : ".\n"); }
        if (!ultimaMusica().isEmpty()) s.append("Lo último que pidió escuchar o ver: ").append(ultimaMusica()).append(".\n");
        if (!Lienzo.obras.isEmpty()) s.append("Dibujaste en pantalla: ").append(Lienzo.obras.keySet().toString().replaceAll("[\\[\\]]", "")).append(".\n");
        if (!Capa.dibujos.isEmpty()) s.append("Creaste en pantalla: ").append(Capa.dibujos.keySet().toString().replaceAll("[\\[\\]]", "")).append(".\n");
        JSONArray re = recuerdos(); if (re.length() > 0) { s.append("Sabés de la persona: "); for (int i = Math.max(0, re.length() - 15); i < re.length(); i++) s.append(re.optString(i)).append("; "); s.append('\n'); }
        return s.append("Acciones, con sus parámetros entre paréntesis (nro = número, si/no = true/false, [pasos] = lista de {id,p}):\n").append(dicc.catalogo).toString();
    }
    /** nombres propios que ayudan a Whisper a escribir bien */
    static String pista() { StringBuilder s = new StringBuilder("Orión, OrionOS, CineReel, YouTube, Netflix, HDMI, launcher"); for (String[] a : apps()) if (s.length() < 420) s.append(", ").append(a[1]); return s.append('.').toString(); }
    static final String CHARLA = "Sos Orión, una inteligencia artificial creada por OrionCodeLabs33. Hablás en español rioplatense, claro y amable. Contestás preguntas y dudas de cualquier tema. Sé preciso: si no sabés algo o puede haber cambiado, decilo. No tenés internet en vivo ni controlás la TV en este chat. Usá texto simple, con listas cortas si ayudan.";
    /** chat libre: no toca la TV */
    static JSONObject charlar(JSONArray msgs) throws Exception {
        init(Orion.app); List<String[]> l = new ArrayList<>(); for (int i = Math.max(0, msgs.length() - 14); i < msgs.length(); i++) { JSONObject m = msgs.getJSONObject(i); l.add(new String[]{"assistant".equals(m.optString("rol")) ? "assistant" : "user", m.optString("texto")}); }
        try { Ia.Respuesta r = ia.pedir(Ia.CHARLA, CHARLA, l, false, 1200); return Orion.obj("texto", r.texto, "prov", r.prov, "modelo", r.modelo); } catch (java.io.IOException e) { throw new Exception(ia.ultimo.isEmpty() ? "Sin conexión a internet" : ia.ultimo); }
    }

    // ---------------- acciones ----------------
    private static final String SIN = "Necesito que el servicio OrionOS esté activo en Accesibilidad.";
    private static R tecla(String k) { return OrionAccessService.key(k) ? new R() : R.mal(null, SIN); }
    private static boolean si(JSONObject p) { return p.optBoolean("activo", true); }

    static R hacer(Dicc.Orden o) throws Exception {
        final JSONObject p = o.p; final Context c = Orion.app;
        if (Capa.enNegro() && !o.id.equals("pantalla.negro") && !o.id.startsWith("volumen") && !o.id.startsWith("medios") && !o.id.equals("charla")) Capa.negro(false);
        if (o.id.startsWith("volumen.")) Ajustes.anotar("vol", "nivel", String.valueOf(Sys.audio(c).optInt("volumen"))); else if (!o.id.matches("pantalla\\.brillo|tv\\.ajuste|tv\\.info|hora\\.decir|ia\\..*")) Ajustes.olvidar();
        if (CAMBIA.matcher(o.id).matches() && !Dicc.norm(o.p.toString()).contains("youtube")) Yt.soltar();
        switch (o.id) {
            case "pantalla.negro": Orion.main.postDelayed(new Runnable() { public void run() { Capa.negro(true); } }, 1500); return null;
            case "pantalla.prender": Capa.negro(false); return null;
            case "pantalla.brillo": { Ajustes.anotar("capa", "brillo", String.valueOf(Capa.nivelBrillo())); int v = p.has("nivel") ? p.optInt("nivel") : Capa.nivelBrillo() + (p.optString("dir").startsWith("b") ? -25 : 25); Capa.brillo(v); return new R(p.has("nivel") ? "listo" : p.optString("dir").startsWith("b") ? "brillo_baja" : "brillo_sube"); }
            case "tv.apagar": Orion.main.postDelayed(new Runnable() { public void run() { OrionAccessService.key("sleep"); } }, 2600); return null;
            case "tv.apagar_en": { long s = p.opt("minutos") instanceof Number ? p.optLong("minutos") * 60 : Dicc.segundos(p.optString("minutos")); if (s <= 0) return R.mal("no_entendi", null); Orion.sleepAt = 0; int m = (int) Math.max(1, Math.round(s / 60.0)); Orion.setSleep(m); return R.di2("", "La TV se apaga en " + dur(m * 60L) + "."); }
            case "tv.cancelar_apagado": Orion.setSleep(0); return null;
            case "volumen.subir": for (int i = 0; i < 3; i++) Orion.volume(1); return null;
            case "volumen.bajar": for (int i = 0; i < 3; i++) Orion.volume(-1); return null;
            case "volumen.poner": Orion.setVolumePct(p.optInt("nivel", 30)); return R.di2("listo", "Volumen al " + p.optInt("nivel", 30) + " por ciento.");
            case "volumen.silenciar": Orion.volume(0); return null;
            case "medios.pausa": if (Media.current != null) Media.cmd("pause"); else OrionAccessService.key("playpause"); return null;
            case "medios.play": if (Media.current != null) Media.cmd("play"); else OrionAccessService.key("playpause"); return null;
            case "medios.siguiente": Media.cmd("next"); return null;
            case "medios.anterior": Media.cmd("prev"); return null;
            case "medios.adelantar": return tecla("ff");
            case "medios.retroceder": return tecla("rew");
            case "medios.omitir_anuncio": return Anuncio.pedir();
            case "medios.repetir": return repetir();
            case "medios.ir": return irA(p.has("tiempo") ? p.optString("tiempo") : p.optString("minuto"));
            case "viaje.ver": if (!Viaje.abrir(c)) return R.mal("fallo", null); return new R("viaje");
            case "tv.limpiar": { JSONObject l = Limpieza.limpiar(true); return R.di2("liberar", Limpieza.frase(l)); }
            case "tv.ajuste": return Ajustes.poner(p.optString("clave"), p.opt("valor") == null ? "" : String.valueOf(p.opt("valor")));
            case "tv.info": return R.dato(Ajustes.info());
            case "ia.temperatura": { StringBuilder b = new StringBuilder("Total: " + ia.temperaturaTotal().optInt("grados") + " grados."); for (String q : ia.orden()) { JSONObject a = ia.temperatura(q); b.append(' ').append(ia.nombre(q)).append(": ").append(a.optInt("grados")).append(" grados, ").append(a.optString("nivel")).append(". ").append(Termo.detalle(a)).append('.'); } return R.dato(b.toString()); }
            case "crear.texto": return letras(p.optString("texto"), p.optString("estilo"), p.optString("color"), p.optString("lugar"));
            case "youtube.poner": return youtube(p.optString("busqueda"));
            case "app.buscar": return buscarEn(p.optString("app"), p.optString("texto"));
            case "app.abrir": { String[] a = app(p.optString("app")); if (a == null) return R.mal("app_falta", "No encontré " + p.optString("app") + " entre las apps instaladas."); if (!abrir(a[0])) return R.mal("fallo", null); String v = Orion.voiceFor(a[0]); return v != null ? new R(v) : a[0].equals("com.cine.reel") ? new R("cinereel") : R.di2("app", "Abriendo " + a[1] + "."); }
            case "app.inicio": Orion.home(c, null, null); return null;
            case "app.atras": return tecla("back");
            case "entrada.pc": Orion.home(c, "launch", "pc"); return R.di2("", "Arrancando el sistema, señor.");
            case "entrada.hdmi": { int n = p.optInt("numero", 1); String e = Tele.entrada(n); if (e == null) { int k = Tele.hdmi().size(); return R.mal("accion_mal", k == 0 ? "Este equipo no tiene entradas HDMI." : "Esta TV tiene " + k + " entradas HDMI. No existe la " + n + "."); } Orion.switchInput(c, e); return R.di2(n == 1 ? "v_hdmi1" : n < 4 ? "hdmi" + n : "listo", "Cambiando a " + Tele.nombreEntrada(e) + "."); }
            case "tecla": { String d = p.optString("dir"); String k = d.startsWith("arr") ? "up" : d.startsWith("aba") ? "down" : d.startsWith("izq") ? "left" : d.startsWith("der") ? "right" : "ok"; int n = Math.max(1, Math.min(12, p.optInt("veces", 1))); R r = null; for (int i = 0; i < n; i++) { r = tecla(k); if (n > 1) esperar(180); } return r; }
            case "texto.escribir": return OrionAccessService.typeText(p.optString("texto"), p.optBoolean("enviar", true)) ? null : R.mal("sin_campo", Voz.texto("sin_campo"));
            case "modo.cine": Orion.setFlag("cine_auto", si(p)); return new R(si(p) ? "cine_on" : "cine_off");
            case "modo.noche": if (si(p) && Orion.num("filtro", 0) == 0) Orion.setNum("filtro", 30); Orion.setStr("noche", si(p) ? "on" : "off"); return new R(si(p) ? "v_noche" : "noche_off");
            case "modo.invitado": if (!si(p) && Orion.hasPin()) return R.di("Para salir del modo invitado hace falta el PIN en la TV."); Orion.setFlag("invitado", si(p)); return new R(si(p) ? "v_invitado_on" : "v_invitado_off");
            case "timer.crear": { long s = p.opt("duracion") instanceof Number ? p.optLong("duracion") * 60 : Dicc.segundos(p.optString("duracion")); if (s <= 0 || s > 86400) return R.mal("no_entendi", "¿De cuánto tiempo el temporizador?"); Capa.timer(s, p.optString("nombre")); return R.di2("timer_inicio", "Temporizador de " + dur(s) + "."); }
            case "timer.cancelar": return Capa.cancelarTimers() ? null : R.di("No hay ningún temporizador en marcha.");
            case "recordatorio.crear": return recordatorio(p.optString("hora"), p.optString("texto"));
            case "hora.decir": { Locale es = new Locale("es", "AR"); Date d = new Date(); if (p.optString("que", "hora").startsWith("h")) { Calendar k = Calendar.getInstance(); return R.dato("Son las " + new SimpleDateFormat("H:mm", es).format(d) + "."); } return R.dato("Hoy es " + new SimpleDateFormat("EEEE d 'de' MMMM", es).format(d) + "."); }
            case "nota.agregar": Orion.addNote(p.optString("texto"), "nota", "Orión"); return null;
            case "nota.leer": { JSONArray n = Orion.notes(); StringBuilder b = new StringBuilder(); int k = 0; for (int i = n.length() - 1; i >= 0 && k < 5; i--) if (!n.getJSONObject(i).optBoolean("hecha")) { b.append(k++ > 0 ? ". " : "").append(n.getJSONObject(i).optString("texto")); } return R.dato(k == 0 ? "No tiene notas pendientes, señor." : "Tiene " + k + (k == 1 ? " nota: " : " notas: ") + b + "."); }
            case "nota.borrar": { JSONArray n = Orion.notes(); for (int i = n.length() - 1; i >= 0; i--) if (Dicc.norm(n.getJSONObject(i).optString("texto")).contains(Dicc.norm(p.optString("texto")))) { Orion.delNote(n.getJSONObject(i).optString("id")); return null; } return R.di("No encontré esa nota."); }
            case "fondo.cambiar": return fondoGuardado(p.optString("nombre"));
            case "fondo.crear": return crear(p.optString("descripcion"), true, null, null);
            case "fondo.anterior": { String a = Orion.str("ia_fondo_antes", ""), h = Orion.str("ia_fondo", ""); Orion.prefs.edit().putString("ia_fondo", a).putString("ia_fondo_antes", h).apply(); Orion.emit("ia_fondo", null); return null; }
            case "tema.color": { String h = color(p.optString("color")); if (h == null) return R.di("No conozco ese color. Pruebe con azul, violeta, verde, rojo, naranja, rosa o celeste."); editar("acento", h); int k = Escena.col(h, Ui.violet); editar("acento2", String.format("#%06X", Ui.mix(k, 0xFFFFFFFF, .45f) & 0xFFFFFF)); Orion.emit("ia_tema", null); return null; }
            case "inicio.reloj": Orion.setFlag("ia_reloj_grande", si(p)); Orion.emit("ia_tema", null); return new R("listo");
            case "inicio.fijar_app": return fijar(p.optString("app"), si(p));
            case "crear.dibujo": return crear(p.optString("descripcion"), false, p.optString("lugar"), null);
            case "crear.widget": return dibujar("Un panel de información moderno arriba a la derecha (unos 420x240 px, margen de 30 px), con vidrio oscuro redondeado, borde fino luminoso, íconos dibujados y textos claros que muestre: " + p.optString("descripcion") + ". Usá dato() en funciones para que se actualice solo. Dejá libre el resto de la pantalla.", null, null);
            case "crear.cambiar": return cambiar(p.optString("cambio"));
            case "crear.guardar": { String n = Dicc.norm(p.optString("nombre")); boolean f = Lienzo.fijar(n) | Capa.fijar(n); if (!f) f = Lienzo.fijar("") | Capa.fijar(""); return f ? R.di2("guardado", "Queda fijo. No lo saco hasta que me lo pidas.") : R.di("No hay nada creado en pantalla para guardar."); }
            case "crear.volver": { String n = Lienzo.volver(Dicc.norm(p.optString("nombre"))); return n == null ? R.di("No tengo ningún dibujo para volver a poner.") : n.isEmpty() ? R.mal("fallo", "No pude volver a dibujarlo.") : R.di2("listo", "Ahí está de nuevo. Si querés que quede fijo, decime guardalo."); }
            case "crear.quitar": return Capa.borrar(p.optString("nombre").isEmpty() ? null : p.optString("nombre")) ? null : R.di("No hay nada creado en pantalla.");
            case "rutina.crear": { JSONArray ps = p.optJSONArray("pasos"), ok = new JSONArray(); for (Dicc.Orden x : aOrdenes(ps)) ok.put(Orion.obj("id", x.id, "p", x.p)); String n = p.optString("nombre"); if (n.isEmpty() || ok.length() == 0) return R.di("Dígame un nombre y qué pasos tiene la rutina."); JSONObject r = rutinas(); r.put(n.toLowerCase(), ok); Orion.prefs.edit().putString("ia_rutinas", r.toString()).apply(); return R.di2("rutina_ok", "Rutina \"" + n + "\" guardada con " + ok.length() + " pasos."); }
            case "rutina.ejecutar": { JSONArray r = rutina(Dicc.norm(p.optString("nombre"))); if (r == null) return R.di("No tengo una rutina con ese nombre."); for (Dicc.Orden x : aOrdenes(r)) { if (dicc.acciones.get(x.id).confirma || x.id.startsWith("rutina")) continue; hacer(x); esperar(600); } return null; }
            case "rutina.borrar": { JSONObject r = rutinas(); for (Iterator<String> it = r.keys(); it.hasNext(); ) { String k = it.next(); if (parecido(k, p.optString("nombre"))) { r.remove(k); Orion.prefs.edit().putString("ia_rutinas", r.toString()).apply(); return null; } } return R.di("No tengo una rutina con ese nombre."); }
            case "memoria.guardar": { JSONArray a = recuerdos(); a.put(p.optString("dato")); while (a.length() > 40) a.remove(0); Orion.prefs.edit().putString("ia_recuerdos", a.toString()).apply(); return R.di2("guardado", "Lo voy a recordar."); }
            case "sistema.estado": { JSONObject m = Sys.mem(c), w = Net.wifi(c); return R.dato("Quedan " + m.optLong("libre") / 1048576 + " megas de memoria libre, el Wi-Fi está al " + w.optInt("calidad") + " por ciento y la temperatura es " + Sys.thermal(c).optString("nombre", "normal").toLowerCase() + "."); }
            case "pedido.anotar": { JSONArray a; try { a = new JSONArray(Orion.str("ia_pedidos", "[]")); } catch (Exception e) { a = new JSONArray(); } a.put(p.optString("texto")); while (a.length() > 30) a.remove(0); Orion.prefs.edit().putString("ia_pedidos", a.toString()).apply(); return R.di2("no_puedo", Voz.texto("no_puedo")); }
            case "charla": return !p.optString("voz").isEmpty() ? new R(p.optString("voz")) : p.optString("texto").isEmpty() ? new R("") : R.di(p.optString("texto"));
            case "pantalla.ver": return R.dato(Ojos.describir());
            case "pantalla.tocar": { String t = Ojos.tocar(p.optInt("numero", 0), p.optString("texto")); return t != null ? R.di2("", "Elegí \"" + t + "\"") : R.mal("no_encontre", "No encontré ese elemento. Pedí pantalla.ver de nuevo."); }
            case "pantalla.mirar": { byte[] j = Ojos.foto(); if (j == null) return R.mal("accion_mal", "La app no permite capturar la pantalla."); return R.dato("En la pantalla se ve: " + ia.mirar(j, "Es la captura de una TV. " + (p.optString("pregunta").isEmpty() ? "Describí qué app es, qué hay y qué elemento tiene el foco." : p.optString("pregunta")) + " Respondé en español, en menos de 90 palabras, con los textos importantes que se lean.")); }
            case "pantalla.desplazar": return Ojos.desplazar(p.optString("dir", "abajo")) || OrionAccessService.key(p.optString("dir").startsWith("arr") ? "up" : "down") ? new R("") : R.mal(null, SIN);
            case "esperar": esperar(Math.max(300, Math.min(8000, Math.round(p.optDouble("segundos", 2) * 1000)))); return new R("");
            case "estilo.crear": return Estilo.crear(p.optString("pedido"));
            case "estilo.fabrica": Estilo.fabrica(); return R.di2("listo", "OrionOS volvió a su aspecto original.");
            case "vistos.abrir": Orion.home(c, "vistos", "1"); return R.di2("enseguida", "Esto es lo que estuviste viendo.");
            case "vistos.quitar": { String q = p.optString("que"); Historial.Visto v = q.trim().isEmpty() ? null : Historial.buscar(q); if (v == null) return R.mal("no_encontre", "No encontré \"" + q + "\" en el historial."); Historial.quitar(v); return R.di2("listo", "Saqué " + v.titulo + " del historial."); }
            case "vistos.borrar": Historial.borrar(); return R.di2("listo", "Borré el historial de esta TV.");
            case "vistos.seguir": { String q = p.optString("que"); Historial.Visto v = Historial.buscar(q); if (v == null) return R.mal("no_encontre", q.isEmpty() ? "Todavía no hay nada para seguir." : "No encontré \"" + q + "\" en lo que estuviste viendo."); if (v.pkg.equals(YT) && !v.titulo.isEmpty()) Historial.poner(v); else { Intent i = Historial.enlace(v); if (i == null || !Orion.start(c, i)) { if (!abrir(v.pkg)) return R.mal("app_falta", null); } } return R.di2("reproduciendo_3", "Seguimos con \"" + (v.titulo.isEmpty() ? Historial.etiqueta(v.pkg) : v.titulo) + "\"."); }
            case "seccion.abrir": { String n = Dicc.norm(p.optString("nombre")); if (n.startsWith("histo") || n.contains("viendo")) Orion.home(c, "vistos", "1"); else if (n.startsWith("control") || n.startsWith("centro")) Orion.home(c, "control", "1"); else if (n.startsWith("nota")) Orion.home(c, "notas", "1"); else { int k = n.startsWith("red") ? 2 : n.startsWith("sis") ? 3 : n.startsWith("app") && !n.contains("movil") ? 4 : n.startsWith("cel") || n.contains("movil") ? 5 : n.startsWith("ori") ? 6 : 1; Orion.home(c, "desk", String.valueOf(k)); } return R.di2("", "Abierto"); }
            case "ajustes.abrir": { String q = Dicc.norm(p.optString("cual")); String ac = q.startsWith("wi") || q.startsWith("red") ? "android.settings.WIFI_SETTINGS" : q.startsWith("blu") ? "android.settings.BLUETOOTH_SETTINGS" : q.startsWith("pant") ? "android.settings.DISPLAY_SETTINGS" : q.startsWith("son") ? "android.settings.SOUND_SETTINGS" : q.startsWith("app") ? "android.settings.MANAGE_APPLICATIONS_SETTINGS" : q.startsWith("alm") ? "android.settings.INTERNAL_STORAGE_SETTINGS" : q.startsWith("fec") ? "android.settings.DATE_SETTINGS" : q.startsWith("idi") ? "android.settings.LOCALE_SETTINGS" : q.startsWith("acc") ? "android.settings.ACCESSIBILITY_SETTINGS" : q.startsWith("act") ? "android.settings.SYSTEM_UPDATE_SETTINGS" : "android.settings.SETTINGS"; Intent aj = new Intent(ac).setPackage("com.android.tv.settings"); java.util.List<ResolveInfo> rs = c.getPackageManager().queryIntentActivities(aj, 0); for (ResolveInfo r : rs) if (rs.size() == 1 || !r.activityInfo.name.endsWith("MainSettings")) { aj.setClassName(r.activityInfo.packageName, r.activityInfo.name); break; } if (!Orion.start(c, aj) && !Orion.start(c, new Intent(ac))) Orion.start(c, new Intent(android.provider.Settings.ACTION_SETTINGS).setPackage("com.android.tv.settings")); return new R("v_ajustes"); }
            case "app.cerrar": { String[] a = app(p.optString("app")); String k = a != null ? a[0] : Orion.fgPkg; Orion.home(c, null, null); esperar(700); try { ((android.app.ActivityManager) c.getSystemService(Context.ACTIVITY_SERVICE)).killBackgroundProcesses(k); } catch (Exception e) { Orion.log("cerrar: " + e.getMessage()); } return R.di2("listo", nombreApp(k) + " cerrada."); }
            case "app.instalar": return Orion.start(c, new Intent(Intent.ACTION_VIEW, Uri.parse("market://search?q=" + Uri.encode(p.optString("nombre")))).setPackage("com.android.vending")) ? R.di2("instalar", "Abrí la tienda con " + p.optString("nombre") + ".") : R.mal("fallo", null);
            case "medios.saltar": { if (Media.current == null || Media.current.getPlaybackState() == null) return R.mal("nada_suena", "No hay nada reproduciéndose."); long pos = Media.posicion(); int q = p.optInt("segundos", 0); if (q == 0 && p.opt("segundos") instanceof String) { q = (int) Reflejo.tiempo(p.optString("segundos").replace("-", "")); if (p.optString("segundos").contains("-")) q = -q; } Media.current.getTransportControls().seekTo(q == 0 ? 0 : Math.max(0, pos + q * 1000L)); return R.di2(q == 0 ? "repetir" : q > 0 ? "adelantar" : "retroceder", q == 0 ? "Desde el principio." : (q > 0 ? "Adelanto " : "Retrocedo ") + dur(Math.abs(q)) + "."); }
            case "medios.info": return R.dato(Media.current == null || Media.title.isEmpty() ? "No hay nada sonando." : (Media.playing ? "Suena " : "En pausa: ") + Media.title + (Media.artist.isEmpty() ? "" : ", de " + Media.artist) + ", en " + Media.appName + ".");
            case "clima.decir": return R.dato(Info.clima(p.optString("ciudad")));
            case "noticias.leer": return R.dato(Info.noticias(p.optString("tema")));
            case "info.buscar": return R.dato(Info.saber(p.optString("tema")));
            case "recordatorio.listar": { JSONArray l = recordatorios(); StringBuilder b = new StringBuilder(); for (int i = 0; i < l.length(); i++) b.append(i > 0 ? "; " : "").append(new SimpleDateFormat("EEEE H:mm", new Locale("es", "AR")).format(new Date(l.getJSONObject(i).optLong("ts")))).append(" ").append(l.getJSONObject(i).optString("texto")); return R.dato(b.length() == 0 ? "No tiene recordatorios." : "Recordatorios: " + b + "."); }
            case "launcher.cambiar": return launcher(p.optString("clave"), p.opt("valor"));
            case "launcher.restaurar": Orion.prefs.edit().remove("ia_cfg").putString("ia_fondo", "").putBoolean("ia_reloj_grande", true).apply(); Orion.cfgStamp = -1; Orion.emit("ia_tema", null); return new R("listo");
            case "animacion.ver": { String q = Dicc.norm(p.optString("cual")); Orion.home(c, "anim", q.startsWith("arr") ? "arrancar" : q.startsWith("bien") ? "intro" : "boot"); return R.di2("", "Reproduciendo"); }
        }
        return R.mal("no_puedo", Voz.texto("no_puedo"));
    }

    // ---------------- apps ----------------
    static List<String[]> cacheApps; static long cacheAt;
    static List<String[]> apps() {
        if (cacheApps != null && System.currentTimeMillis() - cacheAt < 300000) return cacheApps;
        List<String[]> l = new ArrayList<>(); PackageManager pm = Orion.app.getPackageManager(); java.util.HashSet<String> v = new java.util.HashSet<>();
        for (String cat : new String[]{Intent.CATEGORY_LEANBACK_LAUNCHER, Intent.CATEGORY_LAUNCHER}) for (ResolveInfo r : pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(cat), 0)) if (!r.activityInfo.packageName.equals(Orion.app.getPackageName()) && v.add(r.activityInfo.packageName)) l.add(new String[]{r.activityInfo.packageName, String.valueOf(r.loadLabel(pm))});
        cacheApps = l; cacheAt = System.currentTimeMillis(); return l;
    }
    static String nombreApp(String pkg) { if (pkg == null || pkg.isEmpty() || pkg.equals(Orion.app.getPackageName())) return "OrionOS"; for (String[] a : apps()) if (a[0].equals(pkg)) return a[1]; return pkg; }
    static String[] app(String nombre) {
        String n = Dicc.norm(nombre).replaceAll("^(?:la |el )?app(?:licacion)? (?:de )?", ""); if (n.isEmpty()) return null;
        String fijo = n.startsWith("cine") && (n.contains("re") || n.contains("ril")) ? "com.cine.reel" : n.startsWith("youtube") && !n.contains("kids") && !n.contains("music") ? "com.google.android.youtube.tv" : n.equals("ajustes") || n.startsWith("config") ? "com.android.tv.settings" : n.startsWith("play store") || n.equals("tienda") ? "com.android.vending" : n.equals("max") || n.startsWith("hbo") ? "com.wbd.stream" : null;
        for (String[] a : apps()) if (a[0].equals(fijo)) return a; if ("com.android.tv.settings".equals(fijo)) return new String[]{fijo, "Ajustes"};
        String[] mejor = null; int pt = 0; for (String[] a : apps()) { String l = Dicc.norm(a[1]); int q = l.equals(n) ? 100 : l.startsWith(n) ? 80 : l.replace(" ", "").contains(n.replace(" ", "")) ? 60 : n.contains(l) && l.length() > 3 ? 50 : 0; if (q > pt) { pt = q; mejor = a; } }
        return mejor;
    }
    static boolean abrir(final String pkg) { if ("com.android.tv.settings".equals(pkg)) return Orion.start(Orion.app, new Intent(android.provider.Settings.ACTION_SETTINGS)); if (Orion.guest() && !Orion.guestApps().contains(pkg)) return false; if (Orion.isLocked(pkg)) { Orion.home(Orion.app, "launch", pkg); return true; } return Orion.openApp(OrionAccessService.self != null ? OrionAccessService.self : Orion.app, pkg); }
    private static final String YT = Yt.PKG;
    private static R youtube(String q) { return Yt.poner(q); }
    static String ultimaMusica() { return Orion.str("ia_ult_musica", ""); }
    /** "de nuevo": lo que esta sonando vuelve al principio; si ya termino o se cerro, se abre otra vez lo ultimo que pidio */
    private static R repetir() {
        if (Media.current != null && !Media.title.isEmpty()) {
            try { android.media.session.MediaController m = Media.current; android.media.session.PlaybackState s = m.getPlaybackState(); if (s != null && (s.getActions() & android.media.session.PlaybackState.ACTION_SEEK_TO) != 0) { m.getTransportControls().seekTo(0); esperar(350); m.getTransportControls().play(); return R.di2("repetir", "De nuevo: " + Media.title + "."); } } catch (Exception e) { Orion.log("repetir: " + e.getMessage()); }
        }
        String q = ultimaMusica(); if (q.isEmpty()) return R.mal("nada_suena", "No hay nada para repetir. Decime qué ponemos."); R r = youtube(q); return r.ok ? R.di2("repetir", "Pongo de nuevo \"" + q + "\".") : r;
    }
    /** salta a un momento exacto de lo que esta sonando y comprueba que haya llegado */
    private static R irA(String q) {
        android.media.session.MediaController m = Media.current; if (m == null || m.getPlaybackState() == null) return R.mal("nada_suena", "No hay nada reproduciéndose."); long dura = Media.duracion(), t; String n = Dicc.norm(q), v = "ir_minuto";
        if (n.contains("mitad") || n.equals("medio")) { if (dura <= 0) return R.mal("ir_no", "No sé cuánto dura este video."); t = dura / 2; v = "ir_mitad"; } else if (n.startsWith("fin")) { if (dura <= 0) return R.mal("ir_no", "No sé cuánto dura este video."); t = dura - 12000; v = "ir_final"; } else if (n.startsWith("princ") || n.startsWith("comien") || n.startsWith("inic")) t = 0; else { long s = Reflejo.tiempo(q); if (s < 0) return R.mal("no_entendi", "No entendí a qué minuto. Por ejemplo: andá al minuto 1:40."); t = s * 1000; }
        if (dura > 0 && t > dura) return R.mal("ir_largo", "Dura " + Reflejo.reloj(dura / 1000) + ": ese minuto no existe."); if ((m.getPlaybackState().getActions() & android.media.session.PlaybackState.ACTION_SEEK_TO) == 0) return R.mal("ir_no", "Esta app no me deja elegir el minuto.");
        for (int i = 0; i < 3; i++) { m.getTransportControls().seekTo(t); esperar(900 + i * 500); if (Math.abs(Media.posicion() - t) < 9000) break; } if (!Media.playing) m.getTransportControls().play();
        boolean ok = Math.abs(Media.posicion() - t) < 12000; Orion.log("minuto pedido " + t / 1000 + " s, quedó en " + Media.posicion() / 1000 + " s"); return ok ? R.di2(v, t == 0 ? "Desde el principio." : v.equals("ir_minuto") ? "Voy al minuto " + Reflejo.reloj(t / 1000) + "." : v.equals("ir_mitad") ? "Voy a la mitad." : "Voy al final.") : R.mal("ir_no", "La app no aceptó el salto. Si hay un anuncio, primero hay que omitirlo.");
    }
    private static R buscarEn(String app, String q) {
        String[] a = app(app); if (a == null) return R.mal("app_falta", "No encontré " + app + " entre las apps instaladas.");
        Context c = OrionAccessService.self != null ? OrionAccessService.self : Orion.app;
        if (a[0].equals(YT)) return youtube(q);
        if (a[0].equals("com.netflix.ninja") && Orion.start(c, new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.netflix.com/search?q=" + Uri.encode(q))).setPackage(a[0]))) return R.di2("pelicula", "Buscando \"" + q + "\" en Netflix.");
        if (a[0].equals("com.spotify.tv.android") && Orion.start(c, new Intent(Intent.ACTION_VIEW, Uri.parse("spotify:search:" + Uri.encode(q))).setPackage(a[0]))) return R.di2("cancion", "Buscando \"" + q + "\" en Spotify.");
        if (!a[0].equals(Orion.fgPkg)) { if (!abrir(a[0])) return R.mal("fallo", null); esperar(2500); }
        poner("pensando", "Buscando " + q + " en " + a[1] + "…"); Capa.hablar("pensando", texto);
        if (!Ojos.buscar(q, 32000)) return R.dato("Abrí " + a[1] + " pero no encontré un buscador para escribir. " + Ojos.describir());
        esperar(3500); return R.dato("Busqué \"" + q + "\" en " + a[1] + ". Si pidieron verla, elegí el resultado con pantalla.tocar; si solo pidieron buscar, terminá. " + Ojos.describir());
    }

    // ---------------- creaciones ----------------
    /** letras gigantes: nombres, frases y carteles, al instante */
    private static R letras(String t, String estilo, String color, String lugar) {
        t = t.trim(); if (t.isEmpty()) return R.mal("no_entendi", "¿Qué escribo?"); String c = Lienzo.letras(t, estilo, color, lugar); Lienzo.Obra o = new Lienzo.Obra(Lienzo.nombre(c, t), c); String e = Lienzo.poner(o, true); if (e != null) { Orion.log("letras: " + e); return R.mal("crear_fallo", Voz.texto("crear_fallo")); } if (lugar != null && Dicc.norm(lugar).matches(".*(?:arriba|abajo|izquierda|derecha|esquina|costado|rincon|chic|pequen).*")) Lienzo.ajustar(.5, Dicc.norm(lugar)); return R.di2("creado", "\"" + t + "\" en pantalla.");
    }
    private static final Ia.Filtro DIBUJA = new Ia.Filtro() { public boolean sirve(String t) { String c = Lienzo.limpio(t); return c.length() > 40 && c.matches("(?s).*\\b(?:figura|fila|repartir|texto|svg|escena|cada|particulas)\\s*\\(.*"); } };
    private static final java.util.regex.Pattern SOLO_TEXTO = java.util.regex.Pattern.compile("(?i)^(?:(?:el|la|un|una) )?(?:nombre|palabra|texto|cartel|frase|letrero|titulo|título)(?: (?:gigante|grande|enorme))?(?: que diga| con| de)?:? [\"“']?([^\"”']{1,60})[\"”']?$");
    /** dibujo libre: la IA escribe el dibujo, se prueba en la hoja y, si tiene un error, lo corrige una vez */
    private static R dibujar(String que, String lugar, Lienzo.Obra base) throws Exception {
        java.util.regex.Matcher st = SOLO_TEXTO.matcher(que.trim()); if (base == null && (st.matches() || que.trim().matches("[A-ZÁÉÍÓÚÑ0-9 ]{2,40}"))) return letras(st.matches() ? st.group(1) : que.trim(), "", "", lugar);
        String lo = base == null ? Lienzo.componer(frase, true) : null; if (lo == null && base == null) lo = Lienzo.componer(que, true); // se entiende completo: sale al instante con las figuras propias
        if (lo != null && Lienzo.poner(new Lienzo.Obra(Lienzo.nombre(lo, que), lo), true) == null) { Orion.log("dibujo: compuesto en la TV"); return new R("creado"); }
        if (!ia.lista()) { JSONObject e = propio(Dicc.norm(que), false); if (e == null) return R.mal("clave_mal", "Para dibujar eso necesito mis nodos. Sin ellos puedo hacer carteles con texto o un pulpito."); Capa.dibujo(e, true); return new R("creado"); }
        poner("pensando", Voz.texto("creando")); Capa.hablar("pensando", Voz.texto("creando")); Voz.frase("creando");
        List<String[]> m = new ArrayList<>(); m.add(new String[]{"user", base == null ? "Dibujá: " + que + (lugar == null || lugar.isEmpty() ? "" : ". Ubicación: " + lugar) : "Este es el dibujo actual:\n" + base.codigo + "\n\nAplicá este cambio y devolvé el código completo, con el mismo nombre: " + que});
        String error = "";
        for (int i = 0; i < 2; i++) {
            Ia.Respuesta r; try { r = ia.pedir(Ia.DIBUJO, Lienzo.GUIA + Lienzo.contexto(), m, false, 5200, DIBUJA); } catch (java.io.IOException x) { String q = base == null ? Lienzo.componer(que, false) : null; if (q != null && Lienzo.poner(new Lienzo.Obra(Lienzo.nombre(q, que), q), true) == null) return new R("creado"); return x instanceof Ia.Falla ? ((Ia.Falla) x).codigo == 429 ? R.mal("limite", ia.ultimo + ".") : R.mal("crear_fallo", ia.ultimo + ".") : R.mal("sin_internet", Voz.texto("sin_internet")); }
            String c = Lienzo.limpio(r.texto); Lienzo.Obra o = new Lienzo.Obra(base != null ? base.nombre : Lienzo.nombre(c, Ojos.corto(que, 30)), c); if (base != null) { o.escala = base.escala; o.x = base.x; o.y = base.y; } error = Lienzo.poner(o, true); Orion.log("dibujo: " + c.length() + " letras en " + r.ms + " ms" + (error == null ? "" : ", error: " + Ojos.corto(error, 120)));
            if (error == null) return new R("creado"); m.add(new String[]{"assistant", c}); m.add(new String[]{"user", "Ese código dio este error: " + error + ". Devolvé el código completo corregido."});
        }
        return R.mal("crear_fallo", Voz.texto("crear_fallo"));
    }
    private static R crear(String que, boolean fondo, String lugar, JSONObject base) throws Exception {
        if (!fondo && base == null) return dibujar(que, lugar, null);
        String n = Dicc.norm(que); JSONObject e = null;
        if (base == null) e = propio(n, fondo);
        if (e == null) {
            if (!ia.lista()) return R.mal("clave_mal", "Para crear eso necesito mis nodos. Sin ellos puedo poner un fondo de aurora, estrellas, océano o planeta.");
            poner("pensando", Voz.texto("creando")); Capa.hablar("pensando", Voz.texto("creando")); Voz.frase("creando");
            List<String[]> m = new ArrayList<>(); m.add(new String[]{"user", base == null ? (fondo ? "Fondo: " : "Dibujo: ") + que : "Este es el dibujo actual:\n" + base + "\nAplicá este cambio y devolvé el JSON completo: " + que});
            for (int i = 0; i < 2 && e == null; i++) try { Ia.Respuesta r = ia.pedir(Ia.FONDO, Escena.guia(fondo), m, true, 4200); e = Escena.sana(Ia.json(r.texto)); Orion.log("dibujo de " + r.modelo + " en " + r.ms + " ms"); } catch (Ia.Falla x) { return x.codigo == 429 ? R.mal("limite", Voz.texto("limite")) : R.mal("crear_fallo", ia.ultimo); } catch (Exception x) { Orion.log("dibujo: " + x.getMessage()); }
            if (e == null) return R.mal("crear_fallo", Voz.texto("crear_fallo"));
        }
        if (e.optString("nombre").isEmpty()) e.put("nombre", "dibujo");
        if (fondo) { Orion.prefs.edit().putString("ia_fondo_antes", Orion.str("ia_fondo", "")).putString("ia_fondo", e.toString()).apply(); JSONObject g = fondos(); g.put(e.optString("nombre").toLowerCase(), e); while (g.length() > 12) g.remove(g.keys().next()); Orion.prefs.edit().putString("ia_fondos", g.toString()).apply(); Orion.emit("ia_fondo", null); if (!Orion.launcherVisible) Orion.home(Orion.app, null, null); return new R("fondo_listo"); }
        if (base != null) { e.put("nombre", base.optString("nombre")); if (!e.has("escala") && base.has("escala")) e.put("escala", base.get("escala")); if (!e.has("lugar") && base.has("lugar")) e.put("lugar", base.get("lugar")); }
        else if (lugar != null && !lugar.isEmpty()) e.put("lugar", lugar);
        Capa.dibujo(e, true); return new R("creado");
    }
    /** creaciones que vienen incluidas y no necesitan internet */
    private static JSONObject propio(String n, boolean fondo) {
        n = n.replaceAll("^(?:(?:de la|de los|del|de|con|una|un|el|la|que tenga)\\s+)+", "");
        try { JSONObject l = new JSONObject(Orion.read(Orion.app.getAssets().open("ia/propios.json"))).getJSONObject(fondo ? "fondos" : "dibujos"); for (Iterator<String> it = l.keys(); it.hasNext(); ) { String k = it.next(); if (n.matches("^(?:un |una )?(?:fondo de |fondo con )?(?:" + k + ")$")) return l.getJSONObject(k); } } catch (Exception e) { Orion.log("propios: " + e.getMessage()); }
        return null;
    }
    static JSONObject fondos() { try { return new JSONObject(Orion.str("ia_fondos", "{}")); } catch (Exception e) { return new JSONObject(); } }
    private static R fondoGuardado(String nombre) throws Exception {
        String n = Dicc.norm(nombre); Orion.prefs.edit().putString("ia_fondo_antes", Orion.str("ia_fondo", "")).apply();
        if (n.contains("orion") || n.contains("original") || n.contains("constelacion")) { Orion.prefs.edit().putString("ia_fondo", "").apply(); Orion.emit("ia_fondo", null); return null; }
        JSONObject g = fondos(); List<String> ks = new ArrayList<>(); for (Iterator<String> it = g.keys(); it.hasNext(); ) ks.add(it.next());
        if (!n.isEmpty()) { for (String k : ks) if (parecido(k, n)) { Orion.prefs.edit().putString("ia_fondo", g.getJSONObject(k).toString()).apply(); Orion.emit("ia_fondo", null); return null; } JSONObject e = propio(n, true); if (e == null) return crear(nombre, true, null, null); Orion.prefs.edit().putString("ia_fondo", e.toString()).apply(); Orion.emit("ia_fondo", null); return null; }
        // sin nombre: pasa al siguiente de la lista (Orion -> incluidos -> guardados)
        JSONObject inc = new JSONObject(Orion.read(Orion.app.getAssets().open("ia/propios.json"))).getJSONObject("fondos"); List<String> todos = new ArrayList<>(); todos.add(""); for (Iterator<String> it = inc.keys(); it.hasNext(); ) todos.add(inc.getJSONObject(it.next()).toString()); for (String k : ks) todos.add(g.getJSONObject(k).toString());
        int i = (Orion.num("ia_fondo_i", 0) + 1) % todos.size(); Orion.prefs.edit().putInt("ia_fondo_i", i).putString("ia_fondo", todos.get(i)).apply(); Orion.emit("ia_fondo", null); return null;
    }
    private static R cambiar(String que) throws Exception {
        Lienzo.Obra lz = Lienzo.ultima();
        if (lz != null) {
            String n = Dicc.norm(que), lu = ""; double fa = 1; if (n.matches(".*(?:mas grande|agranda|pantalla completa|toda la pantalla).*")) { fa = lz.escala < 1 ? 1 / lz.escala : 1.25; } else if (n.matches(".*(?:mas chic|mas pequen|achica|reduci).*")) fa = .62; for (String x : new String[]{"arriba", "abajo", "izquierda", "derecha", "centro", "medio"}) if (n.contains(x)) lu += (x.equals("medio") ? "centro" : x) + " ";
            String re = n.replaceAll("mucho|mas grande|mas chic\\w+|mas pequen\\w+|agranda\\w*|achica\\w*|reduci\\w*|pantalla completa|toda la pantalla|arriba|abajo|izquierda|derecha|centro|medio", " ").replaceAll("\\b(hacelo|hacela|movelo|movela|ponelo|ponela|dejalo|cambialo|y|un|poco|a|al|en|de|la|el|esquina|pantalla)\\b", " ").trim();
            if (re.isEmpty() && (fa != 1 || !lu.isEmpty())) { Lienzo.ajustar(fa, lu.isEmpty() ? null : lu); return null; } return dibujar(que, null, lz);
        }
        String u = Capa.ultimo(); if (u == null) return R.di("No hay nada creado en pantalla para cambiar."); JSONObject e = new JSONObject(Capa.dibujos.get(u).esc.toString()); String n = Dicc.norm(que); boolean hecho = false; double s = e.optDouble("escala", 1);
        if (n.contains("mas grande") || n.contains("agranda")) { e.put("escala", Math.min(3, s * 1.45)); hecho = true; n = n.replaceAll("(mucho )?mas grande|agranda\\w*", " "); }
        if (n.contains("mas chic") || n.contains("mas pequen") || n.contains("achica")) { e.put("escala", Math.max(.45, s / 1.45)); hecho = true; n = n.replaceAll("(mucho )?mas chic\\w+|mas pequen\\w+|achica\\w*", " "); }
        StringBuilder l = new StringBuilder(); for (String x : new String[]{"arriba", "abajo", "izquierda", "derecha", "centro", "medio"}) if (n.contains(x)) l.append(x.equals("medio") ? "centro" : x).append(' '); if (l.length() > 0) { e.put("lugar", l.toString().trim()); hecho = true; n = n.replaceAll("(?:a la |al |en el |a )?(?:arriba|abajo|izquierda|derecha|centro|medio)", " "); }
        String resto = n.replaceAll("\\b(hacelo|hacela|movelo|movela|ponelo|ponela|cambialo|cambiale|y|un|poco|de|la|el|esquina|pantalla)\\b", " ").trim();
        if (hecho && resto.isEmpty()) { Capa.dibujo(e, true); return null; }
        return crear(que, false, null, e);
    }
    static boolean parecido(String a, String b) { a = Dicc.norm(a); b = Dicc.norm(b); return !a.isEmpty() && !b.isEmpty() && (a.contains(b) || b.contains(a)); }

    // ---------------- rutinas, recuerdos, recordatorios ----------------
    static JSONObject rutinas() { try { return new JSONObject(Orion.str("ia_rutinas", "{}")); } catch (Exception e) { return new JSONObject(); } }
    static JSONArray rutina(String n) { JSONObject r = rutinas(); for (Iterator<String> it = r.keys(); it.hasNext(); ) { String k = it.next(); if (Dicc.norm(k).equals(n)) return r.optJSONArray(k); } return null; }
    static JSONArray recuerdos() { try { return new JSONArray(Orion.str("ia_recuerdos", "[]")); } catch (Exception e) { return new JSONArray(); } }
    static JSONArray recordatorios() { try { return new JSONArray(Orion.str("ia_recordar", "[]")); } catch (Exception e) { return new JSONArray(); } }
    private static R recordatorio(String hora, String txt) throws Exception {
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d{1,2})(?::(\\d{2}))?").matcher(hora); if (!m.find()) return R.di("¿A qué hora se lo recuerdo, señor?");
        int hh = Integer.parseInt(m.group(1)), mm = m.group(2) == null ? 0 : Integer.parseInt(m.group(2)); if (hh > 23 || mm > 59) return R.mal("no_entendi", null);
        Calendar c = Calendar.getInstance(), a = Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY, hh); c.set(Calendar.MINUTE, mm); c.set(Calendar.SECOND, 0);
        if (hh <= 12 && !c.after(a)) { Calendar t = (Calendar) c.clone(); t.add(Calendar.HOUR_OF_DAY, 12); if (hh < 12 && t.after(a) && t.get(Calendar.DAY_OF_YEAR) == a.get(Calendar.DAY_OF_YEAR)) c = t; } if (!c.after(a)) c.add(Calendar.DAY_OF_YEAR, 1);
        JSONArray l = recordatorios(); l.put(Orion.obj("ts", c.getTimeInMillis(), "texto", txt)); Orion.prefs.edit().putString("ia_recordar", l.toString()).apply();
        return R.di2("recordatorio", "Se lo recuerdo a las " + new SimpleDateFormat("H:mm", Locale.ROOT).format(c.getTime()) + ": " + txt + ".");
    }
    /** lo llama el servicio cada 5 segundos */
    static void revisar() {
        String s = Orion.str("ia_recordar", ""); if (s.length() < 5) return; JSONArray l = recordatorios(), q = new JSONArray(); long n = System.currentTimeMillis(); String suena = null;
        for (int i = 0; i < l.length(); i++) { JSONObject o = l.optJSONObject(i); if (o == null) continue; if (o.optLong("ts") <= n) { if (n - o.optLong("ts") < 6 * 3600000L) suena = o.optString("texto"); } else q.put(o); }
        if (q.length() != l.length()) Orion.prefs.edit().putString("ia_recordar", q.toString()).apply();
        if (suena != null) { Capa.negro(false); String t = "Señor, un recordatorio: " + suena + "."; poner("hablando", t); Capa.hablar("hablando", t); Voz.decir(t); luego(); anotar("orion", t, "aviso"); }
    }
    static String dur(long s) { long h = s / 3600, m = s / 60 % 60, g = s % 60; StringBuilder b = new StringBuilder(); if (h > 0) b.append(h == 1 ? "una hora" : h + " horas"); if (m > 0) b.append(b.length() > 0 ? " y " : "").append(m == 1 ? "un minuto" : m + " minutos"); if (g > 0) b.append(b.length() > 0 ? " y " : "").append(g + " segundos"); return b.toString(); }

    // ---------------- launcher ----------------
    static String color(String n) {
        n = Dicc.norm(n); String[][] c = {{"azul", "#5B8CFF"}, {"celeste", "#38BDF8"}, {"violeta", "#8B5CF6"}, {"morado", "#8B5CF6"}, {"lila", "#A78BFA"}, {"rosa", "#F472B6"}, {"rojo", "#F43F5E"}, {"naranja", "#FB923C"}, {"amarillo", "#FACC15"}, {"dorado", "#E9B949"}, {"verde", "#34D399"}, {"turquesa", "#2DD4BF"}, {"blanco", "#CBD5E1"}, {"gris", "#94A3B8"}};
        for (String[] x : c) if (n.startsWith(x[0].substring(0, x[0].length() - 1))) return x[1]; return n.matches("^#?[0-9a-f]{6}$") ? "#" + n.replace("#", "") : null;
    }
    static synchronized void editar(String k, Object v) {
        try { JSONObject j = Orion.cfg(), o; try { o = new JSONObject(Orion.str("ia_cfg", "{}")); } catch (Exception e) { o = new JSONObject(); } o.put("_de", Orion.cfgStamp); o.put(k, v); Orion.prefs.edit().putString("ia_cfg", o.toString()).apply(); j.put(k, v); }
        catch (Exception e) { Orion.log("config: " + e.getMessage()); }
    }
    /** cambios del inicio pedidos a la IA */
    /** ordenes que cambian lo que se esta viendo: si Orion estaba poniendo un video, lo suelta */
    private static final java.util.regex.Pattern CAMBIA = java.util.regex.Pattern.compile("medios\\.pausa|app\\.(?:abrir|inicio|atras|cerrar)|entrada\\..*|tv\\.apagar|viaje\\.ver|(?:seccion|ajustes|vistos)\\.abrir|animacion\\.ver");
    private static R launcher(String clave, Object valor) throws Exception {
        String k = Dicc.norm(clave).replace(' ', '_'), v = valor == null ? "" : valor instanceof JSONArray ? ((JSONArray) valor).join(",").replace("\"", "") : String.valueOf(valor).trim(); boolean si = !Dicc.norm(v).matches("no|false|0|apagado|oculto|ocultar|sacar|off");
        switch (k) {
            case "nombre": editar("operador", v); Orion.emit("ia_tema", null); return new R("nombre_ok");
            case "trato": Orion.setStr("trato", Dicc.norm(v).startsWith("senor") && !Dicc.norm(v).startsWith("senora") ? "senor" : "neutro"); return new R("listo");
            case "saludo": case "dock": inicio(k, v); break;
            case "reloj": Orion.prefs.edit().putBoolean("ia_reloj_grande", si).apply(); break;
            case "fecha": case "chips": case "widget_sistema": case "widget_musica": case "widget_notas": case "widget_red": case "esfera": case "marca": inicio(k, si); break;
            case "dock_apps": { // las pedidas van primero y las demas quedan; con "solo: a, b" quedan unicamente esas
                JSONArray f = Orion.cfg().optJSONArray("favoritos"), g = new JSONArray(); if (f == null) f = new JSONArray(); java.util.HashSet<String> ya = new java.util.HashSet<>(); boolean solo = v.trim().matches("(?is)solo\\b.*"); int k0 = f.length() > 0 && !"app".equals(f.getJSONObject(0).optString("tipo")) ? 1 : 0; if (k0 == 1) g.put(f.get(0));
                for (String x : v.trim().replaceFirst("(?i)^solo\\s*:?\\s*", "").split(",")) { String[] a = app(x); if (a != null && ya.add(a[0])) g.put(Orion.obj("tipo", "app", "paquete", a[0])); } if (ya.isEmpty()) return R.mal("app_falta", "No reconocí ninguna de esas apps.");
                if (!solo) for (int i = k0; i < f.length(); i++) if ("app".equals(f.getJSONObject(i).optString("tipo")) && ya.add(f.getJSONObject(i).optString("paquete"))) g.put(f.get(i)); for (int i = k0; i < f.length(); i++) if (!"app".equals(f.getJSONObject(i).optString("tipo"))) g.put(f.get(i)); editar("favoritos", g); break; }
            case "ciudad": { double[] g = Info.lugar(v); if (g == null) return R.mal("no_encontre", "No encontré esa ciudad."); editar("clima", Orion.obj("ciudad", v, "lat", g[0], "lon", g[1])); DeskHome.wAt = 0; break; }
            case "noche_desde": case "noche_hasta": { JSONObject n = Orion.cfg().optJSONObject("noche"); n = n == null ? new JSONObject() : new JSONObject(n.toString()); n.put(k.substring(6), v); editar("noche", n); break; }
            case "tono_voz": case "tono": { if (Dicc.norm(v).equals("orion")) v = com.orioncodelabs.ia.Ia.VOZ_ORION; for (String x : DeskOrion.VOCES) if (Dicc.norm(x).equals(Dicc.norm(v))) { Orion.prefs.edit().putString("ia_voz", x).apply(); return R.di("Así suena mi voz ahora, señor."); } return R.mal("no_encontre", "Las voces son " + java.util.Arrays.toString(DeskOrion.VOCES).replaceAll("[\\[\\]]", "") + "."); }
            case "voz": Orion.setFlag("voz", si); break;
            case "voz_volumen": { double q = Double.parseDouble(v.replaceAll("[^0-9.]", "")); editar("voz_volumen", Math.max(.1, Math.min(1, q > 1 ? q / 100 : q))); break; }
            case "animaciones": Orion.setFlag("animaciones", si); break;
            case "intro": Orion.setFlag("intro", si); break;
            case "sonidos": Orion.setFlag("sonidos", si); return new R(si ? "sonidos_si" : "sonidos_no");
            case "viaje_sonido": Orion.setFlag("viaje_sonido", si); break;
            case "cine_auto": Orion.setFlag("cine_auto", si); break;
            case "omitir_anuncios": Orion.setFlag("autoskip", si); break;
            case "autolimpieza": Orion.setFlag("autolimpia", si); break;
            case "color": case "tema": return hacer(new Dicc.Orden("tema.color", Orion.obj("color", v)));
            default: return R.mal("no_puedo", "No existe ese ajuste del inicio: " + clave);
        }
        Orion.emit("ia_tema", null); return new R("listo");
    }
    static void inicio(String k, Object v) throws Exception { if (k.startsWith("widget_") && v instanceof Boolean) Estilo.widget(k.substring(7), (Boolean) v); JSONObject i = Orion.cfg().optJSONObject("inicio"); i = i == null ? new JSONObject() : new JSONObject(i.toString()); i.put(k, v); editar("inicio", i); }
    static boolean ve(String k) { JSONObject i = Orion.cfg.optJSONObject("inicio"); return i == null || i.optBoolean(k, true); }

    private static R fijar(String nombre, boolean on) throws Exception {
        String[] a = app(nombre); if (a == null) return R.mal("app_falta", "No encontré " + nombre + " entre las apps instaladas."); JSONArray f = Orion.cfg().optJSONArray("favoritos"), g = new JSONArray(); boolean esta = false; if (f == null) f = new JSONArray();
        for (int i = 0; i < f.length(); i++) { JSONObject o = f.getJSONObject(i); if (a[0].equals(o.optString("paquete"))) { esta = true; if (!on) continue; } g.put(o); }
        if (on && !esta) { JSONArray h = new JSONArray(); int corte = Math.max(1, g.length() - 1); for (int i = 0; i < g.length(); i++) { if (i == corte) h.put(Orion.obj("tipo", "app", "paquete", a[0])); h.put(g.get(i)); } if (g.length() == 0) h.put(Orion.obj("tipo", "app", "paquete", a[0])); g = h; }
        editar("favoritos", g); Orion.emit("ia_tema", null); return R.di2("listo", a[1] + (on ? (esta ? " ya estaba en el inicio." : " ya está en el inicio.") : " salió del inicio."));
    }
}
