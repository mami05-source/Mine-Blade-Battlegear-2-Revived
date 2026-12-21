/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.entity.RenderPlayer
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.client.renderer;

import mods.battlegear2.api.IDyable;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.client.BattlegearClientEvents;
import mods.battlegear2.client.renderer.LayerPlayerBase;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class LayerQuiver
extends LayerPlayerBase {
    public LayerQuiver(RenderPlayer playerRenderer) {
        super(playerRenderer);
    }

    @Override
    protected void doRender(EntityPlayer player, float partialTicks, float scale) {
        ItemStack quiverStack = QuiverArrowRegistry.getArrowContainer(player);
        if (quiverStack != null && ((IArrowContainer2)quiverStack.getItem()).renderDefaultQuiverModel(quiverStack)) {
            IArrowContainer2 quiver = (IArrowContainer2)quiverStack.getItem();
            int maxStack = quiver.getSlotCount(quiverStack);
            int arrowCount = 0;
            for (int i = 0; i < maxStack; ++i) {
                arrowCount += quiver.getStackInSlot(quiverStack, i) == null ? 0 : 1;
            }
            GlStateManager.pushMatrix();
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
            Minecraft.getMinecraft().getTextureManager().bindTexture(BattlegearClientEvents.INSTANCE.quiverDetails);
            if (player.getEquipmentInSlot(3) != null) {
                GlStateManager.translate((float)0.0f, (float)0.0f, (float)scale);
            }
            this.renderer.getMainModel().bipedBody.postRender(scale);
            GlStateManager.scale((float)1.05f, (float)1.05f, (float)1.05f);
            BattlegearClientEvents.INSTANCE.quiverModel.render(arrowCount, scale);
            Minecraft.getMinecraft().getTextureManager().bindTexture(BattlegearClientEvents.INSTANCE.quiverBase);
            if (quiverStack.getItem() instanceof IDyable) {
                int col = ((IDyable)((Object)quiver)).getColor(quiverStack);
                float red = (float)(col >> 16 & 0xFF) / 255.0f;
                float green = (float)(col >> 8 & 0xFF) / 255.0f;
                float blue = (float)(col & 0xFF) / 255.0f;
                GlStateManager.color((float)red, (float)green, (float)blue);
            }
            BattlegearClientEvents.INSTANCE.quiverModel.render(0, scale);
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
            GlStateManager.popMatrix();
        }
    }
}

