/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  tconstruct.client.tabs.AbstractTab
 */
package mods.battlegear2.client.gui.controls;

import mods.battlegear2.client.gui.BattleEquipGUI;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import tconstruct.client.tabs.AbstractTab;

public class EquipGearTab
extends AbstractTab {
    public EquipGearTab() {
        super(0, 0, 0, new ItemStack(BattlegearConfig.findNonNullItemIcon()));
    }

    public void onTabClicked() {
        BattleEquipGUI.open((EntityPlayer)Minecraft.getMinecraft().thePlayer);
    }

    public boolean shouldAddToList() {
        return true;
    }
}

