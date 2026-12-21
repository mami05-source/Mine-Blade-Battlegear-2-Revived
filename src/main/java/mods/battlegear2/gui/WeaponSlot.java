/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.texture.TextureAtlasSprite
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.entity.player.InventoryPlayer
 *  net.minecraft.inventory.IInventory
 *  net.minecraft.inventory.Slot
 *  net.minecraft.item.ItemStack
 *  net.minecraftforge.fml.relauncher.Side
 *  net.minecraftforge.fml.relauncher.SideOnly
 */
package mods.battlegear2.gui;

import mods.battlegear2.Battlegear;
import mods.battlegear2.api.core.BattlegearUtils;
import mods.battlegear2.api.core.InventoryPlayerBattle;
import mods.battlegear2.client.ClientProxy;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public final class WeaponSlot
extends Slot {
    private WeaponSlot partner;
    private final boolean mainHand;

    public WeaponSlot(InventoryPlayer par1iInventory, int par2, int par3, int par4, boolean mainhand) {
        super((IInventory)par1iInventory, par2, par3, par4);
        this.mainHand = mainhand;
    }

    @SideOnly(value=Side.CLIENT)
    public TextureAtlasSprite getBackgroundSprite() {
        return ((ClientProxy)Battlegear.proxy).getSlotIcon(this.mainHand ? 0 : 1);
    }

    public WeaponSlot getPartner() {
        return this.partner;
    }

    public void setPartner(WeaponSlot partner) {
        this.partner = partner;
    }

    public boolean isItemValid(ItemStack par1ItemStack) {
        if (par1ItemStack == null) {
            return super.isItemValid(null);
        }
        if (this.inventory instanceof InventoryPlayer && super.isItemValid(par1ItemStack)) {
            boolean result;
            EntityPlayer player = ((InventoryPlayer)this.inventory).player;
            boolean inBattle = BattlegearUtils.isPlayerInBattlemode(player);
            if (!inBattle) {
                ((InventoryPlayer)this.inventory).currentItem += InventoryPlayerBattle.OFFSET;
            }
            if (this.mainHand) {
                result = BattlegearUtils.isMainHand(par1ItemStack, this.partner.getStack(), player) && BattlegearUtils.isOffHand(this.partner.getStack(), par1ItemStack, player);
            } else {
                boolean bl = result = BattlegearUtils.isOffHand(par1ItemStack, this.partner.getStack(), player) && BattlegearUtils.isMainHand(this.partner.getStack(), par1ItemStack, player);
            }
            if (!inBattle) {
                ((InventoryPlayer)this.inventory).currentItem -= InventoryPlayerBattle.OFFSET;
            }
            return result;
        }
        return false;
    }
}

