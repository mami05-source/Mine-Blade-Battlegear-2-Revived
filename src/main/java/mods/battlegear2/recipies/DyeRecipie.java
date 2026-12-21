/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.passive.EntitySheep
 *  net.minecraft.init.Items
 *  net.minecraft.inventory.InventoryCrafting
 *  net.minecraft.item.EnumDyeColor
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.crafting.IRecipe
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ForgeHooks
 */
package mods.battlegear2.recipies;

import java.util.ArrayList;
import mods.battlegear2.api.IDyable;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

public final class DyeRecipie
implements IRecipe {
    public boolean matches(InventoryCrafting par1InventoryCrafting, World par2World) {
        ItemStack dyableStack = null;
        ArrayList<ItemStack> arraylist = new ArrayList<ItemStack>();
        boolean waterFound = false;
        for (int i = 0; i < par1InventoryCrafting.getSizeInventory(); ++i) {
            ItemStack stack = par1InventoryCrafting.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.getItem() instanceof IDyable) {
                if (dyableStack != null) {
                    return false;
                }
                dyableStack = stack;
                continue;
            }
            if (stack.getItem() == Items.water_bucket && !waterFound) {
                waterFound = true;
                continue;
            }
            if (stack.getItem() != Items.dye) {
                return false;
            }
            arraylist.add(stack);
        }
        return dyableStack != null && !arraylist.isEmpty() ^ waterFound;
    }

    public ItemStack getCraftingResult(InventoryCrafting par1InventoryCrafting) {
        int i1;
        float f1;
        float f;
        int l;
        int k;
        ItemStack dyableStack = null;
        int[] aint = new int[3];
        int i = 0;
        int j = 0;
        IDyable dyeable = null;
        boolean removeColour = false;
        for (k = 0; k < par1InventoryCrafting.getSizeInventory(); ++k) {
            ItemStack stack = par1InventoryCrafting.getStackInSlot(k);
            if (stack == null) continue;
            if (stack.getItem() instanceof IDyable) {
                dyeable = (IDyable)stack.getItem();
                if (dyableStack != null) {
                    return null;
                }
                dyableStack = stack.copy();
                dyableStack.stackSize = 1;
                if (!dyeable.hasColor(stack)) continue;
                l = dyeable.getColor(dyableStack);
                f = (float)(l >> 16 & 0xFF) / 255.0f;
                f1 = (float)(l >> 8 & 0xFF) / 255.0f;
                float f2 = (float)(l & 0xFF) / 255.0f;
                i = (int)((float)i + Math.max(f, Math.max(f1, f2)) * 255.0f);
                aint[0] = (int)((float)aint[0] + f * 255.0f);
                aint[1] = (int)((float)aint[1] + f1 * 255.0f);
                aint[2] = (int)((float)aint[2] + f2 * 255.0f);
                ++j;
                continue;
            }
            if (stack.getItem() == Items.water_bucket) {
                removeColour = true;
            } else if (stack.getItem() != Items.dye) {
                return null;
            }
            float[] afloat = EntitySheep.getDyeRgb((EnumDyeColor)EnumDyeColor.byDyeDamage((int)stack.getItemDamage()));
            int j1 = (int)(afloat[0] * 255.0f);
            int k1 = (int)(afloat[1] * 255.0f);
            i1 = (int)(afloat[2] * 255.0f);
            i += Math.max(j1, Math.max(k1, i1));
            aint[0] = aint[0] + j1;
            aint[1] = aint[1] + k1;
            aint[2] = aint[2] + i1;
            ++j;
        }
        if (dyeable == null) {
            return null;
        }
        if (removeColour) {
            dyeable.removeColor(dyableStack);
        } else {
            k = aint[0] / j;
            int l1 = aint[1] / j;
            l = aint[2] / j;
            f = (float)i / (float)j;
            f1 = Math.max(k, Math.max(l1, l));
            k = (int)((float)k * f / f1);
            l1 = (int)((float)l1 * f / f1);
            l = (int)((float)l * f / f1);
            i1 = (k << 8) + l1;
            i1 = (i1 << 8) + l;
            dyeable.setColor(dyableStack, i1);
        }
        return dyableStack;
    }

    public int getRecipeSize() {
        return 10;
    }

    public ItemStack getRecipeOutput() {
        return null;
    }

    public ItemStack[] getRemainingItems(InventoryCrafting inv) {
        return ForgeHooks.defaultRecipeGetRemainingItems((InventoryCrafting)inv);
    }
}

