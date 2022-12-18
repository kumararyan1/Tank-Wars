package com.mygdx.game;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.ScreenAdapter;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.utils.ScreenUtils;

public class HomeScreen extends ScreenAdapter{
	TankStars game;
	Texture img;
	
	public HomeScreen(TankStars game) {
		this.game = game;
	}

	@Override
	public void render(float delta) {
		ScreenUtils.clear(1, 0, 0, 1);
		game.batch.begin();
		game.batch.draw(img, 0, 0);
		if(Gdx.input.isTouched()){
			if(Gdx.input.getX() > 920 && Gdx.input.getX() < 1160 && Gdx.input.getY() > 485 && Gdx.input.getY() < 590 ) {
				this.dispose();
				game.setScreen(new StartMenu(game));
			}
		
			if(Gdx.input.getX() > 975 && Gdx.input.getX() < 1110 && Gdx.input.getY() > 20 && Gdx.input.getY() < 155) {
				this.dispose();
				game.setScreen(new ChooseTankAScreen(game));
			}
			
			if(Gdx.input.getX() > 70 && Gdx.input.getX() < 290 && Gdx.input.getY() > 490 && Gdx.input.getY() < 585) {
				this.dispose();
				Gdx.app.exit();
			}
		}
		game.batch.end();
		
	}

	@Override
	public void show() {
		img = new Texture("1.png");
		super.show();
	}

	@Override
	public void dispose() {
		
		super.dispose();
	}

}
