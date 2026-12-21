/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.ItemRenderer
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.client.renderer.entity.RenderItem
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.IIcon
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  net.minecraftforge.client.IItemRenderer$ItemRendererHelper
 *  org.lwjgl.opengl.GL11
 */
package mods.battlegear2.client.renderer;

import mods.battlegear2.client.utils.BattlegearRenderHelper;
import mods.battlegear2.items.ItemSpear;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class SpearRenderer
implements IItemRenderer {
    private RenderItem itemRenderer;

    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return item != null && item.getItem() instanceof ItemSpear && (type == IItemRenderer.ItemRenderType.INVENTORY || type == IItemRenderer.ItemRenderType.EQUIPPED || type == IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON);
    }

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack item, IItemRenderer.ItemRendererHelper helper) {
        return false;
    }

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        if (this.itemRenderer == null) {
            this.itemRenderer = new RenderItem();
        }
        GL11.glPushMatrix();
        if (type == IItemRenderer.ItemRenderType.EQUIPPED || type == IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON) {
            IIcon icon = item.getIconIndex();
            if (type == IItemRenderer.ItemRenderType.EQUIPPED) {
                GL11.glTranslatef((float)-0.5f, (float)-0.5f, (float)0.0f);
                GL11.glScalef((float)2.0f, (float)2.0f, (float)1.0f);
                icon = ((ItemSpear)item.getItem()).bigIcon;
            }
            Tessellator tessellator = Tessellator.instance;
            ItemRenderer.renderItemIn2D((Tessellator)tessellator, (float)icon.getMaxU(), (float)icon.getMinV(), (float)icon.getMinU(), (float)icon.getMaxV(), (int)icon.getIconWidth(), (int)icon.getIconHeight(), (float)0.0625f);
            if (item.hasEffect(0)) {
                BattlegearRenderHelper.renderEnchantmentEffects((Tessellator)tessellator);
            }
        } else if (type == IItemRenderer.ItemRenderType.INVENTORY) {
            GL11.glColor4f((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
            GL11.glEnable((int)3008);
            this.itemRenderer.renderIcon(0, 0, item.getIconIndex(), 16, 16);
            GL11.glEnable((int)2896);
            GL11.glDisable((int)3008);
            GL11.glDisable((int)3042);
            if (item.hasEffect(0)) {
                this.itemRenderer.renderEffect(Minecraft.getMinecraft().getTextureManager(), 0, 0);
            }
        }
        GL11.glPopMatrix();
    }
}

