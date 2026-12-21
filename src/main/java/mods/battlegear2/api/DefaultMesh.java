/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.ItemMeshDefinition
 *  net.minecraft.client.resources.model.ModelResourceLocation
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.api;

import net.minecraft.client.renderer.ItemMeshDefinition;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.item.ItemStack;

public final class DefaultMesh
implements ItemMeshDefinition {
    public static final ItemMeshDefinition INVENTORY = new DefaultMesh("inventory");
    private final String var;

    public DefaultMesh(String variant) {
        this.var = variant;
    }

    public ModelResourceLocation getModelLocation(ItemStack stack) {
        return new ModelResourceLocation(stack.getUnlocalizedName().replace("item.", ""), this.var);
    }
}

