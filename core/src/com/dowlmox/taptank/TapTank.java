package com.dowlmox.taptank;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class TapTank extends Game {
	SpriteBatch batch;
	public BitmapFont font;
	public LANServer server;
	public LANClient client;
	int SCREEN_WIDTH = 456;
	int SCREEN_HEIGHT = 270;
	int VERSION = 1;

	public void create () {
		batch = new SpriteBatch();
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
