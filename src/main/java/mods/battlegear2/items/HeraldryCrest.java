/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemMap
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.network.Packet
 *  net.minecraft.world.World
 *  net.minecraft.world.storage.MapData
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package mods.battlegear2.items;

import java.util.List;
import mods.battlegear2.Battlegear;
import mods.battlegear2.api.heraldry.HeraldryData;
import mods.battlegear2.api.heraldry.IHeraldryItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.Packet;
import net.minecraft.world.World;
import net.minecraft.world.storage.MapData;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class HeraldryCrest
extends ItemMap
implements IHeraldryItem {
    public HeraldryCrest() {
        this.setMaxStackSize(1);
    }

    public ItemStack onItemRightClick(ItemStack par1ItemStack, World world, EntityPlayer player) {
        player.openGui((Object)Battlegear.INSTANCE, 3, world, 0, 0, 0);
        return par1ItemStack;
    }

    public boolean getShareTag() {
        return true;
    }

    public boolean hasContainerItem(ItemStack stack) {
        return true;
    }

    public ItemStack getContainerItem(ItemStack itemStack) {
        return itemStack;
    }

    @Override
    public boolean hasHeraldry(ItemStack stack) {
        return stack.hasTagCompound() && stack.getTagCompound().hasKey("hc1");
    }

    @Override
    public byte[] getHeraldry(ItemStack stack) {
        if (!stack.hasTagCompound()) {
            return HeraldryData.getDefault().getByteArray();
        }
        NBTTagCompound compound = stack.getTagCompound();
        if (compound.hasKey("hc1")) {
            return compound.getByteArray("hc1");
        }
        return HeraldryData.getDefault().getByteArray();
    }

    @Override
    public void removeHeraldry(ItemStack item) {
        if (item.hasTagCompound()) {
            item.getTagCompound().removeTag("hc1");
        }
    }

    @Override
    public void setHeraldry(ItemStack stack, byte[] data) {
        if (!stack.hasTagCompound()) {
            stack.setTagCompound(new NBTTagCompound());
        }
        stack.getTagCompound().setByteArray("hc1", data);
    }

    @Override
    public boolean useDefaultRenderer() {
        return false;
    }

    @Override
    public boolean shouldDoPass(IHeraldryItem.HeraldyRenderPassess pass) {
        return !pass.equals((Object)IHeraldryItem.HeraldyRenderPassess.SecondaryColourTrim);
    }

    public MapData getMapData(ItemStack par1ItemStack, World par2World) {
        return null;
    }

    public void updateMapData(World par1World, Entity par2Entity, MapData par3MapData) {
    }

    public void onUpdate(ItemStack par1ItemStack, World par2World, Entity par3Entity, int par4, boolean par5) {
    }

    public Packet createMapDataPacket(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer) {
        return null;
    }

    public void onCreated(ItemStack par1ItemStack, World par2World, EntityPlayer par3EntityPlayer) {
    }

    @SideOnly(value=Side.CLIENT)
    public void addInformation(ItemStack par1ItemStack, EntityPlayer par2EntityPlayer, List par3List, boolean par4) {
    }
}

