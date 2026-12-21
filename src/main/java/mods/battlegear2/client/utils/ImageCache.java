/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.cache.CacheBuilder
 *  com.google.common.cache.CacheLoader
 *  com.google.common.cache.LoadingCache
 *  net.minecraft.client.renderer.texture.DynamicTexture
 *  net.minecraft.item.ItemStack
 */
package mods.battlegear2.client.utils;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import mods.battlegear2.api.heraldry.IHeraldryItem;
import mods.battlegear2.client.utils.ImageData;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.item.ItemStack;

public class ImageCache {
    public static int CACHE_SIZE = 25;
    private static ItemStack temp;
    private static final DynamicTexture defaultTexture;
    private static final DynamicTexture test1;
    private static final LoadingCache<String, DynamicTexture> imageCache;

    public static void setTexture(ItemStack stack) {
        if (stack != null && stack.getItem() instanceof IHeraldryItem && ((IHeraldryItem)stack.getItem()).hasHeraldry(stack)) {
            ImageData id = new ImageData(((IHeraldryItem)stack.getItem()).getHeraldry(stack));
            id.setTexture(test1.getTextureData());
            test1.updateDynamicTexture();
        } else {
            ImageData.defaultImage.setTexture(defaultTexture.getTextureData());
            defaultTexture.updateDynamicTexture();
        }
    }

    static {
        defaultTexture = new DynamicTexture(32, 32);
        test1 = new DynamicTexture(32, 32);
        ImageData.defaultImage.setTexture(defaultTexture.getTextureData());
        imageCache = CacheBuilder.newBuilder().maximumSize((long)CACHE_SIZE).build((CacheLoader)new CacheLoader<String, DynamicTexture>(){

            public DynamicTexture load(String key) throws Exception {
                DynamicTexture texture = new DynamicTexture(32, 32);
                if (temp != null && temp.getItem() instanceof IHeraldryItem && ((IHeraldryItem)temp.getItem()).hasHeraldry(temp)) {
                    new ImageData(((IHeraldryItem)temp.getItem()).getHeraldry(temp)).setTexture(texture.getTextureData());
                }
                return texture;
            }
        });
        CacheBuilder.newBuilder().build();
    }
}

