/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.ScaledResolution
 */
package mods.battlegear2.client.gui.controls;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.ScaledResolution;

public class GuiDrawButton
extends GuiButton {
    private final IDrawnHandler drawer;
    private final int initX;
    private final int initY;
    private boolean dragged = false;
    private int varX;
    private int varY;

    public GuiDrawButton(int id, int posX, int posY, int width, int height, IDrawnHandler handler) {
        super(id, posX, posY, width, height, "");
        this.drawer = handler;
        this.initX = posX;
        this.initY = posY;
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
        this.drawer.drawElement(new ScaledResolution(mc), this.xPosition, this.yPosition);
        this.mouseDragged(mc, mouseX, mouseY);
    }

    protected void mouseDragged(Minecraft par1Minecraft, int x, int y) {
        if (this.dragged) {
            this.xPosition = x - this.varX;
            this.yPosition = y - this.varY;
        }
    }

    public boolean mousePressed(Minecraft mc, int x, int y) {
        if (super.mousePressed(mc, x, y)) {
            this.varX = x - this.xPosition;
            this.varY = y - this.yPosition;
            this.dragged = true;
            return true;
        }
        return false;
    }

    public void mouseReleased(int x, int y) {
        this.dragged = false;
        this.xPosition = x - this.varX;
        this.yPosition = y - this.varY;
    }

    public int getDragX() {
        return this.xPosition - this.initX;
    }

    public int getDragY() {
        return this.yPosition - this.initY;
    }

    public static interface IDrawnHandler {
        public void drawElement(ScaledResolution var1, int var2, int var3);
    }
}

