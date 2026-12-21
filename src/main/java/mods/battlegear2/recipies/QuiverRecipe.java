/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.InventoryCrafting
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.crafting.IRecipe
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ForgeHooks
 */
package mods.battlegear2.recipies;

import java.util.ArrayList;
import java.util.Iterator;
import mods.battlegear2.api.quiver.IArrowContainer2;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

public final class QuiverRecipe
implements IRecipe {
    public boolean matches(InventoryCrafting inventorycrafting, World world) {
        int slot = this.getNextQuiver(inventorycrafting, 0);
        if (slot == -1 || this.getNextQuiver(inventorycrafting, slot + 1) != -1) {
            return false;
        }
        ItemStack quiver = inventorycrafting.getStackInSlot(slot);
        for (int i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            ItemStack stack;
            if (slot == i || (stack = inventorycrafting.getStackInSlot(i)) == null || ((IArrowContainer2)quiver.getItem()).isCraftableWithArrows(quiver, stack)) continue;
            return false;
        }
        return true;
    }

    private int getNextQuiver(InventoryCrafting inventorycrafting, int min) {
        for (int i = min; i < inventorycrafting.getSizeInventory(); ++i) {
            ItemStack stack = inventorycrafting.getStackInSlot(i);
            if (stack == null || !(stack.getItem() instanceof IArrowContainer2)) continue;
            return i;
        }
        return -1;
    }

    public ItemStack getCraftingResult(InventoryCrafting inventorycrafting) {
        int slot = this.getNextQuiver(inventorycrafting, 0);
        if (slot == -1) {
            return null;
        }
        ItemStack quiver = inventorycrafting.getStackInSlot(slot).copy();
        for (int i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            ItemStack stack;
            if (slot == i || (stack = inventorycrafting.getStackInSlot(i)) == null || !((IArrowContainer2)quiver.getItem()).isCraftableWithArrows(quiver, stack)) continue;
            ((IArrowContainer2)quiver.getItem()).addArrows(quiver, stack.copy());
        }
        return quiver;
    }

    public int getRecipeSize() {
        return 10;
    }

    public ItemStack getRecipeOutput() {
        return null;
    }

    public ItemStack[] getRemainingItems(InventoryCrafting inv) {
        int i;
        int slot = this.getNextQuiver(inv, 0);
        if (slot == -1) {
            return new ItemStack[0];
        }
        ItemStack quiver = inv.getStackInSlot(slot).copy();
        ArrayList<ItemStack> arrows = new ArrayList<ItemStack>();
        for (i = 0; i < inv.getSizeInventory(); ++i) {
            ItemStack stack;
            if (slot == i || (stack = inv.getStackInSlot(i)) == null) continue;
            if (!((IArrowContainer2)quiver.getItem()).isCraftableWithArrows(quiver, stack)) break;
            arrows.add(stack);
        }
        if (!arrows.isEmpty()) {
            Iterator itr = arrows.iterator();
            EntityPlayer player = ForgeHooks.getCraftingPlayer();
            while (itr.hasNext()) {
                ItemStack temp = (ItemStack)itr.next();
                ItemStack drop = ((IArrowContainer2)quiver.getItem()).addArrows(quiver, temp);
                if (drop != null && drop.stackSize > 0 && !player.inventory.addItemStackToInventory(temp = drop.copy())) {
                    player.dropPlayerItemWithRandomChoice(temp, false);
                }
                itr.remove();
            }
            for (int index = 0; index < i; ++index) {
                inv.setInventorySlotContents(index, null);
            }
            while (i < inv.getSizeInventory()) {
                ItemStack stack = inv.getStackInSlot(i);
                if (stack != null) {
                    ++stack.stackSize;
                }
                ++i;
            }
        }
        return new ItemStack[i];
    }
}

