package com.mygdx.game.view;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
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
 * SpriteBatch-based gameplay renderer. It avoids ShapeRenderer's immediate-mode
 * mesh path, which is unstable on some Java 24/macOS OpenGL combinations.
 */
public class GameRenderer implements Disposable {
    public static final float DEFAULT_WORLD_WIDTH = 1200f;
    public static final float DEFAULT_WORLD_HEIGHT = 630f;
    public static final float TANK_WIDTH = 54f;
    public static final float TANK_HEIGHT = 25f;
    public static final float BARREL_LENGTH = 45f;
    public static final float PROJECTILE_RADIUS = 6f;

    private final Texture pixel;
    private final BitmapFont font;
    private final boolean ownsFont;

    public GameRenderer() {
        this(new BitmapFont(), true);
    }

    public GameRenderer(BitmapFont font) {
        this(font, false);
    }

    private GameRenderer(BitmapFont font, boolean ownsFont) {
        this.pixel = createPixel();
        this.font = font;
        this.ownsFont = ownsFont;
        this.font.getData().setScale(1.25f);
    }

    public void render(RenderState state, OrthographicCamera camera, Batch batch) {
        float worldWidth = state.getWorldWidth();
        float worldHeight = state.getWorldHeight();

        Gdx.gl.glClearColor(0.47f, 0.76f, 0.94f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        batch.begin();
        drawSky(batch, worldWidth, worldHeight);
        drawTerrain(batch, state.getTerrainHeights());
        drawTanks(batch, state, worldWidth, worldHeight);
        drawProjectile(batch, state.getProjectile());
        drawButtons(batch, state.getButtons());
        drawText(state, batch, worldWidth, worldHeight);
        batch.setColor(Color.WHITE);
        batch.end();
    }

    @Override
    public void dispose() {
        pixel.dispose();
        if (ownsFont) {
            font.dispose();
        }
    }

    private static Texture createPixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        Texture texture = new Texture(pixmap);
        pixmap.dispose();
        return texture;
    }

    private void drawSky(Batch batch, float worldWidth, float worldHeight) {
        drawRect(batch, 0.93f, 0.78f, 0.32f, 1f, worldWidth - 219f, worldHeight - 149f, 88f, 88f);
        drawRect(batch, 1f, 1f, 1f, 0.62f, 130f, worldHeight - 115f, 110f, 34f);
        drawRect(batch, 1f, 1f, 1f, 0.62f, 250f, worldHeight - 70f, 140f, 38f);
        drawRect(batch, 1f, 1f, 1f, 0.62f, worldWidth - 460f, worldHeight - 95f, 170f, 42f);
    }

    private void drawTerrain(Batch batch, float[] terrain) {
        if (terrain == null || terrain.length == 0) {
            return;
        }
        for (int x = 0; x < terrain.length; x += 3) {
            float h = terrain[x];
            float shade = MathUtils.clamp(h / 360f, 0f, 1f);
            drawRect(batch, 0.18f + shade * 0.08f, 0.43f + shade * 0.18f, 0.14f, 1f, x, 0f, 3f, h);
        }
        for (int x = 0; x < terrain.length; x += 18) {
            drawRect(batch, 0.12f, 0.28f, 0.08f, 1f, x, terrain[x] - 5f, 18f, 7f);
        }
    }

    private void drawTanks(Batch batch, RenderState state, float worldWidth, float worldHeight) {
        List<TankView> tanks = state.getTanks();
        for (int i = 0; i < tanks.size(); i++) {
            TankView tank = tanks.get(i);
            if (tank.isDead()) {
                continue;
            }
            float x = tank.getX();
            float y = tank.getY();
            Color color = tank.getColor();

            drawRect(batch, color, x - TANK_WIDTH / 2f, y - TANK_HEIGHT / 2f, TANK_WIDTH, TANK_HEIGHT);
            drawRect(batch, color.r * 0.72f, color.g * 0.72f, color.b * 0.72f, 1f, x - 22f, y - 20f, 44f, 12f);
            drawRect(batch, 0.09f, 0.11f, 0.12f, 1f, x - 24f, y - 22f, 14f, 14f);
            drawRect(batch, 0.09f, 0.11f, 0.12f, 1f, x + 10f, y - 22f, 14f, 14f);

            float radians = tank.getAngle() * MathUtils.degreesToRadians;
            float bx = x + MathUtils.cos(radians) * BARREL_LENGTH;
            float by = y + 10f + MathUtils.sin(radians) * BARREL_LENGTH;
            drawLine(batch, 0.09f, 0.11f, 0.12f, 1f, x, y + 10f, bx, by, 8f);
            drawRect(batch, 0.03f, 0.04f, 0.04f, 1f, x - 14f, y - 5f, 28f, 28f);

            drawHealthBar(batch, tank, i, worldWidth, worldHeight);
        }
    }

    private void drawHealthBar(Batch batch, TankView tank, int index, float worldWidth, float worldHeight) {
        float x = index == 0 ? 28f : worldWidth - 228f;
        float y = worldHeight - 42f;
        float health = MathUtils.clamp(tank.getHealth(), 0f, 100f);
        drawRect(batch, 0.1f, 0.12f, 0.12f, 0.92f, x, y, 200f, 18f);
        drawRect(batch, index == 0 ? Color.SKY : Color.SALMON, x + 2f, y + 2f, 196f * health / 100f, 14f);
    }

    private void drawProjectile(Batch batch, ProjectileView projectile) {
        if (projectile == null || !projectile.isActive()) {
            return;
        }
        float x = projectile.getX();
        float y = projectile.getY();
        drawRect(batch, 0.06f, 0.06f, 0.06f, 1f, x - PROJECTILE_RADIUS, y - PROJECTILE_RADIUS, PROJECTILE_RADIUS * 2f, PROJECTILE_RADIUS * 2f);
        drawRect(batch, 1f, 0.58f, 0.12f, 1f, x - projectile.getVx() * 0.015f - 3f, y - projectile.getVy() * 0.015f - 3f, 6f, 6f);
    }

    private void drawButtons(Batch batch, List<GameControls.Button> buttons) {
        for (int i = 0; i < buttons.size(); i++) {
            Rectangle bounds = buttons.get(i).getBounds();
            drawRect(batch, 0.06f, 0.08f, 0.1f, 0.82f, bounds.x, bounds.y, bounds.width, bounds.height);
            drawRect(batch, 0.98f, 0.73f, 0.24f, 1f, bounds.x, bounds.y + bounds.height - 5f, bounds.width, 5f);
        }
    }

    private void drawText(RenderState state, Batch batch, float worldWidth, float worldHeight) {
        List<TankView> tanks = state.getTanks();
        batch.setColor(Color.WHITE);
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
        font.setColor(Color.WHITE);
    }

    private void drawLine(Batch batch, float r, float g, float b, float a, float x1, float y1, float x2, float y2, float thickness) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float length = (float)Math.sqrt(dx * dx + dy * dy);
        float angle = MathUtils.atan2(dy, dx) * MathUtils.radiansToDegrees;
        batch.setColor(r, g, b, a);
        batch.draw(pixel, x1, y1 - thickness / 2f, 0f, thickness / 2f, length, thickness, 1f, 1f, angle, 0, 0, 1, 1, false, false);
    }

    private void drawRect(Batch batch, Color color, float x, float y, float width, float height) {
        drawRect(batch, color.r, color.g, color.b, color.a, x, y, width, height);
    }

    private void drawRect(Batch batch, float r, float g, float b, float a, float x, float y, float width, float height) {
        batch.setColor(r, g, b, a);
        batch.draw(pixel, x, y, width, height);
    }

    private static String tankHud(TankView tank, String fallbackName) {
        String name = tank.getName() == null ? fallbackName : tank.getName();
        return name + " HP " + tank.getHealth();
    }

    private static String activeTankHud(TankView tank, float wind) {
        return "Angle " + (int)tank.getAngle()
                + "  Power " + (int)tank.getPower()
                + "  Fuel " + (int)tank.getFuel()
                + "  Wind " + (int)wind;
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
