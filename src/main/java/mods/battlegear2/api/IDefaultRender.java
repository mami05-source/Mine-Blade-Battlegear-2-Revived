/*
 * Decompiled with CFR 0.152.
 */
package mods.battlegear2.api;

public interface IDefaultRender {
    public boolean useDefaultRenderer();

    public RenderType getRenderer();

    public void setRenderState(boolean var1);

    public static enum RenderType {
        Bow,
        FlagPole,
        Quiver,
        Shield,
        Spear,
        HeraldryCrest,
        HeraldryItem;

    }
}

