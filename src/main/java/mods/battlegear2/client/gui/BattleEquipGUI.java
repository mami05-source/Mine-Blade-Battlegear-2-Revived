/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.inventory.GuiInventory
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.InventoryEffectRenderer
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.Container
 *  net.minecraft.util.ResourceLocation
 */
package mods.battlegear2.client.gui;

import mods.battlegear2.Battlegear;
import mods.battlegear2.client.ClientProxy;
import mods.battlegear2.gui.ContainerBattle;
import mods.battlegear2.packet.BattlegearGUIPacket;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.InventoryEffectRenderer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.util.ResourceLocation;

public final class BattleEquipGUI
extends InventoryEffectRenderer {
    public static final ResourceLocation resource = new ResourceLocation("battlegear2", "textures/gui/Equip GUI.png");
    public static Class equipTab;
    private float xSize_lo;
    private float ySize_lo;

    public BattleEquipGUI(EntityPlayer entityPlayer, boolean isRemote) {
        super((Container)new ContainerBattle(!isRemote, entityPlayer));
        this.allowUserInput = true;
    }

    public void initGui() {
        super.initGui();
        if (ClientProxy.tconstructEnabled) {
            this.buttonList.clear();
            try {
                if (equipTab == null) {
                    equipTab = Class.forName("mods.battlegear2.client.gui.controls.EquipGearTab");
                }
                ClientProxy.updateTab.invoke(null, this.guiLeft, this.guiTop, equipTab);
                ClientProxy.addTabs.invoke(null, this.buttonList);
            }
            catch (Exception e) {
                ClientProxy.tconstructEnabled = false;
            }
        }
    }

    public void drawScreen(int par1, int par2, float par3) {
        super.drawScreen(par1, par2, par3);
        this.xSize_lo = par1;
        this.ySize_lo = par2;
    }

    protected void drawGuiContainerBackgroundLayer(float par1, int par2, int par3) {
        GlStateManager.color((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        this.mc.renderEngine.bindTexture(resource);
        int var5 = this.guiLeft;
        int var6 = this.guiTop;
        this.drawTexturedModalRect(var5, var6, 0, 0, this.xSize, this.ySize);
        GuiInventory.drawEntityOnScreen((int)(var5 + 31), (int)(var6 + 75), (int)30, (float)((float)(var5 + 51) - this.xSize_lo), (float)((float)(var6 + 75 - 50) - this.ySize_lo), (EntityLivingBase)this.mc.thePlayer);
    }

    public static void open(EntityPlayer player) {
        Battlegear.packetHandler.sendPacketToServer(new BattlegearGUIPacket(1).generatePacket());
    }
}

