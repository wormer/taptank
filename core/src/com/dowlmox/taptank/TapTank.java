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
	private Rectangle bucket;
	int SCREEN_WIDTH = 192;
	int SCREEN_HEIGHT = 120;
	TextureAtlas sprites;

	@Override
	public void create () {
		batch = new SpriteBatch();
		texture = new Texture(Gdx.files.internal("sprites.png"));
		region = new TextureRegion(texture, 16, 0, 16, 16);
		sprite = new Sprite(texture, 0, 0, 16, 16);
		sprite.setRotation(45);
		sprite.setPosition(20, 50);
		sprite.setColor(0,0,1,1);
		camera = new OrthographicCamera();
		camera.setToOrtho(false, SCREEN_WIDTH, SCREEN_HEIGHT);
		bucket = new Rectangle();
		bucket.x =  SCREEN_WIDTH / 2 - 16 / 2;
		bucket.y = 16;
		bucket.width = 16;
		bucket.height = 16;
	}

	@Override
	public void render () {
		Gdx.gl.glClearColor(0, 0, 0, 1);
		Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
		camera.update();
		batch.setProjectionMatrix(camera.combined);
		batch.begin();
		batch.draw(region, bucket.x, bucket.y);
		sprite.draw(batch);
		batch.end();
		if(Gdx.input.isTouched()) {
			Vector3 touchPos = new Vector3();
			touchPos.set(Gdx.input.getX(), Gdx.input.getY(), 0);
			camera.unproject(touchPos);
			bucket.x = Math.round(touchPos.x) - 16 / 2;
		}
	}
}
