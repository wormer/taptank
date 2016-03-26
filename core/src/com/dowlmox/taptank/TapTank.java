package com.dowlmox.taptank;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureAtlas;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;

public class TapTank extends Game {
	SpriteBatch batch;
	ShapeRenderer shapes;
	public BitmapFont font;
	public LANServer server;
	public LANClient client;
	int SCREEN_WIDTH = 456;
	int SCREEN_HEIGHT = 270;

	public void create () {
		batch = new SpriteBatch();
		shapes = new ShapeRenderer();
		font = new BitmapFont();
		server = new LANServer();
		client = new LANClient();
		this.setScreen(new MainMenuScreen(this));
	}

	public void render () {
		super.render();
	}

	public void dispose() {
		batch.dispose();
		font.dispose();
	}
}
