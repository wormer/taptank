package com.dowlmox.taptank;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer.ShapeType;
import com.badlogic.gdx.math.Vector3;

/**
 * Created by User on 11.03.2016.
 */
public class GameScreen implements Screen {
	final TapTank game;

	Texture texture, arrows;
	TextureRegion region;
	Sprite sprite, sprite2;
	private OrthographicCamera camera;
	float cursorx, cursory;
	Battlefield battlefield;
	Dpad dpad;
	Color color;

	public GameScreen(TapTank application, String server_ip, Color color) {
		this.game = application;
		this.color = color;

		camera = new OrthographicCamera();
		camera.setToOrtho(false, game.SCREEN_WIDTH, game.SCREEN_HEIGHT);

		texture = new Texture(Gdx.files.internal("sprites.png"));
		region = new TextureRegion(texture, 16, 0, 1, 1);
		sprite = new Sprite(texture, 0, 0, 16, 16);
		sprite2 = new Sprite(texture, 0, 16, 16, 16);
		Sprite death = new Sprite(texture, 0, 32, 16, 16);

		arrows = new Texture(Gdx.files.internal("dpad.png"));

		battlefield = new Battlefield(200, 1, 16, 16, sprite, sprite2, death);
		dpad = new Dpad(64, 64, arrows);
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

		game.shapes.setProjectionMatrix(camera.combined);
		game.shapes.begin(ShapeType.Line);
		game.shapes.setColor(1,1,1,1);
		game.shapes.rect(200, 1, 256, 256);
		game.shapes.end();

		game.batch.setProjectionMatrix(camera.combined);
		game.batch.begin();
		battlefield.draw(game.batch);
		for (int index=0; index<battlefield.players.size; index++) {
			game.font.setColor(battlefield.players.get(index).color);
			game.font.draw(game.batch, String.valueOf(battlefield.players.get(index).score), 24, game.SCREEN_HEIGHT - 24 * (index+1));
		}
		game.batch.setColor(color);
		dpad.draw(game.batch);
		game.batch.setColor(1, 0, 0, 1);
		game.batch.draw(region, cursorx, cursory);
		game.batch.end();

		if (game.server.is_running()) {
			game.server.update(delta);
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
		texture.dispose();
//		region.dispose();
//		sprite.dispose();
//		arrow.dispose();
//		camera.dispose();
//		battlefield.dispose();
//		dpad.dispose();
	}
}
