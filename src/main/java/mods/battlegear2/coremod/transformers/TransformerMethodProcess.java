/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.objectweb.asm.tree.FieldNode
 *  org.objectweb.asm.tree.MethodNode
 */
package mods.battlegear2.coremod.transformers;

import java.util.List;
import mods.battlegear2.api.core.BattlegearTranslator;
import mods.battlegear2.coremod.transformers.TransformerBase;
import org.objectweb.asm.tree.FieldNode;
import org.objectweb.asm.tree.MethodNode;

public abstract class TransformerMethodProcess
extends TransformerBase {
    private final String meth;
    private final String devName;
    private final String desc;
    private String methName;

    public TransformerMethodProcess(String classPath, String method, String[] devs) {
        super(classPath);
        this.meth = method;
        this.devName = devs[0];
        this.desc = devs[1];
    }

    @Override
    boolean processMethods(List<MethodNode> methods) {
        for (MethodNode method : methods) {
            if (!method.name.equals(this.methName) || !method.desc.equals(this.desc)) continue;
            this.processMethod(method);
            return true;
        }
        return false;
    }

    abstract void processMethod(MethodNode var1);

    @Override
    boolean processFields(List<FieldNode> fields) {
        return true;
    }

    @Override
    void setupMappings() {
        this.methName = BattlegearTranslator.getMapedMethodName(this.meth, this.devName);
    }
}

