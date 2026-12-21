/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.resources.I18n
 */
package mods.battlegear2.utils;

import java.util.Locale;
import net.minecraft.client.resources.I18n;

public enum Sheath {
    BACK,
    HIP,
    NONE;


    public Sheath next() {
        if (this == BACK) {
            return HIP;
        }
        if (this == HIP) {
            return NONE;
        }
        return BACK;
    }

    public String format() {
        return I18n.format((String)"render.sheathed", (Object[])new Object[]{this.toString().toLowerCase(Locale.ENGLISH)});
    }

    public static String[] names() {
        return new String[]{"BACK", "HIP", "NONE"};
    }

    public static Sheath from(String text) {
        try {
            return Sheath.valueOf(text);
        }
        catch (Exception exception) {
            return NONE;
        }
    }
}

