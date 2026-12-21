/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.BlockAir
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.texture.TextureMap
 *  net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.client.renderer;

import java.util.List;
import mods.battlegear2.api.heraldry.IFlagHolder;
import mods.battlegear2.client.utils.ImageCache;
import mods.battlegear2.heraldry.TileEntityFlagPole;
import net.minecraft.block.BlockAir;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;

public class FlagPoleTileRenderer
extends TileEntitySpecialRenderer<TileEntityFlagPole> {
    public static int period = 250;
    public static int flag_sections = 16;

    public static double getZLevel(float x, float size, long time) {
        return Math.pow(x, 0.5 / (double)(size / 5.0f)) * Math.sin(Math.PI * (double)(-x / size * 3.0f + (float)(time % (long)period) / (0.5f * (float)period))) / 4.0;
    }

    public void renderTileEntityAt(TileEntityFlagPole tileentity, double d0, double d1, double d2, float f, int damage) {
        IBlockState banner = tileentity.getWorld().getBlockState(tileentity.getPos());
        if (banner.getBlock() instanceof BlockAir) {
            return;
        }
        Minecraft.getMinecraft().renderEngine.bindTexture(TextureMap.locationBlocksTexture);
        int type = banner.getBlock().getMetaFromState(banner);
        int side = tileentity.getOrientation();
        GlStateManager.pushMatrix();
        GlStateManager.translate((double)d0, (double)d1, (double)d2);
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
        float[] dims = new float[5];
        for (int i = 0; i < 5; ++i) {
            dims[i] = tileentity.getTextureDimensions(type, i);
        }
        switch (side) {
            case 0: {
                this.renderYFlag(tileentity, d0, d1, d2, f, type);
                break;
            }
            case 1: {
                this.renderZFlag(tileentity, d0, d1, d2, f, type);
                break;
            }
            case 2: {
                GlStateManager.rotate((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GlStateManager.translate((float)-1.0f, (float)0.0f, (float)0.0f);
                this.renderZFlag(tileentity, d0, d1, d2, f, type);
            }
        }
        GlStateManager.popMatrix();
    }

    private void renderZFlag(IFlagHolder tileentity, double d0, double d1, double d2, float f, int type) {
        List<ItemStack> flags = tileentity.getFlags();
        if (flags.size() > 0) {
            Tessellator tess = Tessellator.getInstance();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc((int)770, (int)771);
            GlStateManager.disableLighting();
            GlStateManager.matrixMode((int)5890);
            GlStateManager.pushMatrix();
            GlStateManager.rotate((float)-90.0f, (float)0.0f, (float)0.0f, (float)1.0f);
            for (int flagIndex = 0; flagIndex < flags.size(); ++flagIndex) {
                ItemStack flag = flags.get(flagIndex);
                ImageCache.setTexture(flag);
                if (flag_sections == 0) {
                    tess.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
                    tess.getWorldRenderer().pos(0.5, (double)((float)(-flagIndex + 1) - 0.125f), 0.0).tex(0.0, 0.001).endVertex();
                    tess.getWorldRenderer().pos(0.5, (double)((float)(-flagIndex) - 0.125f), 0.0).tex(1.0, 0.001).endVertex();
                    tess.getWorldRenderer().pos(0.5, (double)((float)(-flagIndex) - 0.125f), 1.0).tex(1.0, 0.999).endVertex();
                    tess.getWorldRenderer().pos(0.5, (double)((float)(-flagIndex + 1) - 0.125f), 1.0).tex(0.0, 0.999).endVertex();
                    tess.getWorldRenderer().pos(0.5, (double)((float)(-flagIndex + 1) - 0.125f), 1.0).tex(0.0, 0.999).endVertex();
                    tess.getWorldRenderer().pos(0.5, (double)((float)(-flagIndex) - 0.125f), 1.0).tex(1.0, 0.999).endVertex();
                    tess.getWorldRenderer().pos(0.5, (double)((float)(-flagIndex) - 0.125f), 0.0).tex(1.0, 0.001).endVertex();
                    tess.getWorldRenderer().pos(0.5, (double)((float)(-flagIndex + 1) - 0.125f), 0.0).tex(0.0, 0.001).endVertex();
                    tess.draw();
                    continue;
                }
                long time = System.currentTimeMillis();
                for (int i = 0; i < flag_sections; ++i) {
                    tess.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
                    double z1 = FlagPoleTileRenderer.getZLevel((float)(flag_sections - i) / (float)flag_sections + (float)flagIndex, 5.0f, time) / 5.0;
                    double z2 = FlagPoleTileRenderer.getZLevel((float)(flag_sections - i + 1) / (float)flag_sections + (float)flagIndex, 5.0f, time) / 5.0;
                    tess.getWorldRenderer().pos(0.5 + z1, (double)((float)(-flagIndex) + (float)(i + 1) / (float)flag_sections - 0.125f), 0.0).tex((double)((float)(i + 1) / (float)flag_sections), 0.999).endVertex();
                    tess.getWorldRenderer().pos(0.5 + z2, (double)((float)(-flagIndex) + (float)i / (float)flag_sections - 0.125f), 0.0).tex((double)((float)i / (float)flag_sections), 0.999).endVertex();
                    tess.getWorldRenderer().pos(0.5 + z2, (double)((float)(-flagIndex) + (float)i / (float)flag_sections - 0.125f), 1.0).tex((double)((float)i / (float)flag_sections), 0.001).endVertex();
                    tess.getWorldRenderer().pos(0.5 + z1, (double)((float)(-flagIndex) + (float)(i + 1) / (float)flag_sections - 0.125f), 1.0).tex((double)((float)(i + 1) / (float)flag_sections), 0.001).endVertex();
                    tess.getWorldRenderer().pos(0.5 + z1, (double)((float)(-flagIndex) + (float)(i + 1) / (float)flag_sections - 0.125f), 1.0).tex((double)((float)(i + 1) / (float)flag_sections), 0.001).endVertex();
                    tess.getWorldRenderer().pos(0.5 + z2, (double)((float)(-flagIndex) + (float)i / (float)flag_sections - 0.125f), 1.0).tex((double)((float)i / (float)flag_sections), 0.001).endVertex();
                    tess.getWorldRenderer().pos(0.5 + z2, (double)((float)(-flagIndex) + (float)i / (float)flag_sections - 0.125f), 0.0).tex((double)((float)i / (float)flag_sections), 0.999).endVertex();
                    tess.getWorldRenderer().pos(0.5 + z1, (double)((float)(-flagIndex) + (float)(i + 1) / (float)flag_sections - 0.125f), 0.0).tex((double)((float)(i + 1) / (float)flag_sections), 0.999).endVertex();
                    tess.draw();
                }
            }
            GlStateManager.popMatrix();
            GlStateManager.matrixMode((int)5888);
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
        }
    }

    private void renderYFlag(IFlagHolder tileentity, double d0, double d1, double d2, float f, int type) {
        List<ItemStack> flags = tileentity.getFlags();
        if (flags.size() > 0) {
            Tessellator tess = Tessellator.getInstance();
            GlStateManager.enableBlend();
            GlStateManager.blendFunc((int)770, (int)771);
            GlStateManager.disableLighting();
            for (int flagIndex = 0; flagIndex < flags.size(); ++flagIndex) {
                ItemStack flag = flags.get(flagIndex);
                ImageCache.setTexture(flag);
                if (flag_sections == 0) {
                    tess.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)flagIndex), 0.0, 0.5).tex(0.0, 0.999).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)flagIndex - 1.0f), 0.0, 0.5).tex(1.0025, 0.999).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)flagIndex - 1.0f), 1.0, 0.5).tex(1.0025, 0.001).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)flagIndex), 1.0, 0.5).tex(0.0, 0.001).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)flagIndex), 1.0, 0.5).tex(0.0, 0.001).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)flagIndex - 1.0f), 1.0, 0.5).tex(1.0025, 0.001).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)flagIndex - 1.0f), 0.0, 0.5).tex(1.0025, 0.999).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)flagIndex), 0.0, 0.5).tex(0.0, 0.999).endVertex();
                    tess.draw();
                    continue;
                }
                long time = System.currentTimeMillis();
                for (int i = 0; i < flag_sections; ++i) {
                    tess.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
                    double z1 = FlagPoleTileRenderer.getZLevel((float)i / (float)flag_sections + (float)flagIndex, 3.0f, time);
                    double z2 = FlagPoleTileRenderer.getZLevel((float)(i + 1) / (float)flag_sections + (float)flagIndex, 3.0f, time);
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)i / (float)flag_sections - (float)flagIndex), 0.0, 0.5 + z1).tex((double)((float)i / (float)flag_sections), 0.999).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)(i + 1) / (float)flag_sections - (float)flagIndex), 0.0, 0.5 + z2).tex((double)((float)(i + 1) / (float)flag_sections), 0.999).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)(i + 1) / (float)flag_sections - (float)flagIndex), 1.0025, 0.5 + z2).tex((double)((float)(i + 1) / (float)flag_sections), 0.001).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)i / (float)flag_sections - (float)flagIndex), 1.0025, 0.5 + z1).tex((double)((float)i / (float)flag_sections), 0.001).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)i / (float)flag_sections - (float)flagIndex), 1.0025, 0.5 + z1).tex((double)((float)i / (float)flag_sections), 0.001).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)(i + 1) / (float)flag_sections - (float)flagIndex), 1.0025, 0.5 + z2).tex((double)((float)(i + 1) / (float)flag_sections), 0.001).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)(i + 1) / (float)flag_sections - (float)flagIndex), 0.0, 0.5 + z2).tex((double)((float)(i + 1) / (float)flag_sections), 0.999).endVertex();
                    tess.getWorldRenderer().pos((double)(0.4375f - (float)i / (float)flag_sections - (float)flagIndex), 0.0, 0.5 + z1).tex((double)((float)i / (float)flag_sections), 0.999).endVertex();
                    tess.draw();
                }
            }
            GlStateManager.enableLighting();
            GlStateManager.disableBlend();
        }
    }
}

