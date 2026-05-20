package com.mygdx.game.model;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;
import com.mygdx.game.view.GameRenderer;

public abstract class Tank implements GameRenderer.TankView {
    private final Color color;
    private final String name;
    private final float startingX;
    private final float startingAngle;

    private float x;
    private float y;
    private float angle;
    private float power;
    private float fuel;
    private int health;
    private boolean dead;

    protected Tank(float startingX, float startingAngle, Color color, String name) {
        this.startingX = startingX;
        this.startingAngle = startingAngle;
        this.color = new Color(color);
        this.name = name;
        reset();
    }

    public void reset() {
        this.x = startingX;
        this.angle = startingAngle;
        this.power = GameConfig.STARTING_POWER;
        this.fuel = GameConfig.TURN_FUEL;
        this.health = GameConfig.STARTING_HEALTH;
        this.dead = false;
    }

    public void move(float dx, Terrain terrain) {
        if (dead || fuel <= 0f) {
            return;
        }
        float nextX = MathUtils.clamp(x + dx, GameConfig.TANK_WIDTH / 2f, GameConfig.WORLD_WIDTH - GameConfig.TANK_WIDTH / 2f);
        float cost = Math.abs(nextX - x) * GameConfig.MOVE_FUEL_COST;
        if (cost > fuel) {
            nextX = x + Math.signum(dx) * fuel / GameConfig.MOVE_FUEL_COST;
            cost = fuel;
        }
        x = nextX;
        fuel -= cost;
        snapToTerrain(terrain);
    }

    public void adjustAim(float degrees) {
        angle = MathUtils.clamp(angle + degrees, GameConfig.MIN_AIM_ANGLE, GameConfig.MAX_AIM_ANGLE);
    }

    public void adjustPower(float amount) {
        power = MathUtils.clamp(power + amount, GameConfig.MIN_POWER, GameConfig.MAX_POWER);
    }

    public void aimAt(float targetX, float targetY) {
        float targetAngle = MathUtils.atan2(targetY - y, targetX - x) * MathUtils.radiansToDegrees;
        angle = MathUtils.clamp(targetAngle, GameConfig.MIN_AIM_ANGLE, GameConfig.MAX_AIM_ANGLE);
        float dx = targetX - x;
        float dy = targetY - y;
        float distance = (float) Math.sqrt(dx * dx + dy * dy);
        power = MathUtils.clamp(distance * 0.45f, GameConfig.TOUCH_AIM_MIN_POWER, GameConfig.TOUCH_AIM_MAX_POWER);
    }

    public void snapToTerrain(Terrain terrain) {
        y = terrain.getHeight(x) + GameConfig.TANK_HEIGHT * 0.5f;
    }

    public void startTurn() {
        fuel = GameConfig.TURN_FUEL;
    }

    public void applyDamage(int damage) {
        if (damage <= 0 || dead) {
            return;
        }
        health = Math.max(0, health - damage);
        dead = health <= 0;
    }

    public Color getColor() {
        return color;
    }

    public String getName() {
        return name;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getAngle() {
        return angle;
    }

    public void setAngle(float angle) {
        this.angle = MathUtils.clamp(angle, GameConfig.MIN_AIM_ANGLE, GameConfig.MAX_AIM_ANGLE);
    }

    public float getPower() {
        return power;
    }

    public void setPower(float power) {
        this.power = MathUtils.clamp(power, GameConfig.MIN_POWER, GameConfig.MAX_POWER);
    }

    public float getFuel() {
        return fuel;
    }

    public int getHealth() {
        return health;
    }

    public boolean isDead() {
        return dead;
    }
}
