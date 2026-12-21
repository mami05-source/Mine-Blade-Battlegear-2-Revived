/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.util.ResourceLocation
 */
package mods.battlegear2.client.gui.controls;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

public class GuiToggleButton
extends GuiButton {
    public static final ResourceLocation resourceLocation = new ResourceLocation("battlegear2", "textures/gui/widgets-extra.png");
    private boolean isSelected = false;
    private GuiToggleButton[] siblingButtons = new GuiToggleButton[0];

    public GuiToggleButton(int id, int x, int y, String label, FontRenderer font) {
        this(id, x, y, font.getStringWidth(label) + 10, 20, label);
    }

    public GuiToggleButton(int id, int x, int y, int width, int height, String label) {
        super(id, x, y, width, height, label);
    }

    public void setSelected(boolean b) {
        this.isSelected = b;
    }

    public boolean getSelected() {
        return this.isSelected;
    }

    public void setSiblings(GuiToggleButton[] buttons) {
        this.siblingButtons = buttons;
    }

    public void drawButton(Minecraft par1Minecraft, int par2, int par3) {
        if (this.visible) {
            FontRenderer fontrenderer = par1Minecraft.fontRendererObj;
            par1Minecraft.getTextureManager().bindTexture(resourceLocation);
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            this.hovered = par2 >= this.xPosition && par3 >= this.yPosition && par2 < this.xPosition + this.width && par3 < this.yPosition + this.height;
            int k = this.getHoverState(this.hovered);
            this.drawTexturedModalRect(this.xPosition, this.yPosition, 0, k * 20, this.width / 2, this.height);
            this.drawTexturedModalRect(this.xPosition + this.width / 2, this.yPosition, 200 - this.width / 2, k * 20, this.width / 2, this.height);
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

    public int getHoverState(boolean par1) {
        int b0 = 3;
        if (this.isSelected) {
            b0 = 1;
        } else if (!this.enabled) {
            b0 = 0;
        } else if (par1) {
            b0 = 2;
        }
        return b0;
    }

    public void toggleDisplayString() {
        int i = this.displayString.indexOf("true");
        if (i > 0) {
            this.displayString = this.displayString.substring(0, i) + "false";
        } else {
            i = this.displayString.indexOf("false");
            if (i > 0) {
                this.displayString = this.displayString.substring(0, i) + "true";
            }
        }
    }
}

