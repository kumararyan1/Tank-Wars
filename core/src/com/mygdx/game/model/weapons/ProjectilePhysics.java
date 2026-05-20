package com.mygdx.game.model.weapons;

import com.badlogic.gdx.math.MathUtils;
import com.mygdx.game.model.GameConfig;
import com.mygdx.game.model.Tank;

public final class ProjectilePhysics {
    private ProjectilePhysics() {
    }

    public static void launch(Projectile projectile, Tank tank) {
        float radians = tank.getAngle() * MathUtils.degreesToRadians;
        float muzzleX = tank.getX() + MathUtils.cos(radians) * GameConfig.BARREL_LENGTH;
        float muzzleY = tank.getY() + 10f + MathUtils.sin(radians) * GameConfig.BARREL_LENGTH;
        float velocityX = MathUtils.cos(radians) * tank.getPower() * GameConfig.PROJECTILE_SPEED_SCALE;
        float velocityY = MathUtils.sin(radians) * tank.getPower() * GameConfig.PROJECTILE_SPEED_SCALE;
        projectile.launch(muzzleX, muzzleY, velocityX, velocityY);
    }

    public static void update(Projectile projectile, float delta, float wind) {
        projectile.integrate(delta, wind, GameConfig.GRAVITY);
    }

    public static boolean isOutOfBounds(Projectile projectile) {
        return projectile.getX() < -40f
                || projectile.getX() > GameConfig.WORLD_WIDTH + 40f
                || projectile.getY() < -40f
                || projectile.getY() > GameConfig.WORLD_HEIGHT + 160f;
    }

    public static boolean hitsTank(Projectile projectile, Tank tank) {
        if (tank.isDead()) {
            return false;
        }
        float dx = projectile.getX() - tank.getX();
        float dy = projectile.getY() - (tank.getY() + 10f);
        return Math.sqrt(dx * dx + dy * dy) < 34f;
    }
}
