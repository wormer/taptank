package com.dowlmox.taptank;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class TapTank extends ApplicationAdapter {
	SpriteBatch batch;
	Texture texture;
	TextureRegion region;
	Sprite sprite;
	private OrthographicCamera camera;
	int SCREEN_WIDTH = 456;
	int SCREEN_HEIGHT = 270;
	Battlefield battlefield;

	@Override
	public void create () {
		batch = new SpriteBatch();
		texture = new Texture(Gdx.files.internal("sprites.png"));
		region = new TextureRegion(texture, 16, 0, 16, 16);
		sprite = new Sprite(texture, 0, 0, 16, 16);
		camera = new OrthographicCamera();
		camera.setToOrtho(false, SCREEN_WIDTH, SCREEN_HEIGHT);
		battlefield = new Battlefield(16, 16, sprite);
	}

	@Override
	public void render () {
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
		camera.update();
		batch.setProjectionMatrix(camera.combined);
		batch.begin();
		battlefield.draw(batch);
		batch.end();
		if(Gdx.input.justTouched()) {
			Vector3 touchPos = new Vector3();
			touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
			camera.unproject(touchPos);
			int dir;
			if (touchPos.x < SCREEN_WIDTH / 4) {
				dir = 1;
			} else if (touchPos.x > SCREEN_WIDTH * 3 / 4) {
				dir = 3;
			} else {
				if (touchPos.y > SCREEN_HEIGHT / 2) {
					dir = 0;
				} else {
					dir = 2;
				}
			}
			battlefield.players.first().move(dir);
		}
	}
}
