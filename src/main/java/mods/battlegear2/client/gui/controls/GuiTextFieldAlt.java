/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.client.gui.FontRenderer
 *  net.minecraft.client.gui.GuiTextField
 */
package mods.battlegear2.client.gui.controls;

import java.util.Locale;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;

public class GuiTextFieldAlt
extends GuiTextField {
    public GuiTextFieldAlt(FontRenderer par1FontRenderer, int par2, int par3, int par4, int par5) {
        super(0, par1FontRenderer, par2, par3, par4, par5);
    }

    public void setText(String par1Str) {
        super.setText(this.removeInvalidChars(par1Str));
    }

    public void writeText(String par1Str) {
        super.writeText(this.removeInvalidChars(par1Str));
    }

    private String removeInvalidChars(String string) {
        StringBuilder sb = new StringBuilder();
        string = string.toUpperCase(Locale.ENGLISH);
        for (int i = 0; i < string.length(); ++i) {
            char next = string.charAt(i);
            if (!Character.isDigit(next) && (next < 'A' || next > 'F')) continue;
            sb.append(next);
        }
        return sb.toString();
    }

    public int parseText() {
        int c1 = Integer.parseInt(this.getText(), 16);
        return (c1 & 0xF000) << 16 | (c1 & 0xF00) << 12 | (c1 & 0xF0) << 8 | (c1 & 0xF) << 4 | 0x8080808;
    }
}

