/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.gui.inventory.GuiInventory
 *  net.minecraft.client.renderer.InventoryEffectRenderer
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.fml.client.config.GuiUtils
 */
package mods.battlegear2.client.gui.controls;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.config.GuiUtils;

public abstract class GuiPlaceableButton
extends GuiButton {
    public static final ResourceLocation CREATIVE_TABS = new ResourceLocation("textures/gui/container/creative_inventory/tabs.png");
    public static final int HEIGHT = 20;
    public static final int TAB_DIM = 28;
    public static final int TAB_BORDER = 3;
    protected int deltaY = 0;
    private final String oldName;

    public GuiPlaceableButton(int par1, String name) {
        super(par1, 0, 0, 24, 20, name);
        this.oldName = name;
    }

    public void place(int count, int guiLeft, int guiTop) {
        this.xPosition = guiLeft + count / 2 * this.width;
        this.yPosition = guiTop + count % 2 * this.height;
    }

    public boolean mousePressed(Minecraft mc, int mouseX, int mouseY) {
        boolean inWindow = super.mousePressed(mc, mouseX, mouseY);
        if (inWindow) {
            if (!this.isInGui(mc.currentScreen)) {
                this.openGui(mc);
            } else {
                mc.displayGuiScreen((GuiScreen)new GuiInventory((EntityPlayer)mc.thePlayer));
            }
        }
        return inWindow;
    }

    public final boolean isInGui(GuiScreen currentScreen) {
        return currentScreen.getClass() == this.getGUIClass();
    }

    public int getHoverState(boolean isMouseOver) {
        if (!this.isInGui(Minecraft.getMinecraft().currentScreen)) {
            this.displayString = this.oldName;
            return super.getHoverState(isMouseOver);
        }
        this.displayString = "Main";
        return 0;
    }

    public void drawButton(Minecraft mc, int mouseX, int mouseY) {
        if (this.visible) {
            if (mc.currentScreen instanceof InventoryEffectRenderer) {
                int size;
                if (this.deltaY != 0) {
                    this.yPosition -= this.deltaY;
                    this.deltaY = 0;
                }
                if ((size = mc.thePlayer.getActivePotionEffects().size()) > 0) {
                    int off = 33;
                    if (size > 4) {
                        off = -2 * this.height;
                        size = 1;
                    }
                    this.deltaY = off * size;
                    this.yPosition += this.deltaY;
                }
            }
            this.hovered = mouseX >= this.xPosition && mouseY >= this.yPosition && mouseX < this.xPosition + this.width && mouseY < this.yPosition + this.height;
            int k = this.getHoverState(this.hovered);
            this.drawTextureBox(k);
            this.mouseDragged(mc, mouseX, mouseY);
            int color = 0xE0E0E0;
            if (this.packedFGColour != 0) {
                color = this.packedFGColour;
            } else if (!this.enabled) {
                color = 0xA0A0A0;
            } else if (this.hovered) {
                color = 0xFFFFA0;
            }
            this.drawCenteredString(mc.fontRendererObj, this.displayString, this.xPosition + this.width / 2, this.yPosition + (this.height - 8) / 2, color);
        }
    }

    protected void drawTextureBox(int hoverState) {
        GuiUtils.drawContinuousTexturedBox((ResourceLocation)CREATIVE_TABS, (int)this.xPosition, (int)this.yPosition, (int)0, (int)(2 + (hoverState > 0 ? 30 : 0)), (int)this.width, (int)this.height, (int)28, (int)28, (int)3, (int)3, (int)3, (int)3, (float)this.zLevel);
    }

    protected abstract Class<? extends GuiScreen> getGUIClass();

    protected abstract void openGui(Minecraft var1);

    public abstract GuiPlaceableButton copy();
}

