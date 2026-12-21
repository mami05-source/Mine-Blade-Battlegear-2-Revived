/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.EnumCreatureAttribute
 *  net.minecraft.entity.IEntityMultiPart
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.attributes.BaseAttributeMap
 *  net.minecraft.entity.boss.EntityDragonPart
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemBlock
 *  net.minecraft.item.ItemBow
 *  net.minecraft.item.ItemBucket
 *  net.minecraft.item.ItemEnderPearl
 *  net.minecraft.item.ItemFireball
 *  net.minecraft.item.ItemFlintAndSteel
 *  net.minecraft.item.ItemSnowball
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemSword
 *  net.minecraft.item.ItemTool
 *  net.minecraft.network.Packet
 *  net.minecraft.network.play.server.S12PacketEntityVelocity
 *  net.minecraft.potion.Potion
 *  net.minecraft.stats.AchievementList
 *  net.minecraft.stats.StatBase
 *  net.minecraft.stats.StatList
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.EnumFacing
 *  net.minecraft.util.MathHelper
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ForgeHooks
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.ForgeEventFactory
 *  net.minecraftforge.event.entity.player.EntityInteractEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent
 *  net.minecraftforge.fml.common.eventhandler.Event
 *  net.minecraftforge.fml.common.eventhandler.EventBus
 */
package mods.battlegear2.api.core;

import java.io.Closeable;
import java.io.IOException;
import mods.battlegear2.api.IAllowItem;
import mods.battlegear2.api.IOffhandWield;
import mods.battlegear2.api.IUsableItem;
import mods.battlegear2.api.IWield;
import mods.battlegear2.api.PlayerEventChild;
import mods.battlegear2.api.core.BattlegearTranslator;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.core.InventorySlotType;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.ISpecialBow;
import mods.battlegear2.api.shield.IShield;
import mods.battlegear2.api.weapons.IBattlegearWeapon;
import mods.battlegear2.api.weapons.WeaponRegistry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.IEntityMultiPart;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.BaseAttributeMap;
import net.minecraft.entity.boss.EntityDragonPart;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemBow;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemEnderPearl;
import net.minecraft.item.ItemFireball;
import net.minecraft.item.ItemFlintAndSteel;
import net.minecraft.item.ItemSnowball;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.item.ItemTool;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S12PacketEntityVelocity;
import net.minecraft.potion.Potion;
import net.minecraft.stats.AchievementList;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatList;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.EntityInteractEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.EventBus;

public class BattlegearUtils {
    public static final EventBus RENDER_BUS = new EventBus();
    private static String[] itemBlackListMethodNames = new String[]{BattlegearTranslator.getMapedMethodName("onItemUse", "onItemUse"), BattlegearTranslator.getMapedMethodName("onItemUseFirst", "onItemUseFirst"), BattlegearTranslator.getMapedMethodName("onItemRightClick", "onItemRightClick")};
    private static Class[][] itemBlackListMethodParams = new Class[][]{{ItemStack.class, EntityPlayer.class, World.class, BlockPos.class, EnumFacing.class, Float.TYPE, Float.TYPE, Float.TYPE}, {ItemStack.class, EntityPlayer.class, World.class, BlockPos.class, EnumFacing.class, Float.TYPE, Float.TYPE, Float.TYPE}, {ItemStack.class, World.class, EntityPlayer.class}};
    private static ItemStack prevNotWieldable;
    private static String genericAttack;

    public static boolean canBlockWithShield(EntityPlayer player) {
        if (!(player.inventory instanceof InventoryPlayerBattle)) {
            return false;
        }
        ItemStack offhand = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon();
        return offhand != null && offhand.getItem() instanceof IShield;
    }

    public static boolean isBlockingWithShield(EntityPlayer player) {
        return ((IBattlePlayer)player).isBlockingWithShield();
    }

    public static boolean isPlayerInBattlemode(EntityPlayer player) {
        return player.inventory instanceof InventoryPlayerBattle && ((InventoryPlayerBattle)player.inventory).isBattlemode();
    }

    public static void setPlayerCurrentItem(EntityPlayer player, ItemStack stack, int offset) {
        ((InventoryPlayerBattle)player.inventory).setInventorySlotContents(player.inventory.currentItem + offset, stack, false);
    }

    public static void setPlayerCurrentItem(EntityPlayer player, ItemStack stack) {
        BattlegearUtils.setPlayerCurrentItem(player, stack, 0);
    }

    public static void setPlayerOffhandItem(EntityPlayer player, ItemStack stack) {
        if (BattlegearUtils.isPlayerInBattlemode(player)) {
            BattlegearUtils.setPlayerCurrentItem(player, stack, InventoryPlayerBattle.WEAPON_SETS);
        }
    }

    public static boolean isWeapon(ItemStack main) {
        if (main.getItem() instanceof IBattlegearWeapon) {
            return true;
        }
        if (main.getMaxStackSize() == 1 && main.getMaxDamage() > 0 && !main.getHasSubtypes()) {
            return true;
        }
        if (main == prevNotWieldable) {
            return false;
        }
        if (WeaponRegistry.isWeapon(main)) {
            return true;
        }
        if (!BattlegearUtils.checkForRightClickFunction(main)) {
            WeaponRegistry.addDualWeapon(main);
            return true;
        }
        WeaponRegistry.addDualUsable(main);
        prevNotWieldable = main;
        return false;
    }

    public static boolean isMainHand(ItemStack main, ItemStack off, EntityPlayer wielder) {
        if (main == null) {
            return true;
        }
        if (main.getItem() instanceof IWield && !((IWield)main.getItem()).getWieldStyle(main, wielder).isMainhand()) {
            return false;
        }
        if (main.getItem() instanceof IAllowItem) {
            return ((IAllowItem)main.getItem()).allowOffhand(main, off, wielder);
        }
        if (main.getItem() instanceof IShield) {
            return false;
        }
        if (main.getItem() instanceof IArrowContainer2) {
            return true;
        }
        if (BattlegearUtils.usagePriorAttack(main, wielder, false)) {
            return off == null || !BattlegearUtils.usagePriorAttack(off, wielder, true);
        }
        if (BattlegearUtils.isWeapon(main)) {
            return main.getAttributeModifiers().containsKey((Object)genericAttack) || WeaponRegistry.isMainHand(main);
        }
        return false;
    }

    public static boolean isOffHand(ItemStack off, ItemStack main, EntityPlayer wielder) {
        if (off == null) {
            return true;
        }
        if (off.getItem() instanceof IWield && !((IWield)off.getItem()).getWieldStyle(off, wielder).isOffhand()) {
            return false;
        }
        if (off.getItem() instanceof IOffhandWield && !((IOffhandWield)off.getItem()).isOffhandWieldable(off, wielder)) {
            return false;
        }
        if (off.getItem() instanceof IAllowItem) {
            return ((IAllowItem)off.getItem()).allowOffhand(off, main, wielder);
        }
        if (off.getItem() instanceof IShield || off.getItem() instanceof IArrowContainer2 || BattlegearUtils.usagePriorAttack(off, wielder, true)) {
            return true;
        }
        if (BattlegearUtils.isWeapon(off)) {
            return off.getAttributeModifiers().containsKey((Object)genericAttack) || WeaponRegistry.isOffHand(off);
        }
        return false;
    }

    public static boolean usagePriorAttack(ItemStack itemStack, EntityPlayer wielder, boolean off) {
        if (itemStack.getItem() instanceof IUsableItem) {
            return ((IUsableItem)itemStack.getItem()).isUsedOverAttack(itemStack, wielder);
        }
        EnumAction useAction = itemStack.getItemUseAction();
        return useAction == EnumAction.BOW || useAction == EnumAction.DRINK || useAction == EnumAction.EAT || BattlegearUtils.isCommonlyUsable(itemStack.getItem()) || WeaponRegistry.useOverAttack(itemStack, off);
    }

    public static boolean isCommonlyUsable(Item item) {
        return BattlegearUtils.isBow(item) || item instanceof ItemBlock || item instanceof ItemFlintAndSteel || item instanceof ItemFireball || item instanceof ItemBucket || item instanceof ItemSnowball || item instanceof ItemEnderPearl;
    }

    public static boolean isBow(Item item) {
        return item instanceof ItemBow || item instanceof ISpecialBow;
    }

    public static boolean checkForRightClickFunction(ItemStack stack) {
        if (stack.getItemUseAction() == EnumAction.BLOCK || stack.getItemUseAction() == EnumAction.NONE) {
            Class<?> c = stack.getItem().getClass();
            while (!c.equals(Item.class)) {
                if (c.equals(ItemTool.class) || c.equals(ItemSword.class)) {
                    return false;
                }
                if (BattlegearUtils.getBlackListedMethodIn(c)) {
                    return true;
                }
                c = c.getSuperclass();
            }
            return stack.getMaxItemUseDuration() > 0;
        }
        return true;
    }

    private static boolean getBlackListedMethodIn(Class<?> c) {
        for (int i = 0; i < itemBlackListMethodNames.length; ++i) {
            try {
                c.getDeclaredMethod(itemBlackListMethodNames[i], itemBlackListMethodParams[i]);
                return true;
            }
            catch (NoSuchMethodException noMethod) {
                continue;
            }
            catch (Throwable ignored) {
                return true;
            }
        }
        return false;
    }

    public static InventoryPlayer replaceInventory(EntityPlayer entityPlayer) {
        return new InventoryPlayerBattle(entityPlayer);
    }

    public static int requestInventorySpace(EntityPlayer entityPlayer, InventorySlotType type) {
        return ((InventoryPlayerBattle)entityPlayer.inventory).requestNewSlot(type);
    }

    public static void attackTargetEntityWithCurrentOffItem(EntityPlayer player, Entity target) {
        BattlegearUtils.refreshAttributes(player);
        if (!ForgeHooks.onPlayerAttackTarget((EntityPlayer)player, (Entity)target)) {
            BattlegearUtils.refreshAttributes(player);
            return;
        }
        if (target.canAttackWithItem() && !target.hitByEntity((Entity)player)) {
            float f = (float)player.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue();
            int i = EnchantmentHelper.getKnockbackModifier((EntityLivingBase)player);
            float f1 = 0.0f;
            f1 = target instanceof EntityLivingBase ? EnchantmentHelper.getModifierForCreature((ItemStack)player.getHeldItem(), (EnumCreatureAttribute)((EntityLivingBase)target).getCreatureAttribute()) : EnchantmentHelper.getModifierForCreature((ItemStack)player.getHeldItem(), (EnumCreatureAttribute)EnumCreatureAttribute.UNDEFINED);
            if (player.isSprinting()) {
                ++i;
            }
            if (f > 0.0f || f1 > 0.0f) {
                boolean flag;
                boolean bl = flag = player.fallDistance > 0.0f && !player.onGround && !player.isOnLadder() && !player.isInWater() && !player.isPotionActive(Potion.blindness) && player.ridingEntity == null && target instanceof EntityLivingBase;
                if (flag && f > 0.0f) {
                    f *= 1.5f;
                }
                f += f1;
                boolean flag1 = false;
                int j = EnchantmentHelper.getFireAspectModifier((EntityLivingBase)player);
                if (target instanceof EntityLivingBase && j > 0 && !target.isBurning()) {
                    flag1 = true;
                    target.setFire(1);
                }
                double d0 = target.motionX;
                double d1 = target.motionY;
                double d2 = target.motionZ;
                boolean flag2 = target.attackEntityFrom(DamageSource.causePlayerDamage((EntityPlayer)player), f);
                if (flag2) {
                    if (i > 0) {
                        target.addVelocity((double)(-MathHelper.sin((float)(player.rotationYaw * (float)Math.PI / 180.0f)) * (float)i * 0.5f), 0.1, (double)(MathHelper.cos((float)(player.rotationYaw * (float)Math.PI / 180.0f)) * (float)i * 0.5f));
                        player.motionX *= 0.6;
                        player.motionZ *= 0.6;
                        player.setSprinting(false);
                    }
                    if (target instanceof EntityPlayerMP && target.velocityChanged) {
                        ((EntityPlayerMP)target).playerNetServerHandler.sendPacket((Packet)new S12PacketEntityVelocity(target));
                        target.velocityChanged = false;
                        target.motionX = d0;
                        target.motionY = d1;
                        target.motionZ = d2;
                    }
                    if (flag) {
                        player.onCriticalHit(target);
                    }
                    if (f1 > 0.0f) {
                        player.onEnchantmentCritical(target);
                    }
                    if (f >= 18.0f) {
                        player.triggerAchievement((StatBase)AchievementList.overkill);
                    }
                    player.setLastAttacker(target);
                    if (target instanceof EntityLivingBase) {
                        EnchantmentHelper.applyThornEnchantments((EntityLivingBase)((EntityLivingBase)target), (Entity)player);
                    }
                    EnchantmentHelper.applyArthropodEnchantments((EntityLivingBase)player, (Entity)target);
                    ItemStack itemstack = player.getCurrentEquippedItem();
                    if (itemstack != null) {
                        IEntityMultiPart ientitymultipart;
                        Entity object = target;
                        if (target instanceof EntityDragonPart && (ientitymultipart = ((EntityDragonPart)target).entityDragonObj) != null && ientitymultipart instanceof EntityLivingBase) {
                            object = ientitymultipart;
                        }
                        if (object instanceof EntityLivingBase) {
                            itemstack.hitEntity((EntityLivingBase)object, player);
                            if (itemstack.stackSize <= 0) {
                                player.destroyCurrentEquippedItem();
                            }
                        }
                    }
                    if (target instanceof EntityLivingBase) {
                        player.addStat(StatList.damageDealtStat, Math.round(f * 10.0f));
                        if (j > 0) {
                            target.setFire(j * 4);
                        }
                    }
                    player.addExhaustion(0.3f);
                } else if (flag1) {
                    target.extinguish();
                }
            }
        }
        BattlegearUtils.refreshAttributes(player);
    }

    public static boolean interactWith(EntityPlayer entityPlayer, Entity entity) {
        if (entityPlayer.isSpectator()) {
            if (entity instanceof IInventory) {
                entityPlayer.displayGUIChest((IInventory)entity);
            }
            return false;
        }
        EntityInteractEvent event = new EntityInteractEvent(entityPlayer, entity);
        if (MinecraftForge.EVENT_BUS.post((Event)event)) {
            return false;
        }
        ItemStack itemstack = entityPlayer.getCurrentEquippedItem();
        boolean offset = false;
        ItemStack copyStack = itemstack != null ? itemstack.copy() : null;
        boolean entityInteract = entity.interactFirst(entityPlayer);
        if (!entityInteract && BattlegearUtils.isPlayerInBattlemode(entityPlayer)) {
            offset = true;
            itemstack = BattlegearUtils.refreshAttributes(entityPlayer);
            copyStack = itemstack != null ? itemstack.copy() : null;
            entityInteract = entity.interactFirst(entityPlayer);
        }
        if (!entityInteract) {
            ItemStack offhandItem;
            PlayerEventChild.OffhandAttackEvent offAttackEvent;
            boolean itemInteract = false;
            if (itemstack != null && entity instanceof EntityLivingBase) {
                if (entityPlayer.capabilities.isCreativeMode) {
                    itemstack = copyStack;
                }
                if (!(itemInteract = itemstack.interactWithEntity(entityPlayer, (EntityLivingBase)entity)) && !offset && BattlegearUtils.isPlayerInBattlemode(entityPlayer)) {
                    offset = true;
                    itemstack = BattlegearUtils.refreshAttributes(entityPlayer);
                    if (itemstack != null) {
                        itemInteract = itemstack.interactWithEntity(entityPlayer, (EntityLivingBase)entity);
                    }
                }
                if (itemInteract && itemstack.stackSize <= 0 && !entityPlayer.capabilities.isCreativeMode) {
                    entityPlayer.destroyCurrentEquippedItem();
                }
            }
            if (offset) {
                BattlegearUtils.refreshAttributes(entityPlayer);
            }
            if (!itemInteract && BattlegearUtils.isPlayerInBattlemode(entityPlayer) && !MinecraftForge.EVENT_BUS.post((Event)(offAttackEvent = new PlayerEventChild.OffhandAttackEvent(event, offhandItem = ((InventoryPlayerBattle)entityPlayer.inventory).getCurrentOffhandWeapon())))) {
                if (offAttackEvent.swingOffhand) {
                    BattlegearUtils.sendOffSwingEvent((PlayerEvent)event, offAttackEvent.offHand);
                }
                if (offAttackEvent.shouldAttack) {
                    ((IBattlePlayer)entityPlayer).attackTargetEntityWithCurrentOffItem(offAttackEvent.getTarget());
                }
                if (offAttackEvent.cancelParent) {
                    return true;
                }
            }
            return itemInteract;
        }
        if (itemstack != null && itemstack == entityPlayer.getCurrentEquippedItem()) {
            if (!entityPlayer.capabilities.isCreativeMode) {
                if (itemstack.stackSize <= 0) {
                    entityPlayer.destroyCurrentEquippedItem();
                }
            } else if (itemstack.stackSize < copyStack.stackSize) {
                itemstack.stackSize = copyStack.stackSize;
            }
        }
        if (offset) {
            BattlegearUtils.refreshAttributes(entityPlayer);
        }
        return true;
    }

    public static void sendOffSwingEvent(PlayerEvent event, ItemStack offhandItem) {
        if (!MinecraftForge.EVENT_BUS.post((Event)new PlayerEventChild.OffhandSwingEvent(event, offhandItem))) {
            ((IBattlePlayer)event.entityPlayer).swingOffItem();
        }
    }

    public static ItemStack refreshAttributes(EntityPlayer entityPlayer) {
        ItemStack oldItem = entityPlayer.getCurrentEquippedItem();
        ((InventoryPlayerBattle)entityPlayer.inventory).swapHandItem();
        ItemStack newStack = entityPlayer.getCurrentEquippedItem();
        BattlegearUtils.refreshAttributes(entityPlayer.getAttributeMap(), oldItem, newStack);
        return newStack;
    }

    public static void refreshAttributes(BaseAttributeMap attributeMap, ItemStack oldItem, ItemStack currentItem) {
        if (oldItem != null) {
            attributeMap.removeAttributeModifiers(oldItem.getAttributeModifiers());
        }
        if (currentItem != null) {
            attributeMap.applyAttributeModifiers(currentItem.getAttributeModifiers());
        }
    }

    public static void closeStream(Closeable c) {
        try {
            if (c != null) {
                c.close();
            }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static ItemStack beforeFinishUseEvent(EntityPlayer entityPlayer, ItemStack itemInUse, int itemInUseCount, ItemStack result, int previousStackSize) {
        result = ForgeEventFactory.onItemUseFinish((EntityPlayer)entityPlayer, (ItemStack)itemInUse, (int)itemInUseCount, (ItemStack)result);
        if (BattlegearUtils.isPlayerInBattlemode(entityPlayer)) {
            if (result != itemInUse || result != null && result.stackSize != previousStackSize) {
                if (itemInUse == entityPlayer.getCurrentEquippedItem()) {
                    if (result != null && result.stackSize == 0) {
                        BattlegearUtils.setPlayerCurrentItem(entityPlayer, null);
                    } else {
                        BattlegearUtils.setPlayerCurrentItem(entityPlayer, result);
                    }
                } else if (itemInUse == ((InventoryPlayerBattle)entityPlayer.inventory).getCurrentOffhandWeapon()) {
                    if (result != null && result.stackSize == 0) {
                        BattlegearUtils.setPlayerOffhandItem(entityPlayer, null);
                    } else {
                        BattlegearUtils.setPlayerOffhandItem(entityPlayer, result);
                    }
                }
            }
            entityPlayer.clearItemInUse();
            return null;
        }
        return result;
    }

    public static ItemStack getCurrentItemOnUpdate(EntityPlayer entityPlayer, ItemStack itemInUse) {
        ItemStack itemStack;
        if (BattlegearUtils.isPlayerInBattlemode(entityPlayer) && itemInUse == (itemStack = ((InventoryPlayerBattle)entityPlayer.inventory).getCurrentOffhandWeapon())) {
            return itemStack;
        }
        return entityPlayer.getCurrentEquippedItem();
    }

    public static void onBowStackDepleted(EntityPlayer entityPlayer, ItemStack itemStack) {
        if (itemStack == entityPlayer.getCurrentEquippedItem()) {
            entityPlayer.destroyCurrentEquippedItem();
        } else {
            ItemStack orig = ((InventoryPlayerBattle)entityPlayer.inventory).getCurrentOffhandWeapon();
            if (orig == itemStack) {
                BattlegearUtils.setPlayerOffhandItem(entityPlayer, null);
                ForgeEventFactory.onPlayerDestroyItem((EntityPlayer)entityPlayer, (ItemStack)orig);
            }
        }
    }

    static {
        genericAttack = SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName();
    }
}

