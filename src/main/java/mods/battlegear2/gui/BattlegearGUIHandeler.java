/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.inventory.GuiInventory
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraft.inventory.ContainerPlayer
 *  net.minecraft.world.World
 *  net.minecraftforge.fml.common.network.IGuiHandler
 */
package mods.battlegear2.gui;

import mods.battlegear2.Battlegear;
import mods.battlegear2.client.gui.BattleEquipGUI;
import mods.battlegear2.client.gui.BattlegearSigilGUI;
import mods.battlegear2.client.gui.GuiFlagDesigner;
import mods.battlegear2.gui.ContainerBattle;
import mods.battlegear2.gui.ContainerHeraldry;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public final class BattlegearGUIHandeler
implements IGuiHandler {
    public static final int mainID = 0;
    public static final int equipID = 1;
    public static final int sigilEditor = 2;
    public static final int flagEditor = 3;

    public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        switch (ID) {
            case 0: {
                return new ContainerPlayer(player.inventory, !world.isRemote, player);
            }
            case 1: {
                return new ContainerBattle(!world.isRemote, player);
            }
            case 2: {
                return Battlegear.debug ? new ContainerHeraldry(player.inventory, !world.isRemote, player) : null;
            }
        }
        return null;
    }

    public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
        switch (ID) {
            case 0: {
                return new GuiInventory(player);
            }
            case 1: {
                return new BattleEquipGUI(player, world.isRemote);
            }
            case 2: {
                return Battlegear.debug ? new BattlegearSigilGUI(player, world.isRemote) : null;
            }
            case 3: {
                return new GuiFlagDesigner(player);
            }
        }
        return null;
    }
}

