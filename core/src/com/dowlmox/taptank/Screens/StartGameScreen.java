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

import java.util.List;
import java.util.Random;

/**
 * Created by wormer on 03.04.2016.
 */
public class StartGameScreen implements Screen {
	final TapTank game;
	OrthographicCamera camera;
	List<String> ips;
	List<String> clients;
	String server_name;
	Texture menu_bg;
	TextureRegion button_start;

	public StartGameScreen(final TapTank game, Texture buttons_texture) {
		this.game = game;
		this.menu_bg = new Texture(Gdx.files.internal("menu_bg2.png"));
		this.button_start = new Sprite(buttons_texture, 0, 256, 512, 256);
		camera = new OrthographicCamera();
		camera.setToOrtho(false, game.SCREEN_WIDTH, game.SCREEN_HEIGHT);
		ips = new com.dowlmox.taptank.Client.LANScanner().get_ip();
		server_name = "taptank";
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
		game.font.setColor(0, 1, 1, 1);
		game.font.draw(game.batch, "START LAN GAME", 0, game.SCREEN_HEIGHT);
		game.font.draw(game.batch, "[ MAIN MENU ]", 0, 13);
		game.font.draw(game.batch, "Server name: "+server_name, game.SCREEN_WIDTH / 2, game.SCREEN_HEIGHT);
		for (int i=0; i<ips.size(); i++) {
			game.font.draw(game.batch, "your ip: "+ips.get(i), game.SCREEN_WIDTH / 2, game.SCREEN_HEIGHT-(i+1)*12);
		}
		if (game.server.is_running()) {
			game.font.draw(game.batch, "server running", game.SCREEN_WIDTH / 2, 12);
			clients = game.server.get_clients(); // FIXME: UPDATE each second;
			for (int i=0; i<clients.size(); i++) {
				game.font.draw(game.batch, "client: "+clients.get(i), game.SCREEN_WIDTH / 2, 24 + i*12);
			}
		} else {
			game.batch.draw(this.button_start, 228, 0, 228, 104);
		}
		game.batch.end();

		if (Gdx.input.justTouched()) {
			Vector3 touchPos = new Vector3();
			touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
			camera.unproject(touchPos);
			if (touchPos.x > game.SCREEN_WIDTH / 2) {
				if (touchPos.y < game.SCREEN_HEIGHT / 2) {
					if (game.server.is_running()) {
						game.server.stop();
					} else {
						float random = new Random().nextFloat();
						Color color = new Color(0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*random), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+1/3f)), 0.5f+0.5f*MathUtils.sin(2*MathUtils.PI*(random+2/3f)), 1);
						game.server.run(server_name);
						game.setScreen(new GameScreen(game, "127.0.0.1", color));
						dispose();
					}
				} else {
					final StartGameScreen screen = this;
					com.dowlmox.taptank.UI.TextInput listener = new com.dowlmox.taptank.UI.TextInput();
					listener.setCallback(new TextInputCallback(){
						public void text_input(String text) {
							screen.server_name = text;
						}
					});
					Gdx.input.getTextInput(listener, "Server name", server_name, "");
				}
			} else {
				if (touchPos.y < game.SCREEN_HEIGHT / 2) {
					game.setScreen(new MainMenuScreen(game));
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
