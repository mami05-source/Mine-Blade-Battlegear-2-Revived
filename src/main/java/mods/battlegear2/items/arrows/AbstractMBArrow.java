/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.monster.EntityMob
 *  net.minecraft.entity.monster.EntitySkeleton
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.DamageSource
 *  net.minecraft.world.World
 */
package mods.battlegear2.items.arrows;

import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.items.ItemMBArrow;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public abstract class AbstractMBArrow
extends EntityArrow {
    public AbstractMBArrow(World par1World) {
        super(par1World);
    }

    public AbstractMBArrow(World par1World, EntityLivingBase par2EntityLivingBase, float par3) {
        super(par1World, par2EntityLivingBase, par3);
    }

    public AbstractMBArrow(World par1World, EntityLivingBase par2EntityLivingBase, EntityLivingBase par3EntityLivingBase, float par4, float par5) {
        super(par1World, par2EntityLivingBase, par3EntityLivingBase, par4, par5);
    }

    public abstract boolean onHitEntity(Entity var1, DamageSource var2, float var3);

    public abstract void onHitGround(int var1, int var2, int var3);

    public void onUpdate() {
        super.onUpdate();
        if (this.ticksInGround == 1) {
            this.onHitGround(this.xTile, this.yTile, this.zTile);
        }
    }

    public static AbstractMBArrow generate(int type, EntityArrow arrow, EntitySkeleton skeleton) {
        AbstractMBArrow mbArrow = null;
        if (arrow != null && skeleton != null && skeleton.getAttackTarget() != null && type < ItemMBArrow.arrows.length) {
            try {
                mbArrow = ItemMBArrow.arrows[type].getConstructor(World.class, EntityLivingBase.class, EntityLivingBase.class, Float.TYPE, Float.TYPE).newInstance(arrow.worldObj, skeleton, skeleton.getAttackTarget(), Float.valueOf(1.6f), Float.valueOf(14 - skeleton.worldObj.getDifficulty().getDifficultyId() * 4));
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        }
        return mbArrow;
    }

    public void onCollideWithPlayer(EntityPlayer par1EntityPlayer) {
        if (!this.worldObj.isRemote && this.ticksInGround > 0 && this.arrowShake <= 0) {
            boolean flag;
            if (this.canBePickedUp == 1 && !this.tryPickArrow(par1EntityPlayer)) {
                return;
            }
            boolean bl = flag = this.canBePickedUp == 1 || this.canBePickedUp == 2 && par1EntityPlayer.capabilities.isCreativeMode;
            if (flag) {
                this.playSound("random.pop", 0.2f, ((this.rand.nextFloat() - this.rand.nextFloat()) * 0.7f + 1.0f) * 2.0f);
                par1EntityPlayer.onItemPickup((Entity)this, 1);
                this.setDead();
            }
        }
    }

    public boolean tryPickArrow(EntityPlayer player) {
        ItemStack arrow = this.getPickedUpItem();
        if (arrow != null) {
            boolean hasPickUp = false;
            ItemStack temp = this.addInQuiver(player.getCurrentEquippedItem(), arrow);
            if (temp == null) {
                return true;
            }
            if (temp != arrow) {
                hasPickUp = true;
                arrow = temp;
            }
            if (player.inventory instanceof InventoryPlayerBattle) {
                temp = this.addInQuiver(((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon(), arrow);
                if (temp == null) {
                    return true;
                }
                if (temp != arrow) {
                    hasPickUp = true;
                    arrow = temp;
                }
            }
            if (hasPickUp) {
                if (arrow.stackSize > 0) {
                    this.worldObj.spawnEntityInWorld((Entity)new EntityItem(this.worldObj, this.posX, this.posY, this.posZ, arrow));
                }
                return true;
            }
        }
        return player.inventory.addItemStackToInventory(arrow);
    }

    private ItemStack addInQuiver(ItemStack quiver, ItemStack arrow) {
        if (quiver != null && quiver.getItem() instanceof IArrowContainer2) {
            int size = arrow.stackSize;
            ItemStack arrowLeft = ((IArrowContainer2)quiver.getItem()).addArrows(quiver, arrow);
            if (arrowLeft == null) {
                return null;
            }
            if (arrowLeft.stackSize < size) {
                return arrowLeft.copy();
            }
        }
        return arrow;
    }

    public ItemStack getPickedUpItem() {
        return QuiverArrowRegistry.getItem(((Object)((Object)this)).getClass());
    }

    public boolean canBreakBlocks() {
        return !(this.shootingEntity instanceof EntityMob) || this.worldObj.getGameRules().getBoolean("mobGriefing");
    }
}

