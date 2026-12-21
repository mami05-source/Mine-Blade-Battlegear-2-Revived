/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.material.Material
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.EntityDamageSourceIndirect
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 *  net.minecraftforge.common.IShearable
 */
package mods.battlegear2.items.arrows;

import java.util.List;
import java.util.Random;
import mods.battlegear2.items.arrows.AbstractMBArrow;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.IShearable;

public class EntityPiercingArrow
extends AbstractMBArrow {
    public EntityPiercingArrow(World par1World) {
        super(par1World);
    }

    public EntityPiercingArrow(World par1World, EntityLivingBase par2EntityLivingBase, float par3) {
        super(par1World, par2EntityLivingBase, par3);
    }

    public EntityPiercingArrow(World par1World, EntityLivingBase par2EntityLivingBase, EntityLivingBase par3EntityLivingBase, float par4, float par5) {
        super(par1World, par2EntityLivingBase, par3EntityLivingBase, par4, par5);
    }

    @Override
    public void onUpdate() {
        Vec3 a = new Vec3(this.posX, this.posY, this.posZ);
        Vec3 b = new Vec3(this.posX + this.motionX * 1.5, this.posY + this.motionY * 1.5, this.posZ + this.motionZ * 1.5);
        MovingObjectPosition movingobjectposition = this.worldObj.rayTraceBlocks(a, b, false, true, true);
        if (this.ticksInGround == 0 && movingobjectposition != null && movingobjectposition.entityHit == null) {
            ++this.ticksInGround;
            this.onHitGround(movingobjectposition.getBlockPos().getX(), movingobjectposition.getBlockPos().getY(), movingobjectposition.getBlockPos().getZ());
        }
        super.onUpdate();
    }

    @Override
    public boolean onHitEntity(Entity entityHit, DamageSource source, float ammount) {
        entityHit.attackEntityFrom(this.getPiercingDamage(), ammount);
        if (!this.worldObj.isRemote && entityHit instanceof IShearable && ((IShearable)entityHit).isShearable(null, (IBlockAccess)this.worldObj, new BlockPos(entityHit))) {
            List drops = ((IShearable)entityHit).onSheared(null, (IBlockAccess)this.worldObj, new BlockPos(entityHit), 1);
            Random rand = new Random();
            for (ItemStack stack : drops) {
                EntityItem ent = entityHit.entityDropItem(stack, 1.0f);
                ent.motionY += (double)(rand.nextFloat() * 0.05f);
                ent.motionX += (double)((rand.nextFloat() - rand.nextFloat()) * 0.1f);
                ent.motionZ += (double)((rand.nextFloat() - rand.nextFloat()) * 0.1f);
            }
        }
        return true;
    }

    public DamageSource getPiercingDamage() {
        return new EntityDamageSourceIndirect("piercing.arrow", null, this.shootingEntity).setProjectile().setDamageBypassesArmor();
    }

    @Override
    public void onHitGround(int x, int y, int z) {
        boolean broken = false;
        if (this.canBreakBlocks()) {
            IShearable target;
            BlockPos pos = new BlockPos(x, y, z);
            Block block = this.worldObj.getBlockState(pos).getBlock();
            if (block.getMaterial() == Material.glass) {
                this.worldObj.destroyBlock(pos, false);
            } else if (!this.worldObj.isRemote && block instanceof IShearable && (target = (IShearable)block).isShearable(null, (IBlockAccess)this.worldObj, pos)) {
                List drops = target.onSheared(null, (IBlockAccess)this.worldObj, pos, 1);
                Random rand = new Random();
                for (ItemStack stack : drops) {
                    float f = 0.7f;
                    double d = (double)(rand.nextFloat() * f) + (double)(1.0f - f) * 0.5;
                    double d1 = (double)(rand.nextFloat() * f) + (double)(1.0f - f) * 0.5;
                    double d2 = (double)(rand.nextFloat() * f) + (double)(1.0f - f) * 0.5;
                    EntityItem entityitem = new EntityItem(this.worldObj, (double)x + d, (double)y + d1, (double)z + d2, stack);
                    entityitem.setDefaultPickupDelay();
                    this.worldObj.spawnEntityInWorld((Entity)entityitem);
                }
                broken = this.worldObj.setBlockToAir(pos);
            }
        }
        if (broken) {
            this.ticksInGround = 0;
            this.yTile = -1;
            this.motionY += (double)0.05f;
        }
    }
}

