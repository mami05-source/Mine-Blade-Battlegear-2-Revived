/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.DamageSource
 */
package mods.battlegear2.api.shield;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;

public interface IShield {
    public float getDecayRate(ItemStack var1);

    public float getRecoveryRate(ItemStack var1);

    public boolean canBlock(ItemStack var1, DamageSource var2);

    public float getDamageDecayRate(ItemStack var1, float var2);

    public float getBlockAngle(ItemStack var1);

    public int getBashTimer(ItemStack var1);

    public void blockAnimation(EntityPlayer var1, float var2);

    public float getDamageReduction(ItemStack var1, DamageSource var2);
}

