/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.network.Packet
 *  net.minecraft.network.play.server.S02PacketChat
 *  net.minecraft.network.play.server.S23PacketBlockChange
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.ChatComponentTranslation
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.EnumFacing
 *  net.minecraft.util.IChatComponent
 *  net.minecraft.world.World
 *  net.minecraft.world.WorldSettings$GameType
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.ForgeEventFactory
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent
 *  net.minecraftforge.event.entity.player.PlayerInteractEvent$Action
 *  net.minecraftforge.fml.common.FMLCommonHandler
 *  net.minecraftforge.fml.common.eventhandler.Event
 *  net.minecraftforge.fml.common.eventhandler.Event$Result
 *  net.minecraftforge.fml.common.network.ByteBufUtils
 *  net.minecraftforge.fml.relauncher.Side
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.Battlegear;
import mods.battlegear2.BattlemodeHookContainerClass;
import mods.battlegear2.BukkitWrapper;
import mods.battlegear2.api.PlayerEventChild;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.packet.AbstractMBPacket;
import mods.battlegear2.packet.BattlegearSyncItemPacket;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S02PacketChat;
import net.minecraft.network.play.server.S23PacketBlockChange;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockPos;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.relauncher.Side;

public final class OffhandPlaceBlockPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|Place";
    private int xPosition;
    private int yPosition;
    private int zPosition;
    private int direction;
    private ItemStack itemStack;
    private float xOffset;
    private float yOffset;
    private float zOffset;

    public OffhandPlaceBlockPacket() {
    }

    public OffhandPlaceBlockPacket(ItemStack itemStack) {
        this(-1, -1, -1, 255, itemStack, 0.0f, 0.0f, 0.0f);
    }

    public OffhandPlaceBlockPacket(BlockPos pos, EnumFacing face, ItemStack par5ItemStack, float par6, float par7, float par8) {
        this(pos.getX(), pos.getY(), pos.getZ(), face.getIndex(), par5ItemStack, par6, par7, par8);
    }

    private OffhandPlaceBlockPacket(int par1, int par2, int par3, int par4, ItemStack par5ItemStack, float par6, float par7, float par8) {
        this.xPosition = par1;
        this.yPosition = par2;
        this.zPosition = par3;
        this.direction = par4;
        this.itemStack = ItemStack.copyItemStack((ItemStack)par5ItemStack);
        this.xOffset = par6;
        this.yOffset = par7;
        this.zOffset = par8;
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        out.writeInt(this.xPosition);
        out.writeByte(this.yPosition);
        out.writeInt(this.zPosition);
        out.writeByte(this.direction);
        ByteBufUtils.writeItemStack((ByteBuf)out, (ItemStack)this.itemStack);
        out.writeByte((int)(this.xOffset * 16.0f));
        out.writeByte((int)(this.yOffset * 16.0f));
        out.writeByte((int)(this.zOffset * 16.0f));
    }

    @Override
    public void process(ByteBuf in, EntityPlayer player) {
        try {
            this.xPosition = in.readInt();
            this.yPosition = in.readUnsignedByte();
            this.zPosition = in.readInt();
            this.direction = in.readUnsignedByte();
            this.itemStack = ByteBufUtils.readItemStack((ByteBuf)in);
            this.xOffset = (float)in.readUnsignedByte() / 16.0f;
            this.yOffset = (float)in.readUnsignedByte() / 16.0f;
            this.zOffset = (float)in.readUnsignedByte() / 16.0f;
        }
        catch (Exception io) {
            return;
        }
        if (player == null || !(player instanceof EntityPlayerMP) || !BattlegearUtils.isPlayerInBattlemode(player)) {
            return;
        }
        ItemStack offhandWeapon = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon();
        boolean placeResult = true;
        BlockPos pos = new BlockPos(this.xPosition, this.yPosition, this.zPosition);
        EnumFacing l = EnumFacing.getFront((int)this.direction);
        ((EntityPlayerMP)player).markPlayerActive();
        if (this.direction == 255) {
            if (offhandWeapon == null) {
                return;
            }
            PlayerInteractEvent event = new PlayerInteractEvent(player, PlayerInteractEvent.Action.RIGHT_CLICK_AIR, new BlockPos(0, 0, 0), null, player.getEntityWorld());
            BukkitWrapper.callBukkitInteractEvent(event, offhandWeapon);
            MinecraftForge.EVENT_BUS.post((Event)new PlayerEventChild.UseOffhandItemEvent(event, offhandWeapon));
            if (event.useItem != Event.Result.DENY && ((EntityPlayerMP)player).theItemInWorldManager.getGameType() != WorldSettings.GameType.SPECTATOR) {
                BattlegearUtils.refreshAttributes(player);
                BattlemodeHookContainerClass.tryUseItem(player, offhandWeapon, Side.SERVER);
                BattlegearUtils.refreshAttributes(player);
            }
        } else {
            MinecraftServer mcServer = FMLCommonHandler.instance().getMinecraftServerInstance();
            if (this.yPosition >= mcServer.getBuildLimit() - 1 && (l == EnumFacing.UP || this.yPosition >= mcServer.getBuildLimit())) {
                ChatComponentTranslation chat = new ChatComponentTranslation("build.tooHigh", new Object[]{mcServer.getBuildLimit()});
                chat.getChatStyle().setColor(EnumChatFormatting.RED);
                ((EntityPlayerMP)player).playerNetServerHandler.sendPacket((Packet)new S02PacketChat((IChatComponent)chat));
            } else {
                double dist = ((EntityPlayerMP)player).theItemInWorldManager.getBlockReachDistance() + 1.0;
                dist *= dist;
                if (((EntityPlayerMP)player).playerNetServerHandler.hasMoved && player.getDistanceSq((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5) < dist && !mcServer.isBlockProtected(player.getEntityWorld(), pos, player) && player.getEntityWorld().getWorldBorder().contains(pos)) {
                    placeResult = this.activateBlockOrUseItem((EntityPlayerMP)player, offhandWeapon, pos, l, this.xOffset, this.yOffset, this.zOffset);
                }
            }
            ((EntityPlayerMP)player).playerNetServerHandler.sendPacket((Packet)new S23PacketBlockChange(player.getEntityWorld(), pos));
            ((EntityPlayerMP)player).playerNetServerHandler.sendPacket((Packet)new S23PacketBlockChange(player.getEntityWorld(), pos.offset(l)));
        }
        offhandWeapon = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon();
        if (offhandWeapon != null && offhandWeapon.stackSize <= 0) {
            BattlegearUtils.setPlayerOffhandItem(player, null);
            offhandWeapon = null;
        }
        if (offhandWeapon == null || offhandWeapon.getMaxItemUseDuration() == 0) {
            ((EntityPlayerMP)player).isChangingQuantityOnly = true;
            BattlegearUtils.setPlayerOffhandItem(player, ItemStack.copyItemStack((ItemStack)((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon()));
            player.openContainer.detectAndSendChanges();
            ((EntityPlayerMP)player).isChangingQuantityOnly = false;
            if (!ItemStack.areItemStacksEqual((ItemStack)((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon(), (ItemStack)this.itemStack) || !placeResult) {
                Battlegear.packetHandler.sendPacketToPlayer(new BattlegearSyncItemPacket(player).generatePacket(), (EntityPlayerMP)player);
            }
        }
    }

    public boolean activateBlockOrUseItem(EntityPlayerMP playerMP, ItemStack itemStack, BlockPos pos, EnumFacing side, float xOffset, float yOffset, float zOffset) {
        boolean useBlock;
        World theWorld = playerMP.getEntityWorld();
        if (playerMP.theItemInWorldManager.getGameType() == WorldSettings.GameType.SPECTATOR) {
            return playerMP.theItemInWorldManager.activateBlockOrUseItem((EntityPlayer)playerMP, theWorld, itemStack, pos, side, xOffset, yOffset, zOffset);
        }
        PlayerInteractEvent event = new PlayerInteractEvent((EntityPlayer)playerMP, PlayerInteractEvent.Action.RIGHT_CLICK_BLOCK, pos, side, theWorld);
        BukkitWrapper.callBukkitInteractEvent(event, itemStack);
        MinecraftForge.EVENT_BUS.post((Event)new PlayerEventChild.UseOffhandItemEvent(event, itemStack));
        if (event.isCanceled()) {
            playerMP.playerNetServerHandler.sendPacket((Packet)new S23PacketBlockChange(theWorld, pos));
            return false;
        }
        BattlegearUtils.refreshAttributes((EntityPlayer)playerMP);
        if (itemStack != null && itemStack.getItem().onItemUseFirst(itemStack, (EntityPlayer)playerMP, theWorld, pos, side, xOffset, yOffset, zOffset)) {
            if (itemStack.stackSize <= 0) {
                ForgeEventFactory.onPlayerDestroyItem((EntityPlayer)playerMP, (ItemStack)itemStack);
            }
            BattlegearUtils.refreshAttributes((EntityPlayer)playerMP);
            return true;
        }
        boolean bl = useBlock = !playerMP.isSneaking() || playerMP.getHeldItem() == null;
        if (!useBlock) {
            useBlock = playerMP.getHeldItem().getItem().doesSneakBypassUse(theWorld, pos, (EntityPlayer)playerMP);
        }
        boolean result = false;
        if (useBlock) {
            if (event.useBlock != Event.Result.DENY) {
                IBlockState state = theWorld.getBlockState(pos);
                result = state.getBlock().onBlockActivated(theWorld, pos, state, (EntityPlayer)playerMP, side, xOffset, yOffset, zOffset);
            } else {
                playerMP.playerNetServerHandler.sendPacket((Packet)new S23PacketBlockChange(theWorld, pos));
                boolean bl2 = result = event.useItem != Event.Result.ALLOW;
            }
        }
        if (itemStack != null && !result && event.useItem != Event.Result.DENY) {
            int meta = itemStack.getMetadata();
            int size = itemStack.stackSize;
            result = itemStack.onItemUse((EntityPlayer)playerMP, theWorld, pos, side, xOffset, yOffset, zOffset);
            if (playerMP.theItemInWorldManager.isCreative()) {
                itemStack.setItemDamage(meta);
                itemStack.stackSize = size;
            }
            if (itemStack.stackSize <= 0) {
                ForgeEventFactory.onPlayerDestroyItem((EntityPlayer)playerMP, (ItemStack)itemStack);
            }
        }
        BattlegearUtils.refreshAttributes((EntityPlayer)playerMP);
        return result;
    }
}

