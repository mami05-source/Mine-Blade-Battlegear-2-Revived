/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.api.heraldry;

import java.util.List;
import net.minecraft.item.ItemStack;

public interface IFlagHolder {
    public void clearFlags();

    public boolean addFlag(ItemStack var1);

    public List<ItemStack> getFlags();

    public float getTextureDimensions(int var1, int var2);

    public int getOrientation();
}

