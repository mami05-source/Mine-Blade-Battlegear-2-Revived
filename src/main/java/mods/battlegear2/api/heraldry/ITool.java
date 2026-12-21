/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.util.ResourceLocation
 */
package mods.battlegear2.api.heraldry;

import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public interface ITool {
    public String getToolName();

    public ResourceLocation getToolImage();

    public void drawOverlay(int var1, int var2, int[] var3, DynamicTexture var4, int var5, boolean var6);

    public void draw(int var1, int var2, int[] var3, int var4, boolean var5);
}

