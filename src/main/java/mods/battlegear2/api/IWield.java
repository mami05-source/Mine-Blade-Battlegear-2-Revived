/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.api;

import mods.battlegear2.api.weapons.WeaponRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface IWield {
    public WeaponRegistry.Wield getWieldStyle(ItemStack var1, EntityPlayer var2);
}

