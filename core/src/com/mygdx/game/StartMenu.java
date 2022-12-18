package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;

public class StartMenu extends ScreenAdapter{
	TankStars game;
	Texture img;

	public StartMenu(TankStars game) {
		this.game = game;
		
	}

	@Override
	public void render(float delta) {
		ScreenUtils.clear(1, 0, 0, 1);
		game.batch.begin();
		game.batch.draw(img, 0, 0);
		if(Gdx.input.isTouched()){
			if(Gdx.input.getX() > 400 && Gdx.input.getX() < 815 && Gdx.input.getY() > 340 && Gdx.input.getY() < 540 ) {
				this.dispose();
				game.setScreen(new GameScreen(game));
			}
			if(Gdx.input.getX() > 20 && Gdx.input.getX() < 170 && Gdx.input.getY() > 32 && Gdx.input.getY() < 94 ) {
				this.dispose();
				game.setScreen(new HomeScreen(game));
			}
			
		}
		game.batch.end();
		super.render(delta);
	}

	@Override
	public void show() {
		img = new Texture("4.png");
		super.show();
	}

	@Override
	public void dispose() {
		// TODO Auto-generated method stub
		super.dispose();
	}

}
