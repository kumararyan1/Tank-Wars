package com.mygdx.game.model.weapons;

import com.mygdx.game.view.GameRenderer;

public class Projectile implements GameRenderer.ProjectileView {
    private float x;
    private float y;
    private float velocityX;
    private float velocityY;
    private boolean active;

    public void launch(float x, float y, float velocityX, float velocityY) {
        this.x = x;
        this.y = y;
        this.velocityX = velocityX;
        this.velocityY = velocityY;
        this.active = true;
    }

    public void deactivate() {
        active = false;
    }

    void integrate(float delta, float wind, float gravity) {
        velocityY += gravity * delta;
        velocityX += wind * delta;
        x += velocityX * delta;
        y += velocityY * delta;
    }

    public float getX() {
        return x;
    }

    public float getY() {
        return y;
    }

    public float getVelocityX() {
        return velocityX;
    }

    public float getVx() {
        return velocityX;
    }

    public float getVelocityY() {
        return velocityY;
    }

    public float getVy() {
        return velocityY;
    }

    public boolean isActive() {
        return active;
    }
}
