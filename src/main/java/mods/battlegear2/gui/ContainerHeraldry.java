/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 */
package mods.battlegear2.gui;

import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.gui.ContainerLocalPlayer;
import mods.battlegear2.gui.HeraldrySlot;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;

public class ContainerHeraldry
extends ContainerLocalPlayer {
    public ContainerHeraldry(InventoryPlayer inventoryPlayer, boolean local, EntityPlayer player) {
        super(local, player);
        this.addSlotToContainer(new HeraldrySlot((IInventory)inventoryPlayer, InventoryPlayerBattle.OFFSET + InventoryPlayerBattle.EXTRA_ITEMS + 1, -40, -22));
        this.addSlotToContainer(new HeraldrySlot((IInventory)inventoryPlayer, InventoryPlayerBattle.OFFSET + InventoryPlayerBattle.EXTRA_ITEMS + 2, -20, -22));
        this.addSlotToContainer(new HeraldrySlot((IInventory)inventoryPlayer, InventoryPlayerBattle.OFFSET + InventoryPlayerBattle.EXTRA_ITEMS + 3, 0, -22));
        for (int i = 0; i < 9; ++i) {
            this.addSlotToContainer(new Slot((IInventory)inventoryPlayer, i, i * 20, 184));
        }
    }
}

