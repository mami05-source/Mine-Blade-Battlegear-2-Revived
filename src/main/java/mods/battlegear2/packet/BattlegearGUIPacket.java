/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.Battlegear;
import mods.battlegear2.packet.AbstractMBPacket;
import net.minecraft.entity.player.EntityPlayer;

public final class BattlegearGUIPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|GUI";
    private int equipid = -1;

    public BattlegearGUIPacket(int equipid) {
        this.equipid = equipid;
    }

    public BattlegearGUIPacket() {
    }

    @Override
    public void process(ByteBuf in, EntityPlayer player) {
        this.equipid = in.readInt();
        if (this.equipid != -1) {
            player.openGui((Object)Battlegear.INSTANCE, this.equipid, player.worldObj, 0, 0, 0);
        }
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        out.writeInt(this.equipid);
    }
}

