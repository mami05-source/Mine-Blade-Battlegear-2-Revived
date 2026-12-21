/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.model.ModelBox
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.WorldRenderer
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.entity.Entity
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.fml.client.FMLClientHandler
 *  org.lwjgl.opengl.GL11
 */
package mods.battlegear2.client.heraldry;

import java.util.List;
import mods.battlegear2.api.heraldry.HeraldryData;
import mods.battlegear2.api.heraldry.IHeraldyArmour;
import mods.battlegear2.api.heraldry.PatternStore;
import mods.battlegear2.heraldry.HelaldyArmourPositions;
import mods.battlegear2.heraldry.HeraldryIcon;
import mods.battlegear2.heraldry.SigilHelper;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.model.ModelBox;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.FMLClientHandler;
import org.lwjgl.opengl.GL11;

public class HeraldryArmourModel
extends ModelBiped {
    private ItemStack stack;
    private final int armourSlot;
    private boolean renderDecorations = false;
    private float helmOffset;

    public HeraldryArmourModel(int par1) {
        super(par1 == 2 ? 0.4f : 1.0f);
        this.armourSlot = par1;
        this.bipedHeadwear.cubeList.clear();
        if (this.armourSlot == 2) {
            this.bipedRightLeg.cubeList.clear();
            this.bipedRightLeg.setTextureOffset(40, 16);
            this.bipedRightLeg.mirror = true;
            List legBoxlist = this.bipedLeftLeg.cubeList;
            for (ModelBox modelBox : legBoxlist) {
                this.bipedRightLeg.addBox(modelBox.posX1, modelBox.posY1, modelBox.posZ1, (int)(modelBox.posX2 - modelBox.posX1), (int)(modelBox.posY2 - modelBox.posY1), (int)(modelBox.posZ2 - modelBox.posZ1));
            }
        }
    }

    public void setItemStack(ItemStack stack) {
        this.stack = stack;
        this.setInvisible(false);
    }

    public void render(Entity par1Entity, float par2, float par3, float par4, float par5, float par6, float par7) {
        super.render(par1Entity, par2, par3, par4, par5, par6, par7);
        if (!GL11.glIsEnabled((int)3042) && this.stack != null) {
            GlStateManager.pushMatrix();
            IHeraldyArmour heraldryItem = (IHeraldyArmour)this.stack.getItem();
            if (heraldryItem.hasHeraldry(this.stack)) {
                HeraldryIcon sigil;
                byte[] code = heraldryItem.getHeraldry(this.stack);
                if (this.armourSlot == 0 && this.renderDecorations) {
                    if (par1Entity == null) {
                        this.renderHelmDecoration(0.0f, SigilHelper.getHelm(code), 0);
                    } else {
                        this.renderHelmDecoration(par1Entity.getRotationYawHead(), SigilHelper.getHelm(code), 0);
                    }
                }
                FMLClientHandler.instance().getClient().renderEngine.bindTexture(new ResourceLocation(heraldryItem.getBaseArmourPath(this.armourSlot)));
                float[] colour = SigilHelper.getPrimaryColourArray(code);
                GlStateManager.color((float)colour[0], (float)colour[1], (float)colour[2]);
                this.bipedHead.render(par7);
                this.bipedBody.render(par7);
                this.bipedRightArm.render(par7);
                this.bipedLeftArm.render(par7);
                this.bipedRightLeg.render(par7);
                this.bipedLeftLeg.render(par7);
                this.bipedHeadwear.render(par7);
                if (this.armourSlot == 0 && this.renderDecorations) {
                    if (par1Entity == null) {
                        this.renderHelmDecoration(0.0f, SigilHelper.getHelm(code), 1);
                    } else {
                        this.renderHelmDecoration(par1Entity.getRotationYawHead(), SigilHelper.getHelm(code), 1);
                    }
                }
                colour = SigilHelper.getSecondaryColourArray(code);
                GlStateManager.color((float)colour[0], (float)colour[1], (float)colour[2]);
                GlStateManager.enableBlend();
                GlStateManager.depthFunc((int)515);
                GlStateManager.blendFunc((int)770, (int)771);
                GlStateManager.matrixMode((int)5890);
                FMLClientHandler.instance().getClient().renderEngine.bindTexture(new ResourceLocation(heraldryItem.getPatternArmourPath(PatternStore.DEFAULT, new HeraldryData(code).getPatternIndex(), this.armourSlot)));
                GlStateManager.loadIdentity();
                GlStateManager.matrixMode((int)5888);
                this.bipedHead.render(par7);
                this.bipedBody.render(par7);
                this.bipedRightArm.render(par7);
                this.bipedLeftArm.render(par7);
                this.bipedRightLeg.render(par7);
                this.bipedLeftLeg.render(par7);
                this.bipedHeadwear.render(par7);
                if (this.armourSlot == 0 && this.renderDecorations) {
                    if (par1Entity == null) {
                        this.renderHelmDecoration(0.0f, SigilHelper.getHelm(code), 1);
                    } else {
                        this.renderHelmDecoration(par1Entity.getRotationYawHead(), SigilHelper.getHelm(code), 1);
                    }
                }
                GlStateManager.disableLighting();
                if (this.armourSlot == 1 && !(sigil = SigilHelper.getSigil(code)).equals((Object)HeraldryIcon.Blank)) {
                    boolean flipColours;
                    float yEnd;
                    float xEnd;
                    float y;
                    float x;
                    int pass;
                    float[] colourIconPrimary = SigilHelper.getSigilPrimaryColourArray(code);
                    float[] colourIconSecondary = SigilHelper.getSigilSecondaryColourArray(code);
                    GlStateManager.pushMatrix();
                    HelaldyArmourPositions pos = HelaldyArmourPositions.values()[SigilHelper.getSigilPosition(code).ordinal()];
                    this.bipedBody.postRender(0.0625f);
                    GlStateManager.translate((float)-0.3125f, (float)0.0625f, (float)-0.1885f);
                    GlStateManager.scale((float)0.6f, (float)0.6f, (float)1.0f);
                    GlStateManager.matrixMode((int)5890);
                    FMLClientHandler.instance().getClient().renderEngine.bindTexture(sigil.getForegroundImage());
                    GlStateManager.loadIdentity();
                    GlStateManager.matrixMode((int)5888);
                    for (pass = 0; pass < pos.getPassess(); ++pass) {
                        GlStateManager.pushMatrix();
                        x = pos.getSourceX(pass);
                        y = pos.getSourceY(pass);
                        xEnd = pos.getXEnd(pass);
                        yEnd = pos.getYEnd(pass);
                        flipColours = pos.getAltColours(pass);
                        if (flipColours) {
                            GlStateManager.color((float)colourIconSecondary[0], (float)colourIconSecondary[1], (float)colourIconSecondary[2]);
                        } else {
                            GlStateManager.color((float)colourIconPrimary[0], (float)colourIconPrimary[1], (float)colourIconPrimary[2]);
                        }
                        HeraldryArmourModel.renderTexturedQuad(x, yEnd, xEnd, y);
                        GlStateManager.popMatrix();
                    }
                    GlStateManager.matrixMode((int)5890);
                    FMLClientHandler.instance().getClient().renderEngine.bindTexture(sigil.getBackgroundImage());
                    GlStateManager.loadIdentity();
                    GlStateManager.matrixMode((int)5888);
                    for (pass = 0; pass < pos.getPassess(); ++pass) {
                        GlStateManager.pushMatrix();
                        x = pos.getSourceX(pass);
                        y = pos.getSourceY(pass);
                        xEnd = pos.getXEnd(pass);
                        yEnd = pos.getYEnd(pass);
                        flipColours = pos.getAltColours(pass);
                        if (!flipColours) {
                            GlStateManager.color((float)colourIconSecondary[0], (float)colourIconSecondary[1], (float)colourIconSecondary[2]);
                        } else {
                            GlStateManager.color((float)colourIconPrimary[0], (float)colourIconPrimary[1], (float)colourIconPrimary[2]);
                        }
                        HeraldryArmourModel.renderTexturedQuad(x, yEnd, xEnd, y);
                        GlStateManager.popMatrix();
                    }
                    GlStateManager.popMatrix();
                }
                GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
                GlStateManager.matrixMode((int)5890);
                GlStateManager.depthMask((boolean)true);
                GlStateManager.loadIdentity();
                GlStateManager.matrixMode((int)5888);
                GlStateManager.enableLighting();
                GlStateManager.disableBlend();
                GlStateManager.depthFunc((int)515);
            }
            GlStateManager.popMatrix();
        }
    }

    public static void renderTexturedQuad(float par1, float par2, float par3, float par4) {
        Tessellator par0Tessellator = Tessellator.getInstance();
        WorldRenderer renderer = par0Tessellator.getWorldRenderer();
        renderer.begin(7, DefaultVertexFormats.ITEM);
        renderer.pos(0.0, 0.0, 0.0).tex((double)par1, (double)par4).normal(0.0f, 0.0f, 1.0f).endVertex();
        renderer.pos(1.0, 0.0, 0.0).tex((double)par3, (double)par4).normal(0.0f, 0.0f, 1.0f).endVertex();
        renderer.pos(1.0, 1.0, 0.0).tex((double)par3, (double)par2).normal(0.0f, 0.0f, 1.0f).endVertex();
        renderer.pos(0.0, 1.0, 0.0).tex((double)par1, (double)par2).normal(0.0f, 0.0f, 1.0f).endVertex();
        par0Tessellator.draw();
    }

    public void renderHelmDecoration(float rot, byte style, int pass) {
        GlStateManager.pushMatrix();
        GlStateManager.translate((float)0.0f, (float)this.helmOffset, (float)0.0f);
        switch (style) {
            case 0: {
                break;
            }
            case 1: {
                GlStateManager.pushMatrix();
                this.bipedHead.postRender(0.0625f);
                GlStateManager.rotate((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GlStateManager.rotate((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GlStateManager.translate((float)-1.1875f, (float)0.5f, (float)0.03125f);
                HeraldryArmourModel.renderItemIn2D(1.0f, 0.75f, 0.5f);
                GlStateManager.popMatrix();
                break;
            }
            case 2: {
                if (pass == 0) {
                    GlStateManager.pushMatrix();
                    this.bipedHead.postRender(0.0625f);
                    GlStateManager.rotate((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                    GlStateManager.rotate((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                    GlStateManager.translate((float)-0.6875f, (float)0.0625f, (float)0.03125f);
                    HeraldryArmourModel.renderItemIn2D(0.75f, 0.5f, 0.5f);
                    GlStateManager.popMatrix();
                    break;
                }
                GlStateManager.pushMatrix();
                this.bipedHead.postRender(0.0625f);
                GlStateManager.rotate((float)90.0f, (float)0.0f, (float)1.0f, (float)0.0f);
                GlStateManager.rotate((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GlStateManager.translate((float)-0.6875f, (float)0.0625f, (float)0.0625f);
                GlStateManager.scale((float)1.0f, (float)1.0f, (float)2.0f);
                HeraldryArmourModel.renderItemIn2D(0.75f, 0.5f, 0.5f);
                GlStateManager.scale((float)1.0f, (float)1.0f, (float)0.5f);
                GlStateManager.popMatrix();
                break;
            }
            case 3: {
                GlStateManager.pushMatrix();
                this.bipedHead.postRender(0.0625f);
                GlStateManager.rotate((float)180.0f, (float)1.0f, (float)0.0f, (float)0.0f);
                GlStateManager.scale((float)1.25f, (float)0.5f, (float)1.25f);
                GlStateManager.translate((float)-0.5f, (float)0.875f, (float)0.03125f);
                HeraldryArmourModel.renderItemIn2D(0.5f, 0.25f, 0.25f);
                GlStateManager.scale((float)0.8f, (float)2.0f, (float)0.8f);
                GlStateManager.popMatrix();
            }
        }
        GlStateManager.translate((float)0.0f, (float)0.0f, (float)(-this.helmOffset));
        GlStateManager.popMatrix();
    }

    public static void renderItemIn2D(float p_78439_1_, float p_78439_3_, float p_78439_4_) {
        float f9;
        float f8;
        float f7;
        int k;
        Tessellator tess = Tessellator.getInstance();
        WorldRenderer p_78439_0_ = tess.getWorldRenderer();
        p_78439_0_.begin(7, DefaultVertexFormats.ITEM);
        p_78439_0_.pos(0.0, 0.0, 0.0).tex((double)p_78439_1_, (double)p_78439_4_).normal(0.0f, 0.0f, 1.0f).endVertex();
        p_78439_0_.pos(1.0, 0.0, 0.0).tex((double)p_78439_3_, (double)p_78439_4_).normal(0.0f, 0.0f, 1.0f).endVertex();
        p_78439_0_.pos(1.0, 1.0, 0.0).tex((double)p_78439_3_, 0.0).normal(0.0f, 0.0f, 1.0f).endVertex();
        p_78439_0_.pos(0.0, 1.0, 0.0).tex((double)p_78439_1_, 0.0).normal(0.0f, 0.0f, 1.0f).endVertex();
        tess.draw();
        p_78439_0_.begin(7, DefaultVertexFormats.ITEM);
        p_78439_0_.pos(0.0, 1.0, -0.0625).tex((double)p_78439_1_, 0.0).normal(0.0f, 0.0f, -1.0f).endVertex();
        p_78439_0_.pos(1.0, 1.0, -0.0625).tex((double)p_78439_3_, 0.0).normal(0.0f, 0.0f, -1.0f).endVertex();
        p_78439_0_.pos(1.0, 0.0, -0.0625).tex((double)p_78439_3_, (double)p_78439_4_).normal(0.0f, 0.0f, -1.0f).endVertex();
        p_78439_0_.pos(0.0, 0.0, -0.0625).tex((double)p_78439_1_, (double)p_78439_4_).normal(0.0f, 0.0f, -1.0f).endVertex();
        tess.draw();
        float f5 = 0.5f * (p_78439_1_ - p_78439_3_) / 64.0f;
        float f6 = 0.5f * p_78439_4_ / 32.0f;
        p_78439_0_.begin(7, DefaultVertexFormats.ITEM);
        for (k = 0; k < 64; ++k) {
            f7 = (float)k / 64.0f;
            f8 = p_78439_1_ + (p_78439_3_ - p_78439_1_) * f7 - f5;
            p_78439_0_.pos((double)f7, 0.0, -0.0625).tex((double)f8, (double)p_78439_4_).normal(-1.0f, 0.0f, 0.0f).endVertex();
            p_78439_0_.pos((double)f7, 0.0, 0.0).tex((double)f8, (double)p_78439_4_).normal(-1.0f, 0.0f, 0.0f).endVertex();
            p_78439_0_.pos((double)f7, 1.0, 0.0).tex((double)f8, 0.0).normal(-1.0f, 0.0f, 0.0f).endVertex();
            p_78439_0_.pos((double)f7, 1.0, -0.0625).tex((double)f8, 0.0).normal(-1.0f, 0.0f, 0.0f).endVertex();
        }
        tess.draw();
        p_78439_0_.begin(7, DefaultVertexFormats.ITEM);
        for (k = 0; k < 64; ++k) {
            f7 = (float)k / 64.0f;
            f8 = p_78439_1_ + (p_78439_3_ - p_78439_1_) * f7 - f5;
            f9 = f7 + 0.015625f;
            p_78439_0_.pos((double)f9, 1.0, -0.0625).tex((double)f8, 0.0).normal(1.0f, 0.0f, 0.0f).endVertex();
            p_78439_0_.pos((double)f9, 1.0, 0.0).tex((double)f8, 0.0).normal(1.0f, 0.0f, 0.0f).endVertex();
            p_78439_0_.pos((double)f9, 0.0, 0.0).tex((double)f8, (double)p_78439_4_).normal(1.0f, 0.0f, 0.0f).endVertex();
            p_78439_0_.pos((double)f9, 0.0, -0.0625).tex((double)f8, (double)p_78439_4_).normal(1.0f, 0.0f, 0.0f).endVertex();
        }
        tess.draw();
        p_78439_0_.begin(7, DefaultVertexFormats.ITEM);
        for (k = 0; k < 32; ++k) {
            f7 = (float)k / 32.0f;
            f8 = p_78439_4_ - p_78439_4_ * f7 - f6;
            f9 = f7 + 0.03125f;
            p_78439_0_.pos(0.0, (double)f9, 0.0).tex((double)p_78439_1_, (double)f8).normal(0.0f, 1.0f, 0.0f).endVertex();
            p_78439_0_.pos(1.0, (double)f9, 0.0).tex((double)p_78439_3_, (double)f8).normal(0.0f, 1.0f, 0.0f).endVertex();
            p_78439_0_.pos(1.0, (double)f9, -0.0625).tex((double)p_78439_3_, (double)f8).normal(0.0f, 1.0f, 0.0f).endVertex();
            p_78439_0_.pos(0.0, (double)f9, -0.0625).tex((double)p_78439_1_, (double)f8).normal(0.0f, 1.0f, 0.0f).endVertex();
        }
        tess.draw();
        p_78439_0_.begin(7, DefaultVertexFormats.ITEM);
        for (k = 0; k < 32; ++k) {
            f7 = (float)k / 32.0f;
            f8 = p_78439_4_ - p_78439_4_ * f7 - f6;
            p_78439_0_.pos(1.0, (double)f7, 0.0).tex((double)p_78439_3_, (double)f8).normal(0.0f, -1.0f, 0.0f).endVertex();
            p_78439_0_.pos(0.0, (double)f7, 0.0).tex((double)p_78439_1_, (double)f8).normal(0.0f, -1.0f, 0.0f).endVertex();
            p_78439_0_.pos(0.0, (double)f7, -0.0625).tex((double)p_78439_1_, (double)f8).normal(0.0f, -1.0f, 0.0f).endVertex();
            p_78439_0_.pos(1.0, (double)f7, -0.0625).tex((double)p_78439_3_, (double)f8).normal(0.0f, -1.0f, 0.0f).endVertex();
        }
        tess.draw();
    }
}

