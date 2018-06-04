package com.dowlmox.taptank.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector3;
import com.dowlmox.taptank.TapTank;

/**
 * Created by wormer on 11.03.2016.
 */
public class MainMenuScreen implements Screen {
	final TapTank game;
	OrthographicCamera camera;
	Texture logo_texture, buttons_texture, buttons_texture_2, menu_bg_texture;
	TextureRegion logo, button_start, button_join, menu_bg;

	public MainMenuScreen(final TapTank game) {
		this.game = game;
		this.menu_bg_texture = new Texture(Gdx.files.internal("menu_bg.png"));
		this.menu_bg = new Sprite(menu_bg_texture, 0, 0, 912, 540);
		this.logo_texture = new Texture(Gdx.files.internal("header.png"));
		this.logo = new Sprite(logo_texture, 0, 0, 660, 267);
		this.buttons_texture = new Texture(Gdx.files.internal("menu_buttons.png"));
		this.button_start = new Sprite(buttons_texture, 0, 0, 512, 256);
		this.button_join = new Sprite(buttons_texture, 0, 256, 512, 256);
		this.buttons_texture_2 = new Texture(Gdx.files.internal("menu_buttons2.png"));
		camera = new OrthographicCamera();
		camera.setToOrtho(false, game.SCREEN_WIDTH, game.SCREEN_HEIGHT);
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		camera.update();
		game.batch.setProjectionMatrix(camera.combined);

		game.batch.begin();
		game.batch.setColor(1, 1, 1, 1);
		game.batch.draw(menu_bg, 0, 0, 456, 270);
		game.batch.draw(logo, 63, 136.5f, 330, 133.5f);
		game.font.setColor(1, 1, 1, 1);
		game.font.draw(game.batch, "v." + game.VERSION, 0, game.SCREEN_HEIGHT);
		game.batch.draw(button_start, 0, 32, 228, 104);
		game.batch.draw(button_join, 228, 32, 228, 104);
		game.batch.end();

		if (Gdx.input.justTouched()) {
			Vector3 touchPos = new Vector3();
			touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
			camera.unproject(touchPos);
			if (touchPos.y < game.SCREEN_HEIGHT / 2) {
				if (touchPos.x > game.SCREEN_WIDTH / 2) {
					game.setScreen(new JoinGameScreen(game, buttons_texture_2));
					dispose();
				} else {
					game.setScreen(new StartGameScreen(game, buttons_texture_2));
					dispose();
				}
			}
		}
	}

	@Override
	public void resize(int width, int height) {
	}

	@Override
	public void show() {
	}

	@Override
	public void hide() {
	}

	@Override
	public void pause() {
	}

	@Override
	public void resume() {
	}

	@Override
	public void dispose() {

	}
}
