package com.mygdx.game.model;

import com.badlogic.gdx.math.MathUtils;
import com.mygdx.game.model.weapons.Projectile;
import com.mygdx.game.model.weapons.ProjectilePhysics;

public class MatchState {
    private final Terrain terrain;
    private final PlayerTank player;
    private final EnemyTank enemy;
    private final Tank[] tanks;
    private final Projectile projectile;

    private Turn turn;
    private float wind;
    private float aiTimer;
    private String banner;
    private boolean gameOver;
    private boolean paused;

    public MatchState() {
        this.terrain = new Terrain();
        this.player = new PlayerTank();
        this.enemy = new EnemyTank();
        this.tanks = new Tank[] {player, enemy};
        this.projectile = new Projectile();
        reset();
    }

    public void reset() {
        terrain.generate();
        player.reset();
        enemy.reset();
        turn = Turn.PLAYER;
        projectile.deactivate();
        gameOver = false;
        paused = false;
        banner = "Your turn: aim, set power, fire";
        wind = randomWind();
        aiTimer = 0f;
        snapTanksToTerrain();
    }

    public void update(float delta) {
        if (paused || gameOver) {
            return;
        }
        if (projectile.isActive()) {
            updateProjectile(delta);
            return;
        }
        if (turn == Turn.ENEMY) {
            updateAi(delta);
        }
        snapTanksToTerrain();
    }

    public boolean fire() {
        Tank active = getActiveTank();
        if (active.getFuel() < 0f || projectile.isActive() || gameOver || paused) {
            return false;
        }
        ProjectilePhysics.launch(projectile, active);
        banner = active.getName() + " fired";
        return true;
    }

    public void moveActiveTank(float dx) {
        if (!canControlActiveTank()) {
            return;
        }
        getActiveTank().move(dx, terrain);
    }

    public void movePlayer(float dx) {
        if (turn != Turn.PLAYER || !canControlActiveTank()) {
            return;
        }
        player.move(dx, terrain);
    }

    public void adjustAim(float degrees) {
        if (!canControlActiveTank()) {
            return;
        }
        getActiveTank().adjustAim(degrees);
    }

    public void adjustPower(float amount) {
        if (!canControlActiveTank()) {
            return;
        }
        getActiveTank().adjustPower(amount);
    }

    public void aimActiveTankAt(float x, float y) {
        if (!canControlActiveTank()) {
            return;
        }
        getActiveTank().aimAt(x, y);
    }

    public void aimPlayerAt(float x, float y) {
        if (turn != Turn.PLAYER || !canControlActiveTank()) {
            return;
        }
        player.aimAt(x, y);
    }

    public void setPaused(boolean paused) {
        this.paused = paused;
    }

    public void togglePaused() {
        paused = !paused;
    }

    public Terrain getTerrain() {
        return terrain;
    }

    public float[] getTerrainHeights() {
        return terrain.getHeights();
    }

    public Tank[] getTanks() {
        return tanks;
    }

    public PlayerTank getPlayer() {
        return player;
    }

    public EnemyTank getEnemy() {
        return enemy;
    }

    public Tank getActiveTank() {
        return turn == Turn.PLAYER ? player : enemy;
    }

    public Projectile getProjectile() {
        return projectile;
    }

    public Turn getTurn() {
        return turn;
    }

    public int getCurrentTankIndex() {
        return turn == Turn.PLAYER ? 0 : 1;
    }

    public float getWind() {
        return wind;
    }

    public String getBanner() {
        return banner;
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isPaused() {
        return paused;
    }

    public boolean isPlayerTurn() {
        return turn == Turn.PLAYER;
    }

    private void updateAi(float delta) {
        aiTimer -= delta;
        if (aiTimer > 0f) {
            return;
        }
        enemy.aimAt(player, wind);
        fire();
    }

    private void updateProjectile(float delta) {
        ProjectilePhysics.update(projectile, delta, wind);
        if (ProjectilePhysics.isOutOfBounds(projectile)) {
            endTurn("Shot missed");
            return;
        }
        if (projectile.getY() <= terrain.getHeight(projectile.getX()) + GameConfig.PROJECTILE_RADIUS) {
            explode(projectile.getX(), projectile.getY());
            return;
        }
        for (int i = 0; i < tanks.length; i++) {
            if (ProjectilePhysics.hitsTank(projectile, tanks[i])) {
                explode(projectile.getX(), projectile.getY());
                return;
            }
        }
    }

    private void explode(float x, float y) {
        terrain.deform(x, y);
        for (int i = 0; i < tanks.length; i++) {
            Tank tank = tanks[i];
            float dx = x - tank.getX();
            float dy = y - (tank.getY() + 10f);
            float distance = (float) Math.sqrt(dx * dx + dy * dy);
            if (distance < GameConfig.EXPLOSION_RADIUS * 2.2f) {
                int damage = (int) MathUtils.clamp(78f - distance * 0.58f, 0f, 78f);
                tank.applyDamage(damage);
            }
        }
        snapTanksToTerrain();
        if (player.isDead() || enemy.isDead()) {
            gameOver = true;
            projectile.deactivate();
            banner = player.isDead() ? "Enemy wins - tap any control or press R" : "Player wins - tap any control or press R";
            return;
        }
        endTurn("Impact");
    }

    private void endTurn(String message) {
        projectile.deactivate();
        turn = turn == Turn.PLAYER ? Turn.ENEMY : Turn.PLAYER;
        getActiveTank().startTurn();
        wind = randomWind();
        aiTimer = turn == Turn.ENEMY ? GameConfig.AI_TURN_DELAY : 0f;
        banner = turn == Turn.PLAYER ? "Your turn" : "Enemy is aiming";
        if (message != null && message.length() > 0) {
            banner += " - " + message;
        }
    }

    private boolean canControlActiveTank() {
        return !projectile.isActive() && !gameOver && !paused;
    }

    private void snapTanksToTerrain() {
        for (int i = 0; i < tanks.length; i++) {
            tanks[i].snapToTerrain(terrain);
        }
    }

    private float randomWind() {
        return MathUtils.random(GameConfig.WIND_MIN, GameConfig.WIND_MAX);
    }
}
