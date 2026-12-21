/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.api.weapons;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

@Deprecated
public interface IHitTimeModifier {
    public int getHitTime(ItemStack var1, EntityLivingBase var2);
}

