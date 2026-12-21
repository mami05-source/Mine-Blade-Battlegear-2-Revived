/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.ItemRenderer
 *  net.minecraft.client.renderer.Tessellator
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.monster.EntitySkeleton
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.init.Items
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.IIcon
 *  net.minecraftforge.client.IItemRenderer
 *  net.minecraftforge.client.IItemRenderer$ItemRenderType
 *  net.minecraftforge.client.IItemRenderer$ItemRendererHelper
 *  org.lwjgl.opengl.GL11
 */
package mods.battlegear2.client.renderer;

import mods.battlegear2.MobHookContainerClass;
import mods.battlegear2.api.quiver.IArrowContainer2;
import mods.battlegear2.api.quiver.QuiverArrowRegistry;
import mods.battlegear2.client.ClientProxy;
import mods.battlegear2.client.utils.BattlegearRenderHelper;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class BowRenderer
implements IItemRenderer {
    public boolean handleRenderType(ItemStack item, IItemRenderer.ItemRenderType type) {
        return type == IItemRenderer.ItemRenderType.EQUIPPED || type == IItemRenderer.ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    public boolean shouldUseRenderHelper(IItemRenderer.ItemRenderType type, ItemStack item, IItemRenderer.ItemRendererHelper helper) {
        return false;
    }

    public void renderItem(IItemRenderer.ItemRenderType type, ItemStack item, Object ... data) {
        switch (type) {
            case EQUIPPED_FIRST_PERSON: {
                this.renderEquippedBow(item, (EntityLivingBase)data[1], true);
                break;
            }
            case EQUIPPED: {
                this.renderEquippedBow(item, (EntityLivingBase)data[1], false);
            }
        }
    }

    private void renderEquippedBow(ItemStack item, EntityLivingBase entityLivingBase, boolean firstPerson) {
        IIcon icon = item.getIconIndex();
        ItemStack arrowStack = new ItemStack(Items.arrow);
        int drawAmount = -2;
        boolean drawArrows = false;
        if (entityLivingBase instanceof EntityPlayer) {
            ItemStack quiver;
            EntityPlayer player = (EntityPlayer)entityLivingBase;
            int timer = player.getItemInUseDuration();
            if (timer > 0) {
                drawAmount = timer >= 18 ? 2 : (timer > 13 ? 1 : 0);
                drawArrows = true;
            }
            if ((quiver = QuiverArrowRegistry.getArrowContainer(item, (EntityPlayer)entityLivingBase)) != null) {
                arrowStack = ((IArrowContainer2)quiver.getItem()).getStackInSlot(quiver, ((IArrowContainer2)quiver.getItem()).getSelectedSlot(quiver));
            }
            if (drawAmount >= 0) {
                icon = arrowStack != null && QuiverArrowRegistry.isKnownArrow(arrowStack) ? ClientProxy.bowIcons[drawAmount] : Items.bow.getItemIconForUseDuration(drawAmount);
            }
        } else if (entityLivingBase instanceof EntitySkeleton) {
            arrowStack = MobHookContainerClass.INSTANCE.getArrowForMob((EntitySkeleton)entityLivingBase);
            drawArrows = true;
        } else if (entityLivingBase == null || entityLivingBase.equals((Object)BattlegearRenderHelper.dummyEntity)) {
            arrowStack = null;
        }
        if (BattlegearConfig.arrowForceRendered) {
            drawArrows = true;
        }
        Tessellator tessellator = Tessellator.instance;
        ItemRenderer.renderItemIn2D((Tessellator)tessellator, (float)icon.getMaxU(), (float)icon.getMinV(), (float)icon.getMinU(), (float)icon.getMaxV(), (int)icon.getIconWidth(), (int)icon.getIconHeight(), (float)0.0625f);
        if (drawArrows && QuiverArrowRegistry.isKnownArrow(arrowStack)) {
            icon = arrowStack.getIconIndex();
            GL11.glPushMatrix();
            GL11.glTranslatef((float)(-(-3.0f + (float)drawAmount) / 16.0f), (float)(-(-2.0f + (float)drawAmount) / 16.0f), (float)(firstPerson ? -0.03125f : 0.03125f));
            ItemRenderer.renderItemIn2D((Tessellator)tessellator, (float)icon.getMinU(), (float)icon.getMinV(), (float)icon.getMaxU(), (float)icon.getMaxV(), (int)icon.getIconWidth(), (int)icon.getIconHeight(), (float)0.0625f);
            GL11.glPopMatrix();
        }
        if (item.hasEffect(0)) {
            BattlegearRenderHelper.renderEnchantmentEffects((Tessellator)tessellator);
        }
    }
}

