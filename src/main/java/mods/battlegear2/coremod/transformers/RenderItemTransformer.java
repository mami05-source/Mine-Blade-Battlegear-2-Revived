/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.objectweb.asm.tree.AbstractInsnNode
 *  org.objectweb.asm.tree.FieldInsnNode
 *  org.objectweb.asm.tree.InsnList
 *  org.objectweb.asm.tree.JumpInsnNode
 *  org.objectweb.asm.tree.LabelNode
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
import org.objectweb.asm.tree.JumpInsnNode;
import org.objectweb.asm.tree.LabelNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public class RenderItemTransformer
extends TransformerMethodProcess {
    private String getItemInUseMethodName;
    private String itemModelMesher;

    public RenderItemTransformer() {
        super("net.minecraft.client.renderer.entity.RenderItem", "renderItemModelForEntity", new String[]{"renderItemModelForEntity", "(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;Lnet/minecraft/client/renderer/block/model/ItemCameraTransforms$TransformType;)V"});
    }

    @Override
    void processMethod(MethodNode method) {
        this.sendPatchLog("renderItemModelForEntity");
        ListIterator it = method.instructions.iterator();
        InsnList newList = new InsnList();
        boolean foundGetField = false;
        LabelNode node = null;
        while (it.hasNext()) {
            AbstractInsnNode nextNode = (AbstractInsnNode)it.next();
            if (!foundGetField) {
                if (nextNode instanceof FieldInsnNode && nextNode.getOpcode() == 180 && ((FieldInsnNode)nextNode).name.equals(this.itemModelMesher)) {
                    ((VarInsnNode)nextNode.getPrevious()).var = 1;
                    nextNode = (AbstractInsnNode)it.next();
                    ((VarInsnNode)nextNode).var = 2;
                    foundGetField = true;
                    newList.add(nextNode);
                    nextNode = (AbstractInsnNode)it.next();
                    if (nextNode instanceof MethodInsnNode) {
                        newList.add((AbstractInsnNode)new MethodInsnNode(184, "mods/battlegear2/client/utils/BattlegearRenderHelper", "getItemModel", "(Lnet/minecraft/item/ItemStack;Lnet/minecraft/entity/EntityLivingBase;)Lnet/minecraft/client/resources/model/IBakedModel;", false));
                        continue;
                    }
                }
            } else if (node == null) {
                if (nextNode instanceof JumpInsnNode && nextNode.getOpcode() == 167) {
                    node = ((JumpInsnNode)nextNode).label;
                }
            } else if (nextNode instanceof MethodInsnNode && nextNode.getOpcode() == 182 && ((MethodInsnNode)nextNode).name.equals(this.getItemInUseMethodName)) {
                newList.add(nextNode);
                newList.add((AbstractInsnNode)it.next());
                while (it.hasNext() && (!((nextNode = (AbstractInsnNode)it.next()) instanceof JumpInsnNode) || nextNode.getOpcode() != 167 || ((JumpInsnNode)nextNode).label != node)) {
                }
            }
            newList.add(nextNode);
        }
        method.instructions = newList;
    }

    @Override
    void setupMappings() {
        super.setupMappings();
        this.getItemInUseMethodName = BattlegearTranslator.getMapedMethodName("getItemInUse", "getItemInUse");
        this.itemModelMesher = BattlegearTranslator.getMapedFieldName("itemModelMesher", "itemModelMesher");
    }
}

