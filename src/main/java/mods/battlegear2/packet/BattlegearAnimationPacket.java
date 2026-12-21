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
import mods.battlegear2.utils.EnumBGAnimations;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.Packet;
import net.minecraft.world.WorldServer;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public final class BattlegearAnimationPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|Animation";
    private EnumBGAnimations animation;
    private String username;

    public BattlegearAnimationPacket(EnumBGAnimations animation, EntityPlayer user) {
        this.animation = animation;
        this.username = user.getName();
    }

    public BattlegearAnimationPacket() {
    }

    @Override
    public void process(ByteBuf in, EntityPlayer player) {
        EntityPlayer entity;
        try {
            this.animation = EnumBGAnimations.values()[in.readInt()];
            this.username = ByteBufUtils.readUTF8String((ByteBuf)in);
        }
        catch (Exception e) {
            e.printStackTrace();
            return;
        }
        if (this.username != null && this.animation != null && (entity = player.worldObj.getPlayerEntityByName(this.username)) != null) {
            if (entity.worldObj instanceof WorldServer) {
                ((WorldServer)entity.worldObj).getEntityTracker().sendToAllTrackingEntity((Entity)entity, (Packet)this.generatePacket());
            }
            this.animation.processAnimation((IBattlePlayer)entity);
        }
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        out.writeInt(this.animation.ordinal());
        ByteBufUtils.writeUTF8String((ByteBuf)out, (String)this.username);
    }
}

