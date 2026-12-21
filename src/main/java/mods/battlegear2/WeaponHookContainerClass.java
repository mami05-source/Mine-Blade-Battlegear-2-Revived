/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.ai.attributes.BaseAttributeMap
 *  net.minecraft.entity.ai.attributes.IAttribute
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.potion.Potion
 *  net.minecraft.potion.PotionEffect
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.EntityDamageSource
 *  net.minecraft.util.EntityDamageSourceIndirect
 *  net.minecraftforge.event.entity.EntityEvent$EntityConstructing
 *  net.minecraftforge.event.entity.living.LivingAttackEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.entity.player.PlayerUseItemEvent$Start
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 */
package mods.battlegear2;

import java.util.Map;
import mods.battlegear2.api.weapons.Attributes;
import mods.battlegear2.api.weapons.IBackStabbable;
import mods.battlegear2.api.weapons.IHitTimeModifier;
import mods.battlegear2.api.weapons.IPenetrateWeapon;
import mods.battlegear2.api.weapons.IPotionEffect;
import mods.battlegear2.api.weapons.ISpecialEffect;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class WeaponHookContainerClass {
    public static final WeaponHookContainerClass INSTANCE = new WeaponHookContainerClass();
    private static final float backstabFuzzy = 0.01f;
    private static final int[] dazeEffects = new int[]{Potion.moveSlowdown.getId(), Potion.confusion.getId(), Potion.blindness.getId(), Potion.weakness.getId()};
    public boolean doBlocking = false;

    private WeaponHookContainerClass() {
    }

    @SubscribeEvent
    public void onAttack(LivingAttackEvent event) {
        EntityLivingBase entityHitting;
        ItemStack stack;
        Entity attacker;
        if (event.entityLiving instanceof EntityPlayer && ((EntityPlayer)event.entityLiving).capabilities.isCreativeMode) {
            return;
        }
        EntityLivingBase entityHit = event.entityLiving;
        int hurtTimeTemp = entityHit.hurtTime;
        int hurtResistanceTimeTemp = entityHit.hurtResistantTime;
        if (event.source instanceof EntityDamageSource && !event.source.damageType.startsWith("battlegearExtra") && !(event.source instanceof EntityDamageSourceIndirect) && (attacker = event.source.getEntity()) instanceof EntityLivingBase && (stack = (entityHitting = (EntityLivingBase)attacker).getHeldItem()) != null) {
            boolean hit = false;
            if (stack.getItem() instanceof IBackStabbable) {
                hit = this.performBackStab(stack.getItem(), entityHit, entityHitting);
            }
            if (stack.getItem() instanceof ISpecialEffect) {
                boolean tempHit = ((ISpecialEffect)stack.getItem()).performEffects(entityHit, entityHitting);
                if (!hit) {
                    hit = tempHit;
                }
            }
            if (stack.getItem() instanceof IPotionEffect) {
                this.performEffects(((IPotionEffect)stack.getItem()).getEffectsOnHit(entityHit, entityHitting), entityHit);
            }
            if (!entityHit.worldObj.isRemote) {
                int timeModifier = (int)(-entityHitting.getEntityAttribute((IAttribute)Attributes.attackSpeed).getAttributeValue() * (double)entityHit.maxHurtResistantTime * 0.5);
                if (stack.getItem() instanceof IHitTimeModifier) {
                    timeModifier = ((IHitTimeModifier)stack.getItem()).getHitTime(stack, entityHit);
                }
                if (timeModifier != 0) {
                    if ((float)hurtResistanceTimeTemp > (float)entityHit.maxHurtResistantTime * 0.5f) {
                        if (timeModifier < 0 && entityHit.getAITarget() == entityHitting && entityHit.ticksExisted - entityHit.getLastAttackerTime() < -timeModifier) {
                            return;
                        }
                        entityHit.hurtResistantTime = hurtResistanceTimeTemp + timeModifier;
                        if (entityHit.hurtResistantTime < 0) {
                            entityHit.hurtResistantTime = 0;
                        }
                    }
                } else if (hit) {
                    entityHit.hurtTime = hurtTimeTemp;
                    entityHit.hurtResistantTime = hurtResistanceTimeTemp;
                }
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onLivingHurt(LivingHurtEvent hurt) {
        if (hurt.source.getEntity() instanceof EntityLivingBase && hurt.source instanceof EntityDamageSource && hurt.entityLiving.hurtTime == 0) {
            float damage;
            EntityLivingBase source = (EntityLivingBase)hurt.source.getEntity();
            double chance = source.getEntityAttribute((IAttribute)Attributes.daze).getAttributeValue();
            if (source.getRNG().nextDouble() < chance) {
                for (int effect : dazeEffects) {
                    if (hurt.entityLiving.isPotionActive(effect)) continue;
                    PotionEffect potion = new PotionEffect(effect, 60, 100);
                    potion.getCurativeItems().clear();
                    hurt.entityLiving.addPotionEffect(potion);
                }
            }
            int hurtResistanceTimeTemp = hurt.entityLiving.hurtResistantTime;
            if (!hurt.source.damageType.startsWith("battlegearExtra") && source.isRiding() && (damage = (float)source.getEntityAttribute((IAttribute)Attributes.mountedBonus).getAttributeValue()) > 0.0f) {
                hurt.entityLiving.hurtResistantTime = 0;
                hurt.entityLiving.attackEntityFrom((DamageSource)new EntityDamageSource("battlegearExtra.mounted", (Entity)source), damage);
            }
            damage = (float)source.getEntityAttribute((IAttribute)Attributes.armourPenetrate).getAttributeValue();
            ItemStack itemStack = source.getHeldItem();
            if (itemStack != null && itemStack.getItem() instanceof IPenetrateWeapon) {
                damage = ((IPenetrateWeapon)itemStack.getItem()).getPenetratingPower(itemStack);
            }
            if (damage > 0.0f) {
                hurt.entityLiving.hurtResistantTime = 0;
                hurt.entityLiving.attackEntityFrom(DamageSource.generic, damage);
            }
            hurt.entityLiving.hurtResistantTime = hurtResistanceTimeTemp;
        }
    }

    @SubscribeEvent
    public void onLivingConstructor(EntityEvent.EntityConstructing constructing) {
        if (constructing.entity instanceof EntityLivingBase) {
            BaseAttributeMap attributeMap = ((EntityLivingBase)constructing.entity).getAttributeMap();
            attributeMap.registerAttribute((IAttribute)Attributes.armourPenetrate);
            attributeMap.registerAttribute((IAttribute)Attributes.daze);
            if (constructing.entity instanceof EntityPlayer) {
                attributeMap.registerAttribute((IAttribute)Attributes.extendedReach).setBaseValue(-2.2);
            }
            attributeMap.registerAttribute((IAttribute)Attributes.attackSpeed);
            attributeMap.registerAttribute((IAttribute)Attributes.mountedBonus);
        }
    }

    public boolean performBackStab(Item item, EntityLivingBase entityHit, EntityLivingBase entityHitting) {
        double[] victimView = new double[]{entityHit.getLookVec().xCoord, entityHit.getLookVec().zCoord};
        double[] dArray = new double[]{entityHitting.getLookVec().xCoord, entityHitting.getLookVec().zCoord};
        double[] murdererView = dArray;
        if (Math.abs(victimView[0] * murdererView[1] - victimView[1] * murdererView[0]) < (double)0.01f && Math.signum(victimView[0]) == Math.signum(murdererView[0]) && Math.signum(victimView[1]) == Math.signum(murdererView[1])) {
            return ((IBackStabbable)item).onBackStab(entityHit, entityHitting);
        }
        return false;
    }

    public void performEffects(Map<PotionEffect, Float> map, EntityLivingBase entityHit) {
        double roll = Math.random();
        for (Map.Entry<PotionEffect, Float> effect : map.entrySet()) {
            if (entityHit.isPotionActive(effect.getKey().getPotionID()) || !((double)effect.getValue().floatValue() > roll)) continue;
            entityHit.addPotionEffect(new PotionEffect(effect.getKey()));
        }
    }

    @SubscribeEvent
    public void onBlock(PlayerUseItemEvent.Start use) {
        if (!this.doBlocking && use.duration > 0 && use.item.getItemUseAction() == EnumAction.BLOCK) {
            use.setCanceled(true);
        }
    }
}

