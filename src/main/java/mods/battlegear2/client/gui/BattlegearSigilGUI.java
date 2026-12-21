/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.inventory.GuiContainer
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.client.renderer.vertex.DefaultVertexFormats
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.Container
 *  net.minecraft.util.ResourceLocation
 *  net.minecraft.util.StatCollector
 */
package mods.battlegear2.client.gui;

import java.io.IOException;
import mods.battlegear2.Battlegear;
import mods.battlegear2.api.heraldry.HeraldryData;
import mods.battlegear2.api.heraldry.RefreshableTexture;
import mods.battlegear2.client.BattlegearClientEvents;
import mods.battlegear2.client.gui.controls.GUICrestElementList;
import mods.battlegear2.client.gui.controls.GuiColourPicker;
import mods.battlegear2.client.gui.controls.GuiColourToggleButton;
import mods.battlegear2.client.gui.controls.GuiPatternScrollList;
import mods.battlegear2.client.gui.controls.GuiToggleButton;
import mods.battlegear2.client.gui.controls.IControlListener;
import mods.battlegear2.client.renderer.HeraldryCrestItemRenderer;
import mods.battlegear2.gui.ContainerHeraldry;
import mods.battlegear2.packet.BattlegearGUIPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;

public class BattlegearSigilGUI
extends GuiContainer {
    private static final int ADD = 0;
    private static final int REMOVE = 1;
    private static final int PATTERN = 2;
    private static final int PAT_COL_1 = 3;
    private static final int PAT_COL_2 = 4;
    private static final int PAT_COL_3 = 5;
    private static final int COL_SELECT_PAT = 6;
    private static final int[] PAT_BUTTONS = new int[]{2, 3, 4, 5};
    private static int RES = 32;
    private GUICrestElementList elementList;
    private int selectedIndex;
    private HeraldryData currentData = HeraldryData.getDefault();
    private GuiButton addButton;
    private GuiButton removeButton;
    private GuiToggleButton[] patternToggleButtons;
    private GuiColourPicker colourPickerPattern;
    private GuiPatternScrollList scrollListPattern;
    private final RefreshableTexture currentCrest = new RefreshableTexture(RES, RES);
    private boolean crestDirty = true;

    public BattlegearSigilGUI(EntityPlayer entityPlayer, boolean isRemote) {
        super((Container)new ContainerHeraldry(entityPlayer.inventory, !isRemote, entityPlayer));
    }

    public void initGui() {
        int i;
        super.initGui();
        this.buttonList.clear();
        this.elementList = new GUICrestElementList(this, 125, (this.width - 125) / 2);
        this.addButton = new GuiButton(0, (this.width - 125) / 2 + 2, 5, 60, 20, StatCollector.translateToLocal((String)"gui.sigil.add"));
        this.removeButton = new GuiButton(1, (this.width - 125) / 2 + 63, 5, 60, 20, StatCollector.translateToLocal((String)"gui.sigil.remove"));
        this.buttonList.add(this.addButton);
        this.buttonList.add(this.removeButton);
        this.addButton.enabled = this.elementList.getSize() < 7;
        this.removeButton.enabled = this.selectedIndex != 0;
        this.patternToggleButtons = new GuiToggleButton[PAT_BUTTONS.length];
        int prevIndexSelected = 0;
        for (i = 0; i < this.patternToggleButtons.length; ++i) {
            if (this.patternToggleButtons[i] == null || !this.patternToggleButtons[i].getSelected()) continue;
            prevIndexSelected = i;
        }
        this.patternToggleButtons[0] = new GuiToggleButton(PAT_BUTTONS[0], (this.width + 160) / 2, 15, 65, 20, StatCollector.translateToLocal((String)"gui.sigil.pattern"));
        this.patternToggleButtons[0].enabled = this.selectedIndex == 0;
        this.patternToggleButtons[0].visible = this.selectedIndex == 0;
        this.buttonList.add(this.patternToggleButtons[0]);
        for (i = 1; i < this.patternToggleButtons.length; ++i) {
            this.patternToggleButtons[i] = new GuiColourToggleButton(PAT_BUTTONS[i], (this.width + 160) / 2 + 66 + 16 * (i - 1), 18, this.currentData.getColour(i - 1));
            this.patternToggleButtons[i].enabled = this.selectedIndex == 0;
            this.patternToggleButtons[i].visible = this.selectedIndex == 0;
            this.buttonList.add(this.patternToggleButtons[i]);
        }
        this.patternToggleButtons[prevIndexSelected].setSelected(true);
        this.colourPickerPattern = new GuiColourPicker(6, (this.width + 200) / 2, 45, -16777216, 5);
        this.colourPickerPattern.enabled = this.selectedIndex == 0 && !this.patternToggleButtons[0].getSelected();
        this.colourPickerPattern.visible = this.colourPickerPattern.enabled;
        this.colourPickerPattern.addListener(new IControlListener(){

            @Override
            public void actionPreformed(GuiButton button) {
                int selectedToggle = 1;
                for (int i = 1; i < BattlegearSigilGUI.this.patternToggleButtons.length; ++i) {
                    if (!BattlegearSigilGUI.this.patternToggleButtons[i].getSelected()) continue;
                    selectedToggle = i;
                }
                ((GuiColourToggleButton)BattlegearSigilGUI.this.patternToggleButtons[selectedToggle]).setColour(BattlegearSigilGUI.this.colourPickerPattern.getRGB());
                BattlegearSigilGUI.this.currentData.setColour(selectedToggle - 1, BattlegearSigilGUI.this.colourPickerPattern.getRGB());
                BattlegearSigilGUI.this.elementList.markDirty(0);
                BattlegearSigilGUI.this.crestDirty = true;
            }
        });
        this.buttonList.add(this.colourPickerPattern);
        this.scrollListPattern = new GuiPatternScrollList(this, 125, 45, this.height - 32, (this.width + 160) / 2);
        BattlegearClientEvents.onOpenGui(this.buttonList, this.guiLeft - 100, 5);
    }

    public FontRenderer getFontRenderer() {
        return this.fontRendererObj;
    }

    private void enableButtons() {
        this.removeButton.enabled = this.selectedIndex != 0;
        for (int i = 0; i < this.patternToggleButtons.length; ++i) {
            this.patternToggleButtons[i].enabled = this.selectedIndex == 0;
            this.patternToggleButtons[i].visible = this.selectedIndex == 0;
        }
        this.colourPickerPattern.enabled = this.colourPickerPattern.visible = this.selectedIndex == 0 & !this.patternToggleButtons[0].getSelected();
        this.addButton.enabled = this.elementList.getSize() < 7;
        this.scrollListPattern.drawList = this.selectedIndex == 0 & this.patternToggleButtons[0].getSelected();
    }

    public void select(int index) {
        this.selectedIndex = index;
        this.enableButtons();
        this.crestDirty = true;
    }

    public int getSelectedIndex() {
        return this.selectedIndex;
    }

    public void drawScreen(int par1, int par2, float par3) {
        this.drawDefaultBackground();
        if (this.elementList != null) {
            this.elementList.drawScreen(par1, par2, par3);
        }
        if (this.scrollListPattern != null) {
            this.scrollListPattern.drawScreen(par1, par2, par3);
        }
        this.drawButtonControlPanel();
        super.drawScreen(par1, par2, par3);
        this.drawCrest();
    }

    protected void drawGuiContainerBackgroundLayer(float f, int i, int j) {
    }

    private void drawButtonControlPanel() {
        BattlegearSigilGUI.drawRect((int)((this.width + 150) / 2), (int)0, (int)((this.width + 400) / 2), (int)this.height, (int)0x44000000);
    }

    public HeraldryData getCurrentData() {
        return this.currentData;
    }

    public void actionPerformed(GuiButton button) throws IOException {
        super.actionPerformed(button);
        this.crestDirty = true;
        switch (button.id) {
            case 0: {
                this.elementList.addNewCrest();
                break;
            }
            case 1: {
                this.elementList.removeCrest(this.selectedIndex);
                this.select(this.selectedIndex - 1);
                break;
            }
            case 2: 
            case 3: 
            case 4: 
            case 5: {
                for (int i = 0; i < this.patternToggleButtons.length; ++i) {
                    this.patternToggleButtons[i].setSelected(button.id == this.patternToggleButtons[i].id);
                }
                this.colourPickerPattern.visible = button.id != 2;
                boolean bl = this.colourPickerPattern.enabled = button.id != 2;
                if (button.id == 2) break;
                this.colourPickerPattern.selectColour(((GuiColourToggleButton)button).getColour());
                break;
            }
        }
        this.enableButtons();
    }

    public void markAllDirty() {
        for (int i = 0; i < 7; ++i) {
            this.elementList.markDirty(i);
        }
        this.scrollListPattern.markAllDirty();
        this.crestDirty = true;
    }

    private void drawCrest() {
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        Minecraft.getMinecraft().renderEngine.bindTexture(HeraldryCrestItemRenderer.map_overlay);
        this.drawTexturedModalRect((this.width - 400) / 2, 50, 128, 128, 0, 0, 1, 1);
        if (this.crestDirty) {
            this.currentCrest.refreshWith(this.currentData, true);
            this.crestDirty = false;
        }
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f);
        GlStateManager.enableBlend();
        GlStateManager.blendFunc((int)1, (int)771);
        GlStateManager.disableAlpha();
        this.currentCrest.updateDynamicTexture();
        ResourceLocation rl = Minecraft.getMinecraft().getTextureManager().getDynamicTextureLocation("gui_crest", (DynamicTexture)this.currentCrest);
        Minecraft.getMinecraft().getTextureManager().bindTexture(rl);
        this.drawTexturedModalRect((this.width - 400) / 2 + 16, 66, 96, 96, 0, 0, 1, 1);
        GlStateManager.enableAlpha();
        GlStateManager.disableBlend();
    }

    public void drawTexturedModalRect(int x, int y, int width, int height, int tex_x, int tex_y, int tex_width, int tex_height) {
        Tessellator tessellator = Tessellator.getInstance();
        tessellator.getWorldRenderer().begin(7, DefaultVertexFormats.POSITION_TEX);
        tessellator.getWorldRenderer().pos((double)x, (double)(y + height), (double)this.zLevel).tex((double)tex_x, (double)(tex_y + tex_height)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)(y + height), (double)this.zLevel).tex((double)(tex_x + tex_width), (double)(tex_y + tex_height)).endVertex();
        tessellator.getWorldRenderer().pos((double)(x + width), (double)y, (double)this.zLevel).tex((double)(tex_x + tex_width), (double)tex_y).endVertex();
        tessellator.getWorldRenderer().pos((double)x, (double)y, (double)this.zLevel).tex((double)tex_x, (double)tex_y).endVertex();
        tessellator.draw();
    }

    public static void open(EntityPlayer player) {
        Battlegear.packetHandler.sendPacketToServer(new BattlegearGUIPacket(2).generatePacket());
    }
}

