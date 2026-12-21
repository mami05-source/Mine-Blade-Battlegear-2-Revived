/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.entity.player.EntityPlayer
 */
package mods.battlegear2.client.gui.controls;

import mods.battlegear2.client.gui.BattleEquipGUI;
import mods.battlegear2.client.gui.controls.GuiPlaceableButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.entity.player.EntityPlayer;

public final class GuiBGInventoryButton
extends GuiPlaceableButton {
    public GuiBGInventoryButton(int par1) {
        super(par1, "BG");
    }

    @Override
    protected void openGui(Minecraft mc) {
        BattleEquipGUI.open((EntityPlayer)mc.thePlayer);
    }

    @Override
    protected Class<? extends GuiScreen> getGUIClass() {
        return BattleEquipGUI.class;
    }

    @Override
    public GuiPlaceableButton copy() {
        return new GuiBGInventoryButton(this.id);
    }
}

