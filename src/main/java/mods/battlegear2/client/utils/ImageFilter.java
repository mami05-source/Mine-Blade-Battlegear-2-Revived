/*
 * Decompiled with CFR 0.152.
 */
package mods.battlegear2.client.utils;

import java.io.File;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import javax.swing.filechooser.FileFilter;
import mods.battlegear2.utils.FileExtension;

public class ImageFilter
extends FileFilter {
    public static final List<String> DEFAULT = Arrays.asList("png", "tiff", "tif", "gif", "bmp", "jpeg", "jpg");
    private final List<String> valid;

    public ImageFilter(List<String> validExt) {
        this.valid = validExt;
    }

    @Override
    public boolean accept(File pathname) {
        String extention = new FileExtension(pathname).get();
        return extention == null || this.valid.contains(extention.toLowerCase(Locale.ENGLISH));
    }

    @Override
    public String getDescription() {
        return "Images";
    }
}

