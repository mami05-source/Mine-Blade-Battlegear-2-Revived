/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.texture.AbstractTexture
 *  net.minecraft.client.renderer.texture.TextureUtil
 *  net.minecraft.client.resources.IResourceManager
 */
package mods.battlegear2.api.heraldry;

import java.awt.image.BufferedImage;
import mods.battlegear2.api.heraldry.HeraldryData;
import mods.battlegear2.api.heraldry.PatternStore;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;

public class HeraldryTextureSmall
extends AbstractTexture {
    private HeraldryData heraldryData;

    public HeraldryTextureSmall(HeraldryData crest) {
        this.heraldryData = crest;
    }

    public void loadTexture(IResourceManager resourcemanager) {
        int[][][][] patt = PatternStore.DEFAULT.patterns.get(this.heraldryData.getPatternIndex());
        BufferedImage image = new BufferedImage(patt[this.heraldryData.getPattern()][0].length, patt[this.heraldryData.getPattern()][0][0].length, 6);
        for (int x = 0; x < image.getWidth(); ++x) {
            for (int y = 0; y < image.getHeight(); ++y) {
                image.setRGB(x, y, PatternStore.getBlendedSmallPixel(patt, this.heraldryData.getPattern(), x, y, this.heraldryData.getColour(0), this.heraldryData.getColour(1), this.heraldryData.getColour(2)));
            }
        }
        TextureUtil.uploadTextureImage((int)this.getGlTextureId(), (BufferedImage)image);
    }
}

