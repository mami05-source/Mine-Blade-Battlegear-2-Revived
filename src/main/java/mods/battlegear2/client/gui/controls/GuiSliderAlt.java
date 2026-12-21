/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.renderer.GlStateManager
 */
package mods.battlegear2.client.gui.controls;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;

public class GuiSliderAlt
extends GuiButton {
    public float sliderValue = 1.0f;
    public boolean dragging;
    private int min;
    private int max;
    private String label;

    public GuiSliderAlt(int par1, int par2, int par3, int width, String par5Str, float par6, int min, int max) {
        super(par1, par2, par3, width, 20, par5Str);
        this.min = min;
        this.max = max;
        this.label = par5Str;
        this.sliderValue = par6;
    }

    public int getHoverState(boolean par1) {
        return 0;
    }

    protected void mouseDragged(Minecraft par1Minecraft, int par2, int par3) {
        if (this.visible) {
            if (this.dragging) {
                this.slideChange(par2);
            }
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            this.drawTexturedModalRect(this.xPosition + (int)(this.sliderValue * (float)(this.width - 8)), this.yPosition, 0, 66, 4, 20);
            this.drawTexturedModalRect(this.xPosition + (int)(this.sliderValue * (float)(this.width - 8)) + 4, this.yPosition, 196, 66, 4, 20);
        }
    }

    public void slideChange(int varX) {
        this.sliderValue = (float)(varX - (this.xPosition + 4)) / (float)(this.width - 8);
        if (this.sliderValue < 0.0f) {
            this.sliderValue = 0.0f;
        }
        if (this.sliderValue > 1.0f) {
            this.sliderValue = 1.0f;
        }
        this.displayString = this.label + ": " + ((int)((float)(this.max - this.min) * this.sliderValue) + this.min);
    }

    public boolean mousePressed(Minecraft par1Minecraft, int par2, int par3) {
        if (super.mousePressed(par1Minecraft, par2, par3)) {
            this.slideChange(par2);
            this.dragging = true;
            return true;
        }
        return false;
    }

    public void mouseReleased(int par1, int par2) {
        this.dragging = false;
    }

    public int getValue() {
        return (int)((float)(this.max - this.min) * this.sliderValue) + this.min;
    }
}

