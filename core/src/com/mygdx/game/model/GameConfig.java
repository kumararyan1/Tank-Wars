package com.mygdx.game.model;

public final class GameConfig {
    public static final float WORLD_WIDTH = 1200f;
    public static final float WORLD_HEIGHT = 630f;
    public static final float GRAVITY = -185f;
    public static final float TANK_WIDTH = 54f;
    public static final float TANK_HEIGHT = 25f;
    public static final float BARREL_LENGTH = 45f;
    public static final float PROJECTILE_RADIUS = 6f;
    public static final float EXPLOSION_RADIUS = 48f;
    public static final float WIND_MIN = -22f;
    public static final float WIND_MAX = 22f;
    public static final float TURN_FUEL = 42f;
    public static final float STARTING_POWER = 82f;
    public static final int STARTING_HEALTH = 100;
    public static final float MOVE_FUEL_COST = 0.12f;
    public static final float PLAYER_MOVE_SPEED = 95f;
    public static final float AIM_SPEED = 62f;
    public static final float POWER_SPEED = 55f;
    public static final float PROJECTILE_SPEED_SCALE = 3.15f;
    public static final float AI_TURN_DELAY = 0.85f;

    public static final float MIN_AIM_ANGLE = 8f;
    public static final float MAX_AIM_ANGLE = 172f;
    public static final float MIN_POWER = 25f;
    public static final float MAX_POWER = 140f;
    public static final float TOUCH_AIM_MIN_POWER = 35f;
    public static final float TOUCH_AIM_MAX_POWER = 135f;

    private GameConfig() {
    }
}
