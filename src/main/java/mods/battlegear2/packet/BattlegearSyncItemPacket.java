/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.common.network.ByteBufUtils
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.packet.AbstractMBPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public final class BattlegearSyncItemPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|SyncItem";
    private String user;
    private InventoryPlayer inventory;
    private EntityPlayer player;

    public BattlegearSyncItemPacket(EntityPlayer player) {
        this(player.getName(), player.inventory, player);
    }

    private BattlegearSyncItemPacket(String user, InventoryPlayer inventory, EntityPlayer player) {
        this.user = user;
        this.inventory = inventory;
        this.player = player;
    }

    public BattlegearSyncItemPacket() {
    }

    @Override
    public void process(ByteBuf inputStream, EntityPlayer player) {
        this.user = ByteBufUtils.readUTF8String((ByteBuf)inputStream);
        this.player = player.worldObj.getPlayerEntityByName(this.user);
        if (this.player != null) {
            int current = inputStream.readInt();
            if (InventoryPlayerBattle.isValidSwitch(current)) {
                this.player.inventory.currentItem = current;
            }
            if (player.worldObj.isRemote) {
                int previous;
                int length;
                ItemStack temp = ByteBufUtils.readItemStack((ByteBuf)inputStream);
                if (!ItemStack.areItemStacksEqual((ItemStack)this.player.getCurrentEquippedItem(), (ItemStack)temp)) {
                    BattlegearUtils.setPlayerCurrentItem(this.player, temp);
                }
                if ((length = inputStream.readInt()) != (previous = ((InventoryPlayerBattle)this.player.inventory).extraItems.length)) {
                    if (previous > length) {
                        previous = length;
                    }
                    ItemStack[] change = new ItemStack[length];
                    System.arraycopy(((InventoryPlayerBattle)this.player.inventory).extraItems, 0, change, 0, previous);
                    ((InventoryPlayerBattle)this.player.inventory).extraItems = change;
                    ((InventoryPlayerBattle)this.player.inventory).resizeExtra();
                }
                for (int i = 0; i < length; ++i) {
                    ItemStack stack = ByteBufUtils.readItemStack((ByteBuf)inputStream);
                    if (ItemStack.areItemStacksEqual((ItemStack)this.player.inventory.getStackInSlot(InventoryPlayerBattle.OFFSET + i), (ItemStack)stack)) continue;
                    ((InventoryPlayerBattle)this.player.inventory).setInventorySlotContents(InventoryPlayerBattle.OFFSET + i, stack, false);
                }
            } else if (BattlegearUtils.isPlayerInBattlemode(this.player)) {
                ItemStack inUse = ByteBufUtils.readItemStack((ByteBuf)inputStream);
                int time = inputStream.readInt();
                if (inUse != null && time > 0) {
                    this.player.setItemInUse(inUse, time);
                }
            }
            ((IBattlePlayer)this.player).setSpecialActionTimer(0);
        }
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        ByteBufUtils.writeUTF8String((ByteBuf)out, (String)this.user);
        out.writeInt(this.inventory.currentItem);
        if (!this.player.worldObj.isRemote) {
            ByteBufUtils.writeItemStack((ByteBuf)out, (ItemStack)this.inventory.getCurrentItem());
            int max = ((InventoryPlayerBattle)this.player.inventory).extraItems.length;
            out.writeInt(max);
            for (int i = 0; i < max; ++i) {
                ByteBufUtils.writeItemStack((ByteBuf)out, (ItemStack)this.inventory.getStackInSlot(i + InventoryPlayerBattle.OFFSET));
            }
        } else if (BattlegearUtils.isPlayerInBattlemode(this.player)) {
            ByteBufUtils.writeItemStack((ByteBuf)out, (ItemStack)this.player.getItemInUse());
            out.writeInt(this.player.getItemInUseCount());
        }
    }
}

