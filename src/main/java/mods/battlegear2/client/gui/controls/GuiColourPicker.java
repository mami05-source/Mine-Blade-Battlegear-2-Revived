/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.item.ItemDye
 *  org.lwjgl.input.Mouse
 */
package mods.battlegear2.client.gui.controls;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import mods.battlegear2.client.gui.controls.IControlListener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemDye;
import org.lwjgl.input.Mouse;

public class GuiColourPicker
extends GuiButton {
    private static final int RES = 128;
    private static final DynamicTexture sb_buffer;
    private static final DynamicTexture hue_buffer;
    private static final DynamicTexture background_buffer;
    private static final DynamicTexture default_colours;
    public static final int DEFAULT_COLOURS = 1;
    public static final int ALPHA_SELECTION = 2;
    public static final int COLOUR_DISPLAY = 4;
    private int dragState = 0;
    private static final int DRAG_NONE = 0;
    private static final int DRAG_SB = 1;
    private static final int DRAG_HUE = 2;
    private static final int DRAG_ALPHA = 3;
    private int selectedRGB;
    private float[] selectedHSB;
    private float selected_alpha;
    private int sb_start_x;
    private int sb_start_y;
    private int hue_start_x;
    private int alpha_start_x;
    private int type;
    public List<IControlListener> listeners = new ArrayList<IControlListener>();

    public GuiColourPicker(int id, int x, int y, int rgb, int type) {
        super(id, x, y, (type & 2) == 2 ? 80 : 64, 48 + (type & 1) == 1 ? 0 : (16 + (type & 4) == 4 ? 0 : 16), "");
        this.type = type;
        this.sb_start_x = x;
        this.sb_start_y = y;
        if (this.isSwitchOn(1)) {
            this.sb_start_y += 16;
        }
        this.hue_start_x = this.sb_start_x + 52;
        this.alpha_start_x = this.hue_start_x + 16;
        this.selectColour(rgb);
    }

    private void calculateBuffers() {
        if (this.enabled && this.visible) {
            for (IControlListener l : this.listeners) {
                l.actionPreformed(this);
            }
        }
        int[] pixels = sb_buffer.getTextureData();
        for (int s = 0; s < 128; ++s) {
            for (int b = 0; b < 128; ++b) {
                pixels[s * 128 + b] = Color.getHSBColor(this.selectedHSB[0], 1.0f - (float)s / 128.0f, (float)b / 128.0f).getRGB() | 0xFF000000;
            }
        }
    }

    public void mouseReleased(int par1, int par2) {
        super.mouseReleased(par1, par2);
        this.dragState = 0;
    }

    private float bound(float val) {
        return Math.min(Math.max(val, 0.0f), 1.0f);
    }

    public boolean mousePressed(Minecraft par1Minecraft, int x, int y) {
        if (x >= this.hue_start_x && x < 12 + this.hue_start_x && y >= this.sb_start_y && y < 48 + this.sb_start_y) {
            float hue = (float)(y - this.sb_start_y) / 48.0f;
            hue = this.bound(hue);
            this.selectColour(hue, this.selectedHSB[1], this.selectedHSB[2], this.selected_alpha);
            this.dragState = 2;
            return true;
        }
        if (x >= this.sb_start_x && x < this.sb_start_x + 48 && y >= this.sb_start_y && y < this.sb_start_y + 48) {
            float sat = 1.0f - (float)(y - this.sb_start_y) / 48.0f;
            sat = this.bound(sat);
            float bright = (float)(x - this.sb_start_x) / 48.0f;
            bright = this.bound(bright);
            this.selectColour(this.selectedHSB[0], sat, bright, this.selected_alpha);
            this.dragState = 1;
            return true;
        }
        if (this.isSwitchOn(2) && x >= this.alpha_start_x && x < 12 + this.alpha_start_x && y >= this.sb_start_y && y < 48 + this.sb_start_y) {
            float alpha = 1.0f - (float)(y - this.sb_start_y) / 48.0f;
            alpha = this.bound(alpha);
            this.selectColour(this.selectedHSB[0], this.selectedHSB[1], this.selectedHSB[2], alpha);
            this.dragState = 3;
            return true;
        }
        if (this.isSwitchOn(1) && x >= this.xPosition && x < 48 + this.xPosition && y >= this.yPosition && y < 12 + this.yPosition) {
            this.selectColour(ItemDye.dyeColors[(x - this.xPosition) / 6 + (y - this.yPosition) / 6 * 8] | 0xFF000000);
            return true;
        }
        return super.mousePressed(par1Minecraft, x, y);
    }

    public void drawButton(Minecraft mc, int mouse_x, int mouse_y) {
        if (this.visible) {
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
            GlStateManager.pushMatrix();
            sb_buffer.updateDynamicTexture();
            this.drawTexturedModalRect(this.sb_start_x, this.sb_start_y, 48, 48, 0, 0, 1, 1);
            hue_buffer.updateDynamicTexture();
            this.drawTexturedModalRect(this.hue_start_x, this.sb_start_y, 12, 48, 0, 0, 1, 1);
            if (this.isSwitchOn(2)) {
                background_buffer.updateDynamicTexture();
                this.drawTexturedModalRect(this.alpha_start_x, this.sb_start_y, 12, 48, 0, 0, 2, 8);
                this.drawGradientRect(this.alpha_start_x, this.sb_start_y, this.alpha_start_x + 12, this.sb_start_y + 48, this.selectedRGB | 0xFF000000, this.selectedRGB & 0xFFFFFF);
            }
            if (this.isSwitchOn(1)) {
                default_colours.updateDynamicTexture();
                this.drawTexturedModalRect(this.xPosition, this.yPosition, 48, 12, 0, 0, 1, 1);
            }
            if (this.isSwitchOn(4)) {
                background_buffer.updateDynamicTexture();
                this.drawTexturedModalRect(this.sb_start_x, this.sb_start_y + 52, 48, 12, 0, 0, 8, 2);
                GuiColourPicker.drawRect((int)this.sb_start_x, (int)(this.sb_start_y + 52), (int)(this.sb_start_x + 48), (int)(this.sb_start_y + 64), (int)this.selectedRGB);
                GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
            }
            GlStateManager.pushMatrix();
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
            GlStateManager.enableBlend();
            GlStateManager.blendFunc((int)775, (int)0);
            GuiColourPicker.drawRect2(this.sb_start_x, this.sb_start_y + (int)((1.0f - this.selectedHSB[1]) * 48.0f), this.sb_start_x + 48, this.sb_start_y + (int)((1.0f - this.selectedHSB[1]) * 48.0f) + 1, -1);
            GuiColourPicker.drawRect2(this.sb_start_x + (int)(this.selectedHSB[2] * 48.0f), this.sb_start_y, this.sb_start_x + (int)(this.selectedHSB[2] * 48.0f) + 1, this.sb_start_y + 48, -1);
            GuiColourPicker.drawRect2(this.hue_start_x, this.sb_start_y + (int)(this.selectedHSB[0] * 48.0f), this.hue_start_x + 12, this.sb_start_y + (int)(this.selectedHSB[0] * 48.0f) + 1, -1);
            if (this.isSwitchOn(2)) {
                GuiColourPicker.drawRect2(this.alpha_start_x, this.sb_start_y + (int)((1.0f - this.selected_alpha) * 48.0f), this.alpha_start_x + 12, this.sb_start_y + (int)((1.0f - this.selected_alpha) * 48.0f) + 1, -1);
            }
            GlStateManager.disableBlend();
            GlStateManager.popMatrix();
            GlStateManager.popMatrix();
            if (Mouse.isButtonDown((int)0) && this.enabled) {
                switch (this.dragState) {
                    case 2: {
                        float hue = (float)(mouse_y - this.sb_start_y) / 48.0f;
                        hue = this.bound(hue);
                        this.selectColour(hue, this.selectedHSB[1], this.selectedHSB[2], this.selected_alpha);
                        break;
                    }
                    case 3: {
                        float alpha = 1.0f - (float)(mouse_y - this.sb_start_y) / 48.0f;
                        alpha = this.bound(alpha);
                        this.selectColour(this.selectedHSB[0], this.selectedHSB[1], this.selectedHSB[2], alpha);
                        break;
                    }
                    case 1: {
                        float sat = 1.0f - (float)(mouse_y - this.sb_start_y) / 48.0f;
                        sat = this.bound(sat);
                        float bright = (float)(mouse_x - this.sb_start_x) / 48.0f;
                        bright = this.bound(bright);
                        this.selectColour(this.selectedHSB[0], sat, bright, this.selected_alpha);
                    }
                }
            } else {
                this.dragState = 0;
            }
        }
    }

    public void selectColour(int rgb) {
        this.selectedRGB = rgb;
        this.selectedHSB = Color.RGBtoHSB((rgb & 0xFF0000) >> 16, (rgb & 0xFF00) >> 8, rgb & 0xFF, new float[3]);
        this.selected_alpha = (float)((rgb & 0xFF000000) >>> 24) / 255.0f;
        this.calculateBuffers();
    }

    public void selectColour(float hue, float sat, float bright, float alpha) {
        this.selectedHSB = new float[]{hue, sat, bright};
        this.selected_alpha = alpha;
        this.selectedRGB = Color.HSBtoRGB(hue, sat, bright) & 0xFFFFFF | (int)(alpha * 255.0f) << 24;
        this.calculateBuffers();
    }

    private boolean isSwitchOn(int switchMask) {
        return (this.type & switchMask) == switchMask;
    }

    public void addListener(IControlListener listener) {
        this.listeners.add(listener);
    }

    public void drawTexturedModalRect(int x, int y, int width, int height, int tex_x, int tex_y, int tex_width, int tex_height) {
        Tessellator tessellator = Tessellator.getInstance();
        tessellator.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
        tessellator.getWorldRenderer().pos((double)x, (double)(y + height), (double)this.zLevel).tex((double)tex_x, (double)(tex_y + tex_height)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)(y + height), (double)this.zLevel).tex((double)(tex_x + tex_width), (double)(tex_y + tex_height)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)y, (double)this.zLevel).tex((double)(tex_x + tex_width), (double)tex_y).endVertex();
        tessellator.getWorldRenderer().pos((double)x, (double)y, (double)this.zLevel).tex((double)tex_x, (double)tex_y).endVertex();
        tessellator.draw();
    }

    public static void drawRect2(int x1, int y1, int x2, int y2, int colour) {
        int j1;
        if (x1 < x2) {
            j1 = x1;
            x1 = x2;
            x2 = j1;
        }
        if (y1 < y2) {
            j1 = y1;
            y1 = y2;
            y2 = j1;
        }
        float f = (float)(colour >> 24 & 0xFF) / 255.0f;
        float f1 = (float)(colour >> 16 & 0xFF) / 255.0f;
        float f2 = (float)(colour >> 8 & 0xFF) / 255.0f;
        float f3 = (float)(colour & 0xFF) / 255.0f;
        Tessellator tessellator = Tessellator.getInstance();
        GlStateManager.color((float)f1, (float)f2, (float)f3, (float)f);
        tessellator.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION);
        tessellator.getWorldRenderer().pos((double)x1, (double)y2, 0.0).endVertex();
        tessellator.getWorldRenderer().pos((double)x2, (double)y2, 0.0).endVertex();
        tessellator.getWorldRenderer().pos((double)x2, (double)y1, 0.0).endVertex();
        tessellator.getWorldRenderer().pos((double)x1, (double)y1, 0.0).endVertex();
        tessellator.draw();
    }

    public int getRGB() {
        return this.selectedRGB;
    }

    static {
        int i;
        sb_buffer = new DynamicTexture(128, 128);
        hue_buffer = new DynamicTexture(1, 128);
        background_buffer = new DynamicTexture(2, 2);
        default_colours = new DynamicTexture(8, 2);
        int[] pixels = hue_buffer.getTextureData();
        for (i = 0; i < pixels.length; ++i) {
            pixels[i] = Color.getHSBColor((float)i / 128.0f, 1.0f, 1.0f).getRGB() | 0xFF000000;
        }
        pixels = background_buffer.getTextureData();
        pixels[0] = -10066330;
        pixels[3] = -10066330;
        pixels[1] = -6710887;
        pixels[2] = -6710887;
        pixels = default_colours.getTextureData();
        for (i = 0; i < ItemDye.dyeColors.length; ++i) {
            pixels[i] = ItemDye.dyeColors[i] | 0xFF000000;
        }
    }
}

