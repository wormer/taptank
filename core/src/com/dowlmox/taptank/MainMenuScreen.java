package com.dowlmox.taptank;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

import java.util.List;
import java.util.Random;

/**
 * Created by User on 11.03.2016.
 */
public class MainMenuScreen implements Screen {
	final TapTank game;
	OrthographicCamera camera;
	List<String> ips;
	List<Triplet<String, String, Integer>> servers;
	List<String> clients;
	LANScanner scanner;

	public MainMenuScreen(final TapTank game) {
		this.game = game;
		camera = new OrthographicCamera();
		camera.setToOrtho(false, game.SCREEN_WIDTH, game.SCREEN_HEIGHT);
		scanner = new LANScanner();
		ips = scanner.get_ip();
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		camera.update();
		game.batch.setProjectionMatrix(camera.combined);

		game.batch.begin();
		game.font.setColor(1, 1, 1, 1);
		game.font.draw(game.batch, "version: "+game.VERSION, 0, game.SCREEN_HEIGHT);
		for (int i=0; i<ips.size(); i++) {
			game.font.draw(game.batch, "your ip: "+ips.get(i), 0, game.SCREEN_HEIGHT-(i+1)*12);
		}
		if (game.server.is_running()) {
			game.font.draw(game.batch, "server running", 0, 12);
			clients = game.server.get_clients(); // FIXME: UPDATE each second;
			for (int i=0; i<clients.size(); i++) {
				game.font.draw(game.batch, "client: "+clients.get(i), 0, 24 + i*12);
			}
		} else {
			game.font.draw(game.batch, "start server", 0, 12);
		}
		servers = scanner.get_servers();
		if (servers != null) {
			game.font.draw(game.batch, "local servers:", game.SCREEN_WIDTH / 2, game.SCREEN_HEIGHT);
			for (int i = 0; i < servers.size(); i++) {
				Triplet<String, String, Integer> server = servers.get(i);
				game.font.draw(game.batch, server.getB() + " (" + server.getA() + ") " + server.getC(), game.SCREEN_WIDTH / 2, game.SCREEN_HEIGHT - 12 - i * 12);
			}
			if (servers.size() > 0) {
				game.font.draw(game.batch, "connect to server " + servers.get(0).getA(), game.SCREEN_WIDTH / 2, 12);
			}
		}
		game.batch.end();

		if (Gdx.input.justTouched()) {
			Vector3 touchPos = new Vector3();
			touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
			camera.unproject(touchPos);
			if (touchPos.x > game.SCREEN_WIDTH / 2) {
				if (touchPos.y > game.SCREEN_HEIGHT / 2) {
					servers = null;
					Gdx.app.log("servers", "1:"+String.valueOf(servers));
					new Thread(new Runnable() {
						@Override
						public void run() {
							scanner.scan_lan();
							Gdx.app.log("servers","3:"+String.valueOf(servers));
						}
					}).start();
				} else {
					if (servers != null && servers.size() > 0) {
						float random = new Random().nextFloat();
						Color color = new Color(0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*random), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+1/3f)), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+2/3f)), 1);
						if (game.server.is_running()) {
							game.server.stop();
						}
						game.setScreen(new GameScreen(game, servers.get(0).getA(), color));
						dispose();
					}
				}
			} else {
				if (touchPos.y < game.SCREEN_HEIGHT / 2) {
					if (game.server.is_running()) {
						game.server.stop();
					} else {
						float random = new Random().nextFloat();
						Color color = new Color(0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*random), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+1/3f)), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+2/3f)), 1);
						game.server.run("taptank");
						game.setScreen(new GameScreen(game, "127.0.0.1", color));
					}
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
