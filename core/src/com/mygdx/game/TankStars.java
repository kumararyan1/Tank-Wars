package com.mygdx.game;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class TankStars extends Game {
	public SpriteBatch batch;
	
	public void create () {
		batch = new SpriteBatch();
		this.setScreen(new LoadingScreen(this));
	}

	public void render () {
		super.render();
	}
	
}
