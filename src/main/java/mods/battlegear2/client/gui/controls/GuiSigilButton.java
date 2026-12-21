/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.fml.client.config.GuiUtils
 */
package mods.battlegear2.client.gui.controls;

import mods.battlegear2.client.gui.BattlegearSigilGUI;
import mods.battlegear2.client.gui.controls.GuiPlaceableButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.config.GuiUtils;

public final class GuiSigilButton
extends GuiPlaceableButton {
    public GuiSigilButton(int par1) {
        super(par1, "Sigil");
    }

    @Override
    protected void openGui(Minecraft mc) {
        BattlegearSigilGUI.open((EntityPlayer)mc.thePlayer);
    }

    @Override
    protected Class<? extends GuiScreen> getGUIClass() {
        return BattlegearSigilGUI.class;
    }

    @Override
    public GuiPlaceableButton copy() {
        return new GuiSigilButton(this.id);
    }

    @Override
    protected void drawTextureBox(int hoverState) {
        GuiUtils.drawContinuousTexturedBox((ResourceLocation)CREATIVE_TABS, (int)this.xPosition, (int)this.yPosition, (int)0, (int)(64 + (hoverState > 0 ? 36 : 0)), (int)this.width, (int)this.height, (int)28, (int)28, (int)3, (int)3, (int)3, (int)3, (float)this.zLevel);
    }
}

