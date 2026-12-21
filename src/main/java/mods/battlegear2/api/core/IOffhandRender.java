/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.api.core;

import net.minecraft.item.ItemStack;

public interface IOffhandRender {
    public ItemStack getItemToRender();

    public void setItemToRender(ItemStack var1);

    public int getEquippedItemSlot();

    public void setEquippedItemSlot(int var1);

    public float getEquippedProgress();

    public void setEquippedProgress(float var1);

    public float getPrevEquippedProgress();

    public void setPrevEquippedProgress(float var1);
}

