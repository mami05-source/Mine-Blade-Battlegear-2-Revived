/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  atomicstryker.dynamiclights.client.DynamicLights
 *  atomicstryker.dynamiclights.client.IDynamicLightSource
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  org.apache.commons.lang3.builder.HashCodeBuilder
 */
package mods.battlegear2.client.utils;

import atomicstryker.dynamiclights.client.DynamicLights;
import atomicstryker.dynamiclights.client.IDynamicLightSource;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import org.apache.commons.lang3.builder.HashCodeBuilder;

public final class DualHeldLight
implements IDynamicLightSource {
    private static DualHeldLight lightCache;
    private final EntityPlayer dual;
    private final int light;

    public DualHeldLight(EntityPlayer dual, int light) {
        this.dual = dual;
        this.light = light;
    }

    public Entity getAttachmentEntity() {
        return this.dual;
    }

    public int getLightLevel() {
        return this.light;
    }

    public boolean equals(Object object) {
        if (object == null) {
            return false;
        }
        if (object == this) {
            return true;
        }
        if (object instanceof IDynamicLightSource) {
            return ((IDynamicLightSource)object).getLightLevel() == this.light && ((IDynamicLightSource)object).getAttachmentEntity().getEntityId() == this.dual.getEntityId();
        }
        return false;
    }

    public int hashCode() {
        return new HashCodeBuilder().append(this.getAttachmentEntity().getEntityId()).append(this.light).toHashCode();
    }

    public static void refresh(EntityPlayer player, int newLight, int oldLight) {
        if (lightCache != null) {
            DynamicLights.removeLightSource((IDynamicLightSource)lightCache);
            lightCache = null;
        }
        if (newLight > 0) {
            lightCache = new DualHeldLight(player, newLight);
            DynamicLights.addLightSource((IDynamicLightSource)lightCache);
        }
    }
}

