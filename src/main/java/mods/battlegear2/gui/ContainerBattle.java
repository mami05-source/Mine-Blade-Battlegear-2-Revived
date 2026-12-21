/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 *  net.minecraft.item.ItemArmor
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.gui;

import mods.battlegear2.Battlegear;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.gui.ArmorSlot;
import mods.battlegear2.gui.ContainerLocalPlayer;
import mods.battlegear2.gui.WeaponSlot;
import mods.battlegear2.packet.BattlegearSyncItemPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;

public class ContainerBattle
extends ContainerLocalPlayer {
    public ContainerBattle(boolean local, EntityPlayer player) {
        super(local, player);
        int i;
        InventoryPlayer inventoryPlayer = player.inventory;
        for (i = 0; i < 4; ++i) {
            this.addSlotToContainer(new ArmorSlot(i, inventoryPlayer, inventoryPlayer.getSizeInventory() - 1 - i, 98, 8 + i * 18));
        }
        for (i = 0; i < 3; ++i) {
            for (int j = 0; j < 9; ++j) {
                this.addSlotToContainer(new Slot((IInventory)inventoryPlayer, j + (i + 1) * 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for (i = 0; i < 9; ++i) {
            this.addSlotToContainer(new Slot((IInventory)inventoryPlayer, i, 8 + i * 18, 142));
        }
        for (int x = 0; x < InventoryPlayerBattle.WEAPON_SETS; ++x) {
            WeaponSlot main = new WeaponSlot(inventoryPlayer, x + InventoryPlayerBattle.OFFSET, 78, 15 + x * 18, true);
            WeaponSlot offhand = new WeaponSlot(inventoryPlayer, x + InventoryPlayerBattle.OFFSET + InventoryPlayerBattle.WEAPON_SETS, 118, 15 + x * 18, false);
            main.setPartner(offhand);
            offhand.setPartner(main);
            this.addSlotToContainer(main);
            this.addSlotToContainer(offhand);
        }
    }

    public ItemStack transferStackInSlot(EntityPlayer player, int slotIndex) {
        ItemStack itemStack = null;
        Slot slot = (Slot)this.inventorySlots.get(slotIndex);
        if (slot != null && slot.getHasStack()) {
            ItemStack itemStack1 = slot.getStack();
            itemStack = itemStack1.copy();
            if (slotIndex < 4 || slotIndex > 39) {
                this.mergeItemStack(itemStack1, 4, 39, false);
            } else if (itemStack.getItem() instanceof ItemArmor) {
                int index = ((ItemArmor)itemStack.getItem()).armorType;
                this.mergeItemStack(itemStack1, index, index + 1, false);
            } else {
                for (int index = 40; index < this.inventorySlots.size(); ++index) {
                    Slot destSlot = (Slot)this.inventorySlots.get(index);
                    if (destSlot.getHasStack() || !destSlot.isItemValid(itemStack1)) continue;
                    this.mergeItemStack(itemStack1, index, index + 1, false);
                }
            }
            if (itemStack1.stackSize == 0) {
                slot.putStack(null);
            } else {
                slot.onSlotChanged();
            }
            if (itemStack1.stackSize != itemStack.stackSize) {
                slot.onPickupFromSlot(player, itemStack1);
            } else {
                return null;
            }
        }
        return itemStack;
    }

    public void onCraftMatrixChanged(IInventory par1IInventory) {
        super.onCraftMatrixChanged(par1IInventory);
        if (!this.isLocalWorld) {
            Battlegear.packetHandler.sendPacketToPlayer(new BattlegearSyncItemPacket(this.thePlayer).generatePacket(), (EntityPlayerMP)this.thePlayer);
        }
    }
}

