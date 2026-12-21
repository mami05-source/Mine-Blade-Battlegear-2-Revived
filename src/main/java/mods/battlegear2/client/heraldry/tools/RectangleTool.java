/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.input.Mouse
 */
package mods.battlegear2.client.heraldry.tools;

import mods.battlegear2.api.heraldry.ITool;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.input.Mouse;

public class RectangleTool
implements ITool {
    public int last_x = -1000;
    public int last_y = -1000;

    @Override
    public String getToolName() {
        return "tool.rectangle";
    }

    @Override
    public ResourceLocation getToolImage() {
        return new ResourceLocation("battlegear2:textures/" + this.getToolName() + ".png");
    }

    @Override
    public void drawOverlay(int x, int y, int[] pixelsCurrent, DynamicTexture overlay, int rgb, boolean shift) {
        int[] pixelsOverlay = overlay.getTextureData();
        System.arraycopy(pixelsCurrent, 0, pixelsOverlay, 0, pixelsOverlay.length);
        if (Mouse.isButtonDown((int)0) && this.last_x > -1000 && this.last_y > -1000) {
            if (shift) {
                y = this.last_y > y ? this.last_y - Math.abs(this.last_x - x) : this.last_y + Math.abs(this.last_x - x);
            }
            this.drawShape(Math.min(this.last_x, x), Math.min(this.last_y, y), Math.max(this.last_x, x), Math.max(this.last_y, y), pixelsOverlay, rgb);
        }
    }

    @Override
    public void draw(int x, int y, int[] pixels, int rgb, boolean shift) {
        if (Mouse.getEventButton() == 0 && !Mouse.getEventButtonState() && this.last_x > -1000 && this.last_y > -1000) {
            if (shift) {
                y = this.last_y > y ? this.last_y - Math.abs(this.last_x - x) : this.last_y + Math.abs(this.last_x - x);
            }
            this.drawShape(Math.min(this.last_x, x), Math.min(this.last_y, y), Math.max(this.last_x, x), Math.max(this.last_y, y), pixels, rgb);
        }
    }

    protected void drawShape(int minX, int minY, int maxX, int maxY, int[] pixels, int rgb) {
        int i;
        for (i = minX; i <= maxX; ++i) {
            if (i <= -1 || i >= 32) continue;
            if (minY > -1 && minY < 32) {
                pixels[i + 32 * minY] = rgb;
            }
            if (maxY <= -1 || maxY >= 32) continue;
            pixels[i + 32 * maxY] = rgb;
        }
        for (i = minY; i <= maxY; ++i) {
            if (i <= -1 || i >= 32) continue;
            if (minX > -1 && minX < 32) {
                pixels[minX + 32 * i] = rgb;
            }
            if (maxX <= -1 || maxX >= 32) continue;
            pixels[maxX + 32 * i] = rgb;
        }
    }
}

