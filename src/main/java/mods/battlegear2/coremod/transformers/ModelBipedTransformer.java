/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.objectweb.asm.tree.AbstractInsnNode
 *  org.objectweb.asm.tree.FieldInsnNode
 *  org.objectweb.asm.tree.InsnList
 *  org.objectweb.asm.tree.MethodInsnNode
 *  org.objectweb.asm.tree.MethodNode
 *  org.objectweb.asm.tree.VarInsnNode
 */
package mods.battlegear2.coremod.transformers;

import java.util.ListIterator;
import mods.battlegear2.api.core.BattlegearTranslator;
import mods.battlegear2.coremod.transformers.TransformerMethodProcess;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class ModelBipedTransformer
extends TransformerMethodProcess {
    private String modelBipedClassName;
    private String entityClassName;
    private String isSneakFieldName;

    public ModelBipedTransformer() {
        super("net.minecraft.client.model.ModelBiped", "setRotationAngles", new String[]{"setRotationAngles", "(FFFFFFLnet/minecraft/entity/Entity;)V"});
    }

    @Override
    void setupMappings() {
        super.setupMappings();
        this.modelBipedClassName = BattlegearTranslator.getMapedClassName("client.model.ModelBiped");
        this.entityClassName = BattlegearTranslator.getMapedClassName("entity.Entity");
        this.isSneakFieldName = BattlegearTranslator.getMapedFieldName("isSneak", "isSneak");
    }

    @Override
    void processMethod(MethodNode method) {
        AbstractInsnNode follow;
        this.sendPatchLog("setRotationAngles");
        ListIterator it = method.instructions.iterator();
        AbstractInsnNode nextInsn = null;
        while (!(!it.hasNext() || (nextInsn = (AbstractInsnNode)it.next()).getOpcode() == 25 && ((VarInsnNode)nextInsn).var == 0 && (follow = nextInsn.getNext()).getOpcode() == 180 && ((FieldInsnNode)follow).desc.equals("Z") && ((FieldInsnNode)follow).name.equals(this.isSneakFieldName))) {
            nextInsn = null;
        }
        if (nextInsn != null) {
            InsnList newInsn = new InsnList();
            newInsn.add((AbstractInsnNode)new VarInsnNode(25, 7));
            newInsn.add((AbstractInsnNode)new VarInsnNode(25, 0));
            newInsn.add((AbstractInsnNode)new VarInsnNode(23, 6));
            newInsn.add((AbstractInsnNode)new MethodInsnNode(184, "mods/battlegear2/client/utils/BattlegearRenderHelper", "moveOffHandArm", "(L" + this.entityClassName + ";L" + this.modelBipedClassName + ";F)V"));
            method.instructions.insertBefore(nextInsn, newInsn);
        }
    }
}

