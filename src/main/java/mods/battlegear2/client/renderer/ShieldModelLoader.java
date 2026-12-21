/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.ImmutableMap
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.GlStateManager
 *  net.minecraft.client.renderer.RenderHelper
 *  net.minecraft.client.renderer.block.model.BlockPart
 *  net.minecraft.client.renderer.block.model.BlockPartFace
 *  net.minecraft.client.renderer.block.model.ItemCameraTransforms$TransformType
 *  net.minecraft.client.renderer.block.model.ModelBlock
 *  net.minecraft.client.resources.model.ModelResourceLocation
 *  net.minecraft.item.Item
 *  net.minecraft.item.ItemStack
 *  net.minecraft.util.EnumFacing
 *  net.minecraft.util.ResourceLocation
 *  net.minecraftforge.client.event.ModelBakeEvent
 *  net.minecraftforge.client.event.RenderItemInFrameEvent
 *  net.minecraftforge.client.model.IFlexibleBakedModel
 *  net.minecraftforge.client.model.IModel
 *  net.minecraftforge.client.model.IRetexturableModel
 *  net.minecraftforge.fml.common.eventhandler.SubscribeEvent
 *  org.lwjgl.util.vector.Vector3f
 */
package mods.battlegear2.client.renderer;

import com.google.common.collect.ImmutableMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import mods.battlegear2.api.DefaultMesh;
import mods.battlegear2.client.renderer.BaseModelLoader;
import mods.battlegear2.items.ItemShield;
import mods.battlegear2.utils.BattlegearConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.block.model.BlockPart;
import net.minecraft.client.renderer.block.model.BlockPartFace;
import net.minecraft.client.renderer.block.model.ItemCameraTransforms;
import net.minecraft.client.renderer.block.model.ModelBlock;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.RenderItemInFrameEvent;
import net.minecraftforge.client.model.IFlexibleBakedModel;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.IRetexturableModel;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.util.vector.Vector3f;

public class ShieldModelLoader
extends BaseModelLoader {
    private final Vector3f backTranslation;
    private final Vector3f trimTranslation;
    private static final Pattern NUMBER = Pattern.compile("\\d");
    private static final String BACK_EXTENSION = ".back";
    private static final String TRIM_EXTENSION = ".trim";

    public ShieldModelLoader() {
        this(0.0f, 0.5f);
    }

    public ShieldModelLoader(float backWidth, float trimWidth) {
        this.backTranslation = new Vector3f(0.0f, 0.0f, backWidth);
        this.trimTranslation = new Vector3f(0.0f, 0.0f, trimWidth);
    }

    @SubscribeEvent
    public void onFrame(RenderItemInFrameEvent frameEvent) {
        if (frameEvent.item.getItem() instanceof ItemShield) {
            GlStateManager.scale((float)0.5f, (float)0.5f, (float)0.5f);
            if (!Minecraft.getMinecraft().getRenderItem().shouldRenderItemIn3D(frameEvent.item)) {
                GlStateManager.rotate((float)180.0f, (float)0.0f, (float)1.0f, (float)0.0f);
            }
            GlStateManager.pushAttrib();
            RenderHelper.enableStandardItemLighting();
            Minecraft.getMinecraft().getRenderItem().renderItemModelForEntity(frameEvent.item, null, ItemCameraTransforms.TransformType.GUI);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.popAttrib();
            frameEvent.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onModelBaked(ModelBakeEvent modelBakeEvent) {
        this.setLoader(modelBakeEvent.modelLoader);
        for (ItemShield shield : BattlegearConfig.shield) {
            IFlexibleBakedModel baked;
            ModelBlock front;
            ModelBlock internalFrontModel;
            ModelResourceLocation mainLoc;
            ResourceLocation itemLoc;
            IModel originalModel;
            if (shield == null || !((originalModel = this.getModel(itemLoc = new ResourceLocation((mainLoc = DefaultMesh.INVENTORY.getModelLocation(new ItemStack((Item)shield))).getResourceDomain(), "item/" + mainLoc.getResourcePath()))) instanceof IRetexturableModel) || (internalFrontModel = this.getInternalModel(originalModel)) == null || (front = this.makeItem(internalFrontModel)) == null || (baked = this.wrap(this.join((IRetexturableModel)originalModel, front), (ResourceLocation)mainLoc)) == null) continue;
            modelBakeEvent.modelRegistry.putObject((Object)mainLoc, (Object)baked);
        }
        this.setLoader(null);
    }

    private ModelBlock join(IRetexturableModel model, ModelBlock front) {
        HashMap temp = new HashMap();
        temp.putAll(front.textures);
        int backIndex = -1;
        int trimIndex = -1;
        HashMap copy = new HashMap();
        for (Map.Entry entry : temp.entrySet()) {
            String[] number;
            if (!((String)entry.getKey()).startsWith("layer")) continue;
            if (((String)entry.getValue()).endsWith(BACK_EXTENSION)) {
                number = NUMBER.split((CharSequence)entry.getKey(), 2);
                backIndex = Integer.valueOf(((String)entry.getKey()).substring(number[0].length()));
                continue;
            }
            if (!((String)entry.getValue()).endsWith(TRIM_EXTENSION)) continue;
            number = NUMBER.split((CharSequence)entry.getKey(), 2);
            trimIndex = Integer.valueOf(((String)entry.getKey()).substring(number[0].length()));
            copy.put("layer0", entry.getValue());
        }
        ArrayList<BlockPart> elements = new ArrayList<BlockPart>();
        if (trimIndex != -1) {
            ModelBlock trim;
            String trimTexture = (String)copy.get("layer0");
            for (String key : temp.keySet()) {
                copy.put(key, trimTexture);
            }
            ModelBlock internaltrim = this.getInternalModel(model.retexture(ImmutableMap.copyOf(copy)));
            if (internaltrim != null && (trim = this.makeItem(internaltrim)) != null) {
                for (BlockPart part : trim.getElements()) {
                    part.mapFaces.remove(EnumFacing.SOUTH);
                    HashMap faces = new HashMap();
                    for (Map.Entry entry : part.mapFaces.entrySet()) {
                        if (entry.getValue() == null) continue;
                        faces.put(entry.getKey(), new BlockPartFace(null, trimIndex, "layer" + trimIndex, ((BlockPartFace)entry.getValue()).blockFaceUV));
                    }
                    part.mapFaces.putAll(faces);
                    Vector3f.sub((Vector3f)part.positionFrom, (Vector3f)this.trimTranslation, (Vector3f)part.positionFrom);
                    Vector3f.sub((Vector3f)part.positionTo, (Vector3f)this.trimTranslation, (Vector3f)part.positionTo);
                    Vector3f.sub((Vector3f)part.positionTo, (Vector3f)this.trimTranslation, (Vector3f)part.positionTo);
                    elements.add(part);
                }
            }
        }
        for (BlockPart part : front.getElements()) {
            BlockPartFace face;
            if (trimIndex != -1 && (face = (BlockPartFace)part.mapFaces.get(EnumFacing.NORTH)) != null && face.tintIndex == trimIndex) continue;
            Vector3f.add((Vector3f)part.positionTo, (Vector3f)this.backTranslation, (Vector3f)part.positionTo);
            if (!(backIndex == -1 || (face = (BlockPartFace)part.mapFaces.get(EnumFacing.SOUTH)) == null || face.tintIndex == backIndex && face.texture != null && face.texture.equals("layer" + backIndex))) {
                part.mapFaces.put(EnumFacing.SOUTH, new BlockPartFace(face.cullFace, backIndex, "layer" + backIndex, face.blockFaceUV));
            }
            face = (BlockPartFace)part.mapFaces.get(EnumFacing.NORTH);
            if (!(trimIndex == -1 || face == null || face.tintIndex == trimIndex && face.texture != null && face.texture.equals("layer" + trimIndex))) {
                part.mapFaces.put(EnumFacing.NORTH, new BlockPartFace(face.cullFace, trimIndex, "layer" + trimIndex, face.blockFaceUV));
            }
            if (face != null && face.texture != null && ((String)temp.get(face.texture)).endsWith(BACK_EXTENSION)) {
                part.mapFaces.put(EnumFacing.NORTH, new BlockPartFace(face.cullFace, 0, "layer0", face.blockFaceUV));
            }
            if ((face = (BlockPartFace)part.mapFaces.get(EnumFacing.SOUTH)) != null && face.texture != null && ((String)temp.get(face.texture)).endsWith(TRIM_EXTENSION)) {
                part.mapFaces.put(EnumFacing.SOUTH, new BlockPartFace(face.cullFace, 0, "layer0", face.blockFaceUV));
            }
            elements.add(part);
        }
        return new ModelBlock(null, elements, (Map)ImmutableMap.copyOf((Map)front.textures), false, false, front.getAllTransforms());
    }
}

