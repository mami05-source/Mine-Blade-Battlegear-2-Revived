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

public final class MinecraftTransformer
extends TransformerMethodProcess {
    private String entityClientPlayerClass;
    private String playerInventoryFieldName;

    public MinecraftTransformer() {
        super("net.minecraft.client.Minecraft", "rightClickMouse", new String[]{"rightClickMouse", "()V"});
        this.setDebug(true);
    }

    @Override
    void processMethod(MethodNode method) {
        this.sendPatchLog("Right Click Mouse");
        MinecraftTransformer.replaceInventoryArrayAccess(method, this.entityClientPlayerClass, this.playerInventoryFieldName, 5, 7, 6);
    }

    @Override
    void setupMappings() {
        super.setupMappings();
        this.entityClientPlayerClass = BattlegearTranslator.getMapedClassName("client.entity.EntityPlayerSP");
        this.playerInventoryFieldName = BattlegearTranslator.getMapedFieldName("inventory", "inventory");
    }
}

