/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.IProjectile
 *  net.minecraft.entity.ai.attributes.IAttribute
 *  net.minecraft.entity.ai.attributes.IAttributeInstance
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemBlock
 *  net.minecraft.item.ItemStack
 *  net.minecraft.network.Packet
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.common.util.FakePlayer
 *  net.minecraftforge.event.entity.EntityJoinWorldEvent
 *  net.minecraftforge.event.entity.living.LivingDropsEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.entity.player.AttackEntityEvent
 *  net.minecraftforge.event.entity.player.EntityInteractEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$StartTracking
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$Action
 *  net.minecraftforge.fml.common.eventhandler.Event
 *  net.minecraftforge.fml.common.eventhandler.Event$Result
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.relauncher.Side
 */
package mods.battlegear2;

import java.util.List;
import mods.battlegear2.Battlegear;
import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.api.IHandListener;
import mods.battlegear2.api.IOffhandListener;
import mods.battlegear2.api.PlayerEventChild;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.InventoryExceptionEvent;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.heraldry.IFlagHolder;
import mods.battlegear2.api.heraldry.IHeraldryItem;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.shield.IArrowCatcher;
import mods.battlegear2.api.shield.IShield;
import mods.battlegear2.api.weapons.Attributes;
import mods.battlegear2.api.weapons.IExtendedReachWeapon;
import mods.battlegear2.enchantments.BaseEnchantment;
import mods.battlegear2.packet.BattlegearShieldFlashPacket;
import mods.battlegear2.packet.BattlegearSyncItemPacket;
import mods.battlegear2.utils.EnumBGAnimations;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

public final class BattlemodeHookContainerClass {
    public static final BattlemodeHookContainerClass INSTANCE = new BattlemodeHookContainerClass();

    private BattlemodeHookContainerClass() {
    }

    private boolean isFake(Entity entity) {
        return entity instanceof FakePlayer;
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onEntityJoin(EntityJoinWorldEvent event) {
        if (event.entity instanceof EntityPlayer && !this.isFake(event.entity)) {
            if (!(((EntityPlayer)event.entity).inventory instanceof InventoryPlayerBattle) && !MinecraftForge.EVENT_BUS.post((Event)new InventoryExceptionEvent((EntityPlayer)event.entity))) {
                throw new RuntimeException("Player inventory has been replaced with " + ((EntityPlayer)event.entity).inventory.getClass() + " which is incompatible with Mine & Blade:Battlegear.");
            }
            if (event.entity instanceof EntityPlayerMP) {
                Battlegear.packetHandler.sendPacketToPlayer(new BattlegearSyncItemPacket((EntityPlayer)event.entity).generatePacket(), (EntityPlayerMP)event.entity);
            }
        }
        if (event.entity instanceof EntityLivingBase) {
            ((EntityLivingBase)event.entity).getAttributeMap().getAttributeInstanceByName(Attributes.daze.getAttributeUnlocalizedName()).setBaseValue(0.0);
        }
    }

    @SubscribeEvent
    public void attackEntity(AttackEntityEvent event) {
        if (((IBattlePlayer)event.entityPlayer).getSpecialActionTimer() > 0) {
            event.setCanceled(true);
            return;
        }
        double reachMod = this.maxReachDistance(event.entityPlayer);
        if (reachMod < (double)event.entityPlayer.getDistanceToEntity(event.target)) {
            event.setCanceled(true);
        }
    }

    public double maxReachDistance(EntityPlayer player) {
        IAttributeInstance instance = player.getEntityAttribute((IAttribute)Attributes.extendedReach);
        double reachMod = 0.0;
        if (instance != null) {
            reachMod = instance.getAttributeValue();
            ItemStack itemStack = player.getCurrentEquippedItem();
            if (itemStack != null) {
                reachMod = itemStack.getItem() instanceof IExtendedReachWeapon && !itemStack.getAttributeModifiers().containsKey((Object)Attributes.extendedReach.getAttributeUnlocalizedName()) ? (double)((IExtendedReachWeapon)itemStack.getItem()).getReachModifierInBlocks(itemStack) : (itemStack.getItem() instanceof ItemBlock ? (reachMod += (double)0.1f) : (reachMod -= instance.getBaseValue()));
            }
        }
        return reachMod + (double)BattlemodeHookContainerClass.defaultReachDistance(player.capabilities.isCreativeMode);
    }

    public static float defaultReachDistance(boolean creative) {
        return creative ? 5.0f : 4.5f;
    }

    @SubscribeEvent
    public void playerInteract(PlayerInteractEvent event) {
        TileEntity tile;
        if (this.isFake((Entity)event.entityPlayer)) {
            return;
        }
        if (((IBattlePlayer)event.entityPlayer).getSpecialActionTimer() > 0) {
            event.setCanceled(true);
            event.entityPlayer.isSwingInProgress = false;
        } else if (BattlegearUtils.isPlayerInBattlemode(event.entityPlayer)) {
            if (event.action == PlayerInteractEvent.Action.LEFT_CLICK_BLOCK) {
                ItemStack mainHandItem = event.entityPlayer.getCurrentEquippedItem();
                if (mainHandItem != null && mainHandItem.getItem() instanceof IHandListener) {
                    PlayerInteractEvent copy = BattlemodeHookContainerClass.copy(event);
                    copy.useItem = Event.Result.DENY;
                    Event.Result swing = ((IHandListener)mainHandItem.getItem()).onClickBlock(copy, mainHandItem, ((InventoryPlayerBattle)event.entityPlayer.inventory).getCurrentOffhandWeapon(), false);
                    if (swing != Event.Result.DEFAULT) {
                        event.entityPlayer.isSwingInProgress = false;
                    }
                    if (swing == Event.Result.DENY) {
                        event.setCanceled(true);
                    } else {
                        event.useBlock = copy.useBlock;
                        event.useItem = copy.useItem;
                    }
                }
            } else {
                ItemStack mainHandItem;
                ItemStack offhandItem = ((InventoryPlayerBattle)event.entityPlayer.inventory).getCurrentOffhandWeapon();
                if (offhandItem == null) {
                    BattlemodeHookContainerClass.sendOffSwingEvent(event, null, null);
                } else if (BattlegearUtils.usagePriorAttack(offhandItem, event.entityPlayer, true) && ((mainHandItem = event.entityPlayer.getCurrentEquippedItem()) == null || !BattlegearUtils.usagePriorAttack(mainHandItem, event.entityPlayer, false))) {
                    event.setCanceled(true);
                }
            }
        } else if (event.action == PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK && (tile = event.entityPlayer.worldObj.getTileEntity(event.pos)) != null && tile instanceof IFlagHolder) {
            ItemStack mainHandItem = event.entityPlayer.getCurrentEquippedItem();
            if (mainHandItem == null) {
                List<ItemStack> flags;
                if (!event.entityPlayer.worldObj.isRemote && (flags = ((IFlagHolder)tile).getFlags()).size() > 0) {
                    ItemStack flag = flags.remove(flags.size() - 1);
                    event.entityPlayer.inventory.setInventorySlotContents(event.entityPlayer.inventory.currentItem, flag);
                    event.entityPlayer.worldObj.markBlockForUpdate(event.pos);
                }
            } else if (mainHandItem.getItem() instanceof IHeraldryItem) {
                if (event.entityPlayer.worldObj.isRemote) {
                    event.useItem = Event.Result.DENY;
                } else if (((IFlagHolder)tile).addFlag(mainHandItem)) {
                    if (!event.entityPlayer.capabilities.isCreativeMode) {
                        event.entityPlayer.inventory.decrStackSize(event.entityPlayer.inventory.currentItem, 1);
                    }
                    event.entityPlayer.worldObj.markBlockForUpdate(event.pos);
                    event.setCanceled(true);
                }
            }
        }
    }

    private static PlayerInteractEvent copy(PlayerInteractEvent event) {
        PlayerInteractEvent copy = new PlayerInteractEvent(event.entityPlayer, event.action, event.pos, event.face, event.world, event.localPos);
        if (event.isCanceled()) {
            copy.setCanceled(true);
        }
        copy.useItem = event.useItem;
        copy.useBlock = event.useBlock;
        return copy;
    }

    public static boolean tryUseItem(EntityPlayer entityPlayer, ItemStack itemStack, Side side) {
        int i = itemStack.stackSize;
        int j = itemStack.getMetadata();
        ItemStack itemstack1 = itemStack.useItemRightClick(entityPlayer.getEntityWorld(), entityPlayer);
        if (itemstack1 == itemStack && (itemstack1 == null || itemstack1.stackSize == i && (side.isClient() || itemstack1.getMaxItemUseDuration() <= 0 && itemstack1.getMetadata() == j))) {
            return false;
        }
        BattlegearUtils.setPlayerCurrentItem(entityPlayer, itemstack1);
        if (side.isServer() && ((EntityPlayerMP)entityPlayer).theItemInWorldManager.isCreative()) {
            itemstack1.stackSize = i;
            if (itemstack1.isItemStackDamageable()) {
                itemstack1.setItemDamage(j);
            }
        }
        if (itemstack1.stackSize <= 0) {
            entityPlayer.destroyCurrentEquippedItem();
        }
        if (side.isServer() && !entityPlayer.isUsingItem()) {
            ((EntityPlayerMP)entityPlayer).sendContainerToPlayer(entityPlayer.inventoryContainer);
        }
        return true;
    }

    public static void sendOffSwingEvent(PlayerInteractEvent player, ItemStack mainHandItem, ItemStack offhandItem) {
        PlayerEventChild.OffhandSwingEvent event = new PlayerEventChild.OffhandSwingEvent((PlayerEvent)BattlemodeHookContainerClass.copy(player), offhandItem);
        if (event.mainHand != null && BattlegearUtils.usagePriorAttack(event.mainHand, event.getPlayer(), false)) {
            event.setCanceled(true);
        }
        if (!MinecraftForge.EVENT_BUS.post((Event)event)) {
            ((IBattlePlayer)event.entityPlayer).swingOffItem();
        }
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onOffhandSwingLast(PlayerEventChild.OffhandSwingEvent event) {
        Battlegear.proxy.sendAnimationPacket(EnumBGAnimations.OffHandSwing, event.entityPlayer);
    }

    @SubscribeEvent(priority=EventPriority.LOW)
    public void playerInteractEntity(EntityInteractEvent event) {
        if (this.isFake((Entity)event.entityPlayer)) {
            return;
        }
        if (((IBattlePlayer)event.entityPlayer).getSpecialActionTimer() > 0) {
            event.setCanceled(true);
            event.entityPlayer.isSwingInProgress = false;
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void onOffhandAttack(PlayerEventChild.OffhandAttackEvent event) {
        if (event.offHand != null) {
            if (event.offHand.getItem() instanceof IOffhandListener) {
                ((IOffhandListener)event.offHand.getItem()).onAttackEntity(event, true);
            } else if (event.offHand.getItem() instanceof IShield || BattlegearUtils.usagePriorAttack(event.offHand, event.getPlayer(), true)) {
                event.swingOffhand = false;
                event.shouldAttack = false;
            } else if (event.offHand.getItem() instanceof IArrowContainer2) {
                event.setCanceled(true);
            }
        }
        if (event.mainHand != null) {
            if (event.mainHand.getItem() instanceof IOffhandListener) {
                ((IOffhandListener)event.mainHand.getItem()).onAttackEntity(event, false);
            } else if (event.shouldAttack && !event.isCanceled() && BattlegearUtils.usagePriorAttack(event.mainHand, event.getPlayer(), false)) {
                event.cancelParent = false;
            }
        }
        if (event.shouldAttack && !event.entityPlayer.capabilities.isCreativeMode && !event.entityPlayer.isUsingItem() && Battlegear.proxy.handleAttack(event.entityPlayer)) {
            event.shouldAttack = false;
            event.swingOffhand = false;
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void onOffhandUse(PlayerEventChild.UseOffhandItemEvent offhandItemEvent) {
        ItemStack mainHand;
        if (offhandItemEvent.offhand != null) {
            Event.Result cancel;
            ItemStack offhandItem = offhandItemEvent.offhand;
            if (!BattlegearUtils.usagePriorAttack(offhandItem, offhandItemEvent.getPlayer(), true)) {
                offhandItemEvent.event.useItem = Event.Result.DENY;
                if (offhandItemEvent.onBlock()) {
                    offhandItemEvent.event.useBlock = Event.Result.DENY;
                }
            }
            if (offhandItem.getItem() instanceof IShield || offhandItem.getItem() instanceof IArrowContainer2 || BattlegearUtils.usagePriorAttack(offhandItem, offhandItemEvent.getPlayer(), true)) {
                offhandItemEvent.swingOffhand = false;
            }
            Event.Result result = cancel = offhandItemEvent.swingOffhand ? Event.Result.DEFAULT : Event.Result.ALLOW;
            if (offhandItem.getItem() instanceof IHandListener) {
                if (offhandItemEvent.onBlock()) {
                    cancel = ((IHandListener)offhandItem.getItem()).onClickBlock(offhandItemEvent.event, offhandItemEvent.getPlayer().getCurrentEquippedItem(), offhandItem, true);
                } else if (offhandItem.getItem() instanceof IOffhandListener) {
                    cancel = ((IOffhandListener)offhandItem.getItem()).onClickAir(offhandItemEvent.getPlayer(), offhandItemEvent.getPlayer().getCurrentEquippedItem(), offhandItem);
                }
            }
            if (cancel == Event.Result.DENY) {
                offhandItemEvent.setCanceled(true);
            } else if (cancel == Event.Result.DEFAULT) {
                offhandItemEvent.swingOffhand = true;
            }
        }
        if (!offhandItemEvent.isCanceled() && offhandItemEvent.swingOffhand && (mainHand = offhandItemEvent.getPlayer().getCurrentEquippedItem()) != null && BattlegearUtils.usagePriorAttack(mainHand, offhandItemEvent.getPlayer(), false)) {
            offhandItemEvent.swingOffhand = false;
        }
    }

    @SubscribeEvent
    public void shieldHook(LivingHurtEvent event) {
        if (this.isFake(event.entity)) {
            return;
        }
        if (event.entity instanceof IBattlePlayer) {
            EntityPlayer player = (EntityPlayer)event.entity;
            if (((IBattlePlayer)player).getSpecialActionTimer() > 0) {
                event.setCanceled(true);
            } else if (((IBattlePlayer)player).isBlockingWithShield()) {
                ItemStack shield = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon();
                float dmg = event.ammount;
                if (((IShield)shield.getItem()).canBlock(shield, event.source)) {
                    boolean shouldBlock = true;
                    Entity opponent = event.source.getEntity();
                    if (opponent != null) {
                        float blockAngle;
                        float yaw = this.getAngle(opponent, (Entity)player);
                        boolean bl = shouldBlock = yaw < (blockAngle = ((IShield)shield.getItem()).getBlockAngle(shield)) && yaw > -blockAngle;
                    }
                    if (shouldBlock) {
                        float red;
                        PlayerEventChild.ShieldBlockEvent blockEvent = new PlayerEventChild.ShieldBlockEvent(new PlayerEvent(player), shield, event.source, dmg);
                        MinecraftForge.EVENT_BUS.post((Event)blockEvent);
                        if (blockEvent.ammountRemaining > 0.0f) {
                            event.ammount = blockEvent.ammountRemaining;
                        } else {
                            event.setCanceled(true);
                        }
                        if (blockEvent.performAnimation) {
                            Battlegear.packetHandler.sendPacketAround((Entity)player, 32.0, new BattlegearShieldFlashPacket(player, dmg).generatePacket());
                            ((IShield)shield.getItem()).blockAnimation(player, dmg);
                        }
                        if (event.source.isProjectile() && event.source.getSourceOfDamage() instanceof IProjectile && shield.getItem() instanceof IArrowCatcher && ((IArrowCatcher)shield.getItem()).catchArrow(shield, player, (IProjectile)event.source.getSourceOfDamage())) {
                            ((InventoryPlayerBattle)player.inventory).hasChanged = true;
                        }
                        if (blockEvent.damageShield && !player.capabilities.isCreativeMode && (red = ((IShield)shield.getItem()).getDamageReduction(shield, event.source)) < dmg) {
                            ((InventoryPlayerBattle)player.inventory).swapHandItem();
                            shield.damageItem(Math.round(dmg - red), (EntityLivingBase)player);
                            if (shield.stackSize <= 0) {
                                player.destroyCurrentEquippedItem();
                            }
                            ((InventoryPlayerBattle)player.inventory).swapHandItem();
                        }
                    }
                }
            }
        }
    }

    private float getAngle(Entity opponent, Entity player) {
        double d0 = opponent.posX - player.posX;
        double d1 = opponent.posZ - player.posZ;
        while (d0 * d0 + d1 * d1 < 1.0E-4) {
            d0 = (Math.random() - Math.random()) * 0.01;
            d1 = (Math.random() - Math.random()) * 0.01;
        }
        float yaw = (float)(Math.atan2(d1, d0) * 180.0 / Math.PI) - player.rotationYaw;
        yaw -= 90.0f;
        while (yaw < -180.0f) {
            yaw += 360.0f;
        }
        while (yaw >= 180.0f) {
            yaw -= 360.0f;
        }
        return yaw;
    }

    @SubscribeEvent
    public void onDrop(LivingDropsEvent event) {
        EntityPlayer player;
        ItemStack stack;
        if (BaseEnchantment.bowLoot.isPresent() && event.source.isProjectile() && event.source.getEntity() instanceof EntityLivingBase && !this.addLootFromEnchant(stack = ((EntityLivingBase)event.source.getEntity()).getHeldItem(), event.drops) && event.recentlyHit && event.source.getEntity() instanceof IBattlePlayer && !this.isFake(event.source.getEntity()) && BattlegearUtils.isPlayerInBattlemode(player = (EntityPlayer)event.source.getEntity())) {
            stack = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon();
            this.addLootFromEnchant(stack, event.drops);
        }
    }

    private boolean addLootFromEnchant(ItemStack bow, List<EntityItem> drops) {
        int lvl = EnchantmentHelper.getEnchantmentLevel(BaseEnchantment.bowLoot, bow);
        if (lvl > 0) {
            for (EntityItem items : drops) {
                ItemStack drop = items.getEntityItem();
                if (drop == null || drop.getMaxStackSize() < drop.stackSize + lvl) continue;
                drop.stackSize += lvl;
            }
            return true;
        }
        return false;
    }

    @SubscribeEvent
    public void addTracking(PlayerEvent.StartTracking event) {
        if (event.target instanceof EntityPlayer && !this.isFake(event.target)) {
            ((EntityPlayerMP)event.entityPlayer).playerNetServerHandler.sendPacket((Packet)new BattlegearSyncItemPacket((EntityPlayer)event.target).generatePacket());
        }
    }
}

