/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.entity.RenderPlayer
 *  net.minecraft.client.renderer.entity.layers.LayerRenderer
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 */
package mods.battlegear2.client.renderer;

import net.minecraft.client.renderer.entity.RenderPlayer;
import net.minecraft.client.renderer.entity.layers.LayerRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

public abstract class LayerPlayerBase
implements LayerRenderer {
    protected final RenderPlayer renderer;

    public LayerPlayerBase(RenderPlayer livingEntityRendererIn) {
        this.renderer = livingEntityRendererIn;
    }

    public final void doRenderLayer(EntityLivingBase livingbase, float partialLimbSwing, float partialLimbSwingAmount, float partialTicks, float partialTickExisted, float partialRotationYaw, float partialRotationPitch, float scale) {
        if (livingbase instanceof EntityPlayer) {
            this.doRender((EntityPlayer)livingbase, partialTicks, scale);
        }
    }

    protected abstract void doRender(EntityPlayer var1, float var2, float var3);

    public final boolean shouldCombineTextures() {
        return false;
    }
}

