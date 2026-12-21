/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.HashMultimap
 *  com.google.common.collect.Multimap
 *  net.minecraft.block.Block
 *  net.minecraft.entity.SharedMonsterAttributes
 *  net.minecraft.entity.ai.attributes.AttributeModifier
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.EnumAction
 *  net.minecraft.item.Item$ToolMaterial
 *  net.minecraft.item.ItemStack
 *  net.minecraft.item.ItemSword
 *  net.minecraft.world.World
 */
package mods.battlegear2.items;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.Locale;
import mods.battlegear2.api.weapons.Attributes;
import mods.battlegear2.api.weapons.IBattlegearWeapon;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.block.Block;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.world.World;

public abstract class ItemWeapon
extends ItemSword
implements IBattlegearWeapon,
Attributes {
    protected final Item.ToolMaterial material;
    protected String name;
    protected float baseDamage;

    public ItemWeapon(Item.ToolMaterial material, String named) {
        super(material);
        this.material = material;
        this.setCreativeTab(BattlegearConfig.customTab);
        this.name = material == Item.ToolMaterial.EMERALD ? named + ".diamond" : named + "." + material.name().toLowerCase(Locale.ENGLISH);
        this.setUnlocalizedName("battlegear2:" + this.name);
        this.baseDamage = 4.0f + material.getDamageVsEntity();
    }

    public Item.ToolMaterial getMaterial() {
        return this.material;
    }

    public Multimap getAttributeModifiers(ItemStack stack) {
        HashMultimap map = HashMultimap.create();
        map.put((Object)SharedMonsterAttributes.attackDamage.getAttributeUnlocalizedName(), (Object)new AttributeModifier(itemModifierUUID, "Weapon modifier", (double)this.baseDamage, 0));
        return map;
    }

    public boolean canHarvestBlock(Block par1Block) {
        return false;
    }

    public final ItemStack onItemRightClick(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer) {
        return par1ItemStack;
    }

    public final EnumAction getItemUseAction(ItemStack par1ItemStack) {
        return EnumAction.NONE;
    }

    public final int getMaxItemUseDuration(ItemStack itemStack) {
        return 0;
    }
}

