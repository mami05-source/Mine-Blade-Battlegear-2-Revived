/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.util.ResourceLocation
 */
package mods.battlegear2.client.gui.controls;

import mods.battlegear2.api.heraldry.HeraldryData;
import mods.battlegear2.api.heraldry.PatternStore;
import mods.battlegear2.api.heraldry.RefreshableTexture;
import mods.battlegear2.client.gui.BattlegearSigilGUI;
import mods.battlegear2.client.gui.controls.GUIScrollList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

public class GuiPatternScrollList
extends GUIScrollList {
    private RefreshableTexture[] dynamicTextures;
    private boolean dirtyTextures = true;
    BattlegearSigilGUI parent;

    public GuiPatternScrollList(BattlegearSigilGUI parent, int width, int top, int bottom, int left) {
        super(width, top + 20, bottom - 20, left, 20);
        this.parent = parent;
        this.dynamicTextures = new RefreshableTexture[PatternStore.DEFAULT.patterns.get(parent.getCurrentData().getPatternIndex()).length];
        for (int i = 0; i < this.dynamicTextures.length; ++i) {
            this.dynamicTextures[i] = new RefreshableTexture(32, 32);
        }
    }

    public void markAllDirty() {
        this.dirtyTextures = true;
    }

    @Override
    protected int getSize() {
        return PatternStore.DEFAULT.patterns.get(this.parent.getCurrentData().getPatternIndex()).length;
    }

    @Override
    protected void elementClicked(int index, boolean doubleClick) {
        this.parent.getCurrentData().setPattern(index);
        this.parent.markAllDirty();
    }

    @Override
    protected boolean isSelected(int index) {
        return index == this.parent.getCurrentData().getPattern();
    }

    @Override
    protected void drawBackground() {
        GuiPatternScrollList.drawRect(this.left, this.top - 20, this.left + this.listWidth, this.bottom + 20, -1442840576);
        GuiPatternScrollList.drawRect(this.left, this.parent.height, this.left + this.listWidth, 0, 0x44000000);
    }

    @Override
    protected void drawSlot(int var1, int var2, int var3, int var4, Tessellator var5) {
        if (this.dirtyTextures) {
            HeraldryData heraldryData = this.parent.getCurrentData().clone();
            for (int i = 0; i < this.dynamicTextures.length; ++i) {
                heraldryData.setPattern(i);
                this.dynamicTextures[i].refreshWith(heraldryData, true);
            }
            this.dirtyTextures = false;
        }
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((int)1, (int)771);
        GlStateManager.disableAlpha();
        this.dynamicTextures[var1].updateDynamicTexture();
        ResourceLocation rl = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("gui_dynamic_pattern_" + var1, (DynamicTexture)this.dynamicTextures[var1]);
        Minecraft.getMinecraft().getTextureManager().bindTexture(rl);
        this.drawTexturedModalRect(var5, var2 - this.listWidth / 2 - 8, var3, 16, 16, 0);
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
    }
}

