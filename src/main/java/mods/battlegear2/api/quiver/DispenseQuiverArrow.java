/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.projectile.EntityArrow
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.world.World
 *  net.minecraft.world.WorldServer
 *  net.minecraftforge.common.util.FakePlayerFactory
 */
package mods.battlegear2.api.quiver;

import mods.battlegear2.api.quiver.DispenseArrow;
import mods.battlegear2.api.quiver.IArrowContainer2;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayerFactory;

public class DispenseQuiverArrow
extends DispenseArrow {
    private final Item bow;
    private final float charge;

    public DispenseQuiverArrow(Item bow, float charge) {
        this.bow = bow;
        this.charge = charge;
    }

    @Override
    protected EntityArrow getArrowEntity(World world, ItemStack itemStack) {
        if (itemStack.getItem() instanceof IArrowContainer2) {
            ItemStack bowStack = this.getUsedBow(itemStack);
            EntityPlayer fake = this.getUsingPlayer(world);
            if (((IArrowContainer2)itemStack.getItem()).hasArrowFor(itemStack, bowStack, fake, ((IArrowContainer2)itemStack.getItem()).getSelectedSlot(itemStack))) {
                EntityArrow arrow = ((IArrowContainer2)itemStack.getItem()).getArrowType(itemStack, world, fake, this.charge);
                if (arrow != null) {
                    ((IArrowContainer2)itemStack.getItem()).onArrowFired(world, fake, itemStack, bowStack, arrow);
                }
                return arrow;
            }
        }
        return null;
    }

    protected ItemStack getUsedBow(ItemStack itemStack) {
        return this.bow != null ? new ItemStack(this.bow) : null;
    }

    protected EntityPlayer getUsingPlayer(World world) {
        return world instanceof WorldServer ? FakePlayerFactory.getMinecraft((WorldServer)((WorldServer)world)) : null;
    }

    @Override
    protected void consume(ItemStack itemStack) {
    }
}

