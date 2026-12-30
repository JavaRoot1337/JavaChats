package ru.javaroot.javachats.plat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import net.kyori.adventure.title.Title;

import java.time.Duration;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Hex {
    private static final Pattern SPIGOT_HEX = Pattern.compile(
            "(?i)[&§]x[&§]([0-9a-f])[&§]([0-9a-f])[&§]([0-9a-f])[&§]([0-9a-f])[&§]([0-9a-f])[&§]([0-9a-f])");
    private static final Pattern BRACED_HEX = Pattern.compile("(?i)\\{#([0-9a-f]{6})\\}");
    private static final Pattern SECTION_HEX = Pattern.compile("(?i)§#([0-9a-f]{6})");
    private static final Pattern BARE_HEX = Pattern.compile("(?i)(?<![&§<:])#([0-9a-f]{6})");
    private static final Pattern SECTION_LEGACY = Pattern.compile("(?i)§([0-9a-fk-or])");
    private static final Pattern COLOR_TOKEN = Pattern.compile("(?i)(?:&#[0-9a-f]{6}|&[0-9a-fk-or])");
    private static final Pattern MINI_TAG = Pattern.compile(
            "(?i)<(?:#[0-9a-f]{6}|/(?:gradient|rainbow|color|bold|b|italic|i|em|underlined|u|strikethrough|st|obfuscated|obf|reset|black|dark_blue|dark_green|dark_aqua|dark_red|dark_purple|gold|gray|grey|dark_gray|dark_grey|blue|green|aqua|red|light_purple|yellow|white)|(?:gradient|rainbow|color):[^>]+|(?:bold|b|italic|i|em|underlined|u|strikethrough|st|obfuscated|obf|reset|black|dark_blue|dark_green|dark_aqua|dark_red|dark_purple|gold|gray|grey|dark_gray|dark_grey|blue|green|aqua|red|light_purple|yellow|white))>");
    private static final Map<Character, String> LEGACY_TO_MINI = Map.ofEntries(
            Map.entry('0', "<reset><black>"),
            Map.entry('1', "<reset><dark_blue>"),
            Map.entry('2', "<reset><dark_green>"),
            Map.entry('3', "<reset><dark_aqua>"),
            Map.entry('4', "<reset><dark_red>"),
            Map.entry('5', "<reset><dark_purple>"),
            Map.entry('6', "<reset><gold>"),
            Map.entry('7', "<reset><gray>"),
            Map.entry('8', "<reset><dark_gray>"),
            Map.entry('9', "<reset><blue>"),
            Map.entry('a', "<reset><green>"),
            Map.entry('b', "<reset><aqua>"),
            Map.entry('c', "<reset><red>"),
            Map.entry('d', "<reset><light_purple>"),
            Map.entry('e', "<reset><yellow>"),
            Map.entry('f', "<reset><white>"),
            Map.entry('k', "<obfuscated>"),
            Map.entry('l', "<bold>"),
            Map.entry('m', "<strikethrough>"),
            Map.entry('n', "<underlined>"),
            Map.entry('o', "<italic>"),
            Map.entry('r', "<reset>"));
    private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
            .character('&')
            .hexColors()
            .useUnusualXRepeatedCharacterHexFormat()
            .build();
    private static final MiniMessage MINI = MiniMessage.miniMessage();
    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    private Hex() {
    }

    public static Component parse(String raw) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        String normalized = normalize(raw);
        if (MINI_TAG.matcher(normalized).find()) {
            return MINI.deserialize(legacyToMiniMessage(normalized));
        }
        return LEGACY.deserialize(normalized);
    }

    public static Component literal(String raw) {
        return raw == null || raw.isEmpty() ? Component.empty() : Component.text(raw);
    }

    public static Component formatTemplate(String template, String message) {
        if (template == null || template.isEmpty()) {
            return Component.empty();
        }
        int idx = template.indexOf("%message%");
        if (idx < 0) {
            return parse(template);
        }
        return parse(template.substring(0, idx))
                .append(literal(message))
                .append(parse(template.substring(idx + "%message%".length())));
    }

    public static String plain(Component component) {
        return component == null ? "" : PLAIN.serialize(component);
    }

    public static String activeColors(String raw) {
        if (raw == null || raw.isEmpty()) {
            return "";
        }
        Matcher matcher = COLOR_TOKEN.matcher(normalize(raw));
        StringBuilder out = new StringBuilder();
        while (matcher.find()) {
            String token = matcher.group();
            if (token.equalsIgnoreCase("&r")) {
                out.setLength(0);
            } else {
                out.append(token);
            }
        }
        return out.toString();
    }

    private static String normalize(String raw) {
        String out = SPIGOT_HEX.matcher(raw).replaceAll("&#$1$2$3$4$5$6");
        out = BRACED_HEX.matcher(out).replaceAll("&#$1");
        out = SECTION_HEX.matcher(out).replaceAll("&#$1");
        out = BARE_HEX.matcher(out).replaceAll("&#$1");
        return SECTION_LEGACY.matcher(out).replaceAll("&$1");
    }

    private static String legacyToMiniMessage(String normalized) {
        Matcher matcher = COLOR_TOKEN.matcher(normalized);
        StringBuilder out = new StringBuilder(normalized.length());
        while (matcher.find()) {
            String token = matcher.group();
            String replacement;
            if (token.length() == 8) {
                replacement = "<reset><" + token.substring(1) + ">";
            } else {
                replacement = LEGACY_TO_MINI.getOrDefault(Character.toLowerCase(token.charAt(1)), token);
            }
            matcher.appendReplacement(out, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(out);
        return out.toString();
    }

    public static Title.Times times(long fadeInMs, long stayMs, long fadeOutMs) {
        return Title.Times.times(
                Duration.ofMillis(Math.max(0L, fadeInMs)),
                Duration.ofMillis(Math.max(0L, stayMs)),
                Duration.ofMillis(Math.max(0L, fadeOutMs)));
    }
}
