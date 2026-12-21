/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.enchantment.Enchantment
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.EnumFacing
 *  net.minecraft.util.StatCollector
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ForgeHooks
 *  net.minecraftforge.event.ForgeEventFactory
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package mods.battlegear2.items;

import java.util.List;
import mods.battlegear2.api.IDyable;
import mods.battlegear2.api.ISheathed;
import mods.battlegear2.api.PlayerEventChild;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemQuiver
extends Item
implements IArrowContainer2,
IDyable,
ISheathed {
    public ItemQuiver() {
        this.setMaxStackSize(1);
    }

    private NBTTagCompound getNBTTagComound(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            NBTTagCompound compound = new NBTTagCompound();
            compound.setByte("current", (byte)0);
            stack.setTagCompound(compound);
        }
        return stack.getTagCompound();
    }

    public boolean onItemUse(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float offX, float offY, float offZ) {
        boolean flag = false;
        for (int i = 0; i < this.getSlotCount(stack); ++i) {
            ItemStack temp = this.getStackInSlot(stack, i);
            if (temp == null) continue;
            EntityItem entityitem = ForgeHooks.onPlayerTossEvent((EntityPlayer)player, (ItemStack)temp, (boolean)true);
            if (entityitem != null) {
                entityitem.setNoPickupDelay();
                entityitem.setOwner(player.getName());
            }
            this.setStackInSlot(stack, i, null);
            flag = true;
        }
        return flag;
    }

    @Override
    public int getSlotCount(ItemStack container) {
        return 4;
    }

    @Override
    public int getSelectedSlot(ItemStack container) {
        return this.getNBTTagComound(container).getByte("current");
    }

    @Override
    public void setSelectedSlot(ItemStack container, int newSlot) {
        this.getNBTTagComound(container).setByte("current", (byte)newSlot);
    }

    @Override
    public ItemStack getStackInSlot(ItemStack container, int slot) {
        NBTTagCompound compound = this.getNBTTagComound(container);
        if (compound.hasKey("Slot" + slot)) {
            return ItemStack.loadItemStackFromNBT((NBTTagCompound)compound.getCompoundTag("Slot" + slot));
        }
        return null;
    }

    @Override
    public void setStackInSlot(ItemStack container, int slot, ItemStack stack) {
        NBTTagCompound compound = this.getNBTTagComound(container);
        if (stack == null) {
            compound.removeTag("Slot" + slot);
        } else {
            NBTTagCompound newSlotCompound = new NBTTagCompound();
            stack.writeToNBT(newSlotCompound);
            compound.setTag("Slot" + slot, (NBTBase)newSlotCompound);
        }
    }

    @Override
    public boolean hasArrowFor(ItemStack stack, ItemStack bow, EntityPlayer player, int slot) {
        return bow != null && BattlegearUtils.isBow(bow.getItem()) && ((IArrowContainer2)stack.getItem()).getStackInSlot(stack, slot) != null;
    }

    @Override
    public EntityArrow getArrowType(ItemStack stack, World world, EntityPlayer player, float charge) {
        ItemStack selected = this.getStackInSlot(stack, this.getSelectedSlot(stack));
        if (selected == null) {
            return null;
        }
        return QuiverArrowRegistry.getArrowType(selected, world, player, charge);
    }

    @Override
    public void onArrowFired(World world, EntityPlayer player, ItemStack stack, ItemStack bow, EntityArrow arrow) {
        if (!player.capabilities.isCreativeMode && EnchantmentHelper.getEnchantmentLevel((int)Enchantment.infinity.effectId, (ItemStack)bow) == 0) {
            int selectedSlot = this.getSelectedSlot(stack);
            ItemStack arrowStack = this.getStackInSlot(stack, selectedSlot);
            --arrowStack.stackSize;
            if (arrowStack.stackSize <= 0) {
                ForgeEventFactory.onPlayerDestroyItem((EntityPlayer)player, (ItemStack)arrowStack);
                arrowStack = null;
            }
            this.setStackInSlot(stack, selectedSlot, arrowStack);
        }
    }

    @Override
    public void onPreArrowFired(PlayerEventChild.QuiverArrowEvent.Firing arrowEvent) {
        if (arrowEvent.getArcher().capabilities.isCreativeMode || EnchantmentHelper.getEnchantmentLevel((int)Enchantment.infinity.effectId, (ItemStack)arrowEvent.getBow()) > 0) {
            arrowEvent.arrow.canBePickedUp = 2;
        }
        ItemQuiver.writeBowNBT(arrowEvent.getBow(), this.getStackInSlot(arrowEvent.quiver, this.getSelectedSlot(arrowEvent.quiver)));
    }

    public static void writeBowNBT(ItemStack bow, ItemStack loadedArrow) {
        NBTTagCompound tags = new NBTTagCompound();
        loadedArrow.writeToNBT(tags);
        bow.setTagInfo("Battlegear2-LoadedArrow", (NBTBase)tags);
    }

    @Override
    public boolean isCraftableWithArrows(ItemStack stack, ItemStack arrows) {
        return QuiverArrowRegistry.isKnownArrow(arrows);
    }

    @Override
    public ItemStack addArrows(ItemStack container, ItemStack newStack) {
        if (newStack != null) {
            int left_over = newStack.stackSize;
            int slotCount = this.getSlotCount(container);
            for (int i = 0; i < slotCount && left_over > 0; ++i) {
                ItemStack slotStack = this.getStackInSlot(container, i);
                if (slotStack == null) {
                    newStack.stackSize = left_over;
                    this.setStackInSlot(container, i, newStack);
                    left_over = 0;
                    continue;
                }
                if (newStack.getItem() != slotStack.getItem() || newStack.getItemDamage() != slotStack.getItemDamage()) continue;
                int newSize = Math.min(slotStack.getMaxStackSize(), slotStack.stackSize + left_over);
                left_over -= newSize - slotStack.stackSize;
                slotStack.stackSize = newSize;
                this.setStackInSlot(container, i, slotStack);
            }
            if (left_over > 0) {
                newStack.stackSize = left_over;
                return newStack;
            }
        }
        return null;
    }

    @Override
    public boolean renderDefaultQuiverModel(ItemStack container) {
        return true;
    }

    @SideOnly(value=Side.CLIENT)
    public void addInformation(ItemStack stack, EntityPlayer par2EntityPlayer, List<String> list, boolean par4) {
        super.addInformation(stack, par2EntityPlayer, list, par4);
        list.add(StatCollector.translateToLocal((String)"attribute.quiver.arrow.count"));
        int slotCount = this.getSlotCount(stack);
        int selected = this.getSelectedSlot(stack);
        for (int i = 0; i < slotCount; ++i) {
            ItemStack slotStack = this.getStackInSlot(stack, i);
            if (slotStack != null) {
                list.add(String.format(" %s%s: %s x %s", i, i == selected ? EnumChatFormatting.DARK_GREEN : EnumChatFormatting.GOLD, slotStack.stackSize, slotStack.getDisplayName()));
                continue;
            }
            list.add(String.format(" %s%s: %s", i, i == selected ? EnumChatFormatting.DARK_GREEN : EnumChatFormatting.GOLD, StatCollector.translateToLocal((String)"attribute.quiver.arrow.empty")));
        }
    }

    @SideOnly(value=Side.CLIENT)
    public int getColorFromItemStack(ItemStack stack, int renderPass) {
        if (renderPass > 0) {
            return super.getColorFromItemStack(stack, renderPass);
        }
        return this.getColor(stack);
    }

    @Override
    public boolean hasColor(ItemStack par1ItemStack) {
        return par1ItemStack.hasTagCompound() && par1ItemStack.getTagCompound().hasKey("display") && par1ItemStack.getTagCompound().getCompoundTag("display").hasKey("color");
    }

    @Override
    public int getColor(ItemStack par1ItemStack) {
        NBTTagCompound nbttagcompound = par1ItemStack.getTagCompound();
        if (nbttagcompound == null) {
            return this.getDefaultColor(par1ItemStack);
        }
        NBTTagCompound nbttagcompound1 = nbttagcompound.getCompoundTag("display");
        return nbttagcompound1 == null ? this.getDefaultColor(par1ItemStack) : (nbttagcompound1.hasKey("color") ? nbttagcompound1.getInteger("color") : this.getDefaultColor(par1ItemStack));
    }

    @Override
    public void removeColor(ItemStack par1ItemStack) {
        NBTTagCompound nbttagcompound1;
        NBTTagCompound nbttagcompound = par1ItemStack.getTagCompound();
        if (nbttagcompound != null && (nbttagcompound1 = nbttagcompound.getCompoundTag("display")).hasKey("color")) {
            nbttagcompound1.removeTag("color");
        }
    }

    @Override
    public int getDefaultColor(ItemStack par1ItemStack) {
        return -3777483;
    }

    @Override
    public void setColor(ItemStack par1ItemStack, int par2) {
        NBTTagCompound nbttagcompound = par1ItemStack.getTagCompound();
        if (nbttagcompound == null) {
            nbttagcompound = new NBTTagCompound();
            par1ItemStack.setTagCompound(nbttagcompound);
        }
        NBTTagCompound nbttagcompound1 = nbttagcompound.getCompoundTag("display");
        if (!nbttagcompound.hasKey("display")) {
            nbttagcompound.setTag("display", (NBTBase)nbttagcompound1);
        }
        nbttagcompound1.setInteger("color", par2);
    }

    @Override
    public boolean sheatheOnBack(ItemStack item) {
        return false;
    }
}

