/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.inventory.InventoryCrafting
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.crafting.IRecipe
 *  net.minecraft.world.World
 */
package mods.battlegear2.recipies;

import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;

public final class QuiverRecipie2
implements IRecipe {
    public boolean matches(InventoryCrafting inventorycrafting, World world) {
        ItemStack stack;
        int i;
        ItemStack quiver = null;
        for (i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            stack = inventorycrafting.getStackInSlot(i);
            if (stack == null || !(stack.getItem() instanceof IArrowContainer2)) continue;
            if (quiver != null) {
                return false;
            }
            quiver = stack;
        }
        if (quiver != null) {
            for (i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
                stack = inventorycrafting.getStackInSlot(i);
                if (stack == null || stack == quiver || ((IArrowContainer2)quiver.getItem()).isCraftableWithArrows(quiver, stack)) continue;
                return false;
            }
            return true;
        }
        return false;
    }

    public ItemStack getCraftingResult(InventoryCrafting inventorycrafting) {
        ItemStack stack;
        int i;
        ItemStack quiver = null;
        for (i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            stack = inventorycrafting.getStackInSlot(i);
            if (stack == null || !(stack.getItem() instanceof IArrowContainer2)) continue;
            quiver = stack.copy();
        }
        if (quiver != null) {
            for (i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
                stack = inventorycrafting.getStackInSlot(i);
                if (stack == null || !((IArrowContainer2)quiver.getItem()).isCraftableWithArrows(quiver, stack)) continue;
                ((IArrowContainer2)quiver.getItem()).addArrows(quiver, stack.copy());
            }
        }
        return quiver;
    }

    public int getRecipeSize() {
        return 9;
    }

    public ItemStack getRecipeOutput() {
        return new ItemStack(BattlegearConfig.quiver, 1, 0);
    }
}

