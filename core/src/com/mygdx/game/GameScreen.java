package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;

public class GameScreen extends ScreenAdapter{
	TankStars game;
	private Texture backgroundImage;
	
	public GameScreen(TankStars game) {
		this.game = game;
		backgroundImage = new Texture("hills.gif");
		
	}
	//temp
	@Override
	public void render(float delta) {
		ScreenUtils.clear(1, 0, 0, 1);
		game.batch.begin();
		game.batch.draw(backgroundImage, 0, 0);
		if(Gdx.input.isTouched()){
			if(Gdx.input.getX() > 30 && Gdx.input.getX() < 105 && Gdx.input.getY() > 30 && Gdx.input.getY() < 100 ) {
				this.dispose();
				game.setScreen(new MainMenuScreen(game));
			}
		
		}
		game.batch.end();
		super.render(delta);
	}

	@Override
	public void show() {
		
		super.show();
	}

	@Override
	public void dispose() {
		
		super.dispose();
	}

	

}
