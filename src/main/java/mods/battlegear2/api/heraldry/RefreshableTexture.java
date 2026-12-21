/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.renderer.texture.DynamicTexture
 */
package mods.battlegear2.api.heraldry;

import java.awt.image.BufferedImage;
import mods.battlegear2.api.heraldry.HeraldryData;
import mods.battlegear2.api.heraldry.PatternStore;
import net.minecraft.client.renderer.texture.DynamicTexture;

public class RefreshableTexture
extends DynamicTexture {
    private int width;
    private int height;

    public RefreshableTexture(BufferedImage par1BufferedImage) {
        super(par1BufferedImage);
        this.width = par1BufferedImage.getWidth();
        this.height = par1BufferedImage.getHeight();
    }

    public RefreshableTexture(int par1, int par2) {
        super(par1, par2);
        this.width = par1;
        this.height = par2;
    }

    public void refreshWith(HeraldryData data, boolean scale) {
        this.refreshWith(data.getPatternIndex(), data, scale);
    }

    public void refreshWith(int patternIndex, HeraldryData data, boolean scale) {
        if (patternIndex >= 0 && patternIndex < PatternStore.DEFAULT.patterns.size()) {
            this.refreshWith(PatternStore.DEFAULT.patterns.get(patternIndex), data, scale);
        }
    }

    public void refreshWith(int[][][][] pattern, HeraldryData data, boolean scale) {
        BufferedImage image = new BufferedImage(pattern[data.getPattern()][0].length, pattern[data.getPattern()][0][0].length, 6);
        for (int x = 0; x < image.getWidth(); ++x) {
            for (int y = 0; y < image.getHeight(); ++y) {
                image.setRGB(x, y, PatternStore.getBlendedSmallPixel(pattern, data.getPattern(), x, y, data.getColour(0), data.getColour(1), data.getColour(2)));
            }
        }
        if (scale && (image.getHeight() != this.height || image.getWidth() != this.width)) {
            image = (BufferedImage)image.getScaledInstance(this.width, this.height, 4);
        }
        int[] pixels = this.getTextureData();
        for (int x = 0; x < image.getWidth(); ++x) {
            for (int y = 0; y < image.getHeight(); ++y) {
                pixels[x + y * image.getWidth()] = image.getRGB(x, y);
            }
        }
    }
}

