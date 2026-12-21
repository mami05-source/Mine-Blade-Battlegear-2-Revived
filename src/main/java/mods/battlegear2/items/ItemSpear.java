/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Multimap
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.entity.ai.attributes.AttributeModifier
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.client.event.RenderPlayerEvent
 *  net.minecraftforge.fml.common.registry.GameRegistry
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package mods.battlegear2.items;

import com.google.common.collect.Multimap;
import mods.battlegear2.api.IBackSheathedRender;
import mods.battlegear2.api.shield.IShield;
import mods.battlegear2.items.TwoHandedWeapon;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemSpear
extends TwoHandedWeapon
implements IBackSheathedRender {
    private final int mounted_extra_damage;
    private final float reach;

    public ItemSpear(Item.ToolMaterial material, String name, int mount, float reach) {
        super(material, name);
        this.mounted_extra_damage = mount;
        this.reach = reach;
        this.baseDamage -= 2.0f;
        GameRegistry.registerItem((Item)this, (String)this.name);
    }

    @Override
    public boolean allowOffhand(ItemStack mainhand, ItemStack offhand, EntityPlayer player) {
        return super.allowOffhand(mainhand, offhand, player) || offhand.getItem() instanceof IShield;
    }

    @Override
    public Multimap getAttributeModifiers(ItemStack stack) {
        Multimap map = super.getAttributeModifiers(stack);
        map.put((Object)extendedReach.getAttributeUnlocalizedName(), (Object)new AttributeModifier(extendReachUUID, "Reach Modifier", (double)this.reach, 0));
        map.put((Object)mountedBonus.getAttributeUnlocalizedName(), (Object)new AttributeModifier(mountedBonusUUID, "Attack Modifier", (double)this.mounted_extra_damage, 0));
        return map;
    }

    @Override
    @SideOnly(value=Side.CLIENT)
    public void preRenderBackSheathed(ItemStack itemStack, int amountOnBack, RenderPlayerEvent event, boolean inMainHand) {
        GlStateManager.rotate((float)180.0f, (float)0.0f, (float)0.0f, (float)1.0f);
    }
}

