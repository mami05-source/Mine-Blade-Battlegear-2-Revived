/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.model.ModelBase
 *  net.minecraft.client.model.ModelRenderer
 *  net.minecraft.client.renderer.GlStateManager
 */
package mods.battlegear2.client.model;

import java.util.Random;
import mods.battlegear2.client.utils.BattlegearRenderHelper;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.client.renderer.GlStateManager;

public class QuiverModel
extends ModelBase {
    private final ModelRenderer body;
    private final ModelRenderer quiverBase;
    private final ModelRenderer quiverRight;
    private final ModelRenderer quiverBottom;
    private final ModelRenderer quiverLeft;
    private final ModelRenderer quiverTop;
    private final float[][] arrowPos = new float[10][3];

    public QuiverModel() {
        Random r = new Random();
        for (int i = 0; i < 10; ++i) {
            this.arrowPos[i] = new float[]{r.nextFloat() * 2.0f / 16.0f, r.nextFloat() * 4.0f, r.nextFloat() * 3.0f / 16.0f};
        }
        this.body = new ModelRenderer((ModelBase)this, 16, 16).addBox(-4.0f, 0.0f, -2.0f, 8, 12, 4);
        this.quiverBase = new ModelRenderer((ModelBase)this, 0, 0).addBox(-6.0f, 1.0f, 2.0f, 8, 4, 3);
        this.quiverBase.rotateAngleZ = -0.7853982f;
        this.quiverRight = new ModelRenderer((ModelBase)this, 0, 16).addBox(-0.6f, 0.1f, 0.0f, 1, 2, 3);
        this.quiverRight.setRotationPoint(-3.0f, 5.0f, 2.0f);
        this.quiverRight.rotateAngleZ = 0.2617994f;
        this.quiverBottom = new ModelRenderer((ModelBase)this, 0, 11).addBox(0.0f, 0.0f, 0.0f, 2, 2, 3);
        this.quiverBottom.setRotationPoint(-2.7f, 5.5f, 2.0f);
        this.quiverBottom.rotateAngleZ = 0.7853982f;
        this.quiverLeft = new ModelRenderer((ModelBase)this, 0, 21).addBox(0.0f, 0.0f, 0.0f, 1, 2, 3);
        this.quiverLeft.setRotationPoint(-2.7f, 8.3f, 2.0f);
        this.quiverLeft.rotateAngleZ = -1.832596f;
        this.quiverTop = new ModelRenderer((ModelBase)this, 0, 7).addBox(1.0f, -3.0f, 0.0f, 4, 1, 3);
        this.quiverTop.setRotationPoint(0.0f, 0.0f, 2.0f);
        this.quiverTop.rotateAngleZ = 0.7853982f;
    }

    public void render(int arrowCount, float par7) {
        this.body.render(par7);
        this.quiverBase.render(par7);
        this.quiverRight.render(par7);
        this.quiverBottom.render(par7);
        this.quiverLeft.render(par7);
        this.quiverTop.render(par7);
        for (int i = 0; i < arrowCount && i < this.arrowPos.length; ++i) {
            GlStateManager.pushMatrix();
            this.quiverBase.postRender(par7);
            GlStateManager.translate((float)(-0.875f + this.arrowPos[i][2]), (float)-0.1875f, (float)(0.15625f + this.arrowPos[i][0]));
            BattlegearRenderHelper.renderArrow(true, 0.0f, -this.arrowPos[i][1], 1.0f, 0.0f, 0.0f);
            GlStateManager.popMatrix();
        }
    }
}

