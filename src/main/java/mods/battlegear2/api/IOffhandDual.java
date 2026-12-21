/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.relauncher.Side
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent
 */
package mods.battlegear2.api;

import cpw.mods.fml.relauncher.Side;
import mods.battlegear2.api.PlayerEventChild;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

public interface IOffhandDual {
    public boolean isOffhandHandDual(ItemStack var1);

    public boolean offhandAttackEntity(PlayerEventChild.OffhandAttackEvent var1, ItemStack var2, ItemStack var3);

    public boolean offhandClickAir(PlayerInteractEvent var1, ItemStack var2, ItemStack var3);

    public boolean offhandClickBlock(PlayerInteractEvent var1, ItemStack var2, ItemStack var3);

    public void performPassiveEffects(Side var1, ItemStack var2, ItemStack var3);
}

