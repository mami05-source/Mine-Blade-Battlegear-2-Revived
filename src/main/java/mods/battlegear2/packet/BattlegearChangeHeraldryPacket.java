/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.api.heraldry.IHeraldryItem;
import mods.battlegear2.packet.AbstractMBPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public final class BattlegearChangeHeraldryPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|Heraldry";
    private byte[] data;

    public BattlegearChangeHeraldryPacket() {
    }

    public BattlegearChangeHeraldryPacket(byte[] dat) {
        this.data = dat;
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        out.writeInt(this.data.length);
        out.writeBytes(this.data);
    }

    @Override
    public void process(ByteBuf in, EntityPlayer player) {
        ItemStack targetEquip;
        try {
            this.data = new byte[in.readInt()];
            in.readBytes(this.data);
        }
        catch (Exception e) {
            e.printStackTrace();
            return;
        }
        if (player != null && (targetEquip = player.getCurrentEquippedItem()) != null && targetEquip.getItem() instanceof IHeraldryItem) {
            ((IHeraldryItem)targetEquip.getItem()).setHeraldry(targetEquip, this.data);
        }
    }
}

