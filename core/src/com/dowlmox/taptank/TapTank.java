package com.dowlmox.taptank;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class TapTank extends Game {
	public SpriteBatch batch;
	public BitmapFont font;
	public com.dowlmox.taptank.Server.LANServer server;
	public com.dowlmox.taptank.Client.LANClient client;
	public int SCREEN_WIDTH = 456;
	public int SCREEN_HEIGHT = 270;
	public int VERSION = 2;

	public void create () {
		batch = new SpriteBatch();
		font = new BitmapFont();
		server = new com.dowlmox.taptank.Server.LANServer();
		client = new com.dowlmox.taptank.Client.LANClient();
		this.setScreen(new com.dowlmox.taptank.Screens.MainMenuScreen(this));
	}

	public void render () {
		super.render();
	}

	public void dispose() {
		batch.dispose();
		font.dispose();
	}
}
