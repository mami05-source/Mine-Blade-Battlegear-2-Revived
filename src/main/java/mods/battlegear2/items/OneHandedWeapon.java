/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.items;

import mods.battlegear2.items.ItemWeapon;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class OneHandedWeapon
extends ItemWeapon {
    public OneHandedWeapon(Item.ToolMaterial material, String named) {
        super(material, named);
    }

    @Override
    public boolean allowOffhand(ItemStack mainhand, ItemStack offhand, EntityPlayer player) {
        return true;
    }

    @Override
    public boolean isOffhandWieldable(ItemStack off, EntityPlayer player) {
        return true;
    }

    @Override
    public boolean sheatheOnBack(ItemStack item) {
        return false;
    }

    public int getItemEnchantability() {
        return this.getMaterial().getEnchantability();
    }
}

