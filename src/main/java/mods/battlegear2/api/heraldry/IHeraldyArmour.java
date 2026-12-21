/*
 * Decompiled with CFR 0.152.
 */
package mods.battlegear2.api.heraldry;

import mods.battlegear2.api.heraldry.IHeraldryItem;
import mods.battlegear2.api.heraldry.PatternStore;

public interface IHeraldyArmour
extends IHeraldryItem {
    public String getBaseArmourPath(int var1);

    public String getPatternArmourPath(PatternStore var1, int var2, int var3);
}

