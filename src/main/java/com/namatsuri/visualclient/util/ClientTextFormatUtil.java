package com.namatsuri.visualclient.util;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;

/**
 * クライアント側でのカラーコード (& / &#RRGGBB / <#RRGGBB>) 変換ユーティリティ。
 */
public final class ClientTextFormatUtil {
    private ClientTextFormatUtil() {
    }

    public static MutableComponent parse(String input) {
        if (input == null || input.isEmpty()) {
            return Component.empty();
        }
        MutableComponent root = Component.empty();
        StringBuilder buffer = new StringBuilder();
        Style currentStyle = Style.EMPTY;

        int i = 0;
        int len = input.length();
        while (i < len) {
            char c = input.charAt(i);
            if (c == '<' && i + 8 < len && input.charAt(i + 1) == '#' && input.charAt(i + 8) == '>') {
                Integer rgb = tryParseHex(input.substring(i + 2, i + 8));
                if (rgb != null) {
                    flush(root, buffer, currentStyle);
                    currentStyle = Style.EMPTY.withColor(TextColor.fromRgb(rgb));
                    i += 9;
                    continue;
                }
            }
            if ((c == '&' || c == '§') && i + 7 < len && input.charAt(i + 1) == '#') {
                Integer rgb = tryParseHex(input.substring(i + 2, i + 8));
                if (rgb != null) {
                    flush(root, buffer, currentStyle);
                    currentStyle = Style.EMPTY.withColor(TextColor.fromRgb(rgb));
                    i += 8;
                    continue;
                }
            }
            if ((c == '&' || c == '§') && i + 1 < len) {
                ChatFormatting fmt = ChatFormatting.getByCode(Character.toLowerCase(input.charAt(i + 1)));
                if (fmt != null) {
                    flush(root, buffer, currentStyle);
                    if (fmt == ChatFormatting.RESET) {
                        currentStyle = Style.EMPTY;
                    } else if (fmt.isColor()) {
                        currentStyle = Style.EMPTY.withColor(fmt);
                    } else {
                        currentStyle = applyFormat(currentStyle, fmt);
                    }
                    i += 2;
                    continue;
                }
            }
            buffer.append(c);
            i++;
        }
        flush(root, buffer, currentStyle);
        return root;
    }

    public static String formatElapsed(long totalSeconds) {
        long sec = Math.max(0L, totalSeconds);
        long hours = sec / 3600L;
        long minutes = (sec % 3600L) / 60L;
        long seconds = sec % 60L;
        return hours > 0
                ? String.format("%02d:%02d:%02d", hours, minutes, seconds)
                : String.format("%02d:%02d", minutes, seconds);
    }

    private static void flush(MutableComponent root, StringBuilder buffer, Style style) {
        if (!buffer.isEmpty()) {
            root.append(Component.literal(buffer.toString()).withStyle(style));
            buffer.setLength(0);
        }
    }

    private static Integer tryParseHex(String hex) {
        if (hex.length() != 6) {
            return null;
        }
        try {
            return Integer.parseInt(hex, 16) & 0xFFFFFF;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static Style applyFormat(Style base, ChatFormatting fmt) {
        return switch (fmt) {
            case OBFUSCATED -> base.withObfuscated(true);
            case BOLD -> base.withBold(true);
            case STRIKETHROUGH -> base.withStrikethrough(true);
            case UNDERLINE -> base.withUnderlined(true);
            case ITALIC -> base.withItalic(true);
            default -> base;
        };
    }
}
