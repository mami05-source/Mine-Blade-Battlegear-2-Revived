/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.model.ModelBiped
 *  net.minecraft.client.renderer.entity.Render
 *  net.minecraft.client.renderer.entity.RendererLivingEntity
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemArmor
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.EnumChatFormatting
 *  net.minecraft.util.StatCollector
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ISpecialArmor
 *  net.minecraftforge.common.ISpecialArmor$ArmorProperties
 *  net.minecraftforge.fml.common.registry.GameRegistry
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package mods.battlegear2.items;

import java.util.List;
import mods.battlegear2.Battlegear;
import mods.battlegear2.api.heraldry.IHeraldryItem;
import mods.battlegear2.api.heraldry.IHeraldyArmour;
import mods.battlegear2.api.heraldry.PatternStore;
import mods.battlegear2.client.heraldry.HeraldryArmourModel;
import mods.battlegear2.heraldry.SigilHelper;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;
import net.minecraftforge.common.ISpecialArmor;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemKnightArmour
extends ItemArmor
implements IHeraldyArmour,
ISpecialArmor {
    private Object modelObject;
    private final float motionFactor;

    public ItemKnightArmour(int armourType) {
        super(Battlegear.knightArmourMaterial, 1, armourType);
        this.setCreativeTab(BattlegearConfig.customTab);
        this.setUnlocalizedName("battlegear2:knights_armour." + BattlegearConfig.armourTypes[armourType]);
        this.motionFactor = armourType == 1 ? -0.2f : (armourType == 2 ? -0.15f : -0.05f);
        GameRegistry.registerItem((Item)this, (String)("knights_armour." + BattlegearConfig.armourTypes[armourType]));
    }

    @SideOnly(value=Side.CLIENT)
    public void getSubItems(Item par1, CreativeTabs par2CreativeTabs, List par3List) {
        ItemStack armor = new ItemStack(par1);
        this.setHeraldry(armor, SigilHelper.getDefault());
        par3List.add(armor);
    }

    @SideOnly(value=Side.CLIENT)
    public void addInformation(ItemStack armor, EntityPlayer player, List par3List, boolean par4) {
        super.addInformation(armor, player, par3List, par4);
        par3List.add(String.format("%s +%d %s", EnumChatFormatting.BLUE, this.damageReduceAmount, StatCollector.translateToLocal((String)"tooltip.armour.points")));
        par3List.add(EnumChatFormatting.RED + StatCollector.translateToLocalFormatted((String)"attribute.modifier.take.2", (Object[])new Object[]{ItemStack.DECIMALFORMAT.format((double)(-this.motionFactor) * 100.0), StatCollector.translateToLocal((String)"attribute.name.generic.movementSpeed")}));
    }

    @Override
    public boolean hasHeraldry(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey("hc1");
    }

    @Override
    public byte[] getHeraldry(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        if (!stack.getTagCompound().hasKey("hc1")) {
            stack.getTagCompound().setByteArray("hc1", SigilHelper.getDefault());
        }
        return stack.getTagCompound().getByteArray("hc1");
    }

    @Override
    public void setHeraldry(ItemStack stack, byte[] code) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        stack.getTagCompound().setByteArray("hc1", code);
    }

    @Override
    public void removeHeraldry(ItemStack item) {
        if (item.hasTagCompound()) {
            item.getTagCompound().setByteArray("hc1", SigilHelper.getDefault());
        }
    }

    @Override
    public boolean shouldDoPass(IHeraldryItem.HeraldyRenderPassess pass) {
        return true;
    }

    @Override
    public boolean useDefaultRenderer() {
        return true;
    }

    public String getArmorTexture(ItemStack stack, Entity entity, int slot, String layer) {
        String model = slot - 1 + ".png";
        if (layer != null) {
            model = "base-" + model;
        }
        return "battlegear2:textures/armours/knights/knights-" + model;
    }

    @SideOnly(value=Side.CLIENT)
    public ModelBiped getArmorModel(EntityLivingBase entityLiving, ItemStack itemStack, int armorSlot) {
        if (this.modelObject == null) {
            this.modelObject = new HeraldryArmourModel(this.armorType);
        }
        HeraldryArmourModel model = (HeraldryArmourModel)((Object)this.modelObject);
        model.setItemStack(itemStack);
        if (entityLiving != null) {
            ItemStack heldRight = entityLiving.getHeldItem();
            model.heldItemRight = heldRight == null ? 0 : 1;
            model.isSneak = entityLiving.isSneaking();
            Render renderer = Minecraft.getMinecraft().getRenderManager().getEntityRenderObject((Entity)entityLiving);
            if (renderer instanceof RendererLivingEntity) {
                model.setModelAttributes(((RendererLivingEntity)renderer).getMainModel());
            }
        }
        return model;
    }

    @Override
    public String getBaseArmourPath(int armourSlot) {
        return "battlegear2:textures/armours/knights/knights-base-" + (armourSlot == 2 ? 1 : 0) + ".png";
    }

    @Override
    public String getPatternArmourPath(PatternStore pattern, int index, int armourSlot) {
        return "battlegear2:textures/armours/knights/patterns/knights-pattern-" + (armourSlot == 2 ? 1 : 0) + "-" + index + ".png";
    }

    public ISpecialArmor.ArmorProperties getProperties(EntityLivingBase player, ItemStack armor, DamageSource source, double damage, int slot) {
        int max = this.getMaxAbsorption(armor);
        if (slot == 1 || slot == 2) {
            return new ISpecialArmor.ArmorProperties(1, 0.8, max);
        }
        if (slot == 0) {
            return new ISpecialArmor.ArmorProperties(0, 0.6, max);
        }
        if (slot == 3) {
            return new ISpecialArmor.ArmorProperties(0, 0.4, max);
        }
        return null;
    }

    public int getMaxAbsorption(ItemStack armor) {
        return armor.getMaxDamage() + 1 - armor.getItemDamage();
    }

    public int getArmorDisplay(EntityPlayer player, ItemStack armor, int slot) {
        if (slot == 1 && player.getEquipmentInSlot(1) != null && player.getEquipmentInSlot(1).getItem() instanceof ItemKnightArmour && player.getEquipmentInSlot(3) != null && player.getEquipmentInSlot(3).getItem() instanceof ItemKnightArmour && player.getEquipmentInSlot(4) != null && player.getEquipmentInSlot(4).getItem() instanceof ItemKnightArmour) {
            return 9;
        }
        return this.damageReduceAmount;
    }

    public void damageArmor(EntityLivingBase entity, ItemStack stack, DamageSource source, int damage, int slot) {
        stack.damageItem(damage, entity);
    }

    public void onArmorTick(World world, EntityPlayer player, ItemStack itemStack) {
        player.motionX *= (double)(1.0f + this.motionFactor);
        player.motionZ *= (double)(1.0f + this.motionFactor);
        if (player.motionY > 0.005) {
            player.motionY *= (double)(1.0f + this.motionFactor);
        }
    }
}

