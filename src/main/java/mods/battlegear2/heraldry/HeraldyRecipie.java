/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.init.Items
 *  net.minecraft.inventory.InventoryCrafting
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.crafting.IRecipe
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ForgeHooks
 */
package mods.battlegear2.heraldry;

import mods.battlegear2.api.heraldry.IHeraldryItem;
import mods.battlegear2.heraldry.SigilHelper;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

public class HeraldyRecipie
implements IRecipe {
    protected Item heraldricWeapon;

    public HeraldyRecipie(Item item) {
        this.heraldricWeapon = item;
    }

    public boolean matches(InventoryCrafting inventorycrafting, World world) {
        boolean itemFound = false;
        boolean iconFound = false;
        for (int i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            ItemStack stack = inventorycrafting.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.getItem() == BattlegearConfig.heradricItem || stack.getItem() == Items.water_bucket) {
                if (iconFound) {
                    return false;
                }
                iconFound = true;
                continue;
            }
            if (stack.getItem() != this.heraldricWeapon) continue;
            if (itemFound) {
                return false;
            }
            itemFound = true;
        }
        return itemFound && iconFound;
    }

    public ItemStack getCraftingResult(InventoryCrafting inventorycrafting) {
        ItemStack item = null;
        ItemStack icon = null;
        for (int i = 0; i < inventorycrafting.getSizeInventory(); ++i) {
            ItemStack stack = inventorycrafting.getStackInSlot(i);
            if (stack == null) continue;
            if (stack.getItem() == BattlegearConfig.heradricItem) {
                icon = stack;
                continue;
            }
            if (stack.getItem() == this.heraldricWeapon) {
                item = stack;
                continue;
            }
            if (stack.getItem() != Items.water_bucket) continue;
            icon = stack;
        }
        if (item == null) {
            return null;
        }
        item = item.copy();
        if (this.heraldricWeapon instanceof IHeraldryItem) {
            byte[] code = SigilHelper.getDefault();
            if (icon.getItem() == BattlegearConfig.heradricItem) {
                code = ((IHeraldryItem)icon.getItem()).getHeraldry(icon);
            }
            ((IHeraldryItem)this.heraldricWeapon).setHeraldry(item, code);
        } else {
            NBTTagCompound compound = item.getTagCompound();
            if (compound == null) {
                compound = new NBTTagCompound();
            }
            if (icon.getItem() == BattlegearConfig.heradricItem) {
                byte[] code = ((IHeraldryItem)icon.getItem()).getHeraldry(icon);
                compound.setByteArray("hc2", code);
                item.setTagCompound(compound);
            } else if (compound.hasKey("hc2")) {
                compound.removeTag("hc2");
            }
        }
        return item;
    }

    public int getRecipeSize() {
        return 2;
    }

    public ItemStack getRecipeOutput() {
        ItemStack stack = new ItemStack(this.heraldricWeapon, 1);
        if (this.heraldricWeapon instanceof IHeraldryItem) {
            ((IHeraldryItem)this.heraldricWeapon).setHeraldry(stack, SigilHelper.getDefault());
        } else {
            stack.setTagCompound(new NBTTagCompound());
            stack.getTagCompound().setByteArray("hc", SigilHelper.getDefault());
        }
        return stack;
    }

    public ItemStack[] getRemainingItems(InventoryCrafting inv) {
        return ForgeHooks.defaultRecipeGetRemainingItems((InventoryCrafting)inv);
    }
}

