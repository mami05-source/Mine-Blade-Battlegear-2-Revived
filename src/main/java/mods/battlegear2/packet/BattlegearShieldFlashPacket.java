/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraftforge.fml.common.network.ByteBufUtils
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.Battlegear;
import mods.battlegear2.packet.AbstractMBPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public final class BattlegearShieldFlashPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|ShieldFlash";
    private String username;
    private float damage;

    public BattlegearShieldFlashPacket(EntityPlayer player, float damage) {
        this.username = player.getName();
        this.damage = damage;
    }

    public BattlegearShieldFlashPacket() {
    }

    @Override
    public void process(ByteBuf in, EntityPlayer player) {
        try {
            this.username = ByteBufUtils.readUTF8String((ByteBuf)in);
            this.damage = in.readFloat();
        }
        catch (Exception e) {
            e.printStackTrace();
            return;
        }
        EntityPlayer targetPlayer = player.worldObj.getPlayerEntityByName(this.username);
        if (targetPlayer != null) {
            Battlegear.proxy.startFlash(targetPlayer, this.damage);
        }
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        ByteBufUtils.writeUTF8String((ByteBuf)out, (String)this.username);
        out.writeFloat(this.damage);
    }
}

