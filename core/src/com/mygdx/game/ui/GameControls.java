package com.mygdx.game.ui;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Touch-friendly gameplay controls for the bottom action bar.
 *
 * <p>The helper owns button labels, world-space rectangles, hit testing and
 * simple hold-repeat timing. The battle scene maps returned actions to model
 * commands without duplicating rectangle math.</p>
 */
public class GameControls {
    public enum Action {
        LEFT,
        RIGHT,
        ANGLE_DOWN,
        ANGLE_UP,
        POWER_DOWN,
        POWER_UP,
        FIRE,
        PAUSE,
        MENU
    }

    public static final float DEFAULT_HOLD_DELAY = 0.05f;

    private final List<Button> buttons;
    private final Vector3 touchPoint;
    private float holdDelay;
    private float repeatTimer;

    public GameControls() {
        this(DEFAULT_HOLD_DELAY);
    }

    public GameControls(float holdDelay) {
        this.buttons = new ArrayList<Button>();
        this.touchPoint = new Vector3();
        this.holdDelay = holdDelay;
    }

    public static GameControls createDefaultGameplayControls() {
        GameControls controls = new GameControls();
        controls.add(Action.LEFT, "LEFT", 28f, 28f, 82f, 48f);
        controls.add(Action.RIGHT, "RIGHT", 120f, 28f, 82f, 48f);
        controls.add(Action.ANGLE_DOWN, "ANGLE-", 234f, 28f, 96f, 48f);
        controls.add(Action.ANGLE_UP, "ANGLE+", 340f, 28f, 96f, 48f);
        controls.add(Action.POWER_DOWN, "POWER-", 468f, 28f, 96f, 48f);
        controls.add(Action.POWER_UP, "POWER+", 574f, 28f, 96f, 48f);
        controls.add(Action.FIRE, "FIRE", 704f, 28f, 100f, 48f);
        controls.add(Action.PAUSE, "PAUSE", 835f, 28f, 100f, 48f);
        controls.add(Action.MENU, "MENU", 1065f, 28f, 100f, 48f);
        return controls;
    }

    public Button add(Action action, String label, float x, float y, float width, float height) {
        Button button = new Button(action, label, x, y, width, height);
        buttons.add(button);
        return button;
    }

    public List<Button> getButtons() {
        return Collections.unmodifiableList(buttons);
    }

    public void clear() {
        buttons.clear();
        repeatTimer = 0f;
    }

    public float getHoldDelay() {
        return holdDelay;
    }

    public void setHoldDelay(float holdDelay) {
        this.holdDelay = holdDelay;
    }

    public Button findButton(float worldX, float worldY) {
        for (int i = 0; i < buttons.size(); i++) {
            Button button = buttons.get(i);
            if (button.contains(worldX, worldY)) {
                return button;
            }
        }
        return null;
    }

    public Button findButton(Input input, OrthographicCamera camera) {
        return findButton(input.getX(), input.getY(), camera);
    }

    public Button findButton(int screenX, int screenY, OrthographicCamera camera) {
        Vector3 world = unproject(screenX, screenY, camera);
        return findButton(world.x, world.y);
    }

    public Vector3 unproject(int screenX, int screenY, OrthographicCamera camera) {
        touchPoint.set(screenX, screenY, 0f);
        camera.unproject(touchPoint);
        return touchPoint;
    }

    /**
     * Returns a button event for fresh taps and hold repeats, or null when no
     * control should fire this frame.
     */
    public ButtonEvent update(Input input, OrthographicCamera camera, float delta) {
        if (input.justTouched()) {
            repeatTimer = holdDelay;
            Button button = findButton(input, camera);
            return button == null ? null : new ButtonEvent(button, true);
        }
        if (!input.isTouched()) {
            repeatTimer = 0f;
            return null;
        }

        repeatTimer -= delta;
        if (repeatTimer > 0f) {
            return null;
        }
        repeatTimer = holdDelay;
        Button button = findButton(input, camera);
        return button == null ? null : new ButtonEvent(button, false);
    }

    public static final class Button {
        private final Action action;
        private final String label;
        private final Rectangle bounds;

        public Button(Action action, String label, float x, float y, float width, float height) {
            this.action = action;
            this.label = label;
            this.bounds = new Rectangle(x, y, width, height);
        }

        public Action getAction() {
            return action;
        }

        public String getLabel() {
            return label;
        }

        public Rectangle getBounds() {
            return bounds;
        }

        public boolean contains(float worldX, float worldY) {
            return bounds.contains(worldX, worldY);
        }
    }

    public static final class ButtonEvent {
        private final Button button;
        private final boolean freshTap;

        private ButtonEvent(Button button, boolean freshTap) {
            this.button = button;
            this.freshTap = freshTap;
        }

        public Button getButton() {
            return button;
        }

        public Action getAction() {
            return button.getAction();
        }

        public boolean isFreshTap() {
            return freshTap;
        }
    }
}
