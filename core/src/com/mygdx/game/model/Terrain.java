package com.mygdx.game.model;

import com.badlogic.gdx.math.MathUtils;

public class Terrain {
    private static final float MIN_HEIGHT = 80f;
    private static final float MAX_HEIGHT = 360f;
    private static final float CRATER_FLOOR = 42f;

    private final float[] heights;

    public Terrain() {
        this((int) GameConfig.WORLD_WIDTH + 1);
    }

    public Terrain(int samples) {
        this.heights = new float[samples];
    }

    public void generate() {
        for (int i = 0; i < heights.length; i++) {
            float x = i;
            float base = 130f;
            float hills = 78f * MathUtils.sin(x * 0.008f) + 38f * MathUtils.sin(x * 0.019f + 1.8f);
            float valley = 70f * MathUtils.sin(x * 0.004f + 2.6f);
            heights[i] = MathUtils.clamp(base + hills + valley, MIN_HEIGHT, MAX_HEIGHT);
        }
        smooth(7);
    }

    public void deform(float centerX, float centerY) {
        int left = Math.max(0, (int) (centerX - GameConfig.EXPLOSION_RADIUS));
        int right = Math.min(heights.length - 1, (int) (centerX + GameConfig.EXPLOSION_RADIUS));
        for (int x = left; x <= right; x++) {
            float dx = x - centerX;
            float depth = (float) Math.sqrt(GameConfig.EXPLOSION_RADIUS * GameConfig.EXPLOSION_RADIUS - dx * dx);
            float craterBottom = centerY - depth;
            if (heights[x] > craterBottom) {
                heights[x] = Math.max(CRATER_FLOOR, craterBottom);
            }
        }
        smoothRange(left - 6, right + 6);
    }

    public float getHeight(float x) {
        int ix = MathUtils.clamp((int) x, 0, heights.length - 1);
        return heights[ix];
    }

    public float[] getHeights() {
        return heights;
    }

    public int size() {
        return heights.length;
    }

    private void smooth(int passes) {
        for (int pass = 0; pass < passes; pass++) {
            for (int i = 1; i < heights.length - 1; i++) {
                heights[i] = (heights[i - 1] + heights[i] + heights[i + 1]) / 3f;
            }
        }
    }

    private void smoothRange(int from, int to) {
        int left = Math.max(1, from);
        int right = Math.min(heights.length - 2, to);
        for (int pass = 0; pass < 3; pass++) {
            for (int i = left; i <= right; i++) {
                heights[i] = heights[i] * 0.55f + (heights[i - 1] + heights[i + 1]) * 0.225f;
            }
        }
    }
}
