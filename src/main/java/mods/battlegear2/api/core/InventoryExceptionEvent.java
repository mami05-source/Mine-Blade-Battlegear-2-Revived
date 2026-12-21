/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraftforge.event.entity.player.PlayerEvent
 *  net.minecraftforge.fml.common.eventhandler.Cancelable
 */
package mods.battlegear2.api.core;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.Cancelable;

@Cancelable
public class InventoryExceptionEvent
extends PlayerEvent {
    public InventoryExceptionEvent(EntityPlayer player) {
        super(player);
    }
}

