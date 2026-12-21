/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.block.Block
 *  net.minecraft.block.state.IBlockState
 *  net.minecraft.enchantment.Enchantment
 *  net.minecraft.enchantment.EnchantmentHelper
 *  net.minecraft.entity.Entity
 *  net.minecraft.entity.EntityLivingBase
 *  net.minecraft.entity.item.EntityItem
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.EntityPlayerMP
 *  net.minecraft.init.Blocks
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.BlockPos
 *  net.minecraft.util.DamageSource
 *  net.minecraft.util.EnumParticleTypes
 *  net.minecraft.world.World
 *  net.minecraftforge.common.ForgeHooks
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.event.entity.living.EnderTeleportEvent
 *  net.minecraftforge.fml.common.eventhandler.Event
 */
package mods.battlegear2.items.arrows;

import mods.battlegear2.items.arrows.AbstractMBArrow;
import net.minecraft.block.Block;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.BlockPos;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.fml.common.eventhandler.Event;

public class EntityEnderArrow
extends AbstractMBArrow {
    public static float tpRange = 32.0f;
    public static String SOUND = "mob.endermen.portal";

    public EntityEnderArrow(World par1World) {
        super(par1World);
    }

    public EntityEnderArrow(World par1World, EntityLivingBase par2EntityLivingBase, float par3) {
        super(par1World, par2EntityLivingBase, par3);
    }

    public EntityEnderArrow(World par1World, EntityLivingBase par2EntityLivingBase, EntityLivingBase par3EntityLivingBase, float par4, float par5) {
        super(par1World, par2EntityLivingBase, par3EntityLivingBase, par4, par5);
    }

    @Override
    public boolean onHitEntity(Entity entityHit, DamageSource source, float ammount) {
        this.setDead();
        if (entityHit instanceof EntityLivingBase) {
            if (!this.worldObj.isRemote) {
                if (this.shootingEntity == null) {
                    this.tryTeleport((EntityLivingBase)entityHit);
                } else if (this.shootingEntity instanceof EntityLivingBase) {
                    if (this.shootingEntity instanceof EntityPlayerMP && (!((EntityPlayerMP)this.shootingEntity).playerNetServerHandler.getNetworkManager().isChannelOpen() || this.shootingEntity.worldObj != this.worldObj)) {
                        return false;
                    }
                    double x = this.shootingEntity.posX;
                    double y = this.shootingEntity.posY;
                    double z = this.shootingEntity.posZ;
                    EnderTeleportEvent event = new EnderTeleportEvent((EntityLivingBase)this.shootingEntity, entityHit.posX + 0.5, entityHit.posY, entityHit.posZ + 0.5, this.getDamageAgainst((EntityLivingBase)this.shootingEntity));
                    if (this.handleTeleportEvent(event)) {
                        event = new EnderTeleportEvent((EntityLivingBase)entityHit, x + 0.5, y, z + 0.5, this.getDamageAgainst((EntityLivingBase)entityHit));
                        this.handleTeleportEvent(event);
                    }
                }
            }
            return true;
        }
        return false;
    }

    public float getDamageAgainst(EntityLivingBase entityHit) {
        if (entityHit instanceof EntityPlayer) {
            int fall = EnchantmentHelper.getEnchantmentLevel((int)Enchantment.featherFalling.effectId, (ItemStack)entityHit.getEquipmentInSlot(1));
            return (float)this.getDamage() * 2.5f - 0.5f * (float)fall;
        }
        return entityHit.getMaxHealth() / 10.0f;
    }

    protected void tryTeleport(EntityLivingBase entity) {
        double z;
        double y;
        double x = entity.posX + (this.rand.nextDouble() - 0.5) * (double)tpRange * 2.0;
        EnderTeleportEvent event = new EnderTeleportEvent(entity, x, y = entity.posY + (double)(this.rand.nextInt(4) - 2), z = entity.posZ + (this.rand.nextDouble() - 0.5) * (double)tpRange * 2.0, 0.0f);
        if (MinecraftForge.EVENT_BUS.post((Event)event)) {
            return;
        }
        x = entity.posX;
        y = entity.posY;
        z = entity.posZ;
        entity.posX = event.targetX;
        entity.posY = event.targetY;
        entity.posZ = event.targetZ;
        boolean success = false;
        BlockPos pos = new BlockPos((Entity)entity);
        if (this.worldObj.isBlockLoaded(pos)) {
            while (pos.getY() > 0) {
                BlockPos temp = pos.down();
                Block block = this.worldObj.getBlockState(temp).getBlock();
                if (block.getMaterial().blocksMovement()) {
                    entity.setPosition(entity.posX, entity.posY, entity.posZ);
                    if (!this.worldObj.getCollidingBoundingBoxes((Entity)entity, entity.getEntityBoundingBox()).isEmpty()) break;
                    success = true;
                    for (int l = 0; l < 128; ++l) {
                        double d6 = (double)l / 127.0;
                        float f = (this.rand.nextFloat() - 0.5f) * 0.2f;
                        float f1 = (this.rand.nextFloat() - 0.5f) * 0.2f;
                        float f2 = (this.rand.nextFloat() - 0.5f) * 0.2f;
                        double d7 = x + (entity.posX - x) * d6 + (this.rand.nextDouble() - 0.5) * (double)entity.width * 2.0;
                        double d8 = y + (entity.posY - y) * d6 + this.rand.nextDouble() * (double)entity.height;
                        double d9 = z + (entity.posZ - z) * d6 + (this.rand.nextDouble() - 0.5) * (double)entity.width * 2.0;
                        this.worldObj.spawnParticle(EnumParticleTypes.PORTAL, d7, d8, d9, (double)f, (double)f1, (double)f2, new int[0]);
                    }
                    this.worldObj.playSoundEffect(x, y, z, SOUND, 1.0f, 1.0f);
                    entity.playSound(SOUND, 1.0f, 1.0f);
                    break;
                }
                entity.posY -= 1.0;
                pos = temp;
            }
        }
        if (!success) {
            entity.setPosition(x, y, z);
        }
    }

    @Override
    public void onHitGround(int x, int y, int z) {
        this.setDead();
        BlockPos pos = new BlockPos(x, y, z);
        if (this.shootingEntity instanceof EntityPlayer && this.shootingEntity.isSneaking()) {
            IBlockState id = this.worldObj.getBlockState(pos);
            if (id.getBlock() != Blocks.bedrock && this.worldObj.getGameRules().getBoolean("doTileDrops")) {
                EntityItem entityitem;
                this.worldObj.setBlockToAir(pos);
                ItemStack item = new ItemStack(id.getBlock(), 1, id.getBlock().getMetaFromState(id));
                if (!((EntityPlayer)this.shootingEntity).inventory.addItemStackToInventory(item) && (entityitem = ForgeHooks.onPlayerTossEvent((EntityPlayer)((EntityPlayer)this.shootingEntity), (ItemStack)item, (boolean)true)) != null) {
                    entityitem.setNoPickupDelay();
                    entityitem.setOwner(this.shootingEntity.getName());
                }
            }
        } else if (this.shootingEntity instanceof EntityLivingBase) {
            while (!(y >= 255 || this.worldObj.isAirBlock(pos) && this.worldObj.isAirBlock(pos.up()) || this.worldObj.getBlockState(pos = pos.up()).getBlock() == Blocks.bedrock)) {
            }
            if (!this.worldObj.isAirBlock(pos)) {
                while (!(y <= 0 || this.worldObj.isAirBlock(pos) && this.worldObj.isAirBlock(pos.down()) || this.worldObj.getBlockState(pos = pos.down()).getBlock() == Blocks.bedrock)) {
                }
            }
            if (!this.worldObj.isAirBlock(pos)) {
                return;
            }
            if (this.shootingEntity instanceof EntityPlayerMP && (!((EntityPlayerMP)this.shootingEntity).playerNetServerHandler.getNetworkManager().isChannelOpen() || this.shootingEntity.worldObj != this.worldObj)) {
                return;
            }
            this.handleTeleportEvent(new EnderTeleportEvent((EntityLivingBase)this.shootingEntity, (double)((float)x + 0.5f), (double)pos.getY(), (double)((float)z + 0.5f), this.getDamageAgainst((EntityLivingBase)this.shootingEntity)));
        }
    }

    public DamageSource getEnderDamage() {
        return new DamageSource("fall").setDamageBypassesArmor().setProjectile();
    }

    private boolean handleTeleportEvent(EnderTeleportEvent event) {
        if (!MinecraftForge.EVENT_BUS.post((Event)event)) {
            for (int i = 0; i < 32; ++i) {
                this.worldObj.spawnParticle(EnumParticleTypes.PORTAL, event.targetX, event.targetY + this.rand.nextDouble() * 2.0, event.targetZ, this.rand.nextGaussian(), 0.0, this.rand.nextGaussian(), new int[0]);
            }
            if (event.entity.isRiding()) {
                event.entity.mountEntity(null);
            }
            event.entityLiving.setPositionAndUpdate(event.targetX, event.targetY, event.targetZ);
            event.entity.fallDistance = 0.0f;
            event.entity.attackEntityFrom(this.getEnderDamage(), event.attackDamage);
            return true;
        }
        return false;
    }
}

