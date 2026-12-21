/*
 * Decompiled with CFR 0.152.
 */
package mods.battlegear2.utils;

import java.io.File;

public class FileExtension
extends File {
    public FileExtension(File file) {
        super(file.getAbsolutePath());
    }

    public FileExtension(String path) {
        super(path);
    }

    public String get() {
        int index = this.getPath().lastIndexOf(46);
        if (index >= 0) {
            return this.getPath().substring(index + 1);
        }
        return null;
    }

    public boolean isImage() {
        return this.get() != null && (this.get().equalsIgnoreCase("jpg") || this.get().equalsIgnoreCase("jpeg") || this.get().equalsIgnoreCase("gif") || this.get().equalsIgnoreCase("png"));
    }
}

