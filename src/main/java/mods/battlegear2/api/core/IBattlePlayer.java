/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 */
package mods.battlegear2.api.core;

import net.minecraft.entity.Entity;

public interface IBattlePlayer {
    public void swingOffItem();

    public float getOffSwingProgress(float var1);

    public void attackTargetEntityWithCurrentOffItem(Entity var1);

    public boolean isBattlemode();

    public boolean isBlockingWithShield();

    public void setBlockingWithShield(boolean var1);

    public int getSpecialActionTimer();

    public void setSpecialActionTimer(int var1);
}

