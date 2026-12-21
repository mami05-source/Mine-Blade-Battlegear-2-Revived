/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.util.ResourceLocation
 */
package mods.battlegear2.client.gui.controls;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.ResourceLocation;

public class GuiToggeableButton
extends GuiButton {
    private ResourceLocation image;
    private List<String> tooltip = new ArrayList<String>(1);

    public GuiToggeableButton(int id, int x, int y, int w, int h, String tooltip, boolean isOn, ResourceLocation image) {
        super(id, x, y, w, h, "");
        this.tooltip.add(tooltip);
        this.image = image;
        this.enabled = !isOn;
    }

    public boolean isOn() {
        return !this.enabled;
    }

    public void setToggle(boolean toggle) {
        this.enabled = !toggle;
    }

    public void drawButton(Minecraft par1Minecraft, int par2, int par3) {
        super.drawButton(par1Minecraft, par2, par3);
        int start_x = (this.width - 16) / 2 + this.xPosition;
        int start_y = (this.height - 16) / 2 + this.yPosition;
        par1Minecraft.getTextureManager().bindTexture(this.image);
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
        this.drawTexturedModalRect(start_x, start_y, 16, 16, 0, 1, 1, -1);
        if (par2 >= this.xPosition && par2 <= this.xPosition + this.width && par3 >= this.yPosition && par3 <= this.yPosition + this.height) {
            this.drawHoveringText(this.tooltip, par2, par3, par1Minecraft.fontRendererObj);
        }
    }

    protected void drawHoveringText(List par1List, int par2, int par3, FontRenderer font) {
        if (!par1List.isEmpty()) {
            GlStateManager.disableRescaleNormal();
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableDepth();
            int k = 0;
            for (String s : par1List) {
                int l = font.getStringWidth(s);
                if (l <= k) continue;
                k = l;
            }
            int i1 = par2 + 12;
            int j1 = par3 - 12;
            int k1 = 8;
            if (par1List.size() > 1) {
                k1 += 2 + (par1List.size() - 1) * 10;
            }
            this.zLevel = 300.0f;
            this.zLevel = 300.0f;
            int l1 = -267386864;
            this.drawGradientRect(i1 - 3, j1 - 4, i1 + k + 3, j1 - 3, l1, l1);
            this.drawGradientRect(i1 - 3, j1 + k1 + 3, i1 + k + 3, j1 + k1 + 4, l1, l1);
            this.drawGradientRect(i1 - 3, j1 - 3, i1 + k + 3, j1 + k1 + 3, l1, l1);
            this.drawGradientRect(i1 - 4, j1 - 3, i1 - 3, j1 + k1 + 3, l1, l1);
            this.drawGradientRect(i1 + k + 3, j1 - 3, i1 + k + 4, j1 + k1 + 3, l1, l1);
            int i2 = 0x505000FF;
            int j2 = (i2 & 0xFEFEFE) >> 1 | i2 & 0xFF000000;
            this.drawGradientRect(i1 - 3, j1 - 3 + 1, i1 - 3 + 1, j1 + k1 + 3 - 1, i2, j2);
            this.drawGradientRect(i1 + k + 2, j1 - 3 + 1, i1 + k + 3, j1 + k1 + 3 - 1, i2, j2);
            this.drawGradientRect(i1 - 3, j1 - 3, i1 + k + 3, j1 - 3 + 1, i2, i2);
            this.drawGradientRect(i1 - 3, j1 + k1 + 2, i1 + k + 3, j1 + k1 + 3, j2, j2);
            for (int k2 = 0; k2 < par1List.size(); ++k2) {
                String s1 = (String)par1List.get(k2);
                font.drawStringWithShadow(s1, (float)i1, (float)j1, -1);
                if (k2 == 0) {
                    j1 += 2;
                }
                j1 += 10;
            }
            this.zLevel = 0.0f;
            this.zLevel = 0.0f;
            GlStateManager.enableDepth();
            RenderHelper.enableStandardItemLighting();
            GlStateManager.enableRescaleNormal();
        }
    }

    public void drawTexturedModalRect(int x, int y, int width, int height, int tex_x, int tex_y, int tex_width, int tex_height) {
        Tessellator tessellator = Tessellator.getInstance();
        tessellator.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
        tessellator.getWorldRenderer().pos((double)(x + 0), (double)(y + height), (double)this.zLevel).tex((double)(tex_x + 0), (double)(tex_y + tex_height)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)(y + height), (double)this.zLevel).tex((double)(tex_x + tex_width), (double)(tex_y + tex_height)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)(y + 0), (double)this.zLevel).tex((double)(tex_x + tex_width), (double)(tex_y + 0)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + 0), (double)(y + 0), (double)this.zLevel).tex((double)(tex_x + 0), (double)(tex_y + 0)).endVertex();
        tessellator.draw();
    }
}

