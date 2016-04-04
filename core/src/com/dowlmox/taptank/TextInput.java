package com.dowlmox.taptank;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.TextInputListener;
import com.badlogic.gdx.Screen;

/**
 * Created by User on 04.04.2016.
 */
public class TextInput implements TextInputListener {
	private StartGameScreen screen;
	public void setScreen(StartGameScreen screen) {
		this.screen = screen;
	}
	@Override
	public void input (String text) {
		Gdx.app.log("input", text);
		screen.server_name = text;
	}

	@Override
	public void canceled () {
	}
}
