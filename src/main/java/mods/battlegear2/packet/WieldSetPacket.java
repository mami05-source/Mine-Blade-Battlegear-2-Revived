/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.common.network.ByteBufUtils
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.api.weapons.WeaponRegistry;
import mods.battlegear2.packet.AbstractMBPacket;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public class WieldSetPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|WieldSet";
    private ItemStack stack;
    private String type;

    public WieldSetPacket() {
    }

    public WieldSetPacket(ItemStack itemStack, String text) {
        this.stack = itemStack;
        this.type = text;
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        ByteBufUtils.writeUTF8String((ByteBuf)out, (String)this.type);
        ByteBufUtils.writeItemStack((ByteBuf)out, (ItemStack)this.stack);
    }

    @Override
    public void process(ByteBuf in, EntityPlayer player) {
        this.type = ByteBufUtils.readUTF8String((ByteBuf)in);
        this.stack = ByteBufUtils.readItemStack((ByteBuf)in);
        if (this.stack != null && player.worldObj.isRemote) {
            WeaponRegistry.Wield.valueOf(this.type).setUsable(this.stack);
        }
    }
}

