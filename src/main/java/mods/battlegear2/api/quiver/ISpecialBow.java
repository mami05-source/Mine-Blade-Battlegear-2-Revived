/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.common.eventhandler.Event$Result
 */
package mods.battlegear2.api.quiver;

import java.util.List;
import mods.battlegear2.api.quiver.IArrowFireHandler;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.Event;

public interface ISpecialBow {
    public List<IArrowFireHandler> getFireHandlers(ItemStack var1, ItemStack var2, EntityPlayer var3);

    public Event.Result canDrawBow(ItemStack var1, EntityPlayer var2);
}

