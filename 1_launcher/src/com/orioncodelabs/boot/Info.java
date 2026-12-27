package com.orioncodelabs.boot;

import com.orioncodelabs.ia.Ia;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Datos de hoy para Orion: clima, noticias y enciclopedia. Todo gratis y sin clave. */
final class Info {
    private static String get(String u) throws Exception { return Ia.http("GET", u, null, null, 9000); }
    static String clima(String ciudad) throws Exception {
        double lat, lon; String n; Object[] cw = Tele.lugar(); if (cw == null) cw = new Object[]{-34.61, -58.38, "tu zona"};
        if (ciudad == null || ciudad.isEmpty()) { lat = (Double) cw[0]; lon = (Double) cw[1]; n = (String) cw[2]; }
        else { double[] g = lugar(ciudad); if (g == null) return "No encontré la ciudad " + ciudad; lat = g[0]; lon = g[1]; n = ciudad; }
        JSONObject j = new JSONObject(get(String.format(java.util.Locale.ROOT, "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,apparent_temperature,relative_humidity_2m,wind_speed_10m,weather_code&daily=weather_code,temperature_2m_max,temperature_2m_min,precipitation_probability_max&timezone=auto&forecast_days=4", lat, lon)));
        JSONObject c = j.getJSONObject("current"), d = j.getJSONObject("daily"); StringBuilder s = new StringBuilder("Clima en " + n + " ahora: " + Math.round(c.getDouble("temperature_2m")) + "° (sensación " + Math.round(c.getDouble("apparent_temperature")) + "°), " + DeskHome.wname(c.getInt("weather_code")) + ", humedad " + c.getInt("relative_humidity_2m") + " %, viento " + Math.round(c.getDouble("wind_speed_10m")) + " km/h.");
        for (int i = 0; i < 4; i++) s.append(' ').append(i == 0 ? "Hoy" : i == 1 ? "Mañana" : d.getJSONArray("time").getString(i)).append(": ").append(Math.round(d.getJSONArray("temperature_2m_min").getDouble(i))).append("° a ").append(Math.round(d.getJSONArray("temperature_2m_max").getDouble(i))).append("°, ").append(DeskHome.wname(d.getJSONArray("weather_code").getInt(i))).append(", lluvia ").append(d.getJSONArray("precipitation_probability_max").optInt(i)).append(" %.");
        return s.toString();
    }
    static double[] lugar(String c) throws Exception { JSONArray r = new JSONObject(get("https://geocoding-api.open-meteo.com/v1/search?count=1&language=es&name=" + URLEncoder.encode(c, "UTF-8"))).optJSONArray("results"); return r == null || r.length() == 0 ? null : new double[]{r.getJSONObject(0).getDouble("latitude"), r.getJSONObject(0).getDouble("longitude")}; }
    static String saber(String tema) throws Exception {
        JSONArray s = new JSONObject(get("https://es.wikipedia.org/w/api.php?action=query&list=search&format=json&srlimit=1&srsearch=" + URLEncoder.encode(tema, "UTF-8"))).getJSONObject("query").getJSONArray("search");
        if (s.length() == 0) return "Wikipedia no tiene nada sobre " + tema; String t = s.getJSONObject(0).getString("title");
        JSONObject p = new JSONObject(get("https://es.wikipedia.org/w/api.php?action=query&prop=extracts&exintro=1&explaintext=1&redirects=1&format=json&titles=" + URLEncoder.encode(t, "UTF-8"))).getJSONObject("query").getJSONObject("pages");
        return "Wikipedia, " + t + ": " + Ojos.corto(p.getJSONObject(p.keys().next()).optString("extract").replaceAll("\\s+", " "), 1100);
    }
    static String noticias(String tema) throws Exception {
        String x = get(tema == null || tema.isEmpty() ? "https://news.google.com/rss?hl=es-419&gl=AR&ceid=AR:es-419" : "https://news.google.com/rss/search?hl=es-419&gl=AR&ceid=AR:es-419&q=" + URLEncoder.encode(tema, "UTF-8")); StringBuilder s = new StringBuilder("Titulares" + (tema == null || tema.isEmpty() ? "" : " sobre " + tema) + ": "); int k = 0;
        Matcher m = Pattern.compile("<item>.*?<title>(.*?)</title>.*?<pubDate>(.*?)</pubDate>", Pattern.DOTALL).matcher(x); while (m.find() && k < 6) s.append(++k).append(") ").append(m.group(1).replaceAll("<!\\[CDATA\\[|\\]\\]>", "").replace("&amp;", "&").replace("&quot;", "\"").replace("&#39;", "'")).append(" [").append(m.group(2).replaceAll("^\\w+, |:\\d\\d GMT$", "")).append("]. "); return k == 0 ? "No hay titulares" : s.toString();
    }
}
