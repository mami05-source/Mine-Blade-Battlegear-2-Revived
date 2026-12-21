/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent
 *  net.minecraftforge.fml.common.eventhandler.Event$Result
 */
package mods.battlegear2.api;

import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.Event;

public interface IHandListener {
    public Event.Result onClickBlock(PlayerInteractEvent var1, ItemStack var2, ItemStack var3, boolean var4);
}

