package com.dowlmox.taptank.UI;

import com.badlogic.gdx.Input.TextInputListener;

/**
 * Created by wormer on 04.04.2016.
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
