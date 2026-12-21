/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.network.NetHandlerPlayServer
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.network.FMLEventChannel
 *  net.minecraftforge.fml.common.network.FMLNetworkEvent$ClientCustomPacketEvent
 *  net.minecraftforge.fml.common.network.FMLNetworkEvent$ServerCustomPacketEvent
 *  net.minecraftforge.fml.common.network.NetworkRegistry
 *  net.minecraftforge.fml.common.network.NetworkRegistry$TargetPoint
 *  net.minecraftforge.fml.common.network.internal.FMLProxyPacket
 *  net.minecraftforge.fml.relauncher.Side
 */
package mods.battlegear2.packet;

import java.util.Hashtable;
import java.util.Map;
import mods.battlegear2.Battlegear;
import mods.battlegear2.packet.AbstractMBPacket;
import mods.battlegear2.packet.BattlegearAnimationPacket;
import mods.battlegear2.packet.BattlegearBannerPacket;
import mods.battlegear2.packet.BattlegearChangeHeraldryPacket;
import mods.battlegear2.packet.BattlegearGUIPacket;
import mods.battlegear2.packet.BattlegearShieldBlockPacket;
import mods.battlegear2.packet.BattlegearShieldFlashPacket;
import mods.battlegear2.packet.BattlegearSyncItemPacket;
import mods.battlegear2.packet.LoginPacket;
import mods.battlegear2.packet.OffhandPlaceBlockPacket;
import mods.battlegear2.packet.PickBlockPacket;
import mods.battlegear2.packet.ReachTargetPacket;
import mods.battlegear2.packet.SpecialActionPacket;
import mods.battlegear2.packet.WieldSetPacket;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.FMLEventChannel;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.internal.FMLProxyPacket;
import net.minecraftforge.fml.relauncher.Side;

public final class BattlegearPacketHandeler {
    private final Map<String, AbstractMBPacket> map = new Hashtable<String, AbstractMBPacket>();
    private final Map<String, FMLEventChannel> channels = new Hashtable<String, FMLEventChannel>();

    public BattlegearPacketHandeler() {
        this.map.put("MB2|SyncItem", new BattlegearSyncItemPacket());
        this.map.put("MB2|Animation", new BattlegearAnimationPacket());
        this.map.put("MB2|Banner", new BattlegearBannerPacket());
        this.map.put("MB2|Heraldry", new BattlegearChangeHeraldryPacket());
        this.map.put("MB2|GUI", new BattlegearGUIPacket());
        this.map.put("MB2|Block", new BattlegearShieldBlockPacket());
        this.map.put("MB2|ShieldFlash", new BattlegearShieldFlashPacket());
        this.map.put("MB2|Special", new SpecialActionPacket());
        this.map.put("MB|Login", new LoginPacket());
        this.map.put("MB2|Place", new OffhandPlaceBlockPacket());
        this.map.put("MB2|CreaPick", new PickBlockPacket());
        this.map.put("MB2|WieldSet", new WieldSetPacket());
        this.map.put("MB2|Reach", new ReachTargetPacket());
    }

    public void register() {
        for (String channel : this.map.keySet()) {
            FMLEventChannel eventChannel = NetworkRegistry.INSTANCE.newEventDrivenChannel(channel);
            eventChannel.register((Object)this);
            this.channels.put(channel, eventChannel);
        }
    }

    @SubscribeEvent
    public void onServerPacket(final FMLNetworkEvent.ServerCustomPacketEvent event) {
        final AbstractMBPacket packet = this.map.get(event.packet.channel());
        if (packet != null) {
            Battlegear.proxy.scheduleTask(new Runnable(){

                @Override
                public void run() {
                    packet.process(event.packet.payload(), (EntityPlayer)((NetHandlerPlayServer)event.handler).playerEntity);
                }
            });
        }
    }

    @SubscribeEvent
    public void onClientPacket(final FMLNetworkEvent.ClientCustomPacketEvent event) {
        final AbstractMBPacket packet = this.map.get(event.packet.channel());
        if (packet != null) {
            Battlegear.proxy.scheduleTask(new Runnable(){

                @Override
                public void run() {
                    packet.process(event.packet.payload(), Battlegear.proxy.getClientPlayer());
                }
            });
        }
    }

    public void sendPacketToPlayer(FMLProxyPacket packet, EntityPlayerMP player) {
        this.channels.get(packet.channel()).sendTo(packet, player);
    }

    public void sendPacketToServer(FMLProxyPacket packet) {
        packet.setTarget(Side.SERVER);
        this.channels.get(packet.channel()).sendToServer(packet);
    }

    public void sendPacketAround(Entity entity, double range, FMLProxyPacket packet) {
        this.channels.get(packet.channel()).sendToAllAround(packet, new NetworkRegistry.TargetPoint(entity.dimension, entity.posX, entity.posY, entity.posZ, range));
    }

    public void sendPacketToAll(FMLProxyPacket packet) {
        this.channels.get(packet.channel()).sendToAll(packet);
    }
}

