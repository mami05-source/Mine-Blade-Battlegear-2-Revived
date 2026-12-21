/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  org.apache.commons.lang3.builder.HashCodeBuilder
 */
package mods.battlegear2.api;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public class StackHolder {
    public final ItemStack stack;
    private int hash;

    public StackHolder(ItemStack stack) {
        if (stack == null || stack.getItem() == null) {
            throw new IllegalArgumentException("StackHolder doesn't accept null");
        }
        this.stack = stack;
    }

    public int hashCode() {
        if (this.hash == 0) {
            int init = 17;
            int mult = 37;
            this.hash = new HashCodeBuilder(init, mult).append(Item.getIdFromItem((Item)this.stack.getItem())).append(this.stack.getItemDamage()).append((Object)this.stack.getTagCompound()).toHashCode();
            assert (this.hash != 0) : "Hashcode builder failed to follow its contract";
        }
        return this.hash;
    }

    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        return obj != null && obj instanceof StackHolder && ItemStack.areItemStacksEqual((ItemStack)this.stack, (ItemStack)((StackHolder)obj).stack);
    }
}

