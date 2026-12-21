/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Multimap
 *  net.minecraft.block.Block
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.ai.attributes.AttributeModifier
 *  net.minecraft.init.Blocks
 *  net.minecraft.item.Item
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.EntityDamageSource
 *  net.minecraftforge.fml.common.registry.GameRegistry
 */
package mods.battlegear2.items;

import com.google.common.collect.Multimap;
import mods.battlegear2.api.weapons.IBackStabbable;
import mods.battlegear2.items.OneHandedWeapon;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraftforge.fml.common.registry.GameRegistry;

public class ItemDagger
extends OneHandedWeapon
implements IBackStabbable {
    private final float hitTime;
    private final float reach;

    public ItemDagger(Item.ToolMaterial material, String name, float hitTime, float reach) {
        super(material, name);
        this.hitTime = hitTime;
        this.reach = reach;
        this.baseDamage -= 2.0f;
        GameRegistry.registerItem((Item)this, (String)this.name);
    }

    @Override
    public boolean canHarvestBlock(Block par1Block) {
        return par1Block == Blocks.tallgrass || par1Block == Blocks.wool;
    }

    @Override
    public Multimap getAttributeModifiers(ItemStack stack) {
        Multimap map = super.getAttributeModifiers(stack);
        map.put((Object)extendedReach.getAttributeUnlocalizedName(), (Object)new AttributeModifier(extendReachUUID, "Reach Modifier", (double)this.reach, 0));
        map.put((Object)attackSpeed.getAttributeUnlocalizedName(), (Object)new AttributeModifier(attackSpeedUUID, "Speed Modifier", (double)this.hitTime, 0));
        return map;
    }

    @Override
    public boolean onBackStab(EntityLivingBase entityHit, EntityLivingBase entityHitting) {
        return entityHit.attackEntityFrom((DamageSource)new EntityDamageSource("battlegearExtra.backstab", (Entity)entityHitting), this.baseDamage);
    }
}

