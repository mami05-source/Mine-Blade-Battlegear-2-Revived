/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.enchantment.Enchantment
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.monster.EntitySkeleton
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.MathHelper
 *  net.minecraftforge.event.entity.EntityJoinWorldEvent
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 */
package mods.battlegear2;

import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.items.ItemMBArrow;
import mods.battlegear2.items.arrows.AbstractMBArrow;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class MobHookContainerClass {
    public static final MobHookContainerClass INSTANCE = new MobHookContainerClass();
    public static final int Skell_Arrow_Datawatcher = 25;

    private MobHookContainerClass() {
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public void onEntityJoinWorld(EntityJoinWorldEvent event) {
        if (event.entity instanceof EntitySkeleton) {
            EntitySkeleton skeleton = (EntitySkeleton)event.entity;
            try {
                skeleton.getDataWatcher().addObject(25, (Object)-1);
                for (int i = 0; i < ItemMBArrow.names.length; ++i) {
                    if (!((double)skeleton.getRNG().nextFloat() < BattlegearConfig.skeletonArrowSpawnRate[i])) continue;
                    skeleton.getDataWatcher().updateObject(25, (Object)((byte)i));
                }
            }
            catch (Exception i) {}
        } else if (event.entity instanceof EntityArrow) {
            ItemStack offhand;
            EntityArrow arrow = (EntityArrow)event.entity;
            if (arrow.shootingEntity instanceof EntitySkeleton) {
                AbstractMBArrow mbArrow;
                EntitySkeleton skeleton;
                int type;
                if (event.entity.getClass() == EntityArrow.class && (type = this.getArrowType(skeleton = (EntitySkeleton)arrow.shootingEntity)) > -1 && (mbArrow = AbstractMBArrow.generate(type, arrow, skeleton)) != null) {
                    EntityLivingBase target = skeleton.getAttackTarget();
                    event.setCanceled(true);
                    double d0 = skeleton.getDistanceSq(target.posX, target.getEntityBoundingBox().minY, target.posZ);
                    float pow = MathHelper.sqrt_double((double)d0) / 15.0f;
                    pow = MathHelper.clamp_float((float)pow, (float)0.1f, (float)1.0f);
                    int i = EnchantmentHelper.getEnchantmentLevel((int)Enchantment.power.effectId, (ItemStack)skeleton.getHeldItem());
                    int j = EnchantmentHelper.getEnchantmentLevel((int)Enchantment.punch.effectId, (ItemStack)skeleton.getHeldItem());
                    mbArrow.setDamage((double)(pow * 2.0f) + skeleton.getRNG().nextGaussian() * 0.25 + (double)((float)skeleton.worldObj.getDifficulty().getDifficultyId() * 0.11f));
                    if (i > 0) {
                        mbArrow.setDamage(mbArrow.getDamage() + (double)i * 0.5 + 0.5);
                    }
                    if (j > 0) {
                        mbArrow.setKnockbackStrength(j);
                    }
                    if (EnchantmentHelper.getEnchantmentLevel((int)Enchantment.flame.effectId, (ItemStack)skeleton.getHeldItem()) > 0 || skeleton.getSkeletonType() == 1) {
                        mbArrow.setFire(100);
                    }
                    skeleton.worldObj.spawnEntityInWorld((Entity)mbArrow);
                }
            } else if (arrow.shootingEntity instanceof EntityPlayer && BattlegearUtils.isPlayerInBattlemode((EntityPlayer)arrow.shootingEntity) && (offhand = ((InventoryPlayerBattle)((EntityPlayer)arrow.shootingEntity).inventory).getCurrentOffhandWeapon()) != null && BattlegearUtils.isBow(offhand.getItem())) {
                arrow.setPosition(arrow.posX + 2.0 * (double)(MathHelper.cos((float)(arrow.shootingEntity.rotationYaw / 180.0f * (float)Math.PI)) * 0.16f), arrow.posY, arrow.posZ + 2.0 * (double)(MathHelper.sin((float)(arrow.shootingEntity.rotationYaw / 180.0f * (float)Math.PI)) * 0.16f));
            }
        }
    }

    private int getArrowType(EntitySkeleton skeleton) {
        int type;
        try {
            type = skeleton.getDataWatcher().getWatchableObjectByte(25);
        }
        catch (Exception handled) {
            type = -1;
        }
        return type;
    }

    public ItemStack getArrowForMob(EntitySkeleton skeleton) {
        int type = this.getArrowType(skeleton);
        if (type > -1) {
            return new ItemStack(BattlegearConfig.MbArrows, 1, type);
        }
        return new ItemStack(Items.arrow);
    }
}

