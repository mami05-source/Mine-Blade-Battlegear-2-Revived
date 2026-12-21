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

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface IArrowFireHandler {
    public boolean canFireArrow(ItemStack var1, World var2, EntityPlayer var3, float var4);

    public EntityArrow getFiredArrow(ItemStack var1, World var2, EntityPlayer var3, float var4);
}

