/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 */
package mods.battlegear2.api.quiver;

import mods.battlegear2.api.PlayerEventChild;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface IArrowContainer2 {
    public int getSlotCount(ItemStack var1);

    public int getSelectedSlot(ItemStack var1);

    public void setSelectedSlot(ItemStack var1, int var2);

    public ItemStack getStackInSlot(ItemStack var1, int var2);

    public void setStackInSlot(ItemStack var1, int var2, ItemStack var3);

    public boolean hasArrowFor(ItemStack var1, ItemStack var2, EntityPlayer var3, int var4);

    public EntityArrow getArrowType(ItemStack var1, World var2, EntityPlayer var3, float var4);

    public void onArrowFired(World var1, EntityPlayer var2, ItemStack var3, ItemStack var4, EntityArrow var5);

    public void onPreArrowFired(PlayerEventChild.QuiverArrowEvent.Firing var1);

    public boolean isCraftableWithArrows(ItemStack var1, ItemStack var2);

    public ItemStack addArrows(ItemStack var1, ItemStack var2);

    public boolean renderDefaultQuiverModel(ItemStack var1);
}

