/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.apache.logging.log4j.Level
 *  org.objectweb.asm.Type
 *  org.objectweb.asm.tree.AbstractInsnNode
 *  org.objectweb.asm.tree.FieldInsnNode
 *  org.objectweb.asm.tree.FieldNode
 *  org.objectweb.asm.tree.InsnList
 *  org.objectweb.asm.tree.MethodInsnNode
 *  org.objectweb.asm.tree.MethodNode
 *  org.objectweb.asm.tree.VarInsnNode
 */
package mods.battlegear2.coremod.transformers;

import java.util.List;
import mods.battlegear2.api.core.BattlegearTranslator;
import mods.battlegear2.api.core.IOffhandRender;
import mods.battlegear2.coremod.transformers.TransformerBase;
import org.apache.logging.log4j.Level;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.InsnList;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;
import org.objectweb.asm.tree.VarInsnNode;

public final class ItemRendererTransformer
extends TransformerBase {
    private String itemStackClass;
    private String itemRendererClass;
    private String minecraftClass;
    private String itemRendererMinecraftField;
    private String renderItem1stPersonMethodName;
    private String renderItem1stPersonMethodDesc;
    private String updateEquippedItemMethodName;

    public ItemRendererTransformer() {
        super("net.minecraft.client.renderer.ItemRenderer");
    }

    @Override
    void addInterface(List<String> interfaces) {
        interfaces.add(Type.getInternalName(IOffhandRender.class));
    }

    private AbstractInsnNode getReturnNode(MethodNode mn) {
        for (AbstractInsnNode insn : mn.instructions) {
            if (insn.getOpcode() != 177) continue;
            return insn;
        }
        return null;
    }

    private void processUpdateEquippedMethod(MethodNode mn) {
        this.sendPatchLog("updateEquippedItem");
        AbstractInsnNode insnNode = mn.instructions.getFirst();
        if (insnNode != null) {
            InsnList newList = new InsnList();
            newList.add((AbstractInsnNode)new VarInsnNode(25, 0));
            newList.add((AbstractInsnNode)new VarInsnNode(25, 0));
            newList.add((AbstractInsnNode)new FieldInsnNode(180, this.itemRendererClass, this.itemRendererMinecraftField, "L" + this.minecraftClass + ";"));
            newList.add((AbstractInsnNode)new MethodInsnNode(184, "mods/battlegear2/client/utils/BattlegearRenderHelper", "updateEquippedItem", "(L" + this.itemRendererClass + ";L" + this.minecraftClass + ";)V"));
            mn.instructions.insertBefore(insnNode, newList);
        }
    }

    private void processRenderItemMethod(MethodNode mn) {
        this.sendPatchLog("renderItemInFirstPerson");
        AbstractInsnNode insnNode = this.getReturnNode(mn);
        if (insnNode != null) {
            InsnList newList = new InsnList();
            newList.add((AbstractInsnNode)new VarInsnNode(23, 1));
            newList.add((AbstractInsnNode)new VarInsnNode(25, 0));
            newList.add((AbstractInsnNode)new FieldInsnNode(180, this.itemRendererClass, this.itemRendererMinecraftField, "L" + this.minecraftClass + ";"));
            newList.add((AbstractInsnNode)new VarInsnNode(25, 0));
            newList.add((AbstractInsnNode)new MethodInsnNode(184, "mods/battlegear2/client/utils/BattlegearRenderHelper", "renderItemInFirstPerson", "(FL" + this.minecraftClass + ";L" + this.itemRendererClass + ";)V"));
            mn.instructions.insertBefore(insnNode, newList);
        }
    }

    @Override
    boolean processMethods(List<MethodNode> methods) {
        int found = 0;
        for (MethodNode mn : methods) {
            if (mn.name.equals(this.renderItem1stPersonMethodName) && mn.desc.equals(this.renderItem1stPersonMethodDesc)) {
                this.processRenderItemMethod(mn);
                ++found;
                continue;
            }
            if (!mn.name.equals(this.updateEquippedItemMethodName) || !mn.desc.equals("()V")) continue;
            this.processUpdateEquippedMethod(mn);
            ++found;
        }
        methods.add(methods.size(), ItemRendererTransformer.generateSetter(this.itemRendererClass, "setItemToRender", "offHandItemToRender", "L" + this.itemStackClass + ";"));
        methods.add(methods.size(), ItemRendererTransformer.generateSetter(this.itemRendererClass, "setEquippedItemSlot", "equippedItemOffhandSlot", "I"));
        methods.add(methods.size(), ItemRendererTransformer.generateSetter(this.itemRendererClass, "setEquippedProgress", "equippedOffHandProgress", "F"));
        methods.add(methods.size(), ItemRendererTransformer.generateSetter(this.itemRendererClass, "setPrevEquippedProgress", "prevEquippedOffHandProgress", "F"));
        methods.add(methods.size(), ItemRendererTransformer.generateGetter(this.itemRendererClass, "getItemToRender", "offHandItemToRender", "L" + this.itemStackClass + ";"));
        methods.add(methods.size(), ItemRendererTransformer.generateGetter(this.itemRendererClass, "getEquippedItemSlot", "equippedItemOffhandSlot", "I"));
        methods.add(methods.size(), ItemRendererTransformer.generateGetter(this.itemRendererClass, "getEquippedProgress", "equippedOffHandProgress", "F"));
        methods.add(methods.size(), ItemRendererTransformer.generateGetter(this.itemRendererClass, "getPrevEquippedProgress", "prevEquippedOffHandProgress", "F"));
        return found == 2;
    }

    @Override
    boolean processFields(List<FieldNode> fields) {
        this.logger.log(Level.INFO, "\tAdding new fields to ItemRenderer");
        fields.add(fields.size(), new FieldNode(2, "offHandItemToRender", "L" + this.itemStackClass + ";", null, null));
        fields.add(fields.size(), new FieldNode(2, "equippedItemOffhandSlot", "I", null, (Object)-1));
        fields.add(fields.size(), new FieldNode(2, "equippedOffHandProgress", "F", null, (Object)Float.valueOf(0.0f)));
        fields.add(fields.size(), new FieldNode(2, "prevEquippedOffHandProgress", "F", null, (Object)Float.valueOf(0.0f)));
        return true;
    }

    @Override
    void setupMappings() {
        this.itemStackClass = BattlegearTranslator.getMapedClassName("item.ItemStack");
        this.itemRendererClass = BattlegearTranslator.getMapedClassName("client.renderer.ItemRenderer");
        this.minecraftClass = BattlegearTranslator.getMapedClassName("client.Minecraft");
        this.itemRendererMinecraftField = BattlegearTranslator.getMapedFieldName("mc", "mc");
        this.renderItem1stPersonMethodName = BattlegearTranslator.getMapedMethodName("renderItemInFirstPerson", "renderItemInFirstPerson");
        this.renderItem1stPersonMethodDesc = "(F)V";
        this.updateEquippedItemMethodName = BattlegearTranslator.getMapedMethodName("updateEquippedItem", "updateEquippedItem");
    }
}

