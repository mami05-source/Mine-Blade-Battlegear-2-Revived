/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.GuiButton
 *  net.minecraft.client.gui.GuiScreen
 *  net.minecraft.client.resources.I18n
 *  net.minecraftforge.fml.client.FMLClientHandler
 */
package mods.battlegear2.client.gui;

import java.util.List;
import mods.battlegear2.client.gui.BattlegearFakeGUI;
import mods.battlegear2.client.gui.controls.GUITextList;
import mods.battlegear2.client.gui.controls.GuiToggleButton;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.client.FMLClientHandler;

public final class BattlegearConfigGUI
extends GuiScreen {
    private final String[] availableRenderers = BattlegearConfig.renderNames;
    private final GuiScreen parent;
    private GUITextList possibleValues;

    public BattlegearConfigGUI(GuiScreen parent) {
        this.parent = parent;
    }

    public void initGui() {
        int listWidth = 0;
        GUITextList.Box[] renders = new GUITextList.Box[this.availableRenderers.length];
        for (int i = 0; i < this.availableRenderers.length; ++i) {
            String txt = this.availableRenderers[i];
            if (this.fontRendererObj.getStringWidth(txt) > listWidth) {
                listWidth = this.fontRendererObj.getStringWidth(txt);
            }
            renders[i] = new GUITextList.Box(txt, !BattlegearConfig.hasRender(txt));
        }
        this.possibleValues = new GUITextList(this.fontRendererObj, listWidth + 10, this.height / 2, this.height / 2 + 60, this.width / 2, 12, renders);
        this.buttonList.add(new GuiButton(1, this.width / 2 - 75, this.height - 38, I18n.format((String)"gui.done", (Object[])new Object[0])));
        this.buttonList.add(new GuiToggleButton(2, this.width / 2 - 180, this.height / 2 - 100, I18n.format((String)"use.gui.buttons", (Object[])new Object[0]) + ":" + BattlegearConfig.enableGuiButtons, this.fontRendererObj));
        this.buttonList.add(new GuiToggleButton(3, this.width / 2 + 20, this.height / 2 - 100, I18n.format((String)"use.gui.keys", (Object[])new Object[0]) + ":" + BattlegearConfig.enableGUIKeys, this.fontRendererObj));
        this.buttonList.add(new GuiToggleButton(4, this.width / 2 - 180, this.height / 2 - 70, I18n.format((String)"render.quiver.skeleton", (Object[])new Object[0]) + ":" + BattlegearConfig.enableSkeletonQuiver, this.fontRendererObj));
        this.buttonList.add(new GuiToggleButton(5, this.width / 2 + 20, this.height / 2 - 70, I18n.format((String)"render.arrow.bow", (Object[])new Object[0]) + ":" + BattlegearConfig.arrowForceRendered, this.fontRendererObj));
        this.buttonList.add(new GuiToggleButton(6, this.width / 2 - 180, this.height / 2 - 40, BattlegearConfig.forceSheath.format(), this.fontRendererObj));
        this.buttonList.add(new GuiToggleButton(7, this.width / 2 + 20, this.height / 2 + 60, I18n.format((String)"render.hud.forced", (Object[])new Object[0]) + ":" + BattlegearConfig.forceHUD, this.fontRendererObj));
        this.possibleValues.registerScrollButtons(this.buttonList, 8, 9);
        this.buttonList.add(new GuiButton(10, this.width / 2 - 180, this.height / 2 + 60, I18n.format((String)"gui.open.fake", (Object[])new Object[0])));
    }

    protected void actionPerformed(GuiButton button) {
        if (button.enabled) {
            if (button.id == 1) {
                FMLClientHandler.instance().showGuiScreen((Object)this.parent);
            } else if (button.id == 2) {
                BattlegearConfig.enableGuiButtons = !BattlegearConfig.enableGuiButtons;
            } else if (button.id == 3) {
                BattlegearConfig.enableGUIKeys = !BattlegearConfig.enableGUIKeys;
            } else if (button.id == 4) {
                BattlegearConfig.enableSkeletonQuiver = !BattlegearConfig.enableSkeletonQuiver;
            } else if (button.id == 5) {
                BattlegearConfig.arrowForceRendered = !BattlegearConfig.arrowForceRendered;
            } else if (button.id == 6) {
                BattlegearConfig.forceSheath = BattlegearConfig.forceSheath.next();
                button.displayString = BattlegearConfig.forceSheath.format();
            } else if (button.id == 7) {
                BattlegearConfig.forceHUD = !BattlegearConfig.forceHUD;
            } else if (button.id == 10) {
                FMLClientHandler.instance().showGuiScreen((Object)new BattlegearFakeGUI(this.parent));
            }
            if (button instanceof GuiToggleButton) {
                ((GuiToggleButton)button).toggleDisplayString();
            } else {
                this.possibleValues.actionPerformed(button);
            }
        }
    }

    public void drawScreen(int par1, int par2, float par3) {
        this.drawDefaultBackground();
        this.drawCenteredString(this.fontRendererObj, I18n.format((String)"config.battlegear.title", (Object[])new Object[0]), this.width / 2, this.height / 2 - 115, 0xFFFFFF);
        this.drawCenteredString(this.fontRendererObj, I18n.format((String)"config.battlegear.category", (Object[])new Object[0]), this.width / 2, this.height / 2 - 15, 0xFFFFFF);
        this.fontRendererObj.drawSplitString(I18n.format((String)"config.battlegear.warn", (Object[])new Object[0]), this.width / 2 + 60, this.height / 2 + 20, this.width / 2 - 60, 0xFFFFFF);
        this.possibleValues.drawScreen(par1, par2, par3);
        super.drawScreen(par1, par2, par3);
    }

    public void onGuiClosed() {
        super.onGuiClosed();
        List<String> temp = this.possibleValues.getActivated();
        String[] disabled = temp.toArray(new String[temp.size()]);
        BattlegearConfig.refreshConfig(disabled);
    }
}

