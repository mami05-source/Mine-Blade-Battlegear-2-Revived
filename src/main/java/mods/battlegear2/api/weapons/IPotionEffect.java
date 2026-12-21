/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.potion.PotionEffect
 */
package mods.battlegear2.api.weapons;

import java.util.Map;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;

public interface IPotionEffect {
    public Map<PotionEffect, Float> getEffectsOnHit(EntityLivingBase var1, EntityLivingBase var2);
}

