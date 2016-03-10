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
	Sprite sprite, arrow;
	private OrthographicCamera camera;
	int SCREEN_WIDTH = 456;
	int SCREEN_HEIGHT = 270;
	float cursorx, cursory;
	Battlefield battlefield;
	Dpad dpad;

	@Override
	public void create () {
		batch = new SpriteBatch();
		texture = new Texture(Gdx.files.internal("sprites.png"));
		region = new TextureRegion(texture, 16, 0, 1, 1);
		sprite = new Sprite(texture, 0, 0, 16, 16);
		arrow = new Sprite(texture, 32, 48, 16, 16);
		camera = new OrthographicCamera();
		camera.setToOrtho(false, SCREEN_WIDTH, SCREEN_HEIGHT);
		battlefield = new Battlefield(186, 0, 16, 16, sprite);
		dpad = new Dpad(64, 64, arrow);
		cursorx = 0;
		cursory = 0;
	}

	@Override
	public void render () {
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
		camera.update();
		batch.setProjectionMatrix(camera.combined);
		batch.begin();
		battlefield.draw(batch);
		dpad.draw(batch);
		batch.setColor(1, 0, 0, 1);
		batch.draw(region, 64, 64);
		batch.draw(region, cursorx, cursory);
		batch.setColor(1,1,1,1);
		batch.end();
		if(Gdx.input.justTouched()) {
			Vector3 touchPos = new Vector3();
			touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
			camera.unproject(touchPos);
			cursorx = touchPos.x;
			cursory = touchPos.y;
			if (touchPos.x > 186) {
				battlefield.players.first().fire();
			}
			int dir = dpad.touch(touchPos);
			if (dir >= 0) {
				battlefield.players.first().move(dir);
			}
		}
	}
}
