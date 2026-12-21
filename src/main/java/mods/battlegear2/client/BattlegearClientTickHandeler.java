/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.gui.GuiMainMenu
 *  net.minecraft.client.multiplayer.PlayerControllerMP
 *  net.minecraft.client.renderer.entity.RenderManager
 *  net.minecraft.client.renderer.entity.RenderPlayer
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemBlock
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.EnumFacing
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraft.util.MovingObjectPosition$MovingObjectType
 *  net.minecraft.util.Vec3
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.ForgeEventFactory
 *  net.minecraftforge.event.entity.player.PlayerEvent
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$Action
 *  net.minecraftforge.fml.client.FMLClientHandler
 *  net.minecraftforge.fml.client.registry.ClientRegistry
 *  net.minecraftforge.fml.common.ObfuscationReflectionHelper
 *  net.minecraftforge.fml.common.eventhandler.Event
 *  net.minecraftforge.fml.common.eventhandler.Event$Result
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.gameevent.PlayerEvent$PlayerLoggedOutEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$ClientTickEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$Phase
 *  net.minecraftforge.fml.common.gameevent.TickEvent$PlayerTickEvent
 *  net.minecraftforge.fml.common.gameevent.TickEvent$RenderTickEvent
 *  net.minecraftforge.fml.common.network.internal.FMLProxyPacket
 *  net.minecraftforge.fml.relauncher.Side
 */
package mods.battlegear2.client;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import mods.battlegear2.Battlegear;
import mods.battlegear2.BattlemodeHookContainerClass;
import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.api.PlayerEventChild;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.IOffhandRender;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.api.shield.IShield;
import mods.battlegear2.client.renderer.LayerOffhandItem;
import mods.battlegear2.client.renderer.LayerQuiver;
import mods.battlegear2.enchantments.BaseEnchantment;
import mods.battlegear2.packet.BattlegearAnimationPacket;
import mods.battlegear2.packet.BattlegearShieldBlockPacket;
import mods.battlegear2.packet.OffhandPlaceBlockPacket;
import mods.battlegear2.packet.ReachTargetPacket;
import mods.battlegear2.utils.BattlegearConfig;
import mods.battlegear2.utils.EnumBGAnimations;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.ObfuscationReflectionHelper;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;
import net.minecraftforge.fml.relauncher.Side;

public final class BattlegearClientTickHandeler {
    private static final int FLASH_MAX = 30;
    private final KeyBinding drawWeapons;
    private final KeyBinding special;
    private final Minecraft mc;
    private float blockBar = 1.0f;
    private float partialTick;
    private boolean wasBlocking = false;
    private int previousBattlemode = InventoryPlayerBattle.OFFSET;
    private int previousNormal = 0;
    private int flashTimer;
    private boolean specialDone = false;
    private boolean drawDone = false;
    private boolean inBattle = false;
    private List<RenderPlayer> renderPlayer = new ArrayList<RenderPlayer>();
    public static final BattlegearClientTickHandeler INSTANCE = new BattlegearClientTickHandeler();

    private BattlegearClientTickHandeler() {
        this.drawWeapons = new KeyBinding("key.drawWeapons", 19, "key.categories.gameplay");
        this.special = new KeyBinding("key.special", 44, "key.categories.gameplay");
        ClientRegistry.registerKeyBinding((KeyBinding)this.drawWeapons);
        ClientRegistry.registerKeyBinding((KeyBinding)this.special);
        this.mc = FMLClientHandler.instance().getClient();
    }

    @SubscribeEvent
    public void keyDown(TickEvent.ClientTickEvent event) {
        if (Battlegear.battlegearEnabled && this.mc.thePlayer != null && this.mc.theWorld != null && this.mc.currentScreen == null) {
            EntityPlayerSP player = this.mc.thePlayer;
            if (event.phase == TickEvent.Phase.START) {
                if (!this.specialDone && this.special.isKeyDown() && ((IBattlePlayer)player).getSpecialActionTimer() == 0) {
                    float shieldBashPenalty;
                    ItemStack offhand;
                    ItemStack quiver = QuiverArrowRegistry.getArrowContainer((EntityPlayer)player);
                    if (quiver != null) {
                        FMLProxyPacket p = new BattlegearAnimationPacket(EnumBGAnimations.SpecialAction, (EntityPlayer)player).generatePacket();
                        Battlegear.packetHandler.sendPacketToServer(p);
                        ((IBattlePlayer)player).setSpecialActionTimer(2);
                    } else if (((IBattlePlayer)player).isBattlemode() && (offhand = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon()) != null && offhand.getItem() instanceof IShield && this.blockBar >= (shieldBashPenalty = 0.33f - 0.06f * (float)EnchantmentHelper.getEnchantmentLevel(BaseEnchantment.bashWeight, offhand))) {
                        FMLProxyPacket p = new BattlegearAnimationPacket(EnumBGAnimations.SpecialAction, (EntityPlayer)player).generatePacket();
                        Battlegear.packetHandler.sendPacketToServer(p);
                        ((IBattlePlayer)player).setSpecialActionTimer(((IShield)offhand.getItem()).getBashTimer(offhand));
                        this.blockBar -= shieldBashPenalty;
                    }
                    this.specialDone = true;
                } else if (this.specialDone && !this.special.isKeyDown()) {
                    this.specialDone = false;
                }
                if (!this.drawDone && this.drawWeapons.isKeyDown()) {
                    if (((IBattlePlayer)player).isBattlemode()) {
                        this.previousBattlemode = player.inventory.currentItem;
                        player.inventory.currentItem = this.previousNormal;
                    } else {
                        this.previousNormal = player.inventory.currentItem;
                        player.inventory.currentItem = this.previousBattlemode;
                    }
                    this.mc.playerController.syncCurrentPlayItem();
                    this.drawDone = true;
                } else if (this.drawDone && !this.drawWeapons.isKeyDown()) {
                    this.drawDone = false;
                }
                this.inBattle = ((IBattlePlayer)player).isBattlemode();
            } else if (this.inBattle && !((IBattlePlayer)player).isBattlemode()) {
                for (int i = 0; i < InventoryPlayerBattle.WEAPON_SETS; ++i) {
                    if (!this.mc.gameSettings.keyBindsHotbar[i].isKeyDown()) continue;
                    this.previousBattlemode = InventoryPlayerBattle.OFFSET + i;
                }
                player.inventory.currentItem = this.previousBattlemode;
                this.mc.playerController.syncCurrentPlayItem();
            }
        }
    }

    @SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.player == this.mc.thePlayer) {
            if (event.phase == TickEvent.Phase.START) {
                this.tickStart((EntityPlayer)this.mc.thePlayer);
            } else {
                this.tickEnd((EntityPlayer)this.mc.thePlayer);
            }
        }
    }

    @SubscribeEvent
    public void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        Battlegear.battlegearEnabled = false;
    }

    public void tickStart(EntityPlayer player) {
        ItemStack offhand;
        if (this.renderPlayer.isEmpty()) {
            try {
                Map map = (Map)ObfuscationReflectionHelper.getPrivateValue(RenderManager.class, (Object)this.mc.getRenderManager(), (String[])new String[]{"skinMap", "skinMap"});
                this.renderPlayer.addAll(map.values());
                for (RenderPlayer render : this.renderPlayer) {
                    render.layerRenderers.add(new LayerOffhandItem(render));
                    if (!BattlegearConfig.hasRender("quiver")) continue;
                    render.layerRenderers.add(new LayerQuiver(render));
                }
            }
            catch (Throwable map) {
                // empty catch block
            }
        }
        if (((IBattlePlayer)player).isBattlemode() && (offhand = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon()) != null) {
            if (offhand.getItem() instanceof IShield) {
                if (this.flashTimer == 30) {
                    player.motionY /= 2.0;
                }
                if (this.flashTimer > 0) {
                    --this.flashTimer;
                }
                if (this.mc.gameSettings.keyBindUseItem.isKeyDown() && !player.isSwingInProgress) {
                    this.blockBar -= ((IShield)offhand.getItem()).getDecayRate(offhand);
                    if (this.blockBar > 0.0f) {
                        if (!this.wasBlocking) {
                            Battlegear.packetHandler.sendPacketToServer(new BattlegearShieldBlockPacket(true, player).generatePacket());
                        }
                        this.wasBlocking = true;
                    } else {
                        if (this.wasBlocking) {
                            Battlegear.packetHandler.sendPacketToServer(new BattlegearShieldBlockPacket(false, player).generatePacket());
                        }
                        this.wasBlocking = false;
                        this.blockBar = 0.0f;
                    }
                } else {
                    if (this.wasBlocking) {
                        Battlegear.packetHandler.sendPacketToServer(new BattlegearShieldBlockPacket(false, player).generatePacket());
                    }
                    this.wasBlocking = false;
                    this.blockBar += ((IShield)offhand.getItem()).getRecoveryRate(offhand);
                    if (this.blockBar > 1.0f) {
                        this.blockBar = 1.0f;
                    }
                }
            } else if (this.mc.gameSettings.keyBindUseItem.isKeyDown() && this.mc.rightClickDelayTimer == 4 && !player.isUsingItem()) {
                this.tryCheckUseItem(offhand, player);
            }
        }
    }

    public void tryCheckUseItem(ItemStack offhand, EntityPlayer player) {
        BlockPos pos;
        MovingObjectPosition mouseOver = this.mc.objectMouseOver;
        boolean flag = true;
        if (mouseOver != null && mouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK && !player.worldObj.getBlockState(pos = mouseOver.getBlockPos()).getBlock().isAir((IBlockAccess)player.worldObj, pos)) {
            int size = offhand.stackSize;
            EnumFacing i1 = mouseOver.sideHit;
            PlayerEventChild.UseOffhandItemEvent useItemEvent = new PlayerEventChild.UseOffhandItemEvent(new PlayerInteractEvent(player, PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK, pos, i1, player.worldObj), offhand);
            if (!MinecraftForge.EVENT_BUS.post((Event)useItemEvent)) {
                BattlegearUtils.refreshAttributes(player);
                boolean result = this.onPlayerPlaceBlock(this.mc.playerController, player, useItemEvent.offhand, pos, i1, mouseOver.hitVec);
                BattlegearUtils.refreshAttributes(player);
                if (result) {
                    if (useItemEvent.swingOffhand) {
                        BattlegearUtils.sendOffSwingEvent((PlayerEvent)useItemEvent.event, useItemEvent.offhand);
                    }
                    flag = false;
                }
            }
            if (useItemEvent.offhand.stackSize == 0) {
                BattlegearUtils.setPlayerOffhandItem(player, null);
            } else if (useItemEvent.offhand.stackSize != size || this.mc.playerController.isInCreativeMode()) {
                ((IOffhandRender)this.mc.entityRenderer.itemRenderer).setEquippedProgress(0.0f);
            }
        }
        if (flag) {
            offhand = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon();
            PlayerEventChild.UseOffhandItemEvent useItemEvent = new PlayerEventChild.UseOffhandItemEvent(new PlayerInteractEvent(player, PlayerInteractEvent.Action.RIGHT_CLICK_AIR, new BlockPos(0, 0, 0), null, player.worldObj), offhand);
            if (offhand != null && !MinecraftForge.EVENT_BUS.post((Event)useItemEvent) && !this.mc.playerController.isSpectatorMode()) {
                Battlegear.packetHandler.sendPacketToServer(new OffhandPlaceBlockPacket(useItemEvent.offhand).generatePacket());
                if (useItemEvent.event.useItem != Event.Result.DENY) {
                    BattlegearUtils.refreshAttributes(player);
                    flag = BattlemodeHookContainerClass.tryUseItem(player, useItemEvent.offhand, Side.CLIENT);
                    BattlegearUtils.refreshAttributes(player);
                }
                if (flag) {
                    if (useItemEvent.swingOffhand) {
                        BattlegearUtils.sendOffSwingEvent((PlayerEvent)useItemEvent.event, useItemEvent.offhand);
                    }
                    ((IOffhandRender)this.mc.entityRenderer.itemRenderer).setEquippedProgress(0.0f);
                }
            }
        }
    }

    @SubscribeEvent
    public void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            this.partialTick = event.renderTickTime;
            if (this.mc.currentScreen instanceof GuiMainMenu) {
                Battlegear.battlegearEnabled = false;
                if (!this.renderPlayer.isEmpty()) {
                    for (RenderPlayer render : this.renderPlayer) {
                        Iterator iterator = render.layerRenderers.iterator();
                        while (iterator.hasNext()) {
                            Object object = iterator.next();
                            if (!(object instanceof LayerOffhandItem) && !(object instanceof LayerQuiver)) continue;
                            iterator.remove();
                        }
                    }
                    this.renderPlayer.clear();
                }
            }
        }
    }

    private boolean onPlayerPlaceBlock(PlayerControllerMP controller, EntityPlayer player, ItemStack offhand, BlockPos pos, EnumFacing l, Vec3 hitVec) {
        World worldObj = player.worldObj;
        if (!worldObj.getWorldBorder().contains(pos)) {
            return false;
        }
        float f = (float)hitVec.xCoord - (float)pos.getX();
        float f1 = (float)hitVec.yCoord - (float)pos.getY();
        float f2 = (float)hitVec.zCoord - (float)pos.getZ();
        boolean flag = false;
        if (!controller.isSpectatorMode()) {
            ItemBlock itemblock;
            IBlockState b;
            if (offhand.getItem().onItemUseFirst(offhand, player, worldObj, pos, l, f, f1, f2)) {
                return true;
            }
            if ((!player.isSneaking() || player.getCurrentEquippedItem() == null || player.getCurrentEquippedItem().getItem().doesSneakBypassUse(worldObj, pos, player)) && !(b = worldObj.getBlockState(pos)).getBlock().isAir((IBlockAccess)worldObj, pos) && b.getBlock().onBlockActivated(worldObj, pos, b, player, l, f, f1, f2)) {
                flag = true;
            }
            if (!flag && offhand.getItem() instanceof ItemBlock && !(itemblock = (ItemBlock)offhand.getItem()).canPlaceBlockOnSide(worldObj, pos, l, player, offhand)) {
                return false;
            }
        }
        Battlegear.packetHandler.sendPacketToServer(new OffhandPlaceBlockPacket(pos, l, offhand, f, f1, f2).generatePacket());
        if (flag || controller.isSpectatorMode()) {
            return true;
        }
        if (offhand == null) {
            return false;
        }
        if (controller.isInCreativeMode()) {
            int i1 = offhand.getMetadata();
            int j1 = offhand.stackSize;
            boolean flag1 = offhand.onItemUse(player, worldObj, pos, l, f, f1, f2);
            offhand.setItemDamage(i1);
            offhand.stackSize = j1;
            return flag1;
        }
        if (!offhand.onItemUse(player, worldObj, pos, l, f, f1, f2)) {
            return false;
        }
        if (offhand.stackSize <= 0) {
            ForgeEventFactory.onPlayerDestroyItem((EntityPlayer)player, (ItemStack)offhand);
        }
        return true;
    }

    public void tickEnd(EntityPlayer player) {
        Entity target;
        MovingObjectPosition mouseOver;
        double extendedReach;
        ItemStack offhand = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon();
        Battlegear.proxy.tryUseDynamicLight(player, offhand);
        if (offhand != null && offhand.getItem() instanceof IShield && this.mc.gameSettings.keyBindUseItem.isKeyDown() && !player.isSwingInProgress && this.blockBar > 0.0f) {
            player.motionX /= 5.0;
            player.motionZ /= 5.0;
        }
        if (player.swingProgressInt == 1 && !player.isSpectator() && (extendedReach = BattlemodeHookContainerClass.INSTANCE.maxReachDistance(player)) > (double)BattlemodeHookContainerClass.defaultReachDistance(player.capabilities.isCreativeMode) && (mouseOver = Battlegear.proxy.getMouseOver(extendedReach)) != null && mouseOver.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && (target = mouseOver.entityHit) instanceof EntityLivingBase && target != player && player.getDistanceToEntity(target) > this.mc.playerController.getBlockReachDistance() && target.hurtResistantTime != ((EntityLivingBase)target).maxHurtResistantTime) {
            player.attackTargetEntityWithCurrentItem(target);
            Battlegear.packetHandler.sendPacketToServer(new ReachTargetPacket(target).generatePacket());
        }
    }

    public static void resetFlash() {
        BattlegearClientTickHandeler.INSTANCE.flashTimer = 30;
    }

    public static int getFlashTimer() {
        return BattlegearClientTickHandeler.INSTANCE.flashTimer;
    }

    public static float getBlockTime() {
        return BattlegearClientTickHandeler.INSTANCE.blockBar;
    }

    public static void reduceBlockTime(float value) {
        BattlegearClientTickHandeler.INSTANCE.blockBar -= value;
    }

    public static float getPartialTick() {
        return BattlegearClientTickHandeler.INSTANCE.partialTick;
    }

    public static ItemStack getPreviousMainhand(EntityPlayer player) {
        return player.inventory.getStackInSlot(BattlegearClientTickHandeler.INSTANCE.previousBattlemode);
    }

    public static ItemStack getPreviousOffhand(EntityPlayer player) {
        return player.inventory.getStackInSlot(BattlegearClientTickHandeler.INSTANCE.previousBattlemode + InventoryPlayerBattle.WEAPON_SETS);
    }
}

