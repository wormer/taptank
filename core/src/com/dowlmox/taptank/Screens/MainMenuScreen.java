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
	Texture logo_texture;
	TextureRegion logo;

	public MainMenuScreen(final TapTank game) {
		this.game = game;
		this.logo_texture = new Texture(Gdx.files.internal("header.png"));
		this.logo = new Sprite(logo_texture, 0, 0, 660, 267);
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
		game.batch.draw(logo, 63, 136.5f, 330, 133.5f);
		game.font.setColor(1, 1, 1, 1);
		game.font.draw(game.batch, "v." + game.VERSION, 0, game.SCREEN_HEIGHT);
		game.font.setColor(0, 1, 1, 1);
		game.font.draw(game.batch, "START LAN GAME", 0, game.SCREEN_HEIGHT / 2);
		game.font.setColor(1, 1, 0, 1);
		game.font.draw(game.batch, "JOIN LAN GAME", game.SCREEN_WIDTH/2, game.SCREEN_HEIGHT/2);
		game.batch.end();

		if (Gdx.input.justTouched()) {
			Vector3 touchPos = new Vector3();
			touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
			camera.unproject(touchPos);
			if (touchPos.y > game.SCREEN_HEIGHT / 3 && touchPos.y < 2 * game.SCREEN_HEIGHT / 3) {
				if (touchPos.x > game.SCREEN_WIDTH / 2) {
					game.setScreen(new JoinGameScreen(game));
					dispose();
				} else {
					game.setScreen(new StartGameScreen(game));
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
