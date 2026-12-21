/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.BlockDispenser
 *  net.minecraft.dispenser.BehaviorDefaultDispenseItem
 *  net.minecraft.dispenser.IBlockSource
 *  net.minecraft.dispenser.IPosition
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.EnumFacing
 *  net.minecraft.world.World
 */
package mods.battlegear2.api.quiver;

import net.minecraft.block.BlockDispenser;
import net.minecraft.dispenser.BehaviorDefaultDispenseItem;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public abstract class DispenseArrow
extends BehaviorDefaultDispenseItem {
    public final ItemStack dispenseStack(IBlockSource source, ItemStack itemStack) {
        EntityArrow arrow = this.getArrowEntity(source.getWorld(), itemStack);
        if (arrow != null) {
            IPosition iPosition = BlockDispenser.getDispensePosition((IBlockSource)source);
            EnumFacing enumfacing = BlockDispenser.getFacing((int)source.getBlockMetadata());
            this.setArrowProperties(arrow, iPosition, enumfacing);
            if (source.getWorld().spawnEntityInWorld((Entity)arrow)) {
                this.consume(itemStack);
            }
            return itemStack;
        }
        return super.dispenseStack(source, itemStack);
    }

    protected abstract EntityArrow getArrowEntity(World var1, ItemStack var2);

    protected void setArrowProperties(EntityArrow arrow, IPosition iPosition, EnumFacing enumfacing) {
        arrow.setPosition(iPosition.getX(), iPosition.getY(), iPosition.getZ());
        arrow.canBePickedUp = 1;
        arrow.setThrowableHeading((double)enumfacing.getFrontOffsetX(), (double)((float)enumfacing.getFrontOffsetY() + 0.1f), (double)enumfacing.getFrontOffsetZ(), 1.1f, 6.0f);
    }

    protected void consume(ItemStack itemStack) {
        itemStack.splitStack(1);
    }
}

