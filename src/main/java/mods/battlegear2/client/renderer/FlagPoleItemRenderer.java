/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.IIcon
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  net.minecraftforge.client.IItemRenderer$ItemRendererHelper
 *  org.lwjgl.opengl.GL11
 */
package mods.battlegear2.client.renderer;

import mods.battlegear2.heraldry.BlockFlagPole;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class FlagPoleItemRenderer
implements IItemRenderer {
    private BlockFlagPole pole;
    private Item itemCache;

    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return type != IItemRenderer.ItemRenderType.FIRST_PERSON_MAP;
    }

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack item, IItemRenderer.ItemRendererHelper helper) {
        return helper == IItemRenderer.ItemRendererHelper.ENTITY_BOBBING || helper == IItemRenderer.ItemRendererHelper.ENTITY_ROTATION;
    }

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        int poleType = item.getItemDamage();
        if (this.pole == null || item.getItem() != this.itemCache) {
            this.itemCache = item.getItem();
            Block temp = Block.getBlockFromItem((Item)this.itemCache);
            if (temp instanceof BlockFlagPole) {
                this.pole = (BlockFlagPole)temp;
            } else {
                return;
            }
        }
        IIcon icon = this.pole.getIcon(2, poleType);
        Tessellator tess = Tessellator.instance;
        float[] dims = new float[5];
        for (int i = 0; i < 5; ++i) {
            dims[i] = this.pole.getTextDim(poleType, i);
        }
        float size = 1.5f;
        switch (type) {
            case ENTITY: {
                size = 1.0f;
                GL11.glTranslatef((float)-0.5f, (float)0.0f, (float)0.0f);
                if (item.isOnItemFrame()) {
                    GL11.glTranslatef((float)0.0f, (float)-0.25f, (float)0.0f);
                    size = 0.75f;
                }
            }
            case EQUIPPED: {
                tess.startDrawingQuads();
                tess.addVertexWithUV(0.4375, (double)size, 0.0, (double)icon.getInterpolatedU((double)dims[0]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(0.5625, (double)size, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(0.5625, 0.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(0.4375, 0.0, 0.0, (double)icon.getInterpolatedU((double)dims[0]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.draw();
                tess.startDrawingQuads();
                tess.addVertexWithUV(0.4375, 0.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(0.4375, 0.0, 0.125, (double)icon.getInterpolatedU((double)dims[2]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(0.4375, (double)size, 0.125, (double)icon.getInterpolatedU((double)dims[2]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(0.4375, (double)size, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.draw();
                tess.startDrawingQuads();
                tess.addVertexWithUV(0.4375, 0.0, 0.125, (double)icon.getInterpolatedU((double)dims[2]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(0.5625, 0.0, 0.125, (double)icon.getInterpolatedU((double)dims[3]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(0.5625, (double)size, 0.125, (double)icon.getInterpolatedU((double)dims[3]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(0.4375, (double)size, 0.125, (double)icon.getInterpolatedU((double)dims[2]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.draw();
                tess.startDrawingQuads();
                tess.addVertexWithUV(0.5625, (double)size, 0.0, (double)icon.getInterpolatedU((double)dims[3]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(0.5625, (double)size, 0.125, (double)icon.getInterpolatedU((double)dims[4]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(0.5625, 0.0, 0.125, (double)icon.getInterpolatedU((double)dims[4]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(0.5625, 0.0, 0.0, (double)icon.getInterpolatedU((double)dims[3]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.draw();
                icon = this.pole.getIcon(0, poleType);
                tess.startDrawingQuads();
                tess.addVertexWithUV(0.4375, 0.0, 0.0, (double)icon.getInterpolatedU(6.0), (double)icon.getInterpolatedV(6.0));
                tess.addVertexWithUV(0.5625, 0.0, 0.0, (double)icon.getInterpolatedU(10.0), (double)icon.getInterpolatedV(6.0));
                tess.addVertexWithUV(0.5625, 0.0, 0.125, (double)icon.getInterpolatedU(10.0), (double)icon.getInterpolatedV(10.0));
                tess.addVertexWithUV(0.4375, 0.0, 0.125, (double)icon.getInterpolatedU(6.0), (double)icon.getInterpolatedV(10.0));
                tess.draw();
                tess.startDrawingQuads();
                tess.addVertexWithUV(0.5625, (double)size, 0.0, (double)icon.getInterpolatedU(6.0), (double)icon.getInterpolatedV(6.0));
                tess.addVertexWithUV(0.4375, (double)size, 0.0, (double)icon.getInterpolatedU(10.0), (double)icon.getInterpolatedV(6.0));
                tess.addVertexWithUV(0.4375, (double)size, 0.125, (double)icon.getInterpolatedU(10.0), (double)icon.getInterpolatedV(10.0));
                tess.addVertexWithUV(0.5625, (double)size, 0.125, (double)icon.getInterpolatedU(6.0), (double)icon.getInterpolatedV(10.0));
                tess.draw();
                break;
            }
            case EQUIPPED_FIRST_PERSON: {
                tess.startDrawingQuads();
                tess.addVertexWithUV(0.4375, 1.0, 0.0, (double)icon.getInterpolatedU((double)dims[0]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(0.5625, 1.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(0.5625, 0.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(0.4375, 0.0, 0.0, (double)icon.getInterpolatedU((double)dims[0]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.draw();
                tess.startDrawingQuads();
                tess.addVertexWithUV(0.4375, 0.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(0.4375, 0.0, 0.125, (double)icon.getInterpolatedU((double)dims[2]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(0.4375, 1.0, 0.125, (double)icon.getInterpolatedU((double)dims[2]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(0.4375, 1.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.draw();
                break;
            }
            case INVENTORY: {
                tess.startDrawingQuads();
                tess.addVertexWithUV(6.0, 13.0, 0.0, (double)icon.getInterpolatedU((double)dims[0]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(8.0, 15.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(8.0, 5.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.addVertexWithUV(6.0, 3.0, 0.0, (double)icon.getInterpolatedU((double)dims[0]), (double)icon.getInterpolatedV((double)dims[0]));
                tess.draw();
                tess.startDrawingQuads();
                tess.addVertexWithUV(10.0, 3.0, 0.0, (double)icon.getInterpolatedU((double)dims[2]), (double)icon.getInterpolatedV(0.0));
                tess.addVertexWithUV(8.0, 5.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV(0.0));
                tess.addVertexWithUV(8.0, 15.0, 0.0, (double)icon.getInterpolatedU((double)dims[1]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.addVertexWithUV(10.0, 13.0, 0.0, (double)icon.getInterpolatedU((double)dims[2]), (double)icon.getInterpolatedV((double)dims[4]));
                tess.draw();
                icon = this.pole.getIcon(0, poleType);
                tess.startDrawingQuads();
                tess.addVertexWithUV(8.0, 2.0, 0.0, (double)icon.getInterpolatedU(6.0), (double)icon.getInterpolatedV(10.0));
                tess.addVertexWithUV(6.0, 3.0, 0.0, (double)icon.getInterpolatedU(10.0), (double)icon.getInterpolatedV(10.0));
                tess.addVertexWithUV(8.0, 5.0, 0.0, (double)icon.getInterpolatedU(10.0), (double)icon.getInterpolatedV(6.0));
                tess.addVertexWithUV(10.0, 3.0, 0.0, (double)icon.getInterpolatedU(6.0), (double)icon.getInterpolatedV(6.0));
                tess.draw();
            }
        }
    }
}

