/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.common.eventhandler.Event$Result
 */
package mods.battlegear2.api;

import mods.battlegear2.api.IHandListener;
import mods.battlegear2.api.PlayerEventChild;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.Event;

public interface IOffhandListener
extends IHandListener {
    public void onAttackEntity(PlayerEventChild.OffhandAttackEvent var1, boolean var2);

    public Event.Result onClickAir(EntityPlayer var1, ItemStack var2, ItemStack var3);
}

