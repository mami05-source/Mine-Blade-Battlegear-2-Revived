/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.network.Packet
 *  net.minecraft.world.WorldServer
 *  net.minecraftforge.fml.common.network.ByteBufUtils
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.packet.AbstractMBPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public final class BattlegearShieldBlockPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|Block";
    private boolean block;
    private String username;

    public BattlegearShieldBlockPacket(boolean block, EntityPlayer user) {
        this.block = block;
        this.username = user.getName();
    }

    public BattlegearShieldBlockPacket() {
    }

    @Override
    public void process(ByteBuf in, EntityPlayer player) {
        EntityPlayer entity;
        try {
            this.block = in.readBoolean();
            this.username = ByteBufUtils.readUTF8String((ByteBuf)in);
        }
        catch (Exception e) {
            e.printStackTrace();
            return;
        }
        if (this.username != null && (entity = player.worldObj.getPlayerEntityByName(this.username)) != null) {
            if (entity.worldObj instanceof WorldServer) {
                ((WorldServer)entity.worldObj).getEntityTracker().func_151248_b((Entity)entity, (Packet)this.generatePacket());
            }
            ((IBattlePlayer)entity).setBlockingWithShield(this.block);
        }
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        out.writeBoolean(this.block);
        ByteBufUtils.writeUTF8String((ByteBuf)out, (String)this.username);
    }
}

