/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  io.netty.buffer.Unpooled
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.network.PacketBuffer
 *  net.minecraftforge.fml.common.network.internal.FMLProxyPacket
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;

public abstract class AbstractMBPacket {
    public final FMLProxyPacket generatePacket() {
        PacketBuffer buf = new PacketBuffer(Unpooled.buffer());
        this.write((ByteBuf)buf);
        return new FMLProxyPacket(buf, this.getChannel());
    }

    public abstract String getChannel();

    public abstract void write(ByteBuf var1);

    public abstract void process(ByteBuf var1, EntityPlayer var2);
}

