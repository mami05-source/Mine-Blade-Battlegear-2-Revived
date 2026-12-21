/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.api.heraldry;

import net.minecraft.item.ItemStack;

public interface IHeraldryItem {
    public static final String heraldryTag = "hc1";

    public boolean hasHeraldry(ItemStack var1);

    public byte[] getHeraldry(ItemStack var1);

    public void setHeraldry(ItemStack var1, byte[] var2);

    public void removeHeraldry(ItemStack var1);

    public boolean shouldDoPass(HeraldyRenderPassess var1);

    public boolean useDefaultRenderer();

    public static enum HeraldyRenderPassess {
        Pattern,
        SecondaryColourTrim,
        PostRenderIcon;

    }
}

