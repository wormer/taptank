package com.dowlmox.taptank.Screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector3;
import com.dowlmox.taptank.*;
import com.dowlmox.taptank.Client.Player;

/**
 * Created by wormer on 11.03.2016.
 */
public class GameScreen implements Screen {
	final TapTank game;

	Texture bg, fg;
	Texture texture, arrows, tanks, missiles, map;
	TextureRegion region;
	Sprite tank, tank_paint, missile, missile_paint;
	private OrthographicCamera camera;
	float cursorx, cursory;
	com.dowlmox.taptank.Client.Battlefield battlefield;
	com.dowlmox.taptank.UI.Dpad dpad;
	Color color;

	public GameScreen(TapTank application, String server_ip, Color color) {
		this.game = application;
		this.color = color;

		camera = new OrthographicCamera();
		camera.setToOrtho(false, game.SCREEN_WIDTH, game.SCREEN_HEIGHT);

		bg = new Texture(Gdx.files.internal("bg.png"));
		fg = new Texture(Gdx.files.internal("fg.png"));

		texture = new Texture(Gdx.files.internal("sprites.png"));
		region = new TextureRegion(texture, 16, 0, 1, 1);
		missile = new Sprite(texture, 0, 16, 16, 16);
		Sprite death = new Sprite(texture, 0, 32, 16, 16);

		arrows = new Texture(Gdx.files.internal("dpad.png"));

		tanks = new Texture(Gdx.files.internal("tanks.png"));
		tank = new Sprite(tanks, 0, 0, 16, 16);
		tank_paint = new Sprite(tanks, 0, 16, 16, 16);

		missiles = new Texture(Gdx.files.internal("missiles.png"));
		missile = new Sprite(missiles, 0, 0, 16, 16);
		missile_paint = new Sprite(missiles, 0, 16, 16, 16);

		map = new Texture(Gdx.files.internal("map.png"));

		battlefield = new com.dowlmox.taptank.Client.Battlefield(193, 7, 16, 16, map, tank, tank_paint, missile, missile_paint, death);
		dpad = new com.dowlmox.taptank.UI.Dpad(71, 71, arrows);
		cursorx = 0;
		cursory = 0;

		if (game.client.connect(server_ip)) {
			game.client.listen(battlefield);
			game.client.send("hello "+String.valueOf(Color.rgba8888(color)));
		}

		Gdx.input.setInputProcessor(new InputAdapter() {
			@Override
			public boolean touchDown (int x, int y, int pointer, int button) {
				Vector3 touchPos = new Vector3();
				touchPos.set(x, y, 0);
				camera.unproject(touchPos);
				cursorx = touchPos.x;
				cursory = touchPos.y;
				if (touchPos.x > 186) {
					game.client.send("fire");
				}
				if (touchPos.y > game.SCREEN_HEIGHT * 3/4 && touchPos.x < 100) {
					game.client.dispose();
					if (game.server.is_running()) {
						game.server.stop();
					}
					game.setScreen(new MainMenuScreen(game));
					dispose();
				}
				int dir = dpad.touch(touchPos);
				if (dir >= 0) {
					game.client.send("move "+String.valueOf(dir));
				}
				return true; // event was handled
			}

			@Override
			public boolean touchUp (int x, int y, int pointer, int button) {
				// your touch up code here
				return true; // was handled
			}
		});
	}

	@Override
	public void render(float delta) {
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
		camera.update();

		game.batch.setProjectionMatrix(camera.combined);
		game.batch.begin();
		game.batch.setColor(1, 1, 1, 1);
		game.batch.draw(bg, 0, 0);
		game.font.setColor(1, 1, 1, 1);
		game.font.draw(game.batch, "[ E X I T ]", 24, game.SCREEN_HEIGHT - 24);
		battlefield.draw(game.batch);
		int index = 0;
		for (Player player: battlefield.players.values()) {
			game.font.setColor(player.color);
			game.font.draw(game.batch, String.valueOf(player.score), 160, game.SCREEN_HEIGHT - 24 * (index+1));
			index ++;
		}
		game.batch.setColor(color);
		dpad.draw(game.batch);
		game.batch.setColor(1, 0, 0, 1);
		game.batch.draw(region, cursorx, cursory);
		game.batch.setColor(1, 1, 1, 1);
		game.batch.draw(fg, 0, 0);
		game.batch.end();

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
		texture.dispose();
//		region.dispose();
//		sprite.dispose();
//		arrow.dispose();
//		camera.dispose();
//		battlefield.dispose();
//		dpad.dispose();
	}
}
