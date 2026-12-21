/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.common.ForgeHooks
 */
package mods.battlegear2.recipies;

import java.util.ArrayList;
import java.util.Iterator;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.shield.IArrowDisplay;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.ForgeHooks;

public final class CraftingHandeler {
    public static void onCrafting(EntityPlayer player, ItemStack item, IInventory craftMatrix) {
        block16: {
            block15: {
                int nextStackSize;
                if (!(item.getItem() instanceof IArrowDisplay)) break block15;
                ItemStack shield = null;
                boolean isOnlyShield = true;
                for (int i = 0; i < craftMatrix.getSizeInventory(); ++i) {
                    ItemStack stack = craftMatrix.getStackInSlot(i);
                    if (stack == null) continue;
                    if (stack.getItem() instanceof IArrowDisplay) {
                        if (shield == null) {
                            shield = stack;
                            continue;
                        }
                        isOnlyShield = false;
                        continue;
                    }
                    isOnlyShield = false;
                }
                if (!isOnlyShield || shield == null) break block16;
                for (int arrowCount = ((IArrowDisplay)shield.getItem()).getArrowCount(shield); arrowCount > 0; arrowCount -= nextStackSize) {
                    EntityItem entityitem;
                    nextStackSize = Math.min(arrowCount, 64);
                    ItemStack temp = new ItemStack(Items.arrow, nextStackSize);
                    if (player.inventory.addItemStackToInventory(temp) || (entityitem = ForgeHooks.onPlayerTossEvent((EntityPlayer)player, (ItemStack)temp, (boolean)true)) == null) continue;
                    entityitem.delayBeforeCanPickup = 0;
                    entityitem.setOwner(player.getCommandSenderName());
                }
                break block16;
            }
            if (item.getItem() instanceof IArrowContainer2) {
                ItemStack quiver = null;
                for (int i = 0; i < craftMatrix.getSizeInventory(); ++i) {
                    ItemStack stack = craftMatrix.getStackInSlot(i);
                    if (stack == null || !(stack.getItem() instanceof IArrowContainer2)) continue;
                    if (quiver == null) {
                        quiver = stack;
                        continue;
                    }
                    return;
                }
                if (quiver == null) {
                    return;
                }
                ArrayList<ItemStack> arrows = new ArrayList<ItemStack>();
                for (int i = 0; i < craftMatrix.getSizeInventory(); ++i) {
                    ItemStack stack = craftMatrix.getStackInSlot(i);
                    if (stack == null || stack == quiver) continue;
                    if (((IArrowContainer2)quiver.getItem()).isCraftableWithArrows(quiver, stack)) {
                        arrows.add(stack);
                        continue;
                    }
                    return;
                }
                if (!arrows.isEmpty()) {
                    Iterator itr = arrows.iterator();
                    ItemStack drop = null;
                    while (itr.hasNext() && drop == null) {
                        ItemStack temp = (ItemStack)itr.next();
                        drop = ((IArrowContainer2)quiver.getItem()).addArrows(quiver, temp);
                        if (drop == null) {
                            itr.remove();
                            continue;
                        }
                        temp.stackSize = drop.stackSize;
                    }
                    for (ItemStack temp : arrows) {
                        EntityItem entityitem;
                        if (player.inventory.addItemStackToInventory(temp) || (entityitem = ForgeHooks.onPlayerTossEvent((EntityPlayer)player, (ItemStack)temp, (boolean)true)) == null) continue;
                        entityitem.delayBeforeCanPickup = 0;
                        entityitem.setOwner(player.getCommandSenderName());
                    }
                    for (int index = 0; index < craftMatrix.getSizeInventory(); ++index) {
                        craftMatrix.setInventorySlotContents(index, null);
                    }
                }
            }
        }
    }
}

