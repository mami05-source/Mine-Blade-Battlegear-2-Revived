/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.renderer.GlStateManager
 */
package mods.battlegear2.client.gui.controls;

import mods.battlegear2.client.gui.controls.GuiToggleButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;

public class GuiColourToggleButton
extends GuiToggleButton {
    private int colour;

    public GuiColourToggleButton(int id, int x, int y, int colour) {
        super(id, x, y, 15, 15, "");
        this.colour = colour;
        System.out.println((float)(colour >> 24 & 0xFF) / 255.0f + ", " + (float)(colour >> 16 & 0xFF) / 255.0f + ", " + (float)(colour >> 8 & 0xFF) / 255.0f + ", " + (float)(colour >> 0 & 0xFF) / 255.0f);
    }

    @Override
    public void drawButton(Minecraft par1Minecraft, int par2, int par3) {
        if (this.visible) {
            FontRenderer fontrenderer = par1Minecraft.fontRendererObj;
            par1Minecraft.getTextureManager().bindTexture(GuiToggleButton.resourceLocation);
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            this.hovered = par2 >= this.xPosition && par3 >= this.yPosition && par2 < this.xPosition + this.width && par3 < this.yPosition + this.height;
            int k = this.getHoverState(this.hovered);
            this.drawTexturedModalRect(this.xPosition, this.yPosition, 200, k * 15, this.width, this.height);
            GlStateManager.color((float)((float)(this.colour >> 16 & 0xFF) / 255.0f), (float)((float)(this.colour >> 8 & 0xFF) / 255.0f), (float)((float)(this.colour >> 0 & 0xFF) / 255.0f), (float)((float)(this.colour >> 24 & 0xFF) / 255.0f));
            this.drawTexturedModalRect(this.xPosition, this.yPosition, 200, 60, this.width, this.height);
            this.mouseDragged(par1Minecraft, par2, par3);
            int l = 0xE0E0E0;
            if (!this.enabled) {
                l = -6250336;
            } else if (this.hovered) {
                l = 0xFFFFA0;
            }
            this.drawCenteredString(fontrenderer, this.displayString, this.xPosition + this.width / 2, this.yPosition + (this.height - 8) / 2, l);
        }
    }

    public int getColour() {
        return this.colour;
    }

    public void setColour(int colour) {
        this.colour = colour;
    }
}

