package com.mygdx.game.scene;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;
import com.mygdx.game.MainMenuScreen;
import com.mygdx.game.TankStars;
import com.mygdx.game.model.GameConfig;
import com.mygdx.game.model.MatchState;
import com.mygdx.game.ui.GameControls;
import com.mygdx.game.view.GameRenderer;

public class TankBattleScene extends ScreenAdapter {
    private static final float TOUCH_AIM_FLOOR = 95f;

    private final TankStars game;
    private final OrthographicCamera camera;
    private final MatchState match;
    private final GameRenderer renderer;
    private final GameControls controls;
    private final GameRenderer.RenderState renderState;
    private final Vector3 touchPoint;
    private boolean disposed;

    public TankBattleScene(TankStars game) {
        this.game = game;
        this.camera = new OrthographicCamera();
        this.match = new MatchState();
        this.renderer = new GameRenderer();
        this.controls = GameControls.createDefaultGameplayControls();
        this.renderState = new GameRenderer.RenderState();
        this.touchPoint = new Vector3();
        configureCamera();
    }

    @Override
    public void render(float delta) {
        update(Math.min(delta, 1f / 30f));
        renderer.render(createRenderState(), camera, game.batch);
    }

    @Override
    public void resize(int width, int height) {
        configureCamera();
    }

    @Override
    public void dispose() {
        if (!disposed) {
            renderer.dispose();
            disposed = true;
        }
    }

    private void configureCamera() {
        camera.setToOrtho(false, GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT);
    }

    private void update(float delta) {
        if (Gdx.input.isKeyJustPressed(Keys.ESCAPE)) {
            returnToMenu();
            return;
        }
        if (Gdx.input.isKeyJustPressed(Keys.R)) {
            match.reset();
        }
        if (Gdx.input.isKeyJustPressed(Keys.P)) {
            match.togglePaused();
        }
        handleTouchControls(delta);
        handleKeyboardControls(delta);
        match.update(delta);
    }

    private void handleKeyboardControls(float delta) {
        if (!match.isPlayerTurn()) {
            return;
        }
        if (Gdx.input.isKeyPressed(Keys.A) || Gdx.input.isKeyPressed(Keys.LEFT)) {
            match.movePlayer(-GameConfig.PLAYER_MOVE_SPEED * delta);
        }
        if (Gdx.input.isKeyPressed(Keys.D) || Gdx.input.isKeyPressed(Keys.RIGHT)) {
            match.movePlayer(GameConfig.PLAYER_MOVE_SPEED * delta);
        }
        if (Gdx.input.isKeyPressed(Keys.W) || Gdx.input.isKeyPressed(Keys.UP)) {
            match.adjustAim(GameConfig.AIM_SPEED * delta);
        }
        if (Gdx.input.isKeyPressed(Keys.S) || Gdx.input.isKeyPressed(Keys.DOWN)) {
            match.adjustAim(-GameConfig.AIM_SPEED * delta);
        }
        if (Gdx.input.isKeyPressed(Keys.Q)) {
            match.adjustPower(-GameConfig.POWER_SPEED * delta);
        }
        if (Gdx.input.isKeyPressed(Keys.E)) {
            match.adjustPower(GameConfig.POWER_SPEED * delta);
        }
        if (Gdx.input.isKeyJustPressed(Keys.SPACE)) {
            match.fire();
        }
    }

    private void handleTouchControls(float delta) {
        GameControls.ButtonEvent event = controls.update(Gdx.input, camera, delta);
        if (event != null) {
            handleControlEvent(event);
            return;
        }
        if (Gdx.input.justTouched() && match.isPlayerTurn()) {
            touchPoint.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
            camera.unproject(touchPoint);
            if (touchPoint.y > TOUCH_AIM_FLOOR) {
                match.aimPlayerAt(touchPoint.x, touchPoint.y);
            }
        }
    }

    private void handleControlEvent(GameControls.ButtonEvent event) {
        if (event.getAction() == GameControls.Action.MENU) {
            returnToMenu();
            return;
        }
        if (match.isGameOver()) {
            if (event.isFreshTap()) {
                match.reset();
            }
            return;
        }
        switch (event.getAction()) {
            case LEFT:
                match.movePlayer(-8f);
                break;
            case RIGHT:
                match.movePlayer(8f);
                break;
            case ANGLE_DOWN:
                match.adjustAim(-4f);
                break;
            case ANGLE_UP:
                match.adjustAim(4f);
                break;
            case POWER_DOWN:
                match.adjustPower(-4f);
                break;
            case POWER_UP:
                match.adjustPower(4f);
                break;
            case FIRE:
                if (event.isFreshTap()) {
                    match.fire();
                }
                break;
            case PAUSE:
                if (event.isFreshTap()) {
                    match.togglePaused();
                }
                break;
            default:
                break;
        }
    }

    private GameRenderer.RenderState createRenderState() {
        return renderState
                .setWorldSize(GameConfig.WORLD_WIDTH, GameConfig.WORLD_HEIGHT)
                .setTerrainHeights(match.getTerrainHeights())
                .setTanks(match.getTanks())
                .setProjectile(match.getProjectile())
                .setCurrentTankIndex(match.getCurrentTankIndex())
                .setWind(match.getWind())
                .setBanner(match.getBanner())
                .setPaused(match.isPaused())
                .setGameOver(match.isGameOver())
                .setButtons(controls.getButtons());
    }

    private void returnToMenu() {
        dispose();
        game.setScreen(new MainMenuScreen(game));
    }
}
