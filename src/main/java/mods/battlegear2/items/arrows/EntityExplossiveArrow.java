/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.util.DamageSource
 *  net.minecraft.world.World
 */
package mods.battlegear2.items.arrows;

import mods.battlegear2.items.arrows.AbstractMBArrow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityExplossiveArrow
extends AbstractMBArrow {
    public EntityExplossiveArrow(World par1World) {
        super(par1World);
    }

    public EntityExplossiveArrow(World par1World, EntityLivingBase par2EntityLivingBase, float par3) {
        super(par1World, par2EntityLivingBase, par3);
    }

    public EntityExplossiveArrow(World par1World, EntityLivingBase par2EntityLivingBase, EntityLivingBase par3EntityLivingBase, float par4, float par5) {
        super(par1World, par2EntityLivingBase, par3EntityLivingBase, par4, par5);
    }

    @Override
    public boolean onHitEntity(Entity entityHit, DamageSource source, float ammount) {
        source.setExplosion();
        this.onExplode();
        return false;
    }

    @Override
    public void onHitGround(int x, int y, int z) {
        this.onExplode();
    }

    public void onExplode() {
        if (!this.worldObj.isRemote) {
            this.worldObj.createExplosion((Entity)this, this.posX, this.posY, this.posZ, this.getExplosionStrength(), this.canBreakBlocks());
            this.setDead();
        }
    }

    public float getExplosionStrength() {
        return this.getIsCritical() ? 2.0f : 1.0f;
    }
}

