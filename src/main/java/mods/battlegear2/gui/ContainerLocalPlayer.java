/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.Container
 */
package mods.battlegear2.gui;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;

public class ContainerLocalPlayer
extends Container {
    public boolean isLocalWorld = false;
    public final EntityPlayer thePlayer;

    public ContainerLocalPlayer(boolean local, EntityPlayer player) {
        this.thePlayer = player;
        this.isLocalWorld = local;
    }

    public boolean canInteractWith(EntityPlayer par1EntityPlayer) {
        return true;
    }
}

