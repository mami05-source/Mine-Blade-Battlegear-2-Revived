/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.item.ItemMultiTexture
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.EnumFacing
 *  net.minecraft.world.World
 */
package mods.battlegear2.heraldry;

import mods.battlegear2.heraldry.TileEntityFlagPole;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemMultiTexture;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.world.World;

public class ItemBlockFlagPole
extends ItemMultiTexture {
    public ItemBlockFlagPole(Block block) {
        super(block, block, new String[]{"oak", "spruce", "birch", "jungle", "iron", "acacia", "big_oak"});
        this.setUnlocalizedName("battlegear2:flagpole");
    }

    public int getMetadata(int damage) {
        return damage % 7;
    }

    public boolean placeBlockAt(ItemStack stack, EntityPlayer player, World world, BlockPos pos, EnumFacing side, float hitX, float hitY, float hitZ, IBlockState metadata) {
        boolean valid = super.placeBlockAt(stack, player, world, pos, side, hitX, hitY, hitZ, metadata);
        if (valid) {
            ((TileEntityFlagPole)world.getTileEntity((BlockPos)pos)).side = side.getIndex() / 2;
        }
        return valid;
    }
}

