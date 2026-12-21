/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.common.network.ByteBufUtils
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.Battlegear;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.packet.AbstractMBPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public final class PickBlockPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|CreaPick";
    private ItemStack stack;
    private int slot;

    public PickBlockPacket() {
    }

    public PickBlockPacket(ItemStack stack, int slot) {
        this.stack = stack;
        this.slot = slot;
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        out.writeInt(this.slot);
        ByteBufUtils.writeItemStack((ByteBuf)out, (ItemStack)this.stack);
    }

    @Override
    public void process(ByteBuf inputStream, EntityPlayer player) {
        if (player != null && !((IBattlePlayer)player).isBattlemode()) {
            try {
                this.slot = inputStream.readInt();
                this.stack = ByteBufUtils.readItemStack((ByteBuf)inputStream);
            }
            catch (Exception e) {
                e.printStackTrace();
                return;
            }
            if (InventoryPlayerBattle.isValidSwitch(this.slot)) {
                player.inventory.currentItem = this.slot;
                if (player.capabilities.isCreativeMode && !ItemStack.areItemStacksEqual((ItemStack)this.stack, (ItemStack)player.getCurrentEquippedItem())) {
                    BattlegearUtils.setPlayerCurrentItem(player, this.stack);
                }
                if (player instanceof EntityPlayerMP) {
                    Battlegear.packetHandler.sendPacketToPlayer(this.generatePacket(), (EntityPlayerMP)player);
                }
            }
        }
    }
}

