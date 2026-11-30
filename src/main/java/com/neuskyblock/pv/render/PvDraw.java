package com.neuskyblock.pv.render;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public final class PvDraw {
    private PvDraw() {}

    /**
     * Enforces opaque ARGB alpha channel (0xFF) whenever only 24-bit RGB is passed.
     * Prevents invisible text/fills in Minecraft 26.2 GuiGraphicsExtractor.
     */
    public static int argb(int color) {
        return (color & 0xFF000000) == 0 ? (0xFF000000 | color) : color;
    }

    public static int withAlpha(int rgb, int alpha) {
        return ((alpha & 0xFF) << 24) | (rgb & 0x00FFFFFF);
    }

    public static void blitFull(GuiGraphicsExtractor g, Identifier texture, int x, int y, int width, int height) {
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0.0f, 0.0f, width, height, width, height);
    }

    public static void blitRegion(
            GuiGraphicsExtractor g,
            Identifier texture,
            int x, int y,
            int u, int v,
            int width, int height,
            int texWidth, int texHeight
    ) {
        g.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, (float) u, (float) v, width, height, texWidth, texHeight);
    }

    public static void text(GuiGraphicsExtractor g, Font font, Component text, int x, int y, int color, boolean shadow) {
        g.text(font, text, x, y, argb(color), shadow);
    }

    public static void text(GuiGraphicsExtractor g, Font font, String text, int x, int y, int color, boolean shadow) {
        g.text(font, text, x, y, argb(color), shadow);
    }

    public static void centeredText(GuiGraphicsExtractor g, Font font, Component text, int centerX, int y, int color, boolean shadow) {
        int w = font.width(text);
        g.text(font, text, centerX - w / 2, y, argb(color), shadow);
    }

    public static void centeredText(GuiGraphicsExtractor g, Font font, String text, int centerX, int y, int color, boolean shadow) {
        int w = font.width(text);
        g.text(font, text, centerX - w / 2, y, argb(color), shadow);
    }

    public static void alignedPair(GuiGraphicsExtractor g, Font font, Component left, Component right, int x, int y, int width, int color) {
        g.text(font, left, x, y, argb(color), true);
        int rw = font.width(right);
        g.text(font, right, x + width - rw, y, argb(color), true);
    }

    public static void progressBar(GuiGraphicsExtractor g, int x, int y, int width, float progress, boolean maxed) {
        float clamped = Math.clamp(progress, 0.0f, 1.0f);
        int barHeight = 5;
        // Dark border + track
        g.fill(x, y, x + width, y + barHeight, 0xFF1A1A1A);
        g.fill(x + 1, y + 1, x + width - 1, y + barHeight - 1, 0xFF3A3A3A);

        int innerWidth = Math.max(0, width - 2);
        int filled = Math.round(innerWidth * clamped);
        if (filled > 0) {
            int topColor = maxed ? 0xFFFFD54F : 0xFF55FF55;
            int bottomColor = maxed ? 0xFFE6A100 : 0xFF2EB82E;
            g.fill(x + 1, y + 1, x + 1 + filled, y + 2, topColor);
            g.fill(x + 1, y + 2, x + 1 + filled, y + barHeight - 1, bottomColor);
        }
    }

    public static void slotBackground(GuiGraphicsExtractor g, int x, int y, int rarityRgb, boolean hovered) {
        g.fill(x, y, x + 18, y + 18, 0xFF373737);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
        if (rarityRgb != 0 && rarityRgb != 0xFFFFFF) {
            g.fill(x + 1, y + 1, x + 17, y + 17, withAlpha(rarityRgb, 0x55));
        }
        if (hovered) {
            g.fill(x + 1, y + 1, x + 17, y + 17, 0x60FFFFFF);
        }
    }

    public static void itemWithOverlay(GuiGraphicsExtractor g, Font font, ItemStack stack, int x, int y, String overlayText) {
        if (stack == null || stack.isEmpty()) return;
        g.item(stack, x, y);
        if (overlayText != null && !overlayText.isEmpty()) {
            g.itemDecorations(font, stack, x, y, overlayText);
        } else {
            g.itemDecorations(font, stack, x, y);
        }
    }

    public static void drawScrollableTooltip(
            GuiGraphicsExtractor g,
            Font font,
            List<Component> lines,
            int mouseX,
            int mouseY,
            int screenWidth,
            int screenHeight,
            TooltipScrollState scrollState
    ) {
        if (lines == null || lines.isEmpty()) return;

        int lineHeight = 10;
        int maxVisible = Math.max(6, (screenHeight - 28) / lineHeight);
        int overflow = Math.max(0, lines.size() - maxVisible);
        scrollState.setMaxScroll(overflow);
        int startIdx = scrollState.getOffset();
        int endIdx = Math.min(lines.size(), startIdx + maxVisible);

        List<Component> slice = lines.subList(startIdx, endIdx);
        int maxWidth = 0;
        for (Component line : slice) {
            maxWidth = Math.max(maxWidth, font.width(line));
        }
        if (overflow > 0) {
            maxWidth = Math.max(maxWidth, font.width("Scroll ▲/▼"));
        }

        int boxWidth = maxWidth + 8;
        int boxHeight = slice.size() * lineHeight + 6 + (overflow > 0 ? 10 : 0);

        int x = mouseX + 12;
        if (x + boxWidth > screenWidth - 4) {
            x = Math.max(4, mouseX - 12 - boxWidth);
        }
        int y = mouseY - 12;
        if (y + boxHeight > screenHeight - 4) {
            y = Math.max(4, screenHeight - boxHeight - 4);
        }
        if (y < 4) y = 4;

        // Classic Minecraft / Hypixel purple-bordered tooltip panel
        g.fill(x - 3, y - 4, x + boxWidth + 3, y + boxHeight + 4, 0xF0100010);
        g.fill(x - 4, y - 3, x - 3, y + boxHeight + 3, 0xF0100010);
        g.fill(x + boxWidth + 3, y - 3, x + boxWidth + 4, y + boxHeight + 3, 0xF0100010);

        // Purple border
        int borderTop = 0xFF5000FF;
        int borderBottom = 0xFF28007F;
        g.fill(x - 3, y - 3, x + boxWidth + 3, y - 2, borderTop);
        g.fill(x - 3, y + boxHeight + 2, x + boxWidth + 3, y + boxHeight + 3, borderBottom);
        g.fill(x - 3, y - 2, x - 2, y + boxHeight + 2, borderTop);
        g.fill(x + boxWidth + 2, y - 2, x + boxWidth + 3, y + boxHeight + 2, borderBottom);

        int drawY = y + 2;
        for (int i = 0; i < slice.size(); i++) {
            g.text(font, slice.get(i), x + 4, drawY, 0xFFFFFFFF, true);
            drawY += lineHeight;
        }
        if (overflow > 0) {
            String hint = "§8Scroll " + (startIdx > 0 ? "▲" : " ") + "/" + (endIdx < lines.size() ? "▼" : " ")
                    + " (" + (startIdx + 1) + "-" + endIdx + "/" + lines.size() + ")";
            g.text(font, hint, x + 4, drawY, 0xFFAAAAAA, false);
        }
    }
}
