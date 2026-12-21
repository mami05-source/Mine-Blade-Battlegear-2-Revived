/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.api;

import net.minecraft.item.ItemStack;

public interface IDyable {
    public boolean hasColor(ItemStack var1);

    public int getColor(ItemStack var1);

    public void setColor(ItemStack var1, int var2);

    public void removeColor(ItemStack var1);

    public int getDefaultColor(ItemStack var1);
}

