package ru.javaroot.javachats.cfg;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TranslatableComponent;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import ru.javaroot.javachats.plat.Hex;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class AdvCfg {
    private final Map<String, String> names;
    private final Map<String, String> descriptions;

    public AdvCfg(Map<String, String> names, Map<String, String> descriptions) {
        this.names = Map.copyOf(names);
        this.descriptions = Map.copyOf(descriptions);
    }

    public static AdvCfg from(FileConfiguration source) {
        return new AdvCfg(readEntries(source, "names"), readEntries(source, "descriptions"));
    }

    public Component resolveTitle(String advKey, String pathKey, Component rawTitle) {
        String trKey = rawTitle instanceof TranslatableComponent tr ? tr.key() : null;
        String configured = lookup(names, trKey, advKey, pathKey);
        if (configured != null) {
            return Hex.parse(configured);
        }
        if (rawTitle instanceof TranslatableComponent tr) {
            String fallback = tr.fallback();
            if (fallback != null && !fallback.isBlank()) {
                return Hex.parse(fallback);
            }
            if (advKey != null && advKey.startsWith("minecraft:")) {
                return rawTitle;
            }
            return Component.text(prettifyKey(tr.key(), pathKey));
        }
        return rawTitle == null ? Component.text(prettifyKey(null, pathKey)) : rawTitle;
    }

    public Component resolveDescription(String advKey, String pathKey, Component rawDesc) {
        String trKey = rawDesc instanceof TranslatableComponent tr ? tr.key() : null;
        String configured = lookup(descriptions, trKey, advKey, pathKey);
        if (configured != null) {
            return Hex.parse(configured);
        }
        if (rawDesc instanceof TranslatableComponent tr) {
            String fallback = tr.fallback();
            if (fallback != null && !fallback.isBlank()) {
                return Hex.parse(fallback);
            }
            if (advKey != null && advKey.startsWith("minecraft:")) {
                return rawDesc;
            }
            return Component.empty();
        }
        return rawDesc == null ? Component.empty() : rawDesc;
    }

    static String prettifyKey(String trKey, String pathKey) {
        String candidate = trKey != null && !trKey.isBlank() ? trKey : pathKey;
        if (candidate == null || candidate.isBlank()) {
            return "";
        }
        int slash = candidate.lastIndexOf('/');
        if (slash >= 0 && slash + 1 < candidate.length()) {
            candidate = candidate.substring(slash + 1);
        }
        int dot = candidate.lastIndexOf('.');
        if (dot >= 0 && dot + 1 < candidate.length()) {
            candidate = candidate.substring(dot + 1);
        }
        String[] words = candidate.replace('-', '_').split("_+");
        StringBuilder out = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (!out.isEmpty()) {
                out.append(' ');
            }
            out.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                out.append(word.substring(1).toLowerCase(Locale.ROOT));
            }
        }
        return out.isEmpty() ? candidate : out.toString();
    }

    private static String lookup(Map<String, String> map, String trKey, String advKey, String pathKey) {
        if (trKey != null) {
            String found = map.get(trKey);
            if (found != null) {
                return found;
            }
        }
        if (advKey != null) {
            String found = map.get(advKey);
            if (found != null) {
                return found;
            }
        }
        return pathKey == null ? null : map.get(pathKey);
    }

    private static Map<String, String> readEntries(FileConfiguration source, String sectionPath) {
        Map<String, String> map = new HashMap<>();
        ConfigurationSection sec = source.getConfigurationSection(sectionPath);
        if (sec == null) {
            return map;
        }
        for (String key : sec.getKeys(true)) {
            if (sec.isString(key)) {
                String value = sec.getString(key);
                if (value != null) {
                    map.put(key, value);
                }
            }
        }
        return map;
    }
}
