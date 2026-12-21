/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.netty.buffer.ByteBuf
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.DamageSource
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.eventhandler.Event
 *  net.minecraftforge.fml.common.network.ByteBufUtils
 */
package mods.battlegear2.packet;

import io.netty.buffer.ByteBuf;
import mods.battlegear2.Battlegear;
import mods.battlegear2.api.EnchantmentHelper;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.api.quiver.SwapArrowEvent;
import mods.battlegear2.api.shield.IShield;
import mods.battlegear2.enchantments.BaseEnchantment;
import mods.battlegear2.packet.AbstractMBPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.eventhandler.Event;
import net.minecraftforge.fml.common.network.ByteBufUtils;

public final class SpecialActionPacket
extends AbstractMBPacket {
    public static final String packetName = "MB2|Special";
    private EntityPlayer player;
    private Entity entityHit;

    @Override
    public void process(ByteBuf inputStream, EntityPlayer player) {
        try {
            this.player = player.worldObj.getPlayerEntityByName(ByteBufUtils.readUTF8String((ByteBuf)inputStream));
            this.entityHit = inputStream.readBoolean() ? player.worldObj.getPlayerEntityByName(ByteBufUtils.readUTF8String((ByteBuf)inputStream)) : player.worldObj.getEntityByID(inputStream.readInt());
        }
        catch (Exception e) {
            e.printStackTrace();
            return;
        }
        if (this.player != null) {
            if (this.entityHit instanceof EntityLivingBase) {
                ItemStack offhand = ((InventoryPlayerBattle)this.player.inventory).getCurrentOffhandWeapon();
                if (offhand != null && offhand.getItem() instanceof IShield) {
                    float dam;
                    if (this.entityHit.canBePushed()) {
                        double d0 = this.entityHit.posX - this.player.posX;
                        double d1 = this.entityHit.posZ - this.player.posZ;
                        while (d0 * d0 + d1 * d1 < 1.0E-4) {
                            d0 = (Math.random() - Math.random()) * 0.01;
                            d1 = (Math.random() - Math.random()) * 0.01;
                        }
                        double pow = (double)EnchantmentHelper.getEnchantmentLevel(BaseEnchantment.bashPower, offhand) * 0.1;
                        ((EntityLivingBase)this.entityHit).knockBack((Entity)this.player, 0.0f, -d0 * (1.0 + pow), -d1 * (1.0 + pow));
                    }
                    if (this.entityHit.getDistanceToEntity((Entity)this.player) < 2.0f && (dam = (float)EnchantmentHelper.getEnchantmentLevel(BaseEnchantment.bashDamage, offhand) * 2.0f) > 0.0f) {
                        this.entityHit.attackEntityFrom(DamageSource.causeThornsDamage((Entity)this.player), dam);
                        this.entityHit.playSound("damage.thorns", 0.5f, 1.0f);
                    }
                    if (!this.player.worldObj.isRemote && this.entityHit instanceof EntityPlayerMP) {
                        Battlegear.packetHandler.sendPacketToPlayer(this.generatePacket(), (EntityPlayerMP)this.entityHit);
                    }
                }
            } else {
                SwapArrowEvent swapEvent;
                ItemStack quiver = QuiverArrowRegistry.getArrowContainer(this.player);
                if (quiver != null && !MinecraftForge.EVENT_BUS.post((Event)(swapEvent = new SwapArrowEvent(this.player, quiver))) && swapEvent.slotStep != 0) {
                    ((IArrowContainer2)quiver.getItem()).setSelectedSlot(quiver, swapEvent.getNextSlot());
                    if (this.player instanceof EntityPlayerMP) {
                        Battlegear.packetHandler.sendPacketToPlayer(this.generatePacket(), (EntityPlayerMP)this.player);
                    }
                }
            }
        }
    }

    public SpecialActionPacket(EntityPlayer player, Entity entityHit) {
        this.player = player;
        this.entityHit = entityHit;
    }

    public SpecialActionPacket() {
    }

    @Override
    public String getChannel() {
        return packetName;
    }

    @Override
    public void write(ByteBuf out) {
        boolean isPlayer = this.entityHit instanceof EntityPlayer;
        ByteBufUtils.writeUTF8String((ByteBuf)out, (String)this.player.getName());
        out.writeBoolean(isPlayer);
        if (isPlayer) {
            ByteBufUtils.writeUTF8String((ByteBuf)out, (String)this.entityHit.getName());
        } else {
            out.writeInt(this.entityHit != null ? this.entityHit.getEntityId() : -1);
        }
    }
}

