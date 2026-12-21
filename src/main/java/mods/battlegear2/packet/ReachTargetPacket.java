/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.BattlemodeHookContainerClass;
import mods.battlegear2.packet.AbstractMBPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public class ReachTargetPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|Reach";
    private int id;

    public ReachTargetPacket() {
    }

    public ReachTargetPacket(Entity entity) {
        this.id = entity.getEntityId();
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        out.writeInt(this.id);
    }

    @Override
    public void process(ByteBuf in, EntityPlayer player) {
        if (player.worldObj.isRemote || player.isSpectator()) {
            return;
        }
        Entity entity = player.worldObj.getEntityByID(in.readInt());
        if (entity instanceof EntityLivingBase && entity != player && player.getDistanceToEntity(entity) > BattlemodeHookContainerClass.defaultReachDistance(player.capabilities.isCreativeMode) && entity.hurtResistantTime != ((EntityLivingBase)entity).maxHurtResistantTime) {
            player.attackTargetEntityWithCurrentItem(entity);
        }
    }
}

