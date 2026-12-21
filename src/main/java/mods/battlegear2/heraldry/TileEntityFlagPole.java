/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.item.ItemStack
 *  net.minecraft.nbt.NBTBase
 *  net.minecraft.nbt.NBTTagCompound
 *  net.minecraft.network.NetworkManager
 *  net.minecraft.network.Packet
 *  net.minecraft.network.play.server.S35PacketUpdateTileEntity
 *  net.minecraft.tileentity.TileEntity
 *  net.minecraft.util.AxisAlignedBB
 *  net.minecraft.util.ITickable
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package mods.battlegear2.heraldry;

import java.util.ArrayList;
import java.util.List;
import mods.battlegear2.api.heraldry.IFlagHolder;
import mods.battlegear2.heraldry.BlockFlagPole;
import mods.battlegear2.items.HeraldryCrest;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.Packet;
import net.minecraft.network.play.server.S35PacketUpdateTileEntity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ITickable;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class TileEntityFlagPole
extends TileEntity
implements IFlagHolder,
ITickable {
    private static final int MAX_FLAGS = 4;
    private ArrayList<ItemStack> flags = new ArrayList(4);
    private boolean receiveUpdates = false;
    public int side;

    @SideOnly(value=Side.CLIENT)
    public AxisAlignedBB getRenderBoundingBox() {
        AxisAlignedBB axisAlignedBB = new AxisAlignedBB(this.pos, this.pos.add(1, 1, 1));
        if (this.side == 1 || this.side == 2) {
            return axisAlignedBB.expand(0.0, (double)this.flags.size(), 0.0);
        }
        return axisAlignedBB.expand((double)this.flags.size(), 0.0, 0.0);
    }

    public void readFromNBT(NBTTagCompound par1NBTTagCompound) {
        super.readFromNBT(par1NBTTagCompound);
        this.side = par1NBTTagCompound.getInteger("orientation");
        this.flags = new ArrayList(4);
        for (int i = 0; i < 4; ++i) {
            if (!par1NBTTagCompound.hasKey("flag" + i)) continue;
            this.flags.add(ItemStack.loadItemStackFromNBT((NBTTagCompound)par1NBTTagCompound.getCompoundTag("flag" + i)));
        }
        this.receiveUpdates = par1NBTTagCompound.getBoolean("hasUpdate");
    }

    public void writeToNBT(NBTTagCompound par1NBTTagCompound) {
        super.writeToNBT(par1NBTTagCompound);
        par1NBTTagCompound.setInteger("orientation", this.side);
        for (int i = 0; i < this.flags.size(); ++i) {
            NBTTagCompound flagCompound = new NBTTagCompound();
            this.flags.get(i).writeToNBT(flagCompound);
            par1NBTTagCompound.setTag("flag" + i, (NBTBase)flagCompound);
        }
        par1NBTTagCompound.setBoolean("hasUpdate", this.receiveUpdates);
    }

    public Packet getDescriptionPacket() {
        NBTTagCompound flagCompound = new NBTTagCompound();
        this.writeToNBT(flagCompound);
        return new S35PacketUpdateTileEntity(this.pos, 0, flagCompound);
    }

    public void onDataPacket(NetworkManager net, S35PacketUpdateTileEntity pkt) {
        if (this.getWorld().isRemote && pkt.getTileEntityType() == 0) {
            this.readFromNBT(pkt.getNbtCompound());
        }
    }

    @Override
    public void clearFlags() {
        this.flags.clear();
    }

    @Override
    public boolean addFlag(ItemStack flag) {
        if (flag.getItem() instanceof HeraldryCrest && this.flags.size() < 4) {
            this.flags.add(flag);
            return true;
        }
        return false;
    }

    @Override
    public List<ItemStack> getFlags() {
        return this.flags;
    }

    @Override
    public float getTextureDimensions(int metadata, int section) {
        return ((BlockFlagPole)this.getBlockType()).getTextDim(metadata, section);
    }

    @Override
    public int getOrientation() {
        return this.side;
    }

    public boolean canUpdate() {
        return this.receiveUpdates;
    }

    public void update() {
        List entities;
        if (!this.getWorld().isRemote && this.canUpdate() && this.getWorld().rand.nextInt(100) == 0 && (entities = this.getWorld().getEntitiesWithinAABB(EntityLivingBase.class, new AxisAlignedBB(this.pos, this.pos.up()).expand(3.0, 0.0, 3.0))).isEmpty()) {
            this.spawnUnit();
        }
    }

    public void spawnUnit() {
    }
}

