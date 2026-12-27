package com.orioncodelabs.ia;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Los servicios de IA que Orion sabe usar. Con la forma de la llave alcanza para saber de quien es; si dos servicios usan la misma forma,
 * o no se reconoce, se le pregunta a la persona. Una llave nunca se prueba en un servicio que no sea el suyo.
 */
public final class Prov {
    public static final int OPENAI = 0, GOOGLE = 1, CLAUDE = 2, ELEVEN = 3;
    public final String id, nombre, base, donde; public final int tipo; public final boolean piensa, oye, ve, habla; private final Pattern forma;
    /** que modelos prefiere para ordenes y para dibujar, si estan en la lista de la cuenta (el primero que aparezca) */
    final String chico, grande;
    private Prov(String id, String nombre, int tipo, String base, String forma, String hace, String donde, String chico, String grande) { this.id = id; this.nombre = nombre; this.tipo = tipo; this.base = base; this.forma = forma == null ? null : Pattern.compile(forma); this.donde = donde; piensa = hace.contains("p"); oye = hace.contains("o"); ve = hace.contains("v"); habla = hace.contains("h"); this.chico = chico; this.grande = grande; }

    public static final Prov[] TODOS = {
            new Prov("gemini", "Google AI Studio", GOOGLE, "https://generativelanguage.googleapis.com/v1beta", "AIza[\\w-]{30,}|AQ\\.[\\w.-]{20,}", "povh", "aistudio.google.com/apikey", "", ""),
            new Prov("groq", "Groq", OPENAI, "https://api.groq.com/openai/v1", "gsk_\\w{20,}", "po", "console.groq.com/keys", "", ""),
            new Prov("elevenlabs", "ElevenLabs", ELEVEN, "https://api.elevenlabs.io/v1", "sk_[0-9a-f]{40,}", "ho", "elevenlabs.io/app/settings/api-keys", "", ""),
            new Prov("openai", "OpenAI", OPENAI, "https://api.openai.com/v1", "sk-(?:proj|svcacct|admin)-[\\w-]{20,}|sk-\\w{20}T3BlbkFJ\\w{20}", "povh", "platform.openai.com/api-keys", "luna|mini|nano", "terra|sol|^gpt-[\\d.]+$"),
            new Prov("anthropic", "Claude", CLAUDE, "https://api.anthropic.com/v1", "sk-ant-[\\w-]{20,}", "pv", "platform.claude.com/settings/keys", "haiku", "sonnet"),
            new Prov("openrouter", "OpenRouter", OPENAI, "https://openrouter.ai/api/v1", "sk-or-[\\w-]{20,}", "pv", "openrouter.ai/settings/keys", "", ""),
            new Prov("cerebras", "Cerebras", OPENAI, "https://api.cerebras.ai/v1", "csk-\\w{20,}", "p", "cloud.cerebras.ai", "gpt-oss-120b|qwen|llama", "gpt-oss-120b|glm|qwen"),
            new Prov("mistral", "Mistral", OPENAI, "https://api.mistral.ai/v1", null, "pv", "console.mistral.ai/api-keys", "mistral-small-latest|small|ministral", "mistral-large-latest|mistral-medium-latest|large|medium"),
            new Prov("deepseek", "DeepSeek", OPENAI, "https://api.deepseek.com/v1", "sk-[0-9a-f]{32}", "p", "platform.deepseek.com/api_keys", "flash|chat", "pro|chat"),
            new Prov("qwen", "Qwen (Alibaba)", OPENAI, "https://dashscope-intl.aliyuncs.com/compatible-mode/v1", "sk-[0-9a-f]{32}", "p", "modelstudio.console.alibabacloud.com", "flash|turbo|plus", "max|plus"),
            new Prov("xai", "Grok (xAI)", OPENAI, "https://api.x.ai/v1", "xai-\\w{20,}", "p", "console.x.ai", "fast|mini", "^grok-[\\d.]+$|grok"),
            new Prov("perplexity", "Perplexity", OPENAI, "https://api.perplexity.ai", "pplx-\\w{20,}", "p", "perplexity.ai/settings/api", "", ""),
            new Prov("nvidia", "NVIDIA", OPENAI, "https://integrate.api.nvidia.com/v1", "nvapi-[\\w-]{20,}", "p", "build.nvidia.com", "gpt-oss-120b|llama-3.3-70b|nemotron", "gpt-oss-120b|deepseek|qwen"),
            new Prov("huggingface", "Hugging Face", OPENAI, "https://router.huggingface.co/v1", "hf_\\w{20,}", "p", "huggingface.co/settings/tokens", "gpt-oss-120b|qwen|llama", "gpt-oss-120b|glm|qwen|deepseek"),
            new Prov("together", "Together AI", OPENAI, "https://api.together.xyz/v1", "tgp_v1_[\\w-]{20,}|[0-9a-f]{64}", "p", "api.together.ai/settings/api-keys", "gpt-oss-120b|qwen|llama", "gpt-oss-120b|deepseek|qwen"),
            new Prov("fireworks", "Fireworks", OPENAI, "https://api.fireworks.ai/inference/v1", "fw_\\w{10,}", "p", "fireworks.ai/account/api-keys", "gpt-oss-120b|qwen|llama", "gpt-oss-120b|deepseek|qwen")};
    public static Prov de(String id) { for (Prov p : TODOS) if (p.id.equals(id)) return p; return null; }
    /** todos los que usan esa forma de llave: uno = seguro; ninguno o varios = hay que preguntar */
    public static List<Prov> reconocer(String clave) { List<Prov> l = new ArrayList<>(); String k = limpia(clave); for (Prov p : TODOS) if (p.forma != null && p.forma.matcher(k).matches()) l.add(p); return l; }
    /** la llave puede venir con espacios, comillas o "Bearer" al copiarla */
    public static String limpia(String k) { return k == null ? "" : k.replaceAll("[\\s\\u200B-\\u200D\\uFEFF]+", "").replaceAll("^(?i:bearer|apikey|api_key|key)[:=]?", "").replaceAll("^[\"'“”‘’`<]+|[\"'“”‘’`>,;]+$", ""); }
    /** "pensar, escuchar y hablar": para que la usa Orion */
    public String para() { List<String> l = new ArrayList<>(); if (piensa) l.add("pensar"); if (oye && piensa) l.add("escuchar"); if (ve) l.add("ver la pantalla"); if (habla) l.add("hablar"); StringBuilder s = new StringBuilder(); for (int i = 0; i < l.size(); i++) s.append(i == 0 ? "" : i == l.size() - 1 ? " y " : ", ").append(l.get(i)); return s.toString(); }
    public String hace() { StringBuilder s = new StringBuilder(); if (piensa) s.append("piensa"); if (oye) s.append(s.length() > 0 ? ", " : "").append("escucha"); if (ve) s.append(s.length() > 0 ? ", " : "").append("ve"); if (habla) s.append(s.length() > 0 ? ", " : "").append("habla"); int i = s.lastIndexOf(", "); if (i > 0) s.replace(i, i + 2, " y "); return s.toString(); }
}
