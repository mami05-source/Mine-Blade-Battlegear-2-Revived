/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Gui
 *  net.minecraft.client.gui.ScaledResolution
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.event.RenderGameOverlayEvent
 *  net.minecraftforge.common.ForgeHooks
 *  net.minecraftforge.fml.client.FMLClientHandler
 *  net.minecraftforge.fml.common.eventhandler.Event
 */
package mods.battlegear2.client.gui;

import mods.battlegear2.Battlegear;
import mods.battlegear2.api.RenderItemBarEvent;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.api.shield.IShield;
import mods.battlegear2.client.BattlegearClientTickHandeler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.eventhandler.Event;

public class BattlegearInGameGUI
extends Gui {
    public static final float[] COLOUR_DEFAULT = new float[]{0.0f, 0.75f, 1.0f};
    public static final float[] COLOUR_RED = new float[]{1.0f, 0.1f, 0.1f};
    public static final float[] COLOUR_YELLOW = new float[]{1.0f, 1.0f, 0.1f};
    public static final int SLOT_H = 22;
    public static final ResourceLocation resourceLocation = new ResourceLocation("textures/gui/widgets.png");
    public static final ResourceLocation resourceLocationShield = new ResourceLocation("battlegear2", "textures/gui/Shield Bar.png");
    private final Minecraft mc = FMLClientHandler.instance().getClient();

    public void renderGameOverlay(float frame) {
        if (Battlegear.battlegearEnabled && !this.mc.playerController.isSpectator() && this.mc.getRenderViewEntity() instanceof EntityPlayer) {
            ItemStack quiver;
            ItemStack offhand;
            ScaledResolution scaledresolution = new ScaledResolution(this.mc);
            int width = scaledresolution.getScaledWidth();
            int height = scaledresolution.getScaledHeight();
            RenderGameOverlayEvent renderEvent = new RenderGameOverlayEvent(frame, scaledresolution);
            GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            this.zLevel = -90.0f;
            RenderItemBarEvent event = new RenderItemBarEvent.BattleSlots(renderEvent, true);
            if (!BattlegearUtils.RENDER_BUS.post((Event)event)) {
                this.renderBattleSlots(width / 2 + 121 + event.xOffset, height - 22 + event.yOffset, frame, true);
            }
            if (!BattlegearUtils.RENDER_BUS.post((Event)(event = new RenderItemBarEvent.BattleSlots(renderEvent, false)))) {
                this.renderBattleSlots(width / 2 - 184 + event.xOffset, height - 22 + event.yOffset, frame, false);
            }
            if ((offhand = ((InventoryPlayerBattle)this.mc.thePlayer.inventory).getCurrentOffhandWeapon()) != null && offhand.getItem() instanceof IShield && !BattlegearUtils.RENDER_BUS.post((Event)(event = new RenderItemBarEvent.ShieldBar(renderEvent, offhand)))) {
                this.renderBlockBar(width / 2 - 91 + event.xOffset, height - 35 + event.yOffset);
            }
            ItemStack mainhand = this.mc.thePlayer.getCurrentEquippedItem();
            boolean quiverFound = false;
            if (mainhand != null && (quiver = QuiverArrowRegistry.getArrowContainer(mainhand, (EntityPlayer)this.mc.thePlayer)) != null) {
                event = new RenderItemBarEvent.QuiverSlots(renderEvent, mainhand, quiver);
                if (!BattlegearUtils.RENDER_BUS.post((Event)event)) {
                    this.renderQuiverBar(quiver, frame, event.xOffset + width / 2, event.yOffset);
                }
                quiverFound = true;
            }
            if (!quiverFound && (mainhand = ((InventoryPlayerBattle)this.mc.thePlayer.inventory).getCurrentOffhandWeapon()) != null && (quiver = QuiverArrowRegistry.getArrowContainer(mainhand, (EntityPlayer)this.mc.thePlayer)) != null && !BattlegearUtils.RENDER_BUS.post((Event)(event = new RenderItemBarEvent.QuiverSlots(renderEvent, mainhand, quiver)))) {
                this.renderQuiverBar(quiver, frame, event.xOffset + width / 2, event.yOffset);
            }
        }
    }

    public void renderBattleSlots(int x, int y, float frame, boolean isMainHand) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((int)770, (int)771);
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.mc.renderEngine.bindTexture(resourceLocation);
        this.drawTexturedModalRect(x, y, 0, 0, 31, 22);
        this.drawTexturedModalRect(x + 31, y, 151, 0, 31, 22);
        if (this.mc.thePlayer != null) {
            if (((IBattlePlayer)this.mc.thePlayer).isBattlemode()) {
                this.drawTexturedModalRect(x + (this.mc.thePlayer.inventory.currentItem - InventoryPlayerBattle.OFFSET) * 20 - 1, y - 1, 0, 22, 24, 22);
            }
            GlStateManager.enableRescaleNormal();
            RenderHelper.enableGUIStandardItemLighting();
            for (int i = 0; i < InventoryPlayerBattle.WEAPON_SETS; ++i) {
                int varx = x + i * 20 + 3;
                this.renderInventorySlot(i + InventoryPlayerBattle.OFFSET + (isMainHand ? 0 : InventoryPlayerBattle.WEAPON_SETS), varx, y + 3, frame);
            }
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableRescaleNormal();
        }
        GlStateManager.disableBlend();
    }

    public void renderQuiverBar(ItemStack quiver, float frame, int xOffset, int yOffset) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((int)770, (int)771);
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.mc.renderEngine.bindTexture(resourceLocation);
        int maxSlots = ((IArrowContainer2)quiver.getItem()).getSlotCount(quiver) * 10;
        this.drawTexturedModalRect(xOffset - (1 + maxSlots), yOffset, 0, 0, 1 + maxSlots, 22);
        this.drawTexturedModalRect(xOffset, yOffset, 182 - (1 + maxSlots), 0, 1 + maxSlots, 22);
        int selectedSlot = ((IArrowContainer2)quiver.getItem()).getSelectedSlot(quiver);
        this.drawTexturedModalRect(xOffset - (2 + maxSlots) + 20 * selectedSlot, yOffset - 1, 0, 22, 24, 22);
        GlStateManager.enableRescaleNormal();
        RenderHelper.enableGUIStandardItemLighting();
        for (int i = 0; i < maxSlots / 10; ++i) {
            int x = xOffset - (1 + maxSlots) + i * 20 + 3;
            this.renderStackAt(x, yOffset + 3, ((IArrowContainer2)quiver.getItem()).getStackInSlot(quiver, i), frame);
        }
        RenderHelper.disableStandardItemLighting();
        GlStateManager.disableRescaleNormal();
        GlStateManager.disableBlend();
    }

    public void renderBlockBar(int x, int y) {
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((int)770, (int)771);
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.mc.renderEngine.bindTexture(resourceLocationShield);
        if (this.mc.thePlayer != null) {
            if (this.mc.thePlayer.capabilities.isCreativeMode) {
                if (this.mc.thePlayer.isRidingHorse()) {
                    y -= 5;
                }
            } else {
                y -= 16;
                if (this.mc.thePlayer.isRidingHorse() || this.mc.thePlayer.getAir() < 300 || ForgeHooks.getTotalArmorValue((EntityPlayer)this.mc.thePlayer) > 0) {
                    y -= 10;
                }
            }
        }
        this.drawTexturedModalRect(x, y, 0, 0, 182, 9);
        float[] colour = COLOUR_DEFAULT;
        if (BattlegearClientTickHandeler.getBlockTime() < 0.33f) {
            colour = COLOUR_RED;
        }
        if (BattlegearClientTickHandeler.getFlashTimer() > 0 && System.currentTimeMillis() / 250L % 2L == 0L) {
            colour = COLOUR_YELLOW;
        }
        GlStateManager.color((float)colour[0], (float)colour[1], (float)colour[2]);
        this.drawTexturedModalRect(x, y, 0, 9, (int)(182.0f * BattlegearClientTickHandeler.getBlockTime()), 9);
        GlStateManager.disableBlend();
    }

    private void renderInventorySlot(int par1, int par2, int par3, float par4) {
        ItemStack itemstack = this.mc.thePlayer.inventory.getStackInSlot(par1);
        this.renderStackAt(par2, par3, itemstack, par4);
    }

    private void renderStackAt(int x, int y, ItemStack itemstack, float frame) {
        if (itemstack != null) {
            float f1 = (float)itemstack.animationsToGo - frame;
            if (f1 > 0.0f) {
                GlStateManager.pushMatrix();
                float f2 = 1.0f + f1 / 5.0f;
                GlStateManager.translate((float)(x + 8), (float)(y + 12), (float)0.0f);
                GlStateManager.scale((float)(1.0f / f2), (float)((f2 + 1.0f) / 2.0f), (float)1.0f);
                GlStateManager.translate((float)(-(x + 8)), (float)(-(y + 12)), (float)0.0f);
            }
            this.mc.getRenderItem().renderItemAndEffectIntoGUI(itemstack, x, y);
            if (f1 > 0.0f) {
                GlStateManager.popMatrix();
            }
            this.mc.getRenderItem().renderItemOverlayIntoGUI(this.mc.fontRendererObj, itemstack, x, y, null);
        }
    }
}

