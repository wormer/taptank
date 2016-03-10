package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector3;

/**
 * Created by User on 03.03.2016.
 */
public class Dpad {
	int x, y;
	int w = 16;
	TextureRegion arrow;
	public Dpad(int x, int y, TextureRegion arrow) {
		this.x = x;
		this.y = y;
		this.arrow = arrow;
	}
	public void draw(SpriteBatch batch) {
		batch.draw(arrow, x-w, y+3*w-w, w, w, 2*w, 2*w, 1, 1, 0);
		batch.draw(arrow, x+3*w-w, y-w, w, w, 2*w, 2*w, 1, 1, 270);
		batch.draw(arrow, x-w, y-3*w-w, w, w, 2*w, 2*w, 1, 1, 180);
		batch.draw(arrow, x-3*w-w, y-w, w, w, 2*w, 2*w, 1, 1, 90);
	}
	public int touch(Vector3 pos){
		int dir = -1;
		if (x-4*w < pos.x && pos.x < x-2*w && y-w < pos.y && pos.y < y+w) {
			dir = 1;
		} else if (x+2*w < pos.x && pos.x < x+4*w && y-w < pos.y && pos.y < y+w) {
			dir = 3;
		} else if (x-w < pos.x && pos.x < x+w && y-4*w < pos.y && pos.y < y-2*w) {
			dir = 2;
		} else if (x-w < pos.x && pos.x < x+w && y+2*w < pos.y && pos.y < y+4*w) {
			dir = 0;
		}
		return dir;
	}
}
