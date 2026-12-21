/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.entity.AbstractClientPlayer
 *  net.minecraft.client.entity.EntityPlayerSP
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.ItemModelMesher
 *  net.minecraft.client.renderer.ItemRenderer
 *  net.minecraft.client.renderer.OpenGlHelper
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType
 *  net.minecraft.client.renderer.entity.RenderPlayer
 *  net.minecraft.client.renderer.entity.layers.LayerArmorBase
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.client.resources.model.IBakedModel
 *  net.minecraft.client.resources.model.ModelResourceLocation
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.monster.EntitySkeleton
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Blocks
 *  net.minecraft.init.Items
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemBlock
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.MathHelper
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.ForgeHooksClient
 *  net.minecraftforge.client.event.RenderPlayerEvent
 *  net.minecraftforge.client.event.RenderPlayerEvent$Post
 *  net.minecraftforge.client.event.RenderPlayerEvent$Pre
 *  net.minecraftforge.fml.common.eventhandler.Event
 *  org.apache.commons.lang3.tuple.Pair
 *  org.lwjgl.opengl.GL11
 *  org.lwjgl.util.vector.Vector3f
 */
package mods.battlegear2.client.utils;

import mods.battlegear2.MobHookContainerClass;
import mods.battlegear2.api.IBackSheathedRender;
import mods.battlegear2.api.ISheathed;
import mods.battlegear2.api.RenderPlayerEventChild;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.IBattlePlayer;
import mods.battlegear2.api.core.IOffhandRender;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.api.shield.IArrowDisplay;
import mods.battlegear2.api.shield.IShield;
import mods.battlegear2.client.BattlegearClientTickHandeler;
import mods.battlegear2.utils.BattlegearConfig;
import mods.battlegear2.utils.Sheath;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.AbstractClientPlayer;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.ItemModelMesher;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerArmorBase;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.client.resources.model.IBakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.Event;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.opengl.GL11;
import org.lwjgl.util.vector.Vector3f;

public final class BattlegearRenderHelper {
    private static final ItemStack dummyStack = new ItemStack((Block)Blocks.flowing_lava);
    public static final float RENDER_UNIT = 0.0625f;
    public static float PROGRESS_INCREMENT_LIMIT = 0.4f;
    private static final ResourceLocation DEFAULT_ARROW = new ResourceLocation("textures/entity/arrow.png");
    public static final float[] arrowX = new float[64];
    public static final float[] arrowY = new float[arrowX.length];
    public static final float[] arrowDepth = new float[arrowX.length];
    public static final float[] arrowPitch = new float[arrowX.length];
    public static final float[] arrowYaw = new float[arrowX.length];

    public static void renderItemInFirstPerson(float frame, Minecraft mc, ItemRenderer itemRenderer) {
        IOffhandRender offhandRender = (IOffhandRender)itemRenderer;
        if (offhandRender.getItemToRender() != dummyStack) {
            float progress = offhandRender.getPrevEquippedProgress() + (offhandRender.getEquippedProgress() - offhandRender.getPrevEquippedProgress()) * frame;
            EntityPlayerSP player = mc.thePlayer;
            float rotation = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * frame;
            GlStateManager.pushMatrix();
            GlStateManager.rotate((float)rotation, (float)1.0f, (float)0.0f, (float)0.0f);
            GlStateManager.rotate((float)(player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * frame), (float)0.0f, (float)1.0f, (float)0.0f);
            RenderHelper.enableStandardItemLighting();
            GlStateManager.popMatrix();
            int var18 = mc.theWorld.getCombinedLight(new BlockPos(player.posX, player.posY + (double)player.getEyeHeight(), player.posZ), 0);
            float var6 = var18 & 0xFFFF;
            float var7 = var18 >> 16;
            OpenGlHelper.setLightmapTextureCoords((int)OpenGlHelper.lightmapTexUnit, (float)var6, (float)var7);
            var6 = player.prevRenderArmPitch + (player.renderArmPitch - player.prevRenderArmPitch) * frame;
            var7 = player.prevRenderArmYaw + (player.renderArmYaw - player.prevRenderArmYaw) * frame;
            GlStateManager.rotate((float)((player.rotationPitch - var6) * 0.1f), (float)1.0f, (float)0.0f, (float)0.0f);
            GlStateManager.rotate((float)((player.rotationYaw - var7) * 0.1f), (float)0.0f, (float)1.0f, (float)0.0f);
            RenderPlayer var26 = (RenderPlayer)mc.getRenderManager().getEntityRenderObject((Entity)player);
            RenderPlayerEvent.Pre preRender = new RenderPlayerEvent.Pre((EntityPlayer)player, var26, frame);
            RenderPlayerEvent.Post postRender = new RenderPlayerEvent.Post((EntityPlayer)player, var26, frame);
            if (offhandRender.getItemToRender() != null) {
                BattlegearRenderHelper.applyColorFromItemStack(offhandRender.getItemToRender(), 0);
                GlStateManager.pushMatrix();
                if (offhandRender.getItemToRender().getItem() instanceof IShield) {
                    float swingProgress = (float)((IBattlePlayer)player).getSpecialActionTimer() / (float)((IShield)offhandRender.getItemToRender().getItem()).getBashTimer(offhandRender.getItemToRender());
                    swingProgress = MathHelper.sin((float)(swingProgress * (float)Math.PI));
                    GlStateManager.translate((float)(-0.95f + 0.25f * swingProgress), (float)(-1.3f - (1.0f - progress) * 0.6f), (float)(-0.8f - 0.25f * swingProgress));
                    if (((IBattlePlayer)player).isBlockingWithShield()) {
                        GlStateManager.translate((float)0.25f, (float)0.15f, (float)0.0f);
                    }
                    GlStateManager.rotate((float)-25.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                    GlStateManager.rotate((float)(145.0f - 35.0f * swingProgress), (float)0.0f, (float)1.0f, (float)0.0f);
                    if (!BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PreRenderPlayerElement((RenderPlayerEvent)preRender, true, RenderPlayerEventChild.PlayerElementType.ItemOffhand, offhandRender.getItemToRender()))) {
                        itemRenderer.renderItem((EntityLivingBase)player, offhandRender.getItemToRender(), ItemCameraTransforms.TransformType.FIRST_PERSON);
                    }
                    BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PostRenderPlayerElement((RenderPlayerEvent)postRender, true, RenderPlayerEventChild.PlayerElementType.ItemOffhand, offhandRender.getItemToRender()));
                } else {
                    float var20;
                    float var10;
                    float var21;
                    EnumAction action;
                    if (player.getItemInUseCount() > 0) {
                        action = offhandRender.getItemToRender().getItemUseAction();
                        if (action == EnumAction.EAT || action == EnumAction.DRINK) {
                            var21 = (float)player.getItemInUseCount() - frame + 1.0f;
                            float var11 = var21 / (float)offhandRender.getItemToRender().getMaxItemUseDuration();
                            var10 = var11 < 0.8f ? MathHelper.abs((float)(MathHelper.cos((float)(var21 / 4.0f * (float)Math.PI)) * 0.1f)) : 0.0f;
                            float var12 = 1.0f - (float)Math.pow(var11, 27.0);
                            GlStateManager.translate((float)0.0f, (float)var10, (float)0.0f);
                            GlStateManager.translate((float)(var12 * 0.6f), (float)(-var12 * 0.5f), (float)0.0f);
                            GlStateManager.rotate((float)(var12 * 90.0f), (float)0.0f, (float)1.0f, (float)0.0f);
                            GlStateManager.rotate((float)(var12 * 10.0f), (float)1.0f, (float)0.0f, (float)0.0f);
                            GlStateManager.rotate((float)(var12 * 30.0f), (float)0.0f, (float)0.0f, (float)1.0f);
                        }
                    } else {
                        var20 = ((IBattlePlayer)player).getOffSwingProgress(frame);
                        var21 = MathHelper.sin((float)(var20 * (float)Math.PI));
                        var10 = MathHelper.sin((float)(MathHelper.sqrt_float((float)var20) * (float)Math.PI));
                        GlStateManager.translate((float)(var10 * 0.4f), (float)(MathHelper.sin((float)(MathHelper.sqrt_float((float)var20) * (float)Math.PI * 2.0f)) * 0.2f), (float)(-var21 * 0.2f));
                    }
                    GlStateManager.translate((float)-0.56f, (float)(-0.52f - (1.0f - progress) * 0.6f), (float)-0.72f);
                    GlStateManager.rotate((float)-45.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                    GlStateManager.enableRescaleNormal();
                    var20 = ((IBattlePlayer)player).getOffSwingProgress(frame);
                    var21 = MathHelper.sin((float)(var20 * var20 * (float)Math.PI));
                    var10 = MathHelper.sin((float)(MathHelper.sqrt_float((float)var20) * (float)Math.PI));
                    GlStateManager.rotate((float)(-var21 * 20.0f), (float)0.0f, (float)1.0f, (float)0.0f);
                    GlStateManager.rotate((float)(var10 * 20.0f), (float)0.0f, (float)0.0f, (float)1.0f);
                    GlStateManager.rotate((float)(-var10 * 80.0f), (float)1.0f, (float)0.0f, (float)0.0f);
                    GlStateManager.rotate((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                    GlStateManager.scale((float)0.4f, (float)0.4f, (float)0.4f);
                    if (player.getItemInUseCount() > 0) {
                        action = offhandRender.getItemToRender().getItemUseAction();
                        if (action == EnumAction.BLOCK) {
                            GlStateManager.translate((float)0.0f, (float)0.2f, (float)0.0f);
                            GlStateManager.rotate((float)30.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                            GlStateManager.rotate((float)30.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                            GlStateManager.rotate((float)60.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                        } else if (action == EnumAction.BOW) {
                            GlStateManager.rotate((float)-18.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                            GlStateManager.rotate((float)-12.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                            GlStateManager.rotate((float)-8.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                            GlStateManager.translate((float)-0.9f, (float)0.2f, (float)0.0f);
                            float var13 = (float)offhandRender.getItemToRender().getMaxItemUseDuration() - ((float)player.getItemInUseCount() - frame + 1.0f);
                            float var14 = var13 / 20.0f;
                            var14 = (var14 * var14 + var14 * 2.0f) / 3.0f;
                            if (var14 > 1.0f) {
                                var14 = 1.0f;
                            }
                            if (var14 > 0.1f) {
                                GlStateManager.translate((float)0.0f, (float)(MathHelper.sin((float)((var13 - 0.1f) * 1.3f)) * 0.01f * (var14 - 0.1f)), (float)0.0f);
                            }
                            GlStateManager.translate((float)0.0f, (float)0.0f, (float)(var14 * 0.1f));
                            GlStateManager.rotate((float)-335.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                            GlStateManager.rotate((float)-50.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                            GlStateManager.translate((float)0.0f, (float)0.5f, (float)0.0f);
                            GlStateManager.scale((float)1.0f, (float)1.0f, (float)(1.0f + var14 * 0.2f));
                            GlStateManager.translate((float)0.0f, (float)-0.5f, (float)0.0f);
                            GlStateManager.rotate((float)50.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                            GlStateManager.rotate((float)335.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                        }
                    }
                    if (offhandRender.getItemToRender().getItem().shouldRotateAroundWhenRendering()) {
                        GlStateManager.rotate((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                    }
                    if (!BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PreRenderPlayerElement((RenderPlayerEvent)preRender, true, RenderPlayerEventChild.PlayerElementType.ItemOffhand, offhandRender.getItemToRender()))) {
                        itemRenderer.renderItem((EntityLivingBase)player, offhandRender.getItemToRender(), ItemCameraTransforms.TransformType.FIRST_PERSON);
                    }
                    BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PostRenderPlayerElement((RenderPlayerEvent)postRender, true, RenderPlayerEventChild.PlayerElementType.ItemOffhand, offhandRender.getItemToRender()));
                }
                GlStateManager.popMatrix();
            } else if (!player.isInvisible()) {
                GlStateManager.pushMatrix();
                GlStateManager.scale((float)-1.0f, (float)1.0f, (float)1.0f);
                float var20 = ((IBattlePlayer)player).getOffSwingProgress(frame);
                float var21 = MathHelper.sin((float)(var20 * (float)Math.PI));
                float var10 = MathHelper.sin((float)(MathHelper.sqrt_float((float)var20) * (float)Math.PI));
                GlStateManager.translate((float)(-var10 * 0.3f), (float)(MathHelper.sin((float)(MathHelper.sqrt_float((float)var20) * (float)Math.PI * 2.0f)) * 0.4f), (float)(-var21 * 0.4f));
                GlStateManager.translate((float)0.64f, (float)(-0.6f - (1.0f - progress) * 0.6f), (float)-0.72f);
                GlStateManager.rotate((float)45.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GlStateManager.enableRescaleNormal();
                var21 = MathHelper.sin((float)(var20 * var20 * (float)Math.PI));
                GlStateManager.rotate((float)(var10 * 70.0f), (float)0.0f, (float)1.0f, (float)0.0f);
                GlStateManager.rotate((float)(var21 * 20.0f), (float)0.0f, (float)0.0f, (float)1.0f);
                mc.getTextureManager().bindTexture(player.getLocationSkin());
                GlStateManager.translate((float)-1.0f, (float)3.6f, (float)3.5f);
                GlStateManager.rotate((float)120.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                GlStateManager.rotate((float)200.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GlStateManager.rotate((float)-135.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GlStateManager.scale((float)1.0f, (float)1.0f, (float)-1.0f);
                GlStateManager.translate((float)5.6f, (float)0.0f, (float)0.0f);
                GlStateManager.scale((float)1.0f, (float)1.0f, (float)1.0f);
                if (!BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PreRenderPlayerElement((RenderPlayerEvent)preRender, true, RenderPlayerEventChild.PlayerElementType.Offhand, null))) {
                    var26.renderRightArm((AbstractClientPlayer)player);
                }
                BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PostRenderPlayerElement((RenderPlayerEvent)postRender, true, RenderPlayerEventChild.PlayerElementType.Offhand, null));
                GlStateManager.popMatrix();
            }
            GlStateManager.disableRescaleNormal();
            RenderHelper.disableStandardItemLighting();
        }
    }

    public static void updateEquippedItem(ItemRenderer itemRenderer, Minecraft mc) {
        boolean sameItem;
        IOffhandRender offhandRender = (IOffhandRender)itemRenderer;
        offhandRender.setPrevEquippedProgress(offhandRender.getEquippedProgress());
        EntityPlayerSP var1 = mc.thePlayer;
        int slot = var1.inventory.currentItem + InventoryPlayerBattle.WEAPON_SETS;
        ItemStack var2 = ((IBattlePlayer)var1).isBattlemode() ? var1.inventory.getStackInSlot(slot) : dummyStack;
        boolean bl = sameItem = offhandRender.getEquippedItemSlot() == slot && var2 == offhandRender.getItemToRender();
        if (offhandRender.getItemToRender() == null && var2 == null) {
            sameItem = true;
        } else if (var2 != null && offhandRender.getItemToRender() != null && !(sameItem = offhandRender.getItemToRender().getIsItemStackEqual(var2)) && offhandRender.getItemToRender().getItem() != null && !offhandRender.getItemToRender().getItem().shouldCauseReequipAnimation(offhandRender.getItemToRender(), var2, offhandRender.getEquippedItemSlot() != slot)) {
            offhandRender.setItemToRender(var2);
            offhandRender.setEquippedItemSlot(slot);
            return;
        }
        float increment = (float)(sameItem ? 1 : 0) - offhandRender.getEquippedProgress();
        if (increment < -PROGRESS_INCREMENT_LIMIT) {
            increment = -PROGRESS_INCREMENT_LIMIT;
        }
        if (increment > PROGRESS_INCREMENT_LIMIT) {
            increment = PROGRESS_INCREMENT_LIMIT;
        }
        offhandRender.setEquippedProgress(offhandRender.getEquippedProgress() + increment);
        if (offhandRender.getEquippedProgress() < 0.1f) {
            offhandRender.setItemToRender(var2);
            offhandRender.setEquippedItemSlot(slot);
        }
    }

    public static void moveOffHandArm(Entity entity, ModelBiped biped, float frame) {
        if (entity instanceof IBattlePlayer) {
            IBattlePlayer player = (IBattlePlayer)entity;
            float offhandSwing = 0.0f;
            if (player.isBattlemode()) {
                ItemStack offhand = ((InventoryPlayerBattle)((EntityPlayer)entity).inventory).getCurrentOffhandWeapon();
                offhandSwing = offhand != null && offhand.getItem() instanceof IShield ? (float)player.getSpecialActionTimer() / (float)((IShield)offhand.getItem()).getBashTimer(offhand) : player.getOffSwingProgress(frame);
            }
            if (offhandSwing > 0.0f) {
                if (biped.bipedBody.rotateAngleY != 0.0f) {
                    biped.bipedLeftArm.rotateAngleY -= biped.bipedBody.rotateAngleY;
                    biped.bipedLeftArm.rotateAngleX -= biped.bipedBody.rotateAngleY;
                }
                biped.bipedBody.rotateAngleY = -MathHelper.sin((float)(MathHelper.sqrt_float((float)offhandSwing) * (float)Math.PI * 2.0f)) * 0.2f;
                biped.bipedLeftArm.rotationPointZ = -MathHelper.sin((float)biped.bipedBody.rotateAngleY) * 5.0f;
                biped.bipedLeftArm.rotationPointX = MathHelper.cos((float)biped.bipedBody.rotateAngleY) * 5.0f;
                float f6 = 1.0f - offhandSwing;
                f6 = 1.0f - f6 * f6 * f6;
                double f8 = (double)MathHelper.sin((float)(f6 * (float)Math.PI)) * 1.2;
                double f10 = MathHelper.sin((float)(offhandSwing * (float)Math.PI)) * -(biped.bipedHead.rotateAngleX - 0.7f) * 0.75f;
                biped.bipedLeftArm.rotateAngleX = (float)((double)biped.bipedLeftArm.rotateAngleX - (f8 + f10));
                biped.bipedLeftArm.rotateAngleY += biped.bipedBody.rotateAngleY * 3.0f;
                biped.bipedLeftArm.rotateAngleZ = MathHelper.sin((float)(offhandSwing * (float)Math.PI)) * -0.4f;
            }
        }
    }

    public static void renderItemIn3rdPerson(EntityPlayer par1EntityPlayer, RenderPlayer render, float frame) {
        ItemStack var21 = ((InventoryPlayerBattle)par1EntityPlayer.inventory).getCurrentOffhandWeapon();
        if (var21 != null) {
            RenderPlayerEvent.Pre preRender;
            GlStateManager.pushMatrix();
            if (render.getMainModel().isChild) {
                GlStateManager.translate((float)0.0f, (float)0.625f, (float)0.0f);
                GlStateManager.rotate((float)-20.0f, (float)-1.0f, (float)0.0f, (float)0.0f);
                GlStateManager.scale((float)0.5f, (float)0.5f, (float)0.5f);
            }
            render.getMainModel().bipedLeftArm.postRender(0.0625f);
            GlStateManager.translate((float)0.0625f, (float)0.4375f, (float)0.0625f);
            if (par1EntityPlayer.fishEntity != null) {
                if (par1EntityPlayer.getHeldItem() != null) {
                    return;
                }
                var21 = new ItemStack((Item)Items.fishing_rod, 0);
            }
            if (var21.getItem() instanceof ItemBlock && Block.getBlockFromItem((Item)var21.getItem()).getRenderType() == 2) {
                GlStateManager.translate((float)0.0f, (float)0.1875f, (float)-0.3125f);
                float var7 = 0.375f;
                GlStateManager.rotate((float)20.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GlStateManager.rotate((float)45.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GlStateManager.scale((float)(-var7), (float)(-var7), (float)var7);
            }
            if (!BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PreRenderPlayerElement((RenderPlayerEvent)(preRender = new RenderPlayerEvent.Pre(par1EntityPlayer, render, frame)), false, RenderPlayerEventChild.PlayerElementType.ItemOffhand, var21))) {
                BattlegearRenderHelper.renderItemAllPasses((EntityLivingBase)par1EntityPlayer, var21);
            }
            RenderPlayerEvent.Post postRender = new RenderPlayerEvent.Post(par1EntityPlayer, render, frame);
            BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PostRenderPlayerElement((RenderPlayerEvent)postRender, false, RenderPlayerEventChild.PlayerElementType.ItemOffhand, var21));
            GlStateManager.popMatrix();
        } else if (!((IBattlePlayer)par1EntityPlayer).isBattlemode()) {
            BattlegearRenderHelper.renderSheathedItems(par1EntityPlayer, render, frame);
        }
    }

    private static void renderSheathedItems(EntityPlayer par1EntityPlayer, RenderPlayer render, float frame) {
        Vector3f scale;
        ModelBiped target;
        boolean onBack;
        if (BattlegearConfig.forceSheath == Sheath.NONE) {
            return;
        }
        Pair<Boolean, ModelBiped> chest = BattlegearRenderHelper.getEquippedModel(par1EntityPlayer, render, 3);
        Pair<Boolean, ModelBiped> legs = BattlegearRenderHelper.getEquippedModel(par1EntityPlayer, render, 2);
        int backCount = (Boolean)chest.getLeft() != false ? 1 : 0;
        RenderPlayerEvent.Pre preRender = new RenderPlayerEvent.Pre(par1EntityPlayer, render, frame);
        RenderPlayerEvent.Post postRender = new RenderPlayerEvent.Post(par1EntityPlayer, render, frame);
        ItemStack sheathed = BattlegearClientTickHandeler.getPreviousMainhand(par1EntityPlayer);
        if (sheathed != null && !(sheathed.getItem() instanceof ItemBlock)) {
            onBack = BattlegearRenderHelper.isBackSheathed(sheathed);
            target = BattlegearRenderHelper.getTarget(render, (ModelBase)chest.getRight(), (ModelBase)legs.getRight(), onBack);
            GlStateManager.pushMatrix();
            target.bipedBody.postRender(0.0625f);
            if (onBack) {
                GlStateManager.translate((double)0.0, (double)0.3125, (double)((2.5 + (double)backCount) * 0.0625));
                GlStateManager.rotate((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                if (sheathed.getItem() instanceof IBackSheathedRender) {
                    ((IBackSheathedRender)sheathed.getItem()).preRenderBackSheathed(sheathed, backCount, (RenderPlayerEvent)preRender, true);
                }
                ++backCount;
            } else {
                GlStateManager.translate((float)0.25f, (float)0.625f, (float)0.0f);
                if (((Boolean)chest.getLeft()).booleanValue() || ((Boolean)legs.getLeft()).booleanValue()) {
                    GlStateManager.translate((float)0.0625f, (float)0.0f, (float)0.0f);
                }
                GlStateManager.rotate((float)270.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            }
            scale = Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getItemModel((ItemStack)sheathed).getItemCameraTransforms().thirdPerson.scale;
            GlStateManager.scale((float)scale.getX(), (float)scale.getY(), (float)scale.getZ());
            if (!BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PreRenderSheathed((RenderPlayerEvent)preRender, onBack, backCount, true, sheathed))) {
                BattlegearRenderHelper.renderItemAllPasses(null, sheathed);
            }
            BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PostRenderSheathed((RenderPlayerEvent)postRender, onBack, backCount, true, sheathed));
            GlStateManager.popMatrix();
        }
        if ((sheathed = BattlegearClientTickHandeler.getPreviousOffhand(par1EntityPlayer)) != null && !(sheathed.getItem() instanceof ItemBlock)) {
            onBack = BattlegearRenderHelper.isBackSheathed(sheathed);
            target = BattlegearRenderHelper.getTarget(render, (ModelBase)chest.getRight(), (ModelBase)legs.getRight(), onBack);
            GlStateManager.pushMatrix();
            target.bipedBody.postRender(0.0625f);
            if (onBack) {
                GlStateManager.translate((double)0.0, (double)0.3125, (double)((2.5 + (double)backCount) * 0.0625));
                if (sheathed.getItem() instanceof IBackSheathedRender) {
                    ((IBackSheathedRender)sheathed.getItem()).preRenderBackSheathed(sheathed, backCount, (RenderPlayerEvent)preRender, false);
                } else if (sheathed.getItem() instanceof IShield) {
                    GlStateManager.rotate((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                    GlStateManager.rotate((float)180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
                }
                ++backCount;
            } else {
                GlStateManager.translate((float)-0.25f, (float)0.625f, (float)0.0f);
                if (((Boolean)chest.getLeft()).booleanValue() || ((Boolean)legs.getLeft()).booleanValue()) {
                    GlStateManager.translate((float)-0.0625f, (float)0.0f, (float)0.0f);
                }
                GlStateManager.rotate((float)270.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            }
            scale = Minecraft.getMinecraft().getRenderItem().getItemModelMesher().getItemModel((ItemStack)sheathed).getItemCameraTransforms().thirdPerson.scale;
            GlStateManager.scale((float)scale.getX(), (float)scale.getY(), (float)scale.getZ());
            if (!BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PreRenderSheathed((RenderPlayerEvent)preRender, onBack, backCount, false, sheathed))) {
                BattlegearRenderHelper.renderItemAllPasses(null, sheathed);
            }
            BattlegearUtils.RENDER_BUS.post((Event)new RenderPlayerEventChild.PostRenderSheathed((RenderPlayerEvent)postRender, onBack, backCount, false, sheathed));
            GlStateManager.popMatrix();
        }
    }

    private static ModelBiped getTarget(RenderPlayer render, ModelBase chest, ModelBase legs, boolean onBack) {
        if (chest instanceof ModelBiped) {
            return (ModelBiped)chest;
        }
        if (legs instanceof ModelBiped && !onBack) {
            return (ModelBiped)legs;
        }
        return render.getMainModel();
    }

    public static Pair<Boolean, ModelBiped> getEquippedModel(EntityPlayer player, RenderPlayer render, int slot) {
        boolean hasEquip;
        ItemStack equip = player.getEquipmentInSlot(slot);
        boolean bl = hasEquip = equip != null;
        if (hasEquip) {
            for (Object object : render.layerRenderers) {
                if (!(object instanceof LayerArmorBase) || !(((LayerArmorBase)object).getArmorModel(slot) instanceof ModelBiped)) continue;
                return Pair.of((Object)true, (Object)ForgeHooksClient.getArmorModel((EntityLivingBase)player, (ItemStack)equip, (int)slot, (ModelBiped)((ModelBiped)((LayerArmorBase)object).getArmorModel(slot))));
            }
        }
        return Pair.of((Object)hasEquip, null);
    }

    public static void renderItemAllPasses(EntityLivingBase livingBase, ItemStack itemStack) {
        Minecraft.getMinecraft().getItemRenderer().renderItem(livingBase, itemStack, livingBase != null ? ItemCameraTransforms.TransformType.THIRD_PERSON : ItemCameraTransforms.TransformType.NONE);
    }

    public static IBakedModel getItemModel(ItemStack itemStack, EntityLivingBase livingBase) {
        ItemModelMesher modelMesher = Minecraft.getMinecraft().getRenderItem().getItemModelMesher();
        if (itemStack.getItem() == Items.bow) {
            if (livingBase instanceof EntityPlayer) {
                EntityPlayer entityPlayer = (EntityPlayer)livingBase;
                String bow = "bow";
                if (entityPlayer.getItemInUse() == itemStack || BattlegearConfig.arrowForceRendered) {
                    int i;
                    ItemStack arrowStack;
                    ItemStack quiver = QuiverArrowRegistry.getArrowContainer(itemStack, (EntityPlayer)livingBase);
                    if (quiver != null && QuiverArrowRegistry.isKnownArrow(arrowStack = ((IArrowContainer2)quiver.getItem()).getStackInSlot(quiver, ((IArrowContainer2)quiver.getItem()).getSelectedSlot(quiver)))) {
                        bow = BattlegearRenderHelper.getArrowLocation(arrowStack);
                    }
                    if ((i = itemStack.getMaxItemUseDuration() - entityPlayer.getItemInUseCount()) > 0) {
                        bow = bow + BattlegearRenderHelper.getPullBowModel(i);
                    }
                    return modelMesher.getModelManager().getModel(new ModelResourceLocation(bow, "inventory"));
                }
            } else if (livingBase instanceof EntitySkeleton) {
                String bow = BattlegearRenderHelper.getArrowLocation(MobHookContainerClass.INSTANCE.getArrowForMob((EntitySkeleton)livingBase));
                return modelMesher.getModelManager().getModel(new ModelResourceLocation(bow, "inventory"));
            }
        }
        return modelMesher.getItemModel(itemStack);
    }

    public static String getArrowLocation(ItemStack arrowStack) {
        if (BattlegearConfig.hasRender("bow")) {
            if (arrowStack.getItem() == Items.arrow) {
                return "battlegear2:bow_arrow";
            }
            ResourceLocation location = new ResourceLocation(arrowStack.getUnlocalizedName().replace("item.", ""));
            return location.getResourceDomain() + ":bow_" + location.getResourcePath();
        }
        return "bow";
    }

    private static String getPullBowModel(int usage) {
        if (usage >= 18) {
            return "_pulling_2";
        }
        if (usage > 13) {
            return "_pulling_1";
        }
        return "_pulling_0";
    }

    public static void applyColorFromItemStack(ItemStack itemStack, int pass) {
        int col = itemStack.getItem().getColorFromItemStack(itemStack, pass);
        float r = (float)(col >> 16 & 0xFF) / 255.0f;
        float g = (float)(col >> 8 & 0xFF) / 255.0f;
        float b = (float)(col & 0xFF) / 255.0f;
        GlStateManager.color((float)r, (float)g, (float)b, (float)1.0f);
    }

    private static boolean isBackSheathed(ItemStack sheathed) {
        if (sheathed.getItem() instanceof ISheathed) {
            return ((ISheathed)sheathed.getItem()).sheatheOnBack(sheathed);
        }
        if (BattlegearUtils.isBow(sheathed.getItem())) {
            return true;
        }
        return BattlegearConfig.forceSheath == Sheath.BACK;
    }

    public static void renderArrows(ItemStack stack, boolean isEntity) {
        if (stack.getItem() instanceof IArrowDisplay) {
            int arrowCount = ((IArrowDisplay)stack.getItem()).getArrowCount(stack);
            if (arrowCount > 64) {
                arrowCount = 64;
            }
            for (int i = 0; i < arrowCount; ++i) {
                BattlegearRenderHelper.renderArrow(isEntity, i);
            }
        }
    }

    public static void renderArrow(boolean isEntity, int id) {
        if (id < arrowX.length) {
            float pitch = arrowPitch[id] + 90.0f;
            float yaw = arrowYaw[id] + 45.0f;
            BattlegearRenderHelper.renderArrow(isEntity, arrowX[id], arrowY[id], arrowDepth[id], pitch, yaw);
        }
    }

    public static void renderArrow(boolean isEntity, float x, float y, float depth, float pitch, float yaw) {
        GlStateManager.pushMatrix();
        Minecraft.getMinecraft().renderEngine.bindTexture(DEFAULT_ARROW);
        float f10 = 0.05f;
        GlStateManager.scale((float)f10, (float)f10, (float)f10);
        if (isEntity) {
            GlStateManager.scale((float)1.0f, (float)1.0f, (float)-1.0f);
        }
        GlStateManager.translate((float)(x + 10.5f), (float)(y + 9.5f), (float)0.0f);
        GlStateManager.rotate((float)pitch, (float)0.0f, (float)1.0f, (float)0.0f);
        GlStateManager.rotate((float)yaw, (float)1.0f, (float)0.0f, (float)0.0f);
        GL11.glNormal3f((float)f10, (float)0.0f, (float)0.0f);
        double f2 = 0.375f * depth;
        double f5 = 0.15625;
        Tessellator tessellator = Tessellator.getInstance();
        for (int i = 0; i < 2; ++i) {
            GlStateManager.rotate((float)90.0f, (float)1.0f, (float)0.0f, (float)0.0f);
            GL11.glNormal3f((float)0.0f, (float)0.0f, (float)f10);
            tessellator.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
            tessellator.getWorldRenderer().pos(0.0, -2.0, 0.0).tex(f2, 0.0).endVertex();
            tessellator.getWorldRenderer().pos((double)(16.0f * depth), -2.0, 0.0).tex(0.0, 0.0).endVertex();
            tessellator.getWorldRenderer().pos((double)(16.0f * depth), 2.0, 0.0).tex(0.0, f5).endVertex();
            tessellator.getWorldRenderer().pos(0.0, 2.0, 0.0).tex(f2, f5).endVertex();
            tessellator.draw();
            tessellator.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
            tessellator.getWorldRenderer().pos(0.0, 2.0, 0.0).tex(f2, f5).endVertex();
            tessellator.getWorldRenderer().pos((double)(16.0f * depth), 2.0, 0.0).tex(0.0, f5).endVertex();
            tessellator.getWorldRenderer().pos((double)(16.0f * depth), -2.0, 0.0).tex(0.0, 0.0).endVertex();
            tessellator.getWorldRenderer().pos((double)(0.0f * depth), -2.0, 0.0).tex(f2, 0.0).endVertex();
            tessellator.draw();
        }
        GlStateManager.popMatrix();
    }

    public static void renderTexturedQuad(int x, int y, float z, int width, int height) {
        Tessellator tessellator = Tessellator.getInstance();
        tessellator.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
        tessellator.getWorldRenderer().pos((double)x, (double)(y + height), (double)z).tex(0.0, 1.0).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)(y + height), (double)z).tex(1.0, 1.0).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)y, (double)z).tex(1.0, 0.0).endVertex();
        tessellator.getWorldRenderer().pos((double)x, (double)y, (double)z).tex(0.0, 0.0).endVertex();
        tessellator.draw();
    }

    static {
        for (int i = 0; i < arrowX.length; ++i) {
            double r = Math.random() * 5.0;
            double theta = Math.random() * Math.PI * 2.0;
            BattlegearRenderHelper.arrowX[i] = (float)(r * Math.cos(theta));
            BattlegearRenderHelper.arrowY[i] = (float)(r * Math.sin(theta));
            BattlegearRenderHelper.arrowDepth[i] = (float)(Math.random() * 0.5 + 0.5);
            BattlegearRenderHelper.arrowPitch[i] = (float)(Math.random() * 50.0 - 25.0);
            BattlegearRenderHelper.arrowYaw[i] = (float)(Math.random() * 50.0 - 25.0);
        }
    }
}

