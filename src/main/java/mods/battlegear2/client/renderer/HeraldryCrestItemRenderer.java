/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.entity.RenderItem
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.ResourceLocation
 *  org.lwjgl.opengl.GL11
 */
package mods.battlegear2.client.renderer;

import mods.battlegear2.api.heraldry.HeraldryData;
import mods.battlegear2.api.heraldry.HeraldryTextureSmall;
import mods.battlegear2.api.heraldry.IHeraldryItem;
import mods.battlegear2.api.heraldry.RefreshableTexture;
import mods.battlegear2.client.utils.BattlegearRenderHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class HeraldryCrestItemRenderer {
    private RenderItem itemRenderer;
    public static final ResourceLocation map_overlay = new ResourceLocation("battlegear2", "textures/heraldry/Background.png");

    private void doMapRendering(ItemStack item, HeraldryData heraldryData, IHeraldryItem item1) {
        GL11.glPushMatrix();
        Tessellator tess = Tessellator.getInstance();
        Minecraft.getMinecraft().getTextureManager().bindTexture(map_overlay);
        tess.getWorldRenderer().begin(7, DefaultVertexFormats.ITEM);
        tess.getWorldRenderer().pos(-8.0, 136.0, -0.01).tex(0.0, 1.0).endVertex();
        tess.getWorldRenderer().pos(136.0, 136.0, -0.01).tex(1.0, 1.0).endVertex();
        tess.getWorldRenderer().pos(136.0, -8.0, -0.01).tex(1.0, 0.0).endVertex();
        tess.getWorldRenderer().pos(-8.0, -8.0, -0.01).tex(0.0, 0.0).endVertex();
        tess.draw();
        RefreshableTexture currentCrest = new RefreshableTexture(32, 32);
        currentCrest.refreshWith(heraldryData, false);
        ResourceLocation crestLocation = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("gui_crest", (DynamicTexture)currentCrest);
        Object texture = Minecraft.getMinecraft().getTextureManager().getTexture(crestLocation);
        if (texture == null) {
            texture = new HeraldryTextureSmall(heraldryData);
            Minecraft.getMinecraft().getTextureManager().loadTexture(crestLocation, texture);
        }
        Minecraft.getMinecraft().getTextureManager().bindTexture(crestLocation);
        tess.getWorldRenderer().begin(7, DefaultVertexFormats.ITEM);
        tess.getWorldRenderer().pos(8.0, 120.0, -0.015).tex(0.0, 1.0).endVertex();
        tess.getWorldRenderer().pos(120.0, 120.0, -0.015).tex(1.0, 1.0).endVertex();
        tess.getWorldRenderer().pos(120.0, 8.0, -0.015).tex(1.0, 0.0).endVertex();
        tess.getWorldRenderer().pos(8.0, 8.0, -0.015).tex(0.0, 0.0).endVertex();
        tess.draw();
        GL11.glPopMatrix();
    }

    private void doInventoryRendering(ItemStack item, HeraldryData heraldryData, IHeraldryItem heraldryItem) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(map_overlay);
        BattlegearRenderHelper.renderTexturedQuad(0, 0, this.itemRenderer.zLevel, 16, 16);
        this.itemRenderer.zLevel += 100.0f;
        GL11.glPushMatrix();
        RefreshableTexture currentCrest = new RefreshableTexture(32, 32);
        currentCrest.refreshWith(heraldryData, false);
        ResourceLocation crestLocation = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("gui_crest", (DynamicTexture)currentCrest);
        Object texture = Minecraft.getMinecraft().getTextureManager().getTexture(crestLocation);
        if (texture == null) {
            texture = new HeraldryTextureSmall(heraldryData);
            Minecraft.getMinecraft().getTextureManager().loadTexture(crestLocation, texture);
        }
        Minecraft.getMinecraft().getTextureManager().bindTexture(crestLocation);
        BattlegearRenderHelper.renderTexturedQuad(2, 2, this.itemRenderer.zLevel, 12, 12);
        GL11.glPopMatrix();
        this.itemRenderer.zLevel -= 100.0f;
    }
}

