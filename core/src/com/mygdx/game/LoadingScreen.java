package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;

public class LoadingScreen extends ScreenAdapter {
  TankStars game;
  Texture img;
  private boolean transitionPending;

  public LoadingScreen(TankStars game) {
    this.game = game;
  }

  @Override
  public void show() {
    img = new Texture("LoadingScreen.png");
  }

  @Override
  public void dispose() {
    if (img != null) {
      img.dispose();
      img = null;
    }
    super.dispose();
  }

  @Override
  public void render(float delta) {
    ScreenUtils.clear(1, 0, 0, 1);
    game.batch.begin();
    game.batch.draw(img, 0, 0);
    game.batch.end();

    if (Gdx.input.isTouched()) {
      transitionPending = true;
      dispose();
      game.setScreen(new HomeScreen(game));
    }
  }
}
