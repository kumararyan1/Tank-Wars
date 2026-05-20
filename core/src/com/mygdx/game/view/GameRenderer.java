package com.mygdx.game.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Disposable;
import com.mygdx.game.ui.GameControls;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * LibGDX renderer for the Tank Wars gameplay view.
 *
 * <p>The renderer deliberately consumes a small typed RenderState instead of
 * owning gameplay logic.</p>
 */
public class GameRenderer implements Disposable {
    public static final float DEFAULT_WORLD_WIDTH = 1200f;
    public static final float DEFAULT_WORLD_HEIGHT = 630f;
    public static final float TANK_WIDTH = 54f;
    public static final float TANK_HEIGHT = 25f;
    public static final float BARREL_LENGTH = 45f;
    public static final float PROJECTILE_RADIUS = 6f;

    private final ShapeRenderer shapes;
    private final BitmapFont font;
    private final boolean ownsShapeRenderer;
    private final boolean ownsFont;

    public GameRenderer() {
        this(new ShapeRenderer(), new BitmapFont(), true, true);
    }

    public GameRenderer(ShapeRenderer shapes, BitmapFont font) {
        this(shapes, font, false, false);
    }

    private GameRenderer(ShapeRenderer shapes, BitmapFont font, boolean ownsShapeRenderer, boolean ownsFont) {
        this.shapes = shapes;
        this.font = font;
        this.ownsShapeRenderer = ownsShapeRenderer;
        this.ownsFont = ownsFont;
        this.font.getData().setScale(1.25f);
    }

    public void render(RenderState state, OrthographicCamera camera, Batch batch) {
        float worldWidth = state.getWorldWidth();
        float worldHeight = state.getWorldHeight();

        Gdx.gl.glClearColor(0.47f, 0.76f, 0.94f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        shapes.setProjectionMatrix(camera.combined);
        batch.setProjectionMatrix(camera.combined);

        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawSky(worldWidth, worldHeight);
        drawTerrain(state.getTerrainHeights());
        drawTanks(state, worldWidth, worldHeight);
        drawProjectile(state.getProjectile());
        drawButtons(state.getButtons());
        shapes.end();

        drawText(state, batch, worldWidth, worldHeight);
    }

    public void drawWorld(RenderState state) {
        shapes.begin(ShapeRenderer.ShapeType.Filled);
        drawSky(state.getWorldWidth(), state.getWorldHeight());
        drawTerrain(state.getTerrainHeights());
        drawTanks(state, state.getWorldWidth(), state.getWorldHeight());
        drawProjectile(state.getProjectile());
        drawButtons(state.getButtons());
        shapes.end();
    }

    @Override
    public void dispose() {
        if (ownsShapeRenderer) {
            shapes.dispose();
        }
        if (ownsFont) {
            font.dispose();
        }
    }

    private void drawSky(float worldWidth, float worldHeight) {
        shapes.setColor(0.93f, 0.78f, 0.32f, 1f);
        shapes.circle(worldWidth - 175f, worldHeight - 105f, 44f);
        shapes.setColor(1f, 1f, 1f, 0.62f);
        shapes.ellipse(130f, worldHeight - 115f, 110f, 34f);
        shapes.ellipse(250f, worldHeight - 70f, 140f, 38f);
        shapes.ellipse(worldWidth - 460f, worldHeight - 95f, 170f, 42f);
    }

    private void drawTerrain(float[] terrain) {
        if (terrain == null || terrain.length == 0) {
            return;
        }
        for (int x = 0; x < terrain.length; x += 3) {
            float h = terrain[x];
            float shade = MathUtils.clamp(h / 360f, 0f, 1f);
            shapes.setColor(0.18f + shade * 0.08f, 0.43f + shade * 0.18f, 0.14f, 1f);
            shapes.rect(x, 0f, 3f, h);
        }
        shapes.setColor(0.12f, 0.28f, 0.08f, 1f);
        for (int x = 0; x < terrain.length; x += 18) {
            shapes.rect(x, terrain[x] - 5f, 18f, 7f);
        }
    }

    private void drawTanks(RenderState state, float worldWidth, float worldHeight) {
        List<TankView> tanks = state.getTanks();
        for (int i = 0; i < tanks.size(); i++) {
            TankView tank = tanks.get(i);
            if (tank.isDead()) {
                continue;
            }
            float x = tank.getX();
            float y = tank.getY();
            Color color = tank.getColor();

            shapes.setColor(color);
            shapes.rect(x - TANK_WIDTH / 2f, y - TANK_HEIGHT / 2f, TANK_WIDTH, TANK_HEIGHT);
            shapes.setColor(color.r * 0.72f, color.g * 0.72f, color.b * 0.72f, 1f);
            shapes.ellipse(x - 19f, y - 20f, 38f, 12f);
            shapes.setColor(0.09f, 0.11f, 0.12f, 1f);
            shapes.circle(x - 17f, y - 15f, 7f);
            shapes.circle(x + 17f, y - 15f, 7f);

            float radians = tank.getAngle() * MathUtils.degreesToRadians;
            float bx = x + MathUtils.cos(radians) * BARREL_LENGTH;
            float by = y + 10f + MathUtils.sin(radians) * BARREL_LENGTH;
            shapes.rectLine(x, y + 10f, bx, by, 8f);
            shapes.setColor(0.03f, 0.04f, 0.04f, 1f);
            shapes.circle(x, y + 9f, 14f);

            drawHealthBar(tank, i, worldWidth, worldHeight);
        }
    }

    private void drawHealthBar(TankView tank, int index, float worldWidth, float worldHeight) {
        float x = index == 0 ? 28f : worldWidth - 228f;
        float y = worldHeight - 42f;
        float health = MathUtils.clamp(tank.getHealth(), 0f, 100f);
        shapes.setColor(0.1f, 0.12f, 0.12f, 0.92f);
        shapes.rect(x, y, 200f, 18f);
        shapes.setColor(index == 0 ? Color.SKY : Color.SALMON);
        shapes.rect(x + 2f, y + 2f, 196f * health / 100f, 14f);
    }

    private void drawProjectile(ProjectileView projectile) {
        if (projectile == null || !projectile.isActive()) {
            return;
        }
        float x = projectile.getX();
        float y = projectile.getY();
        float vx = projectile.getVx();
        float vy = projectile.getVy();
        shapes.setColor(0.06f, 0.06f, 0.06f, 1f);
        shapes.circle(x, y, PROJECTILE_RADIUS);
        shapes.setColor(1f, 0.58f, 0.12f, 1f);
        shapes.circle(x - vx * 0.015f, y - vy * 0.015f, 3f);
    }

    private void drawButtons(List<GameControls.Button> buttons) {
        for (int i = 0; i < buttons.size(); i++) {
            Rectangle bounds = buttons.get(i).getBounds();
            shapes.setColor(0.06f, 0.08f, 0.1f, 0.82f);
            shapes.rect(bounds.x, bounds.y, bounds.width, bounds.height);
            shapes.setColor(0.98f, 0.73f, 0.24f, 1f);
            shapes.rect(bounds.x, bounds.y + bounds.height - 5f, bounds.width, 5f);
        }
    }

    private void drawText(RenderState state, Batch batch, float worldWidth, float worldHeight) {
        List<TankView> tanks = state.getTanks();
        batch.begin();
        font.setColor(Color.WHITE);
        font.draw(batch, "Tank Wars", worldWidth * 0.456f, worldHeight - 26f);
        if (tanks.size() > 0) {
            font.draw(batch, tankHud(tanks.get(0), "Player"), 32f, worldHeight - 22f);
        }
        if (tanks.size() > 1) {
            font.draw(batch, tankHud(tanks.get(1), "Enemy"), worldWidth - 186f, worldHeight - 22f);
        }

        font.draw(batch, valueOrEmpty(state.getBanner()), 32f, worldHeight - 82f);
        TankView active = state.getCurrentTank();
        if (active != null) {
            font.draw(batch, activeTankHud(active, state.getWind()), 32f, worldHeight - 110f);
        }
        font.draw(batch, "Keyboard: A/D move, W/S aim, Q/E power, SPACE fire, P pause, R restart, ESC menu", 250f, 100f);

        List<GameControls.Button> buttons = state.getButtons();
        for (int i = 0; i < buttons.size(); i++) {
            GameControls.Button button = buttons.get(i);
            Rectangle bounds = button.getBounds();
            font.draw(batch, button.getLabel(), bounds.x + 10f, bounds.y + 31f);
        }
        if (state.isPaused()) {
            font.setColor(Color.YELLOW);
            font.draw(batch, "PAUSED", worldWidth * 0.47f, worldHeight * 0.52f);
        }
        if (state.isGameOver()) {
            font.setColor(Color.YELLOW);
            font.draw(batch, "MATCH OVER - press R to restart", worldWidth * 0.392f, worldHeight * 0.52f);
        }
        batch.end();
    }

    private static String tankHud(TankView tank, String fallbackName) {
        String name = tank.getName() == null ? fallbackName : tank.getName();
        return name + " HP " + tank.getHealth();
    }

    private static String activeTankHud(TankView tank, float wind) {
        return "Angle " + (int) tank.getAngle()
                + "  Power " + (int) tank.getPower()
                + "  Fuel " + (int) tank.getFuel()
                + "  Wind " + (int) wind;
    }

    private static String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }

    public interface TankView {
        float getX();

        float getY();

        float getAngle();

        float getPower();

        float getFuel();

        int getHealth();

        boolean isDead();

        Color getColor();

        String getName();
    }

    public interface ProjectileView {
        float getX();

        float getY();

        float getVx();

        float getVy();

        boolean isActive();
    }

    public static final class RenderState {
        private float worldWidth = DEFAULT_WORLD_WIDTH;
        private float worldHeight = DEFAULT_WORLD_HEIGHT;
        private float[] terrainHeights;
        private final List<TankView> tanks = new ArrayList<TankView>();
        private ProjectileView projectile;
        private int currentTankIndex;
        private float wind;
        private String banner;
        private boolean paused;
        private boolean gameOver;
        private List<GameControls.Button> buttons = Collections.emptyList();

        public float getWorldWidth() {
            return worldWidth;
        }

        public RenderState setWorldSize(float worldWidth, float worldHeight) {
            this.worldWidth = worldWidth;
            this.worldHeight = worldHeight;
            return this;
        }

        public float getWorldHeight() {
            return worldHeight;
        }

        public float[] getTerrainHeights() {
            return terrainHeights;
        }

        public RenderState setTerrainHeights(float[] terrainHeights) {
            this.terrainHeights = terrainHeights;
            return this;
        }

        public List<TankView> getTanks() {
            return tanks;
        }

        public RenderState setTanks(TankView... tanks) {
            this.tanks.clear();
            if (tanks != null) {
                this.tanks.addAll(Arrays.asList(tanks));
            }
            return this;
        }

        public RenderState setTanks(Iterable<? extends TankView> tanks) {
            this.tanks.clear();
            if (tanks != null) {
                Iterator<? extends TankView> iterator = tanks.iterator();
                while (iterator.hasNext()) {
                    this.tanks.add(iterator.next());
                }
            }
            return this;
        }

        public ProjectileView getProjectile() {
            return projectile;
        }

        public RenderState setProjectile(ProjectileView projectile) {
            this.projectile = projectile;
            return this;
        }

        public int getCurrentTankIndex() {
            return currentTankIndex;
        }

        public RenderState setCurrentTankIndex(int currentTankIndex) {
            this.currentTankIndex = currentTankIndex;
            return this;
        }

        public TankView getCurrentTank() {
            if (currentTankIndex < 0 || currentTankIndex >= tanks.size()) {
                return null;
            }
            return tanks.get(currentTankIndex);
        }

        public float getWind() {
            return wind;
        }

        public RenderState setWind(float wind) {
            this.wind = wind;
            return this;
        }

        public String getBanner() {
            return banner;
        }

        public RenderState setBanner(String banner) {
            this.banner = banner;
            return this;
        }

        public boolean isPaused() {
            return paused;
        }

        public RenderState setPaused(boolean paused) {
            this.paused = paused;
            return this;
        }

        public boolean isGameOver() {
            return gameOver;
        }

        public RenderState setGameOver(boolean gameOver) {
            this.gameOver = gameOver;
            return this;
        }

        public List<GameControls.Button> getButtons() {
            return buttons;
        }

        public RenderState setButtons(List<GameControls.Button> buttons) {
            this.buttons = buttons == null ? Collections.<GameControls.Button>emptyList() : buttons;
            return this;
        }
    }

}
