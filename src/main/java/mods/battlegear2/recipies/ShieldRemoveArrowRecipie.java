/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.inventory.InventoryCrafting
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.crafting.IRecipe
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ForgeHooks
 */
package mods.battlegear2.recipies;

import mods.battlegear2.api.shield.IArrowDisplay;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

public final class ShieldRemoveArrowRecipie
implements IRecipe {
    public boolean matches(InventoryCrafting inventorycrafting, World world) {
        boolean foundStack = false;
        for (int i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            ItemStack stack = inventorycrafting.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.getItem() instanceof IArrowDisplay) {
                if (foundStack) {
                    return false;
                }
                foundStack = true;
                continue;
            }
            return false;
        }
        return foundStack;
    }

    public ItemStack getCraftingResult(InventoryCrafting inventorycrafting) {
        for (int i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            ItemStack stack = inventorycrafting.getStackInSlot(i);
            if (stack == null || !(stack.getItem() instanceof IArrowDisplay)) continue;
            ItemStack shieldCopy = stack.copy();
            ((IArrowDisplay)shieldCopy.getItem()).setArrowCount(shieldCopy, 0);
            return shieldCopy;
        }
        return null;
    }

    public int getRecipeSize() {
        return 1;
    }

    public ItemStack getRecipeOutput() {
        return null;
    }

    public ItemStack[] getRemainingItems(InventoryCrafting craftMatrix) {
        ItemStack[] result = new ItemStack[craftMatrix.getSizeInventory()];
        for (int i = 0; i < craftMatrix.getSizeInventory(); ++i) {
            int nextStackSize;
            ItemStack shield = craftMatrix.getStackInSlot(i);
            if (shield == null || !(shield.getItem() instanceof IArrowDisplay)) continue;
            int j = 0;
            for (int arrowCount = ((IArrowDisplay)shield.getItem()).getArrowCount(shield); arrowCount > 0; arrowCount -= nextStackSize) {
                nextStackSize = Math.min(arrowCount, Items.arrow.getItemStackLimit());
                ItemStack temp = new ItemStack(Items.arrow, nextStackSize);
                if (j < craftMatrix.getSizeInventory()) {
                    result[j] = temp;
                    ++j;
                    continue;
                }
                EntityPlayer player = ForgeHooks.getCraftingPlayer();
                if (player.inventory.addItemStackToInventory(temp)) continue;
                player.dropPlayerItemWithRandomChoice(temp, false);
            }
            break;
        }
        return result;
    }
}

