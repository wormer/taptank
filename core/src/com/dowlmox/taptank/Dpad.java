package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector3;

/**
 * Created by User on 03.03.2016.
 */
public class Dpad {
	int x, y;
	int radius = 64;
	Texture arrows;
	public Dpad(int x, int y, Texture arrows) {
		this.x = x;
		this.y = y;
		this.arrows = arrows;
	}
	public void draw(SpriteBatch batch) {
		batch.draw(arrows, x-radius, y-radius, radius*2, radius*2);
	}
	public int touch(Vector3 pos){
		int dir = -1;
		float dx = pos.x - x;
		float dy = pos.y - y;
		if (Math.pow(dx, 2) + Math.pow(dy, 2) < Math.pow(radius, 2)) {
			if (dx > 0 && Math.abs(dx) > Math.abs(dy)) {
				dir = 3;
			} else if (dx < 0 && Math.abs(dx) > Math.abs(dy)) {
				dir = 1;
			} else if (dy > 0 && Math.abs(dy) > Math.abs(dx)) {
				dir = 0;
			} else if (dy < 0 && Math.abs(dy) > Math.abs(dx)) {
				dir = 2;
			}
		}
		return dir;
	}
}
