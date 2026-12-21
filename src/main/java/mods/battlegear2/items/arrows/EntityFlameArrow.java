/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.init.Blocks
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.DamageSource
 *  net.minecraft.world.World
 */
package mods.battlegear2.items.arrows;

import mods.battlegear2.items.arrows.AbstractMBArrow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityFlameArrow
extends AbstractMBArrow {
    public EntityFlameArrow(World par1World) {
        super(par1World);
        this.isImmuneToFire = true;
    }

    public EntityFlameArrow(World par1World, EntityLivingBase par2EntityLivingBase, float par3) {
        super(par1World, par2EntityLivingBase, par3);
        this.isImmuneToFire = true;
    }

    public EntityFlameArrow(World par1World, EntityLivingBase par2EntityLivingBase, EntityLivingBase par3EntityLivingBase, float par4, float par5) {
        super(par1World, par2EntityLivingBase, par3EntityLivingBase, par4, par5);
        this.isImmuneToFire = true;
    }

    @Override
    public boolean onHitEntity(Entity entityHit, DamageSource source, float ammount) {
        source.setFireDamage();
        entityHit.setFire(3);
        return false;
    }

    @Override
    public void onHitGround(int x, int y, int z) {
        BlockPos pos = new BlockPos(x, y + 1, z);
        if (this.worldObj.isAirBlock(pos) && Blocks.fire.canPlaceBlockAt(this.worldObj, pos)) {
            this.worldObj.playSoundEffect((double)x + 0.5, (double)y + 1.5, (double)z + 0.5, "fire.ignite", 1.0f, this.rand.nextFloat() * 0.4f + 0.8f);
            this.worldObj.setBlockState(pos, Blocks.fire.getDefaultState());
        }
    }

    public boolean isBurning() {
        return true;
    }
}

