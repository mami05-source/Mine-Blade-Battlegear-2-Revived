/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  tconstruct.client.tabs.AbstractTab
 */
package mods.battlegear2.client.gui.controls;

import mods.battlegear2.client.gui.BattlegearSigilGUI;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import tconstruct.client.tabs.AbstractTab;

public class SigilTab
extends AbstractTab {
    public SigilTab() {
        super(1, 0, 0, new ItemStack(Items.item_frame, 1, 0));
    }

    public void onTabClicked() {
        BattlegearSigilGUI.open((EntityPlayer)Minecraft.getMinecraft().thePlayer);
    }

    public boolean shouldAddToList() {
        return true;
    }
}

