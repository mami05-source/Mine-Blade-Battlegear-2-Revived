/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Multimap
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockLog
 *  net.minecraft.entity.ai.attributes.AttributeModifier
 *  net.minecraft.item.Item
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.common.registry.GameRegistry
 */
package mods.battlegear2.items;

import com.google.common.collect.Multimap;
import mods.battlegear2.items.OneHandedWeapon;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLog;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class ItemWaraxe
extends OneHandedWeapon {
    private final int ignoreDamageAmount;

    public ItemWaraxe(Item.ToolMaterial material, String name, int ignoreDamageAmount) {
        super(material, name);
        this.ignoreDamageAmount = ignoreDamageAmount;
        this.baseDamage -= (float)(1 + ignoreDamageAmount);
        this.setMaxDamage(material.getMaxUses() * 2);
        GameRegistry.registerItem((Item)this, (String)this.name);
    }

    @Override
    public Multimap getAttributeModifiers(ItemStack stack) {
        Multimap map = super.getAttributeModifiers(stack);
        map.put((Object)armourPenetrate.getAttributeUnlocalizedName(), (Object)new AttributeModifier(penetrateArmourUUID, "Attack Modifier", (double)this.ignoreDamageAmount, 0));
        return map;
    }

    @Override
    public boolean canHarvestBlock(Block par1Block) {
        return par1Block instanceof BlockLog;
    }
}

