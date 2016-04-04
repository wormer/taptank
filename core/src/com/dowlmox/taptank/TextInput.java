package com.dowlmox.taptank;

import com.badlogic.gdx.Input.TextInputListener;
import com.badlogic.gdx.Screen;

/**
 * Created by User on 04.04.2016.
 */
public class TextInput implements TextInputListener {
	private TextInputCallback callback;
	public void setCallback(TextInputCallback callback) {
		this.callback = callback;
	}
	@Override
	public void input (String text) {
		callback.text_input(text);
	}

	@Override
	public void canceled () {
	}
}
