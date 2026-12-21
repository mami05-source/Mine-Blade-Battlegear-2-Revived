/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.init.Items
 *  net.minecraft.inventory.InventoryCrafting
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemArmor
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.crafting.IRecipe
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.world.World
 */
package mods.battlegear2.heraldry;

import mods.battlegear2.heraldry.SigilHelper;
import mods.battlegear2.items.ItemKnightArmour;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class KnightArmourRecipie
implements IRecipe {
    private ItemArmor knightArmour;
    private Item chainArmourId;
    private Item ironArmourId;

    public KnightArmourRecipie(int armourType) {
        this.knightArmour = BattlegearConfig.knightArmor[armourType];
        switch (armourType) {
            case 0: {
                this.chainArmourId = Items.chainmail_helmet;
                this.ironArmourId = Items.iron_helmet;
                break;
            }
            case 1: {
                this.chainArmourId = Items.chainmail_chestplate;
                this.ironArmourId = Items.iron_chestplate;
                break;
            }
            case 2: {
                this.chainArmourId = Items.chainmail_leggings;
                this.ironArmourId = Items.iron_leggings;
                break;
            }
            case 3: {
                this.chainArmourId = Items.chainmail_boots;
                this.ironArmourId = Items.iron_boots;
            }
        }
    }

    public boolean matches(InventoryCrafting inventorycrafting, World world) {
        boolean chainFound = false;
        boolean ironFound = false;
        for (int i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            ItemStack stack = inventorycrafting.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.getItem() == this.chainArmourId) {
                if (chainFound) {
                    return false;
                }
                chainFound = true;
                continue;
            }
            if (stack.getItem() == this.ironArmourId) {
                if (ironFound) {
                    return false;
                }
                ironFound = true;
                continue;
            }
            return false;
        }
        return chainFound && ironFound;
    }

    public ItemStack getCraftingResult(InventoryCrafting inventorycrafting) {
        ItemStack chain = null;
        ItemStack iron = null;
        for (int i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            ItemStack stack = inventorycrafting.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.getItem() == this.chainArmourId) {
                chain = stack;
                continue;
            }
            if (stack.getItem() != this.ironArmourId) continue;
            iron = stack;
        }
        if (iron == null || chain == null) {
            return null;
        }
        float damage = 1.0f - ((1.0f - (float)iron.getItemDamage() / (float)iron.getMaxDamage()) * 0.67f + (1.0f - (float)chain.getItemDamage() / (float)chain.getMaxDamage()) * 0.33f);
        ItemStack kArmourStack = new ItemStack((Item)this.knightArmour, 1, (int)((float)this.knightArmour.getMaxDamage() * damage));
        if (iron.hasTagCompound()) {
            kArmourStack.setTagCompound(iron.getTagCompound());
        } else {
            kArmourStack.setTagCompound(new NBTTagCompound());
        }
        ((ItemKnightArmour)kArmourStack.getItem()).setHeraldry(kArmourStack, SigilHelper.getDefault());
        return kArmourStack;
    }

    public int getRecipeSize() {
        return 2;
    }

    public ItemStack getRecipeOutput() {
        return new ItemStack((Item)this.knightArmour);
    }

    public ItemStack[] getRemainingItems(InventoryCrafting inv) {
        return new ItemStack[inv.getSizeInventory()];
    }
}

