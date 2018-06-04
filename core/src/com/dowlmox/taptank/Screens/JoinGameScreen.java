package com.dowlmox.taptank.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;
import com.dowlmox.taptank.*;
import com.dowlmox.taptank.UI.TextInputCallback;
import com.dowlmox.taptank.Utils.*;

import java.util.List;
import java.util.Random;

/**
 * Created by wormer on 03.04.2016.
 */
public class JoinGameScreen implements Screen {
	final TapTank game;
	OrthographicCamera camera;
	List<String> ips;
	List<Triplet<String, String, Integer>> servers;
	com.dowlmox.taptank.Client.LANScanner scanner;
	Texture menu_bg;
	TextureRegion button_join;

	public JoinGameScreen(final TapTank game, Texture buttons_texture) {
		this.game = game;
		this.menu_bg = new Texture(Gdx.files.internal("menu_bg2.png"));
		this.button_join = new Sprite(buttons_texture, 0, 0, 512, 256);
		camera = new OrthographicCamera();
		camera.setToOrtho(false, game.SCREEN_WIDTH, game.SCREEN_HEIGHT);
		scanner = new com.dowlmox.taptank.Client.LANScanner();
		ips = scanner.get_ip();
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

		camera.update();
		game.batch.setProjectionMatrix(camera.combined);

		game.batch.begin();
		game.batch.setColor(1, 1, 1, 1);
		game.batch.draw(menu_bg, 0, 0);
		game.font.setColor(1, 1, 0, 1);
		game.font.draw(game.batch, "JOIN LAN GAME", 0, game.SCREEN_HEIGHT);
		game.font.draw(game.batch, "click to enter server ip", 0, game.SCREEN_HEIGHT - 24);
		game.font.draw(game.batch, "[ MAIN MENU ]", 0, 13);
		servers = scanner.get_servers();
		if (servers != null) {
			game.font.draw(game.batch, "local servers:", game.SCREEN_WIDTH / 2, game.SCREEN_HEIGHT);
			for (int i = 0; i < servers.size(); i++) {
				Triplet<String, String, Integer> server = servers.get(i);
				game.font.draw(game.batch, server.getB() + " (" + server.getA() + ") " + server.getC(), game.SCREEN_WIDTH / 2, game.SCREEN_HEIGHT - 12 - i * 12);
			}
			if (servers.size() > 0) {
				game.batch.draw(this.button_join, 228, 0, 228, 104);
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
						Color color = new Color(0.5f+0.5f* MathUtils.sin(2 * MathUtils.PI * random), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+1/3f)), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+2/3f)), 1);
						if (game.server.is_running()) {
							game.server.stop();
						}
						game.setScreen(new GameScreen(game, servers.get(0).getA(), color));
						dispose();
					}
				}
			} else {
				if (touchPos.y < game.SCREEN_HEIGHT / 2) {
					game.setScreen(new MainMenuScreen(game));
					dispose();
				} else {
					com.dowlmox.taptank.UI.TextInput listener = new com.dowlmox.taptank.UI.TextInput();
					listener.setCallback(new TextInputCallback() {
						@Override
						public void text_input(String text) {
							float random = new Random().nextFloat();
							Color color = new Color(0.5f+0.5f* MathUtils.sin(2 * MathUtils.PI * random), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+1/3f)), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+2/3f)), 1);
							game.setScreen(new GameScreen(game, text, color));
							dispose();
						}
					});
					Gdx.input.getTextInput(listener, "Connect server ip:", "", "");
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
