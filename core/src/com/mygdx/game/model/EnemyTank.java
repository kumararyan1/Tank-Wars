package com.mygdx.game.model;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.MathUtils;

public class EnemyTank extends Tank {
    public EnemyTank() {
        super(1010f, 138f, new Color(0.95f, 0.32f, 0.18f, 1f), "Enemy");
    }

    public void aimAt(PlayerTank player, float wind) {
        float distance = Math.abs(getX() - player.getX());
        setAngle(MathUtils.clamp(145f - distance * 0.035f + MathUtils.random(-7f, 7f), 106f, 166f));
        setPower(MathUtils.clamp(63f + distance * 0.065f + MathUtils.random(-9f, 12f), 55f, 128f));
    }
}
