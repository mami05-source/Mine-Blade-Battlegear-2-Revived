/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.objectweb.asm.tree.MethodNode
 */
package mods.battlegear2.coremod.transformers;

import mods.battlegear2.api.core.BattlegearTranslator;
import mods.battlegear2.coremod.transformers.TransformerMethodProcess;
import org.objectweb.asm.tree.MethodNode;

public final class PlayerControllerMPTransformer
extends TransformerMethodProcess {
    private String entityPlayerClassName;
    private String playerInventoryFieldName;

    public PlayerControllerMPTransformer() {
        super("net.minecraft.client.multiplayer.PlayerControllerMP", "sendUseItem", new String[]{"sendUseItem", "(Lnet/minecraft/entity/player/EntityPlayer;Lnet/minecraft/world/World;Lnet/minecraft/item/ItemStack;)Z"});
    }

    @Override
    void processMethod(MethodNode method) {
        this.sendPatchLog("sendUseItem");
        PlayerControllerMPTransformer.replaceInventoryArrayAccess(method, this.entityPlayerClassName, this.playerInventoryFieldName, 4, 6);
    }

    @Override
    void setupMappings() {
        super.setupMappings();
        this.entityPlayerClassName = BattlegearTranslator.getMapedClassName("entity.player.EntityPlayer");
        this.playerInventoryFieldName = BattlegearTranslator.getMapedFieldName("inventory", "inventory");
    }
}

