/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.settings.KeyBinding
 *  net.minecraft.entity.player.EntityPlayer
 *  net.minecraftforge.fml.client.FMLClientHandler
 *  net.minecraftforge.fml.client.registry.ClientRegistry
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  net.minecraftforge.fml.common.gameevent.InputEvent$KeyInputEvent
 *  org.lwjgl.input.Keyboard
 */
package mods.battlegear2.client.gui;

import mods.battlegear2.Battlegear;
import mods.battlegear2.client.gui.BattleEquipGUI;
import mods.battlegear2.client.gui.BattlegearSigilGUI;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

public final class BattlegearGuiKeyHandler {
    private final KeyBinding battleInv = new KeyBinding("Battle Inventory", 23, "key.categories.inventory");
    private final KeyBinding openSigilEditor = new KeyBinding("Open Sigil Editor", 25, "key.categories.misc");
    public static final BattlegearGuiKeyHandler INSTANCE = new BattlegearGuiKeyHandler();

    private BattlegearGuiKeyHandler() {
        ClientRegistry.registerKeyBinding((KeyBinding)this.battleInv);
        ClientRegistry.registerKeyBinding((KeyBinding)this.openSigilEditor);
    }

    @SubscribeEvent
    public void keyDown(InputEvent.KeyInputEvent event) {
        Minecraft mc;
        if (Battlegear.battlegearEnabled && (mc = FMLClientHandler.instance().getClient()) != null && mc.thePlayer != null && mc.theWorld != null && mc.currentScreen == null) {
            if (Keyboard.getEventKey() == this.battleInv.getKeyCode()) {
                BattleEquipGUI.open((EntityPlayer)mc.thePlayer);
            } else if (Keyboard.getEventKey() == this.openSigilEditor.getKeyCode()) {
                BattlegearSigilGUI.open((EntityPlayer)mc.thePlayer);
            }
        }
    }
}

