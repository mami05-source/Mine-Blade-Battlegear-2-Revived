/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.server.MinecraftServer
 *  net.minecraft.util.MovingObjectPosition
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.fml.common.FMLCommonHandler
 */
package mods.battlegear2;

import java.util.HashMap;
import mods.battlegear2.BattlegearTickHandeler;
import mods.battlegear2.BattlemodeHookContainerClass;
import mods.battlegear2.BowHookContainerClass2;
import mods.battlegear2.MobHookContainerClass;
import mods.battlegear2.WeaponHookContainerClass;
import mods.battlegear2.utils.EnumBGAnimations;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.MovingObjectPosition;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class CommonProxy {
    private HashMap<Integer, Long> timers;

    public void registerHandlers() {
        this.timers = new HashMap();
        FMLCommonHandler.instance().bus().register((Object)BattlegearTickHandeler.INSTANCE);
        MinecraftForge.EVENT_BUS.register((Object)BattlemodeHookContainerClass.INSTANCE);
        MinecraftForge.EVENT_BUS.register((Object)WeaponHookContainerClass.INSTANCE);
        MinecraftForge.EVENT_BUS.register((Object)BowHookContainerClass2.INSTANCE);
        MinecraftForge.EVENT_BUS.register((Object)MobHookContainerClass.INSTANCE);
    }

    public void sendAnimationPacket(EnumBGAnimations animation, EntityPlayer entityPlayer) {
    }

    public MovingObjectPosition getMouseOver(double v) {
        return null;
    }

    public void registerItemRenderers() {
    }

    public void startFlash(EntityPlayer player, float damage) {
    }

    public void doSpecialAction(EntityPlayer entityPlayer, ItemStack item) {
    }

    public boolean handleAttack(EntityPlayer entityPlayer) {
        long prev;
        int id = entityPlayer.getEntityId();
        long time = System.currentTimeMillis();
        if (this.timers.containsKey(id) && time - (prev = this.timers.get(id).longValue()) < 500L) {
            return true;
        }
        this.timers.put(id, time);
        return false;
    }

    public void tryUseTConstruct() {
    }

    public void tryUseDynamicLight(EntityPlayer player, ItemStack stack) {
    }

    public EntityPlayer getClientPlayer() {
        return null;
    }

    public void scheduleTask(Runnable runnable) {
        MinecraftServer.getServer().addScheduledTask(runnable);
    }
}

