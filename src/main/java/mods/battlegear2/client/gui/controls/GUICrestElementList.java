/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.util.StatCollector
 */
package mods.battlegear2.client.gui.controls;

import java.util.ArrayList;
import java.util.List;
import mods.battlegear2.api.heraldry.Crest;
import mods.battlegear2.api.heraldry.RefreshableTexture;
import mods.battlegear2.client.gui.BattlegearSigilGUI;
import mods.battlegear2.client.gui.controls.GUIScrollList;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

public class GUICrestElementList
extends GUIScrollList {
    private BattlegearSigilGUI parent;
    private List<Crest> entries;
    private RefreshableTexture[] dynamicTextures = new RefreshableTexture[7];
    private boolean[] dirtyTextures = new boolean[7];

    public GUICrestElementList(BattlegearSigilGUI parent, int listWidth, int x) {
        super(listWidth, 55, parent.height - 30 - 25, x, 25);
        this.parent = parent;
        this.entries = new ArrayList<Crest>();
        for (int i = 0; i < this.dynamicTextures.length; ++i) {
            this.dynamicTextures[i] = new RefreshableTexture(32, 32);
            this.dirtyTextures[i] = true;
        }
    }

    public void markDirty(int index) {
        this.dirtyTextures[index] = true;
    }

    @Override
    public int getSize() {
        return 1 + this.entries.size();
    }

    public void addNewCrest() {
        this.entries.add(new Crest(new int[]{0, -1}, 0, 16, 4, 4));
    }

    public void removeCrest(int index) {
        this.entries.remove(index - 1);
    }

    @Override
    protected void elementClicked(int index, boolean doubleClick) {
        this.parent.select(index);
    }

    @Override
    protected boolean isSelected(int index) {
        return index == this.parent.getSelectedIndex();
    }

    @Override
    protected void drawBackground() {
        GUICrestElementList.drawRect(this.left, this.top - 25, this.left + this.listWidth, this.bottom + 25, -1442840576);
        GUICrestElementList.drawRect(this.left, this.parent.height, this.left + this.listWidth, 0, 0x44000000);
    }

    @Override
    protected void drawSlot(int listIndex, int var2, int var3, int var4, Tessellator var5) {
        if (this.dirtyTextures[listIndex]) {
            if (listIndex == 0) {
                this.dynamicTextures[0].refreshWith(this.parent.getCurrentData(), true);
            }
            this.dirtyTextures[listIndex] = false;
        }
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((int)1, (int)771);
        GlStateManager.disableAlpha();
        this.dynamicTextures[listIndex].updateDynamicTexture();
        ResourceLocation rl = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("gui_dynamic_sigil_" + listIndex, (DynamicTexture)this.dynamicTextures[listIndex]);
        Minecraft.getMinecraft().getTextureManager().bindTexture(rl);
        this.drawTexturedModalRect(var5, var2 - this.listWidth + 9, var3, 21, 21, 0);
        if (listIndex == 0) {
            this.parent.getFontRenderer().drawString(StatCollector.translateToLocal((String)"gui.sigil.pattern"), var2 - this.listWidth + 9 + 25, var3 + 4, this.isSelected(listIndex) ? -256 : -1);
        } else {
            this.parent.getFontRenderer().drawString(StatCollector.translateToLocal((String)"gui.sigil.crest") + " " + listIndex, var2 - this.listWidth + 9 + 25, var3 + 4, this.isSelected(listIndex) ? -256 : -1);
        }
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
    }
}

