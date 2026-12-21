/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.nbt.NBTTagList
 *  net.minecraft.nbt.NBTUtil
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.eventhandler.Event
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package mods.battlegear2.api.core;

import mods.battlegear2.api.core.InventorySlotType;
import mods.battlegear2.api.core.UnhandledInventoryItemEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTUtil;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class InventoryPlayerBattle
extends InventoryPlayer {
    public boolean hasChanged = true;
    public static int ARMOR_OFFSET = 100;
    public static int OFFSET = 150;
    public static int WEAPON_SETS = 3;
    public static int EXTRA_ITEMS = WEAPON_SETS * 2;
    public ItemStack[] extraItems = new ItemStack[EXTRA_ITEMS];

    public InventoryPlayerBattle(EntityPlayer entityPlayer) {
        super(entityPlayer);
    }

    public boolean isBattlemode() {
        return this.currentItem >= OFFSET && this.currentItem < OFFSET + EXTRA_ITEMS;
    }

    public void resizeExtra() {
        if (EXTRA_ITEMS < this.extraItems.length) {
            EXTRA_ITEMS = this.extraItems.length;
        }
    }

    public int requestNewSlot(InventorySlotType type) {
        switch (type) {
            case MAIN: {
                if (this.mainInventory.length + 1 >= ARMOR_OFFSET) break;
                ItemStack[] temp = new ItemStack[this.mainInventory.length + 1];
                System.arraycopy(this.mainInventory, 0, temp, 0, this.mainInventory.length);
                this.mainInventory = temp;
                return this.mainInventory.length - 1;
            }
            case ARMOR: {
                if (ARMOR_OFFSET + this.armorInventory.length + 1 >= OFFSET) break;
                ItemStack[] temp = new ItemStack[this.armorInventory.length + 1];
                System.arraycopy(this.armorInventory, 0, temp, 0, this.armorInventory.length);
                this.armorInventory = temp;
                return ARMOR_OFFSET + this.armorInventory.length - 1;
            }
            case BATTLE: {
                ItemStack[] temp = new ItemStack[this.extraItems.length + 1];
                System.arraycopy(this.extraItems, 0, temp, 0, this.extraItems.length);
                this.extraItems = temp;
                this.resizeExtra();
                return OFFSET + this.extraItems.length - 1;
            }
        }
        return Integer.MIN_VALUE;
    }

    public static boolean isValidSwitch(int id) {
        return id >= 0 && id < InventoryPlayerBattle.getHotbarSize() || id >= OFFSET && id < OFFSET + EXTRA_ITEMS;
    }

    private int getInventorySlotContainItem(Item par1) {
        for (int j = 0; j < this.extraItems.length; ++j) {
            if (this.extraItems[j] == null || this.extraItems[j].getItem() != par1) continue;
            return j;
        }
        return -1;
    }

    public ItemStack getCurrentItem() {
        return this.isBattlemode() ? this.extraItems[this.currentItem - OFFSET] : super.getCurrentItem();
    }

    @SideOnly(value=Side.CLIENT)
    public void setCurrentItem(Item targetItem, int targetDamage, boolean compareWithDamage, boolean forceInEmptySlots) {
        if (!this.isBattlemode()) {
            super.setCurrentItem(targetItem, targetDamage, compareWithDamage, forceInEmptySlots);
        }
    }

    @SideOnly(value=Side.CLIENT)
    public void changeCurrentItem(int direction) {
        if (this.isBattlemode()) {
            if (direction > 0) {
                --this.currentItem;
            } else if (direction != 0) {
                ++this.currentItem;
            }
            if (this.currentItem < OFFSET) {
                this.currentItem = OFFSET + WEAPON_SETS - 1;
            } else if (this.currentItem >= OFFSET + WEAPON_SETS) {
                this.currentItem = OFFSET;
            }
        } else {
            super.changeCurrentItem(direction);
        }
    }

    public int clearMatchingItems(Item targetId, int targetDamage, int amount, NBTTagCompound targetNBT) {
        int stacks = super.clearMatchingItems(targetId, targetDamage, amount, targetNBT);
        if (amount > 0 && stacks >= amount) {
            return stacks;
        }
        for (int i = 0; i < this.extraItems.length; ++i) {
            ItemStack stack = this.extraItems[i];
            if (stack == null || targetId != null && stack.getItem() != targetId || targetDamage > -1 && stack.getMetadata() != targetDamage || targetNBT != null && !NBTUtil.func_181123_a((NBTBase)targetNBT, (NBTBase)stack.getTagCompound(), (boolean)true)) continue;
            int temp = amount <= 0 ? stack.stackSize : Math.min(amount - stacks, stack.stackSize);
            stacks += temp;
            if (amount == 0) continue;
            this.extraItems[i].stackSize -= temp;
            if (this.extraItems[i].stackSize == 0) {
                this.extraItems[i] = null;
                this.hasChanged = true;
            }
            if (amount <= 0 || stacks < amount) continue;
            return stacks;
        }
        return stacks;
    }

    public void decrementAnimations() {
        super.decrementAnimations();
        for (int i = 0; i < this.extraItems.length; ++i) {
            if (this.extraItems[i] == null) continue;
            this.extraItems[i].updateAnimation(this.player.worldObj, (Entity)this.player, i + OFFSET, this.currentItem == i + OFFSET);
        }
    }

    public boolean consumeInventoryItem(Item par1) {
        int j = this.getInventorySlotContainItem(par1);
        if (j < 0) {
            return super.consumeInventoryItem(par1);
        }
        this.hasChanged = true;
        if (--this.extraItems[j].stackSize <= 0) {
            this.extraItems[j] = null;
        }
        return true;
    }

    public boolean hasItem(Item par1) {
        if (super.hasItem(par1)) {
            return true;
        }
        int j = this.getInventorySlotContainItem(par1);
        return j >= 0;
    }

    public ItemStack decrStackSize(int slot, int amount) {
        if (slot >= OFFSET) {
            ItemStack targetStack = this.extraItems[slot - OFFSET];
            if (targetStack != null) {
                this.hasChanged = true;
                if (targetStack.stackSize <= amount) {
                    this.extraItems[slot - InventoryPlayerBattle.OFFSET] = null;
                    return targetStack;
                }
                targetStack = this.extraItems[slot - OFFSET].splitStack(amount);
                if (this.extraItems[slot - InventoryPlayerBattle.OFFSET].stackSize == 0) {
                    this.extraItems[slot - InventoryPlayerBattle.OFFSET] = null;
                }
                return targetStack;
            }
            return null;
        }
        return super.decrStackSize(slot, amount);
    }

    public ItemStack removeStackFromSlot(int slot) {
        ItemStack result = this.getStackInSlot(slot);
        this.setInventorySlotContents(slot, null);
        return result;
    }

    public void setInventorySlotContents(int slot, ItemStack itemStack) {
        this.setInventorySlotContents(slot, itemStack, true);
    }

    public void setInventorySlotContents(int slot, ItemStack itemStack, boolean changed) {
        if (slot >= OFFSET) {
            this.hasChanged = changed;
            this.extraItems[slot - InventoryPlayerBattle.OFFSET] = itemStack;
        } else {
            super.setInventorySlotContents(slot, itemStack);
        }
    }

    public float getStrVsBlock(Block block) {
        if (this.isBattlemode()) {
            ItemStack currentItemStack = this.getCurrentItem();
            return currentItemStack != null ? currentItemStack.getStrVsBlock(block) : 1.0f;
        }
        return super.getStrVsBlock(block);
    }

    public NBTTagList writeToNBT(NBTTagList par1nbtTagList) {
        NBTTagList nbtList = super.writeToNBT(par1nbtTagList);
        for (int i = 0; i < this.extraItems.length; ++i) {
            if (this.extraItems[i] == null) continue;
            NBTTagCompound nbttagcompound = new NBTTagCompound();
            nbttagcompound.setByte("Slot", (byte)(i + OFFSET));
            this.extraItems[i].writeToNBT(nbttagcompound);
            nbtList.appendTag((NBTBase)nbttagcompound);
        }
        return nbtList;
    }

    public void readFromNBT(NBTTagList nbtTagList) {
        int j;
        NBTTagCompound nbttagcompound;
        int i;
        int highestMain = this.mainInventory.length;
        int highestArmor = this.armorInventory.length;
        int highestExtra = this.extraItems.length;
        for (i = 0; i < nbtTagList.tagCount(); ++i) {
            nbttagcompound = nbtTagList.getCompoundTagAt(i);
            j = nbttagcompound.getByte("Slot") & 0xFF;
            if (j >= 0 && j < ARMOR_OFFSET) {
                if (j < highestMain) continue;
                highestMain = j + 1;
                continue;
            }
            if (j >= ARMOR_OFFSET && j < OFFSET) {
                if (j - ARMOR_OFFSET < highestArmor) continue;
                highestArmor = j + 1 - ARMOR_OFFSET;
                continue;
            }
            if (j < OFFSET || j >= 255 || j - OFFSET < highestExtra) continue;
            highestExtra = j + 1 - OFFSET;
        }
        this.mainInventory = new ItemStack[highestMain];
        this.armorInventory = new ItemStack[highestArmor];
        this.extraItems = new ItemStack[highestExtra];
        for (i = 0; i < nbtTagList.tagCount(); ++i) {
            nbttagcompound = nbtTagList.getCompoundTagAt(i);
            j = nbttagcompound.getByte("Slot") & 0xFF;
            ItemStack itemstack = ItemStack.loadItemStackFromNBT((NBTTagCompound)nbttagcompound);
            if (itemstack == null) continue;
            if (j >= 0 && j < this.mainInventory.length) {
                this.mainInventory[j] = itemstack;
                continue;
            }
            if (j >= ARMOR_OFFSET && j - ARMOR_OFFSET < this.armorInventory.length) {
                this.armorInventory[j - InventoryPlayerBattle.ARMOR_OFFSET] = itemstack;
                continue;
            }
            if (j >= OFFSET && j - OFFSET < this.extraItems.length) {
                this.extraItems[j - InventoryPlayerBattle.OFFSET] = itemstack;
                continue;
            }
            MinecraftForge.EVENT_BUS.post((Event)new UnhandledInventoryItemEvent(this.player, j, itemstack));
        }
        this.resizeExtra();
    }

    public ItemStack getStackInSlot(int slot) {
        if (slot >= OFFSET) {
            return this.extraItems[slot - OFFSET];
        }
        return super.getStackInSlot(slot);
    }

    public int getSizeInventory() {
        return this.mainInventory.length + this.armorInventory.length;
    }

    public void dropAllItems() {
        this.hasChanged = true;
        super.dropAllItems();
        for (int i = 0; i < this.extraItems.length; ++i) {
            if (this.extraItems[i] == null) continue;
            this.player.dropItem(this.extraItems[i], true, false);
            this.extraItems[i] = null;
        }
    }

    public void copyInventory(InventoryPlayer par1InventoryPlayer) {
        this.mainInventory = new ItemStack[par1InventoryPlayer.mainInventory.length];
        this.armorInventory = new ItemStack[par1InventoryPlayer.armorInventory.length];
        super.copyInventory(par1InventoryPlayer);
        if (par1InventoryPlayer instanceof InventoryPlayerBattle) {
            this.extraItems = new ItemStack[((InventoryPlayerBattle)par1InventoryPlayer).extraItems.length];
            for (int i = 0; i < this.extraItems.length; ++i) {
                this.extraItems[i] = ItemStack.copyItemStack((ItemStack)par1InventoryPlayer.getStackInSlot(i + OFFSET));
            }
        }
    }

    public void clear() {
        super.clear();
        for (int i = 0; i < this.extraItems.length; ++i) {
            this.extraItems[i] = null;
        }
    }

    public ItemStack getCurrentOffhandWeapon() {
        if (this.isBattlemode()) {
            if (this.isOffset()) {
                return this.getStackInSlot(this.currentItem);
            }
            return this.getStackInSlot(this.currentItem + WEAPON_SETS);
        }
        return null;
    }

    public ItemStack getCurrentOppositeHand() {
        if (this.isBattlemode()) {
            if (this.isOffset()) {
                return this.getStackInSlot(this.currentItem - WEAPON_SETS);
            }
            return this.getStackInSlot(this.currentItem + WEAPON_SETS);
        }
        return null;
    }

    public int swapHandItem() {
        if (this.isBattlemode()) {
            this.currentItem = this.isOffset() ? (this.currentItem -= WEAPON_SETS) : (this.currentItem += WEAPON_SETS);
        }
        return this.currentItem;
    }

    public boolean isOffset() {
        return this.currentItem + WEAPON_SETS >= OFFSET + EXTRA_ITEMS;
    }
}

