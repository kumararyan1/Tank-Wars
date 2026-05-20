package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;

public class ChooseTankBScreen extends ScreenAdapter {

  TankStars game;
  Texture img;
  private boolean transitionPending;

  public ChooseTankBScreen(TankStars game) {
    this.game = game;
  }

  @Override
  public void render(float delta) {
    ScreenUtils.clear(1, 0, 0, 1);
    game.batch.begin();
    game.batch.draw(img, 0, 0);
    game.batch.end();

    if (Gdx.input.isTouched()) {
      if (Gdx.input.getX() > 260
          && Gdx.input.getX() < 395
          && Gdx.input.getY() > 320
          && Gdx.input.getY() < 440) {
        transitionPending = true;
        dispose();
        game.setScreen(new ChooseTankAScreen(game));
      }
      if (Gdx.input.getX() > 20
          && Gdx.input.getX() < 170
          && Gdx.input.getY() > 32
          && Gdx.input.getY() < 94) {
        transitionPending = true;
        dispose();
        game.setScreen(new HomeScreen(game));
      }
    }
    if (!transitionPending) {
      super.render(delta);
    }
  }

  @Override
  public void show() {
    img = new Texture("3.png");
    super.show();
  }

  @Override
  public void dispose() {
    if (img != null) {
      img.dispose();
      img = null;
    }
    super.dispose();
  }
}
