/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.entity.EntityOtherPlayerMP
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemBucket
 *  net.minecraft.item.ItemPotion
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.common.eventhandler.EventPriority
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 */
package mods.battlegear2.client.utils;

import mods.battlegear2.api.RenderItemBarEvent;
import mods.battlegear2.api.RenderPlayerEventChild;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemBucket;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public final class BattlegearClientUtils {
    public static boolean entityOtherPlayerIsItemInUseHook(EntityOtherPlayerMP player, boolean isItemInUse) {
        ItemStack offhand;
        ItemStack itemStack = player.getCurrentEquippedItem();
        if (BattlegearUtils.isPlayerInBattlemode((EntityPlayer)player) && (offhand = ((InventoryPlayerBattle)player.inventory).getCurrentOffhandWeapon()) != null && BattlegearUtils.usagePriorAttack(offhand, (EntityPlayer)player, true)) {
            itemStack = offhand;
        }
        if (!isItemInUse && player.isEating() && itemStack != null) {
            player.setItemInUse(itemStack, itemStack.getMaxItemUseDuration());
            return true;
        }
        if (isItemInUse && !player.isEating()) {
            player.clearItemInUse();
            return false;
        }
        return isItemInUse;
    }

    private void onRenderSheathedItem(ItemStack stack) {
        if (stack.getItem() instanceof ItemBucket || stack.getItem() instanceof ItemPotion || stack.getItem() instanceof IArrowContainer2) {
            GlStateManager.rotate((float)180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGH)
    public void onRenderOffhandItem(RenderPlayerEventChild.PreRenderPlayerElement preRender) {
        if (preRender.element != null) {
            if (preRender instanceof RenderPlayerEventChild.PreRenderSheathed) {
                this.onRenderSheathedItem(preRender.element);
            } else {
                ItemStack quiverStack;
                if (preRender.element.getItem() instanceof IArrowContainer2 && ((IArrowContainer2)preRender.element.getItem()).renderDefaultQuiverModel(preRender.element) && BattlegearConfig.hasRender("quiver") && preRender.element == (quiverStack = QuiverArrowRegistry.getArrowContainer(preRender.entityPlayer))) {
                    preRender.setCanceled(true);
                    return;
                }
                ItemStack inUse = preRender.entityPlayer.getItemInUse();
                if (preRender.element != inUse && inUse != null && BattlegearUtils.isBow(inUse.getItem())) {
                    preRender.setCanceled(true);
                }
            }
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void postRenderBar(RenderItemBarEvent.BattleSlots event) {
        if (!event.isMainHand) {
            event.xOffset += BattlegearConfig.battleBarOffset[0];
            event.yOffset += BattlegearConfig.battleBarOffset[1];
        } else {
            event.xOffset += BattlegearConfig.battleBarOffset[2];
            event.yOffset += BattlegearConfig.battleBarOffset[3];
        }
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void postRenderQuiver(RenderItemBarEvent.QuiverSlots event) {
        event.xOffset += BattlegearConfig.quiverBarOffset[0];
        event.yOffset += BattlegearConfig.quiverBarOffset[1];
    }

    @SubscribeEvent(priority=EventPriority.HIGHEST)
    public void postRenderShield(RenderItemBarEvent.ShieldBar event) {
        event.xOffset += BattlegearConfig.shieldBarOffset[0];
        event.yOffset += BattlegearConfig.shieldBarOffset[1];
    }
}

