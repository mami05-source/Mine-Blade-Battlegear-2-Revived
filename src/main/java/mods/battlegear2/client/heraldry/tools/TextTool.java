/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.util.ResourceLocation
 */
package mods.battlegear2.client.heraldry.tools;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import mods.battlegear2.api.heraldry.ITool;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class TextTool
implements ITool {
    public int click_x = -1000;
    public int click_y = -1000;
    public String text = "";

    @Override
    public String getToolName() {
        return "tool.text";
    }

    @Override
    public ResourceLocation getToolImage() {
        return new ResourceLocation("battlegear2:textures/" + this.getToolName() + ".png");
    }

    @Override
    public void drawOverlay(int x, int y, int[] pixals, DynamicTexture overlay, int rgb, boolean shift) {
        BufferedImage bi = new BufferedImage(32, 32, 6);
        bi.setRGB(0, 0, 32, 32, pixals, 0, 32);
        Graphics2D g = (Graphics2D)bi.getGraphics();
        g.setColor(new Color(rgb));
        Font f = new Font("Arial", 0, 10);
        g.setFont(f);
        g.drawString(this.text, this.click_x, this.click_y);
        int length = (int)f.getStringBounds(this.text, 0, this.text.length(), g.getFontRenderContext()).getMaxX();
        if (System.currentTimeMillis() / 500L % 2L == 0L) {
            g.drawLine(length + this.click_x + 1, this.click_y, length + this.click_x + 1, this.click_y - 8);
        }
        int[] pixelsOverlay = overlay.getTextureData();
        for (int x0 = 0; x0 < 32; ++x0) {
            for (int y0 = 0; y0 < 32; ++y0) {
                pixelsOverlay[x0 + 32 * y0] = bi.getRGB(x0, y0);
            }
        }
        overlay.updateDynamicTexture();
    }

    public void pressEnter(int[] pixals, int rgb) {
        BufferedImage bi = new BufferedImage(32, 32, 6);
        bi.setRGB(0, 0, 32, 32, pixals, 0, 32);
        Graphics2D g = (Graphics2D)bi.getGraphics();
        g.setColor(new Color(rgb));
        Font f = new Font("Arial", 0, 10);
        g.setFont(f);
        g.drawString(this.text, this.click_x, this.click_y);
        for (int x0 = 0; x0 < 32; ++x0) {
            for (int y0 = 0; y0 < 32; ++y0) {
                pixals[x0 + 32 * y0] = bi.getRGB(x0, y0);
            }
        }
        this.click_x = -1000;
        this.click_y = -1000;
        this.text = "";
    }

    @Override
    public void draw(int x, int y, int[] pixels, int rgb, boolean shift) {
        this.click_x = x;
        this.click_y = y;
    }
}

