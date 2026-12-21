/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.event.entity.player.PlayerEvent
 *  net.minecraftforge.fml.common.eventhandler.Cancelable
 */
package mods.battlegear2.api.quiver;

import mods.battlegear2.api.quiver.IArrowContainer2;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.Cancelable;

@Cancelable
public class SwapArrowEvent
extends PlayerEvent {
    public final ItemStack quiverStack;
    public final int selected;
    public int slotStep = 1;

    public SwapArrowEvent(EntityPlayer player, ItemStack quiver) {
        super(player);
        this.quiverStack = quiver;
        this.selected = ((IArrowContainer2)quiver.getItem()).getSelectedSlot(this.quiverStack);
    }

    public int getNextSlot() {
        return (this.selected + this.slotStep) % ((IArrowContainer2)this.quiverStack.getItem()).getSlotCount(this.quiverStack);
    }

    public ItemStack getNextArrow() {
        return ((IArrowContainer2)this.quiverStack.getItem()).getStackInSlot(this.quiverStack, this.getNextSlot());
    }

    public ItemStack getCurrentArrow() {
        return ((IArrowContainer2)this.quiverStack.getItem()).getStackInSlot(this.quiverStack, this.selected);
    }
}

