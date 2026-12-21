/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.client.event.RenderPlayerEvent
 *  net.minecraftforge.fml.common.eventhandler.Cancelable
 */
package mods.battlegear2.api;

import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.Cancelable;

public abstract class RenderPlayerEventChild
extends RenderPlayerEvent {
    public final PlayerElementType type;
    public final boolean isFirstPerson;
    public final ItemStack element;

    public RenderPlayerEventChild(RenderPlayerEvent parent, PlayerElementType type, boolean firstPerson, ItemStack item) {
        super(parent.entityPlayer, parent.renderer, parent.partialRenderTick, parent.x, parent.y, parent.z);
        this.type = type;
        this.isFirstPerson = firstPerson;
        this.element = item;
    }

    public static class PostRenderSheathed
    extends PostRenderPlayerElement {
        public final boolean isOnBack;
        public final int backCount;

        public PostRenderSheathed(RenderPlayerEvent parent, boolean isOnBack, int count, boolean isMainHand, ItemStack item) {
            super(parent, false, isMainHand ? PlayerElementType.ItemMainhandSheathed : PlayerElementType.ItemOffhandSheathed, item);
            this.isOnBack = isOnBack;
            this.backCount = count;
        }
    }

    @Cancelable
    public static class PreRenderSheathed
    extends PreRenderPlayerElement {
        public final boolean isOnBack;
        public final int backCount;

        public PreRenderSheathed(RenderPlayerEvent parent, boolean isOnBack, int count, boolean isMainHand, ItemStack item) {
            super(parent, false, isMainHand ? PlayerElementType.ItemMainhandSheathed : PlayerElementType.ItemOffhandSheathed, item);
            this.isOnBack = isOnBack;
            this.backCount = count;
        }
    }

    public static class PostRenderPlayerElement
    extends RenderPlayerEventChild {
        public PostRenderPlayerElement(RenderPlayerEvent parent, boolean isFirstPerson, PlayerElementType type, ItemStack item) {
            super(parent, type, isFirstPerson, item);
        }
    }

    @Cancelable
    public static class PreRenderPlayerElement
    extends RenderPlayerEventChild {
        public PreRenderPlayerElement(RenderPlayerEvent parent, boolean isFirstPerson, PlayerElementType type, ItemStack item) {
            super(parent, type, isFirstPerson, item);
        }
    }

    public static enum PlayerElementType {
        Offhand,
        ItemOffhand,
        ItemOffhandSheathed,
        ItemMainhandSheathed;

    }
}

