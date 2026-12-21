/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.projectile.EntityPotion
 *  net.minecraft.init.Items
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.DamageSource
 *  net.minecraft.world.World
 */
package mods.battlegear2.items.arrows;

import mods.battlegear2.items.arrows.AbstractMBArrow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityPotion;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityLeechArrow
extends AbstractMBArrow {
    public static final int SPLASH_WEAKNESS = 16392;
    public static float LEECH_FACTOR = 0.2f;

    public EntityLeechArrow(World par1World) {
        super(par1World);
    }

    public EntityLeechArrow(World par1World, EntityLivingBase par2EntityLivingBase, float par3) {
        super(par1World, par2EntityLivingBase, par3);
    }

    public EntityLeechArrow(World par1World, EntityLivingBase par2EntityLivingBase, EntityLivingBase par3EntityLivingBase, float par4, float par5) {
        super(par1World, par2EntityLivingBase, par3EntityLivingBase, par4, par5);
    }

    @Override
    public boolean onHitEntity(Entity entityHit, DamageSource source, float ammount) {
        if (entityHit instanceof EntityLivingBase) {
            float value = ((EntityLivingBase)entityHit).getHealth() * LEECH_FACTOR;
            if (entityHit.attackEntityFrom(this.getLeechDamage(), value)) {
                if (this.shootingEntity instanceof EntityLivingBase) {
                    ((EntityLivingBase)this.shootingEntity).heal(value);
                }
                ((EntityLivingBase)entityHit).addPotionEffect(new PotionEffect(Potion.weakness.getId(), 40));
            }
            ((EntityLivingBase)entityHit).setArrowCountInEntity(((EntityLivingBase)entityHit).getArrowCountInEntity() + 1);
            this.setDead();
            return true;
        }
        return false;
    }

    @Override
    public void onHitGround(int x, int y, int z) {
        if (!this.worldObj.isRemote) {
            this.worldObj.spawnEntityInWorld((Entity)new EntityPotion(this.worldObj, (double)x, (double)y, (double)z, new ItemStack((Item)Items.potionitem, 1, 16392)));
        }
        this.setDead();
    }

    public DamageSource getLeechDamage() {
        return DamageSource.causeThornsDamage((Entity)this.shootingEntity).setProjectile();
    }
}

