/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.BlockRotatedPillar
 *  net.minecraft.block.material.Material
 *  net.minecraft.block.properties.IProperty
 *  net.minecraft.block.properties.PropertyEnum
 *  net.minecraft.block.state.BlockState
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.creativetab.CreativeTabs
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.EnumFacing$Axis
 *  net.minecraft.util.EnumWorldBlockLayer
 *  net.minecraft.util.IStringSerializable
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package mods.battlegear2.heraldry;

import java.util.List;
import mods.battlegear2.api.heraldry.IFlagHolder;
import mods.battlegear2.heraldry.TileEntityFlagPole;
import net.minecraft.block.Block;
import net.minecraft.block.BlockRotatedPillar;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.IProperty;
import net.minecraft.block.properties.PropertyEnum;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.IBlockState;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.BlockPos;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumWorldBlockLayer;
import net.minecraft.util.IStringSerializable;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class BlockFlagPole
extends BlockRotatedPillar {
    public static final PropertyEnum<Variants> VARIANT = PropertyEnum.create((String)"variant", Variants.class);
    private static final float[] woodTexDims = new float[]{0.0f, 4.0f, 8.0f, 12.0f, 16.0f};
    private static final float[] ironTexDims = new float[]{1.0f, 4.5f, 8.0f, 11.5f, 15.0f};

    public BlockFlagPole() {
        super(Material.wood);
        this.setDefaultState(this.blockState.getBaseState().withProperty((IProperty)AXIS, (Comparable)EnumFacing.Axis.Y).withProperty(VARIANT, (Comparable)((Object)Variants.OAK)));
    }

    @SideOnly(value=Side.CLIENT)
    public void getSubBlocks(Item par1, CreativeTabs par2CreativeTabs, List<ItemStack> par3List) {
        for (int i = 0; i < Variants.values().length; ++i) {
            par3List.add(new ItemStack(par1, 1, i));
        }
    }

    public IBlockState getActualState(IBlockState state, IBlockAccess worldIn, BlockPos pos) {
        TileEntity te = worldIn.getTileEntity(pos);
        if (te instanceof IFlagHolder) {
            int side = ((IFlagHolder)te).getOrientation();
            if (side == 1) {
                return state.withProperty((IProperty)AXIS, (Comparable)EnumFacing.Axis.Z);
            }
            if (side == 2) {
                return state.withProperty((IProperty)AXIS, (Comparable)EnumFacing.Axis.X);
            }
        }
        return state.withProperty((IProperty)AXIS, (Comparable)EnumFacing.Axis.Y);
    }

    public int damageDropped(IBlockState state) {
        return ((Variants)((Object)state.getValue(VARIANT))).ordinal();
    }

    public IBlockState getStateFromMeta(int meta) {
        return this.getDefaultState().withProperty(VARIANT, (Comparable)((Object)Variants.byMetadata(meta)));
    }

    public int getMetaFromState(IBlockState state) {
        return ((Variants)((Object)state.getValue(VARIANT))).ordinal();
    }

    protected BlockState createBlockState() {
        return new BlockState((Block)this, new IProperty[]{AXIS, VARIANT});
    }

    @SideOnly(value=Side.CLIENT)
    public AxisAlignedBB getSelectedBoundingBox(World world, BlockPos pos) {
        return this.getCollisionBoundingBox(world, pos, null);
    }

    public AxisAlignedBB getCollisionBoundingBox(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof IFlagHolder) {
            switch (((IFlagHolder)te).getOrientation()) {
                case 0: {
                    return new AxisAlignedBB((double)((float)pos.getX() + 0.375f), (double)pos.getY(), (double)((float)pos.getZ() + 0.375f), (double)((float)pos.getX() + 0.625f), (double)(pos.getY() + 1), (double)((float)pos.getZ() + 0.625f));
                }
                case 1: {
                    return new AxisAlignedBB((double)((float)pos.getX() + 0.375f), (double)((float)pos.getY() + 0.8125f), (double)pos.getZ(), (double)((float)pos.getX() + 0.625f), (double)(pos.getY() + 1), (double)(pos.getZ() + 1));
                }
                case 2: {
                    return new AxisAlignedBB((double)pos.getX(), (double)((float)pos.getY() + 0.8125f), (double)((float)pos.getZ() + 0.375f), (double)(pos.getX() + 1), (double)(pos.getY() + 1), (double)((float)pos.getZ() + 0.625f));
                }
            }
        }
        return super.getCollisionBoundingBox(world, pos, state);
    }

    public float getTextDim(int metadata, int section) {
        if (metadata % 7 == 4) {
            return ironTexDims[section];
        }
        return woodTexDims[section];
    }

    @SideOnly(value=Side.CLIENT)
    public EnumWorldBlockLayer getBlockLayer() {
        return EnumWorldBlockLayer.CUTOUT;
    }

    public int getRenderType() {
        return 3;
    }

    public boolean isOpaqueCube() {
        return false;
    }

    public boolean isFullCube() {
        return false;
    }

    public boolean hasTileEntity(IBlockState state) {
        return true;
    }

    public TileEntity createTileEntity(World world, IBlockState i) {
        return new TileEntityFlagPole();
    }

    public void breakBlock(World par1World, BlockPos pos, IBlockState par5) {
        TileEntity te;
        if (!par1World.isRemote && (te = par1World.getTileEntity(pos)) instanceof IFlagHolder) {
            List<ItemStack> flags = ((IFlagHolder)te).getFlags();
            for (ItemStack f : flags) {
                par1World.spawnEntityInWorld((Entity)new EntityItem(par1World, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ(), f));
            }
            ((IFlagHolder)te).clearFlags();
        }
        super.breakBlock(par1World, pos, par5);
    }

    public static enum Variants implements IStringSerializable
    {
        OAK("oak"),
        SPRUCE("spruce"),
        BIRCH("birch"),
        JUNGLE("jungle"),
        IRON("iron"),
        ACACIA("acacia"),
        DARK_OAK("dark_oak");

        private final String name;

        private Variants(String name) {
            this.name = name;
        }

        public String toString() {
            return this.name;
        }

        public static Variants byMetadata(int meta) {
            Variants[] vals = Variants.values();
            return vals[meta % vals.length];
        }

        public String getName() {
            return this.name;
        }
    }
}

