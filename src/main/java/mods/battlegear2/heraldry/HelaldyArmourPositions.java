/*
 * Decompiled with CFR 0.152.
 */
package mods.battlegear2.heraldry;

public enum HelaldyArmourPositions {
    SINGLE(1, new float[]{0.0f}, new float[]{0.0f}, new float[]{1.0f}, new float[]{1.0f}, new boolean[]{false}),
    SINGLE_FLIP(1, new float[]{1.0f}, new float[]{0.0f}, new float[]{0.0f}, new float[]{1.0f}, new boolean[]{false}),
    DOUBLE_HORIZ(2, new float[]{1.0f, -1.0f}, new float[]{-0.5f, -0.5f}, new float[]{-1.0f, 1.0f}, new float[]{1.5f, 1.5f}, new boolean[]{false, false}),
    DOUBLE_HORIZ_FLIP_COLOURS(2, new float[]{1.0f, -1.0f}, new float[]{-0.5f, -0.5f}, new float[]{-1.0f, 1.0f}, new float[]{1.5f, 1.5f}, new boolean[]{false, true}),
    DOUBLE_VERT(2, new float[]{-0.5f, -0.5f}, new float[]{0.0f, -1.0f}, new float[]{1.5f, 1.5f}, new float[]{2.0f, 1.0f}, new boolean[]{false, false}),
    DOUBLE_VERT_FLIP_COLOURS(2, new float[]{-0.5f, -0.5f}, new float[]{0.0f, -1.0f}, new float[]{1.5f, 1.5f}, new float[]{2.0f, 1.0f}, new boolean[]{false, true}),
    FOUR(4, new float[]{1.0f, -1.0f, 1.0f, -1.0f}, new float[]{0.0f, 0.0f, -1.0f, -1.0f}, new float[]{-1.0f, 1.0f, -1.0f, 1.0f}, new float[]{2.0f, 2.0f, 1.0f, 1.0f}, new boolean[]{false, false, false, false}),
    FOUR_FLIP_COLOURS(4, new float[]{1.0f, -1.0f, 1.0f, -1.0f}, new float[]{0.0f, 0.0f, -1.0f, -1.0f}, new float[]{-1.0f, 1.0f, -1.0f, 1.0f}, new float[]{2.0f, 2.0f, 1.0f, 1.0f}, new boolean[]{false, true, true, false});

    private int passess;
    private float[] sourceX;
    private float[] sourceY;
    private float[] sourceXEnd;
    private float[] sourceYEnd;
    private boolean[] altColours;

    private HelaldyArmourPositions(int passess, float[] sourceX, float[] sourceY, float[] sourceXEnd, float[] sourceYEnd, boolean[] altColours) {
        this.passess = passess;
        this.sourceX = sourceX;
        this.sourceY = sourceY;
        this.sourceXEnd = sourceXEnd;
        this.sourceYEnd = sourceYEnd;
        this.altColours = altColours;
    }

    public int getPassess() {
        return this.passess;
    }

    public float getSourceX(int pass) {
        return this.sourceX[pass];
    }

    public float getSourceY(int pass) {
        return this.sourceY[pass];
    }

    public float getXEnd(int pass) {
        return this.sourceXEnd[pass];
    }

    public float getYEnd(int pass) {
        return this.sourceYEnd[pass];
    }

    public boolean getAltColours(int pass) {
        return this.altColours[pass];
    }
}

