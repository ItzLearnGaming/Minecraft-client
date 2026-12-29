package net.client.util;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import org.lwjgl.opengl.GL11;

/**
 * Lightweight LWJGL 2 / GlStateManager 2D rendering helpers for 1.8.9.
 * Avoids allocating Color objects or extra buffers on hot render paths.
 */
public final class RenderUtil {

    private RenderUtil() {
    }

    public static void drawRect(float left, float top, float right, float bottom, int color) {
        if (left > right) {
            float tmp = left;
            left = right;
            right = tmp;
        }
        if (top > bottom) {
            float tmp = top;
            top = bottom;
            bottom = tmp;
        }

        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(r, g, b, a);
        worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION);
        worldrenderer.pos(left, bottom, 0.0D).endVertex();
        worldrenderer.pos(right, bottom, 0.0D).endVertex();
        worldrenderer.pos(right, top, 0.0D).endVertex();
        worldrenderer.pos(left, top, 0.0D).endVertex();
        tessellator.draw();
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void drawBorderedRect(float left, float top, float right, float bottom,
                                        float borderWidth, int fillColor, int borderColor) {
        drawRect(left, top, right, bottom, fillColor);
        drawRect(left, top, right, top + borderWidth, borderColor);
        drawRect(left, bottom - borderWidth, right, bottom, borderColor);
        drawRect(left, top + borderWidth, left + borderWidth, bottom - borderWidth, borderColor);
        drawRect(right - borderWidth, top + borderWidth, right, bottom - borderWidth, borderColor);
    }

    public static void drawGradientRect(float left, float top, float right, float bottom,
                                        int topColor, int bottomColor) {
        float ta = (float) (topColor >> 24 & 255) / 255.0F;
        float tr = (float) (topColor >> 16 & 255) / 255.0F;
        float tg = (float) (topColor >> 8 & 255) / 255.0F;
        float tb = (float) (topColor & 255) / 255.0F;

        float ba = (float) (bottomColor >> 24 & 255) / 255.0F;
        float br = (float) (bottomColor >> 16 & 255) / 255.0F;
        float bg = (float) (bottomColor >> 8 & 255) / 255.0F;
        float bb = (float) (bottomColor & 255) / 255.0F;

        GlStateManager.disableTexture2D();
        GlStateManager.enableBlend();
        GlStateManager.disableAlpha();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.shadeModel(GL11.GL_SMOOTH);

        Tessellator tessellator = Tessellator.getInstance();
        WorldRenderer worldrenderer = tessellator.getWorldRenderer();
        worldrenderer.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        worldrenderer.pos(right, top, 0.0D).color(tr, tg, tb, ta).endVertex();
        worldrenderer.pos(left, top, 0.0D).color(tr, tg, tb, ta).endVertex();
        worldrenderer.pos(left, bottom, 0.0D).color(br, bg, bb, ba).endVertex();
        worldrenderer.pos(right, bottom, 0.0D).color(br, bg, bb, ba).endVertex();
        tessellator.draw();

        GlStateManager.shadeModel(GL11.GL_FLAT);
        GlStateManager.disableBlend();
        GlStateManager.enableAlpha();
        GlStateManager.enableTexture2D();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
    }

    public static void drawRoundedRect(float x, float y, float right, float bottom, float radius, int color) {
        if (radius <= 0.0F) {
            drawRect(x, y, right, bottom, color);
            return;
        }
        float w = right - x;
        float h = bottom - y;
        float maxRadius = Math.min(w, h) * 0.5F;
        if (radius > maxRadius) {
            radius = maxRadius;
        }

        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(r, g, b, a);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glBegin(GL11.GL_POLYGON);

        int segments = 6;
        // Top-right
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 0.5D) * ((double) i / (double) segments);
            GL11.glVertex2d(right - radius + Math.sin(angle) * radius, y + radius - Math.cos(angle) * radius);
        }
        // Bottom-right
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 0.5D) * ((double) i / (double) segments);
            GL11.glVertex2d(right - radius + Math.cos(angle) * radius, bottom - radius + Math.sin(angle) * radius);
        }
        // Bottom-left
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 0.5D) * ((double) i / (double) segments);
            GL11.glVertex2d(x + radius - Math.sin(angle) * radius, bottom - radius + Math.cos(angle) * radius);
        }
        // Top-left
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 0.5D) * ((double) i / (double) segments);
            GL11.glVertex2d(x + radius - Math.cos(angle) * radius, y + radius - Math.sin(angle) * radius);
        }

        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    public static void drawRoundedOutline(float x, float y, float right, float bottom, float radius,
                                          float lineWidth, int color) {
        float w = right - x;
        float h = bottom - y;
        float maxRadius = Math.min(w, h) * 0.5F;
        if (radius > maxRadius) {
            radius = maxRadius;
        }

        float a = (float) (color >> 24 & 255) / 255.0F;
        float r = (float) (color >> 16 & 255) / 255.0F;
        float g = (float) (color >> 8 & 255) / 255.0F;
        float b = (float) (color & 255) / 255.0F;

        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.disableTexture2D();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GlStateManager.color(r, g, b, a);
        GL11.glLineWidth(lineWidth);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glBegin(GL11.GL_LINE_LOOP);

        int segments = 6;
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 0.5D) * ((double) i / (double) segments);
            GL11.glVertex2d(right - radius + Math.sin(angle) * radius, y + radius - Math.cos(angle) * radius);
        }
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 0.5D) * ((double) i / (double) segments);
            GL11.glVertex2d(right - radius + Math.cos(angle) * radius, bottom - radius + Math.sin(angle) * radius);
        }
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 0.5D) * ((double) i / (double) segments);
            GL11.glVertex2d(x + radius - Math.sin(angle) * radius, bottom - radius + Math.cos(angle) * radius);
        }
        for (int i = 0; i <= segments; i++) {
            double angle = (Math.PI * 0.5D) * ((double) i / (double) segments);
            GL11.glVertex2d(x + radius - Math.cos(angle) * radius, y + radius - Math.sin(angle) * radius);
        }

        GL11.glEnd();
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManager.enableTexture2D();
        GlStateManager.disableBlend();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        GlStateManager.popMatrix();
    }

    public static int lerpColor(int startColor, int endColor, float t) {
        if (t <= 0.0F) {
            return startColor;
        }
        if (t >= 1.0F) {
            return endColor;
        }
        int sa = (startColor >> 24) & 255;
        int sr = (startColor >> 16) & 255;
        int sg = (startColor >> 8) & 255;
        int sb = startColor & 255;

        int ea = (endColor >> 24) & 255;
        int er = (endColor >> 16) & 255;
        int eg = (endColor >> 8) & 255;
        int eb = endColor & 255;

        int a = (int) (sa + (ea - sa) * t);
        int r = (int) (sr + (er - sr) * t);
        int g = (int) (sg + (eg - sg) * t);
        int b = (int) (sb + (eb - sb) * t);

        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int withAlpha(int color, int alpha) {
        if (alpha < 0) {
            alpha = 0;
        } else if (alpha > 255) {
            alpha = 255;
        }
        return (alpha << 24) | (color & 0x00FFFFFF);
    }

    public static int chromaColor(long offsetMs, float saturation, float brightness) {
        float hue = ((System.currentTimeMillis() + offsetMs) % 4000L) / 4000.0F;
        return java.awt.Color.HSBtoRGB(hue, saturation, brightness);
    }
}
