package com.dowlmox.taptank;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector3;

import java.util.List;

/**
 * Created by User on 11.03.2016.
 */
public class MainMenuScreen implements Screen {
	final TapTank game;
	OrthographicCamera camera;
	List<String> ips;

	public MainMenuScreen(final TapTank game) {
		this.game = game;
		camera = new OrthographicCamera();
		camera.setToOrtho(false, game.SCREEN_WIDTH, game.SCREEN_HEIGHT);
		ips = game.client.get_ip();
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0.2f, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		camera.update();
		game.batch.setProjectionMatrix(camera.combined);

		game.batch.begin();
		for (int i=0; i<ips.size(); i++) {
			game.font.draw(game.batch, "server -> "+ips.get(i), 0, 150-i*12);
		}
		game.font.draw(game.batch, "client ->", game.SCREEN_WIDTH/2, 150);
		game.batch.end();

		if (Gdx.input.isTouched()) {
			Vector3 touchPos = new Vector3();
			touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
			camera.unproject(touchPos);
			if (touchPos.x > game.SCREEN_WIDTH / 2) {
				game.client.scan_lan();
			} else {
				game.server.run();
			}
			game.setScreen(new GameScreen(game));
			dispose();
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
