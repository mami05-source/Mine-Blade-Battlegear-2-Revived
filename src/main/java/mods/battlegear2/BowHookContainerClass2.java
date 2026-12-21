/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.enchantment.Enchantment
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.entity.living.LivingAttackEvent
 *  net.minecraftforge.event.entity.player.ArrowLooseEvent
 *  net.minecraftforge.event.entity.player.ArrowNockEvent
 *  net.minecraftforge.event.entity.player.PlayerUseItemEvent$Start
 *  net.minecraftforge.fml.common.eventhandler.Event
 *  net.minecraftforge.fml.common.eventhandler.Event$Result
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 */
package mods.battlegear2;

import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.api.PlayerEventChild;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.IQuiverSelection;
import mods.battlegear2.api.quiver.ISpecialBow;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.enchantments.BaseEnchantment;
import mods.battlegear2.items.arrows.AbstractMBArrow;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.ArrowNockEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class BowHookContainerClass2 {
    public static final BowHookContainerClass2 INSTANCE = new BowHookContainerClass2();

    private BowHookContainerClass2() {
        QuiverArrowRegistry.addQuiverSelection(new OffhandQuiverSelection());
        QuiverArrowRegistry.addQuiverSelection(new MainQuiverSelection());
    }

    @SubscribeEvent
    public void onBowUse(ArrowNockEvent event) {
        ItemStack quiver;
        Event.Result canDrawBow = Event.Result.DEFAULT;
        if (event.result.getItem() instanceof ISpecialBow) {
            canDrawBow = ((ISpecialBow)event.result.getItem()).canDrawBow(event.result, event.entityPlayer);
        }
        if (canDrawBow == Event.Result.DEFAULT && (event.entityPlayer.capabilities.isCreativeMode || event.entityPlayer.inventory.hasItem(Items.arrow))) {
            canDrawBow = Event.Result.ALLOW;
        }
        if (canDrawBow == Event.Result.DEFAULT && (quiver = QuiverArrowRegistry.getArrowContainer(event.result, event.entityPlayer)) != null && ((IArrowContainer2)quiver.getItem()).hasArrowFor(quiver, event.result, event.entityPlayer, ((IArrowContainer2)quiver.getItem()).getSelectedSlot(quiver))) {
            canDrawBow = Event.Result.ALLOW;
        }
        if (canDrawBow == Event.Result.ALLOW) {
            event.entityPlayer.setItemInUse(event.result, event.result.getMaxItemUseDuration());
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onBowStartDraw(PlayerUseItemEvent.Start use) {
        int lvl;
        if (use.duration > 1 && BattlegearUtils.isBow(use.item.getItem()) && (lvl = EnchantmentHelper.getEnchantmentLevel(BaseEnchantment.bowCharge, use.item)) > 0) {
            use.duration -= lvl * 20000;
            if (use.duration <= 0) {
                use.duration = 1;
            }
        }
    }

    public static boolean isLoadedContainer(ItemStack item, ItemStack bow, EntityPlayer entityPlayer) {
        if (item != null && item.getItem() instanceof IArrowContainer2) {
            int maxSlot = ((IArrowContainer2)item.getItem()).getSlotCount(item);
            for (int i = 0; i < maxSlot; ++i) {
                if (!((IArrowContainer2)item.getItem()).hasArrowFor(item, bow, entityPlayer, i)) continue;
                return true;
            }
        }
        return false;
    }

    @SubscribeEvent
    public void onBowFiring(ArrowLooseEvent event) {
        World world;
        IArrowContainer2 quiver;
        EntityArrow entityarrow;
        ItemStack stack;
        float f = new PlayerEventChild.QuiverArrowEvent.ChargeCalculations(event).getCharge();
        if (f > 0.0f && (stack = QuiverArrowRegistry.getArrowContainer(event.bow, event.entityPlayer)) != null && (entityarrow = (quiver = (IArrowContainer2)stack.getItem()).getArrowType(stack, world = event.entityPlayer.worldObj, event.entityPlayer, f * 2.0f)) != null) {
            PlayerEventChild.QuiverArrowEvent.Firing arrowEvent = new PlayerEventChild.QuiverArrowEvent.Firing(event, stack, entityarrow);
            quiver.onPreArrowFired(arrowEvent);
            if (!MinecraftForge.EVENT_BUS.post((Event)arrowEvent)) {
                if (arrowEvent.isCritical || f == 1.0f) {
                    entityarrow.setIsCritical(true);
                }
                if (arrowEvent.addEnchantments) {
                    int l;
                    int k = net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel((int)Enchantment.power.effectId, (ItemStack)event.bow);
                    if (k > 0) {
                        entityarrow.setDamage(entityarrow.getDamage() + (double)k * 0.5 + 0.5);
                    }
                    if ((l = net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel((int)Enchantment.punch.effectId, (ItemStack)event.bow)) > 0) {
                        entityarrow.setKnockbackStrength(l);
                    }
                    if (net.minecraft.enchantment.EnchantmentHelper.getEnchantmentLevel((int)Enchantment.flame.effectId, (ItemStack)event.bow) > 0) {
                        entityarrow.setFire(100);
                    }
                }
                if (arrowEvent.bowDamage > 0) {
                    event.bow.damageItem(arrowEvent.bowDamage, (EntityLivingBase)event.entityPlayer);
                }
                if (arrowEvent.bowSoundVolume > 0.0f) {
                    world.playSoundAtEntity((Entity)arrowEvent.getPlayer(), arrowEvent.bowSound, arrowEvent.bowSoundVolume, 1.0f / (arrowEvent.getPlayer().getRNG().nextFloat() * 0.4f + 1.2f) + f * 0.5f);
                }
                if (!world.isRemote) {
                    world.spawnEntityInWorld((Entity)entityarrow);
                }
                quiver.onArrowFired(world, arrowEvent.getPlayer(), stack, event.bow, entityarrow);
                event.setCanceled(true);
            }
        }
    }

    @SubscribeEvent
    public void onEntityHitByArrow(LivingAttackEvent event) {
        if (event.source.isProjectile() && event.source.getSourceOfDamage() instanceof AbstractMBArrow) {
            boolean isCanceled = ((AbstractMBArrow)event.source.getSourceOfDamage()).onHitEntity(event.entity, event.source, event.ammount);
            event.setCanceled(isCanceled);
        }
    }

    public static class MainQuiverSelection
    implements IQuiverSelection {
        @Override
        public ItemStack getQuiverFor(ItemStack bow, EntityPlayer player) {
            for (int i = 0; i < player.inventory.mainInventory.length; ++i) {
                ItemStack temp = player.inventory.getStackInSlot(i);
                if (!BowHookContainerClass2.isLoadedContainer(temp, bow, player)) continue;
                return temp;
            }
            return null;
        }
    }

    public static class OffhandQuiverSelection
    implements IQuiverSelection {
        @Override
        public ItemStack getQuiverFor(ItemStack bow, EntityPlayer player) {
            ItemStack offhand = ((InventoryPlayerBattle)player.inventory).getCurrentOppositeHand();
            if (bow != offhand) {
                return BowHookContainerClass2.isLoadedContainer(offhand, bow, player) ? offhand : null;
            }
            offhand = player.getCurrentEquippedItem();
            if (bow != offhand) {
                return BowHookContainerClass2.isLoadedContainer(offhand, bow, player) ? offhand : null;
            }
            return null;
        }
    }
}

