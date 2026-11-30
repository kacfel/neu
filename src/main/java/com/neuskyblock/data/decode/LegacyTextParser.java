package com.neuskyblock.data.decode;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;

import java.util.ArrayList;
import java.util.List;

public final class LegacyTextParser {
    private LegacyTextParser() {}

    public static Component parse(String raw) {
        if (raw == null || raw.isEmpty()) {
            return Component.empty();
        }
        MutableComponent root = Component.empty();
        Style currentStyle = Style.EMPTY.withItalic(false);
        StringBuilder buffer = new StringBuilder();

        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if ((c == '§' || c == '&') && i + 1 < raw.length()) {
                char code = Character.toLowerCase(raw.charAt(i + 1));
                ChatFormatting fmt = ChatFormatting.getByCode(code);
                if (fmt != null) {
                    if (!buffer.isEmpty()) {
                        root.append(Component.literal(buffer.toString()).withStyle(currentStyle));
                        buffer.setLength(0);
                    }
                    if (fmt == ChatFormatting.RESET) {
                        currentStyle = Style.EMPTY.withItalic(false);
                    } else if (isColor(fmt)) {
                        currentStyle = Style.EMPTY.withColor(fmt).withItalic(false);
                    } else {
                        currentStyle = currentStyle.applyFormat(fmt);
                    }
                    i++;
                    continue;
                }
            }
            buffer.append(c);
        }

        if (!buffer.isEmpty()) {
            root.append(Component.literal(buffer.toString()).withStyle(currentStyle));
        }
        return root;
    }

    public static List<Component> parseLines(List<String> lines) {
        if (lines == null || lines.isEmpty()) {
            return List.of();
        }
        List<Component> result = new ArrayList<>(lines.size());
        for (String line : lines) {
            result.add(parse(line));
        }
        return result;
    }

    public static String strip(String raw) {
        if (raw == null) return "";
        StringBuilder out = new StringBuilder(raw.length());
        for (int i = 0; i < raw.length(); i++) {
            char c = raw.charAt(i);
            if ((c == '§' || c == '&') && i + 1 < raw.length()) {
                i++;
                continue;
            }
            out.append(c);
        }
        return out.toString();
    }

    private static boolean isColor(ChatFormatting fmt) {
        if (fmt == null) {
            return false;
        }
        return switch (fmt) {
            case OBFUSCATED, BOLD, STRIKETHROUGH, UNDERLINE, ITALIC, RESET -> false;
            default -> true;
        };
    }
}
