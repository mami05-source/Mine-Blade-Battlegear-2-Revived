/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.client.event.RenderGameOverlayEvent
 *  net.minecraftforge.fml.common.eventhandler.Cancelable
 */
package mods.battlegear2.api;

import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.Cancelable;

public abstract class RenderItemBarEvent
extends RenderGameOverlayEvent {
    public int xOffset = 0;
    public int yOffset = 0;

    public RenderItemBarEvent(RenderGameOverlayEvent parent) {
        super(parent.partialTicks, parent.resolution);
    }

    @Cancelable
    public static class BattleSlots
    extends RenderItemBarEvent {
        public final boolean isMainHand;

        public BattleSlots(RenderGameOverlayEvent parent, boolean isMainHand) {
            super(parent);
            this.isMainHand = isMainHand;
        }
    }

    @Cancelable
    public static class QuiverSlots
    extends RenderItemBarEvent {
        public final ItemStack mainhand;
        public final ItemStack quiver;

        public QuiverSlots(RenderGameOverlayEvent parent, ItemStack mainhand, ItemStack item) {
            super(parent);
            this.mainhand = mainhand;
            this.quiver = item;
        }
    }

    @Cancelable
    public static class ShieldBar
    extends RenderItemBarEvent {
        public final ItemStack shield;

        public ShieldBar(RenderGameOverlayEvent parent, ItemStack item) {
            super(parent);
            this.shield = item;
        }
    }
}

