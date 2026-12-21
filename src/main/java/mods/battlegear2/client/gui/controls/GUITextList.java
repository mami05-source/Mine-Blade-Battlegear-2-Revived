/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 */
package mods.battlegear2.client.gui.controls;

import java.util.ArrayList;
import java.util.List;
import mods.battlegear2.client.gui.controls.GUIScrollList;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;

public class GUITextList
extends GUIScrollList {
    private final Box[] texts;
    private final FontRenderer font;

    public GUITextList(FontRenderer font, int width, int top, int bottom, int left, int entryHeight, Box[] texts) {
        super(width, top, bottom, left, entryHeight);
        this.font = font;
        this.texts = texts;
    }

    @Override
    protected int getSize() {
        return this.texts.length;
    }

    @Override
    protected void elementClicked(int index, boolean doubleClick) {
        if (!doubleClick) {
            this.texts[index].isActivated = !this.texts[index].isActivated;
        }
    }

    @Override
    protected boolean isSelected(int index) {
        return this.texts[index].isActivated;
    }

    @Override
    protected void drawBackground() {
        GUITextList.drawRect(this.left, this.top, this.left + this.listWidth, this.bottom, -1442840576);
    }

    @Override
    protected void drawSlot(int index, int var2, int var3, int var4, Tessellator var5) {
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((int)1, (int)771);
        GlStateManager.disableAlpha();
        this.font.drawStringWithShadow(this.texts[index].text, (float)this.left, (float)var3, this.isSelected(index) ? 0xE0E0E0 : 0x707070);
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
    }

    public List<String> getActivated() {
        ArrayList<String> data = new ArrayList<String>();
        for (int i = 0; i < this.texts.length; ++i) {
            if (!this.texts[i].isActivated) continue;
            data.add(this.texts[i].text);
        }
        return data;
    }

    public static class Box {
        private final String text;
        public boolean isActivated;

        public Box(String text, boolean activated) {
            this.text = text;
            this.isActivated = activated;
        }
    }
}

