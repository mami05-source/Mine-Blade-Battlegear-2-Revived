/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityAgeable
 *  net.minecraft.entity.EntityCreature
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.DamageSource
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ForgeHooks
 */
package mods.battlegear2.items.arrows;

import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.items.ItemMBArrow;
import mods.battlegear2.items.arrows.AbstractMBArrow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;

public class EntityLoveArrow
extends AbstractMBArrow {
    public static int AGE_TIMER = -24000;
    public static int PICKUP_TIME = 10;

    public EntityLoveArrow(World world) {
        super(world);
    }

    public EntityLoveArrow(World par1World, EntityLivingBase par2EntityLivingBase, float par3) {
        super(par1World, par2EntityLivingBase, par3);
    }

    public EntityLoveArrow(World par1World, EntityLivingBase par2EntityLivingBase, EntityLivingBase par3EntityLivingBase, float par4, float par5) {
        super(par1World, par2EntityLivingBase, par3EntityLivingBase, par4, par5);
    }

    @Override
    public boolean onHitEntity(Entity entityHit, DamageSource source, float ammount) {
        if (entityHit != this.shootingEntity) {
            if (entityHit instanceof EntityAgeable) {
                EntityAgeable child;
                if (!((EntityAgeable)entityHit).isChild() && (child = ((EntityAgeable)entityHit).createChild((EntityAgeable)entityHit)) != null && !this.worldObj.isRemote) {
                    child.setGrowingAge(AGE_TIMER);
                    child.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0f, 0.0f);
                    this.worldObj.spawnEntityInWorld((Entity)child);
                }
                ((EntityAgeable)entityHit).setGrowingAge(AGE_TIMER);
                this.setDead();
                return true;
            }
            if (entityHit instanceof EntityCreature) {
                ((EntityCreature)entityHit).setAttackTarget(null);
                if (((EntityCreature)entityHit).getHeldItem() == null) {
                    entityHit.setCurrentItemOrArmor(0, new ItemStack(ItemMBArrow.component[5]));
                }
                this.setDead();
                return true;
            }
            if (entityHit instanceof EntityPlayer) {
                EntityItem entityitem = ForgeHooks.onPlayerTossEvent((EntityPlayer)((EntityPlayer)entityHit), (ItemStack)((EntityPlayer)entityHit).getCurrentEquippedItem(), (boolean)true);
                if (entityitem != null) {
                    entityitem.setPickupDelay(PICKUP_TIME);
                    entityitem.setOwner(entityHit.getName());
                }
                if (!((IBattlePlayer)entityHit).isBattlemode()) {
                    ((EntityPlayer)entityHit).inventory.setInventorySlotContents(((EntityPlayer)entityHit).inventory.currentItem, new ItemStack(ItemMBArrow.component[5]));
                }
                this.setDead();
                return true;
            }
        }
        return false;
    }

    @Override
    public void onHitGround(int x, int y, int z) {
    }
}

