/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.ItemMeshDefinition
 *  net.minecraft.client.resources.model.ModelResourceLocation
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.api.quiver;

import mods.battlegear2.api.quiver.IArrowContainer2;
import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.item.ItemStack;

public final class QuiverMesh
implements ItemMeshDefinition {
    private final ItemMeshDefinition empty;
    private final String suf;

    public QuiverMesh(String suffix, ItemMeshDefinition emptyQuiverMesh) {
        this.suf = suffix;
        this.empty = emptyQuiverMesh;
    }

    public ModelResourceLocation getModelLocation(ItemStack stack) {
        ModelResourceLocation emptyQuiver = this.empty.getModelLocation(stack);
        if (stack.getItem() instanceof IArrowContainer2) {
            IArrowContainer2 quiver = (IArrowContainer2)stack.getItem();
            boolean hasArrows = false;
            int maxStack = quiver.getSlotCount(stack);
            for (int i = 0; i < maxStack && !hasArrows; ++i) {
                hasArrows = quiver.getStackInSlot(stack, i) != null;
            }
            if (hasArrows) {
                String variant = emptyQuiver.getVariant();
                String path = emptyQuiver.toString().replace("#" + variant, this.suf);
                return new ModelResourceLocation(path, variant);
            }
        }
        return emptyQuiver;
    }
}

