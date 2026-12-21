/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.event.entity.player.PlayerEvent
 */
package mods.battlegear2.api.core;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;

public class UnhandledInventoryItemEvent
extends PlayerEvent {
    public final int inventorySlot;
    public final ItemStack item;

    public UnhandledInventoryItemEvent(EntityPlayer player, int slot, ItemStack itemStack) {
        super(player);
        this.inventorySlot = slot;
        this.item = itemStack;
    }
}

