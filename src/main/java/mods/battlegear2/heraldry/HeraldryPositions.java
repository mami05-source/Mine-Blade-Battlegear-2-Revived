/*
 * Decompiled with CFR 0.152.
 */
package mods.battlegear2.heraldry;

public enum HeraldryPositions {
    SINGLE(1, new float[]{-0.2f}, new float[]{-0.2f}, 1.4f, new boolean[]{false}, new boolean[]{false}),
    SINGLE_FLIP(1, new float[]{-0.2f}, new float[]{-0.2f}, 1.4f, new boolean[]{true}, new boolean[]{false}),
    DOUBLE_HORIZ(2, new float[]{-1.25f, -1.25f}, new float[]{-0.75f, -0.75f}, 2.5f, new boolean[]{false, true}, new boolean[]{false, false}),
    DOUBLE_HORIZ_FLIP_COLOURS(2, new float[]{-1.25f, -1.25f}, new float[]{-0.75f, -0.75f}, 2.5f, new boolean[]{false, true}, new boolean[]{true, false}),
    DOUBLE_VERT(2, new float[]{-0.75f, -0.75f}, new float[]{-0.25f, -1.25f}, 2.5f, new boolean[]{false, false}, new boolean[]{false, false}),
    DOUBLE_VERT_FLIP_COLOURS(2, new float[]{-0.75f, -0.75f}, new float[]{-0.25f, -1.25f}, 2.5f, new boolean[]{false, false}, new boolean[]{false, true}),
    FOUR(4, new float[]{-1.25f, -1.25f, -1.25f, -1.25f}, new float[]{-0.25f, -1.25f, -1.25f, -0.25f}, 2.5f, new boolean[]{false, true, false, true}, new boolean[]{false, false, false, false}),
    FOUR_FLIP_COLOURS(4, new float[]{-1.25f, -1.25f, -1.25f, -1.25f}, new float[]{-0.25f, -1.25f, -1.25f, -0.25f}, 2.5f, new boolean[]{false, true, false, true}, new boolean[]{true, true, false, false});

    private int passess;
    private float[] sourceX;
    private float[] sourceY;
    private float width;
    private boolean[] patternFlip;
    private boolean[] altColours;

    private HeraldryPositions(int passess, float[] sourceX, float[] sourceY, float width, boolean[] patternFlip, boolean[] altColours) {
        this.passess = passess;
        this.sourceX = sourceX;
        this.sourceY = sourceY;
        this.width = width;
        this.patternFlip = patternFlip;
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

    public float getWidth() {
        return this.width;
    }

    public boolean getPatternFlip(int pass) {
        return this.patternFlip[pass];
    }

    public boolean getAltColours(int pass) {
        return this.altColours[pass];
    }
}

