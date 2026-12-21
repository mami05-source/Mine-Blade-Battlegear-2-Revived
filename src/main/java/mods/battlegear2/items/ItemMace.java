/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Multimap
 *  net.minecraft.entity.ai.attributes.AttributeModifier
 *  net.minecraft.item.Item
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.common.registry.GameRegistry
 */
package mods.battlegear2.items;

import com.google.common.collect.Multimap;
import mods.battlegear2.items.OneHandedWeapon;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class ItemMace
extends OneHandedWeapon {
    private float stunChance;

    public ItemMace(Item.ToolMaterial material, String name, float stunChance) {
        super(material, name);
        this.baseDamage -= 1.0f;
        this.stunChance = stunChance;
        this.setMaxDamage(material.getMaxUses() * 2);
        GameRegistry.registerItem((Item)this, (String)this.name);
    }

    @Override
    public Multimap getAttributeModifiers(ItemStack stack) {
        Multimap map = super.getAttributeModifiers(stack);
        map.put((Object)daze.getAttributeUnlocalizedName(), (Object)new AttributeModifier(dazeUUID, "Daze Modifier", (double)this.stunChance, 0));
        return map;
    }
}

