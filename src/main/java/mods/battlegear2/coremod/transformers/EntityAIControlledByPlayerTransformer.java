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

public final class EntityAIControlledByPlayerTransformer
extends TransformerMethodProcess {
    private String entityPlayerClassName;
    private String playerInventoryFieldName;

    public EntityAIControlledByPlayerTransformer() {
        super("net.minecraft.entity.ai.EntityAIControlledByPlayer", "updateTask", new String[]{"updateTask", "()V"});
    }

    @Override
    void processMethod(MethodNode method) {
        this.sendPatchLog("updateTask");
        EntityAIControlledByPlayerTransformer.replaceInventoryArrayAccess(method, this.entityPlayerClassName, this.playerInventoryFieldName, 12, 24);
    }

    @Override
    void setupMappings() {
        super.setupMappings();
        this.entityPlayerClassName = BattlegearTranslator.getMapedClassName("entity.player.EntityPlayer");
        this.playerInventoryFieldName = BattlegearTranslator.getMapedFieldName("inventory", "inventory");
    }
}

