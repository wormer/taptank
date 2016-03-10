package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Created by User on 03.03.2016.
 */
public class Player {
	Battlefield battlefield;
	TextureRegion tank;
	int x, y, dir;
	int score;
	int mx, my, mdir;
	int mtime;

	public Player(Battlefield battlefield, TextureRegion tank) {
		this.battlefield = battlefield;
		this.tank = tank;
		this.dir = 0;
	}

	public void move_to(int x, int y){
		this.x = x;
		this.y = y;
	}

	public void move(int direction) {
		dir = direction;
		int new_x = x;
		int new_y = y;
		switch (dir) {
			case 0: new_y += 1; break;
			case 1: new_x -= 1; break;
			case 2: new_y -= 1; break;
			case 3: new_x += 1; break;
		}
		if (battlefield.is_clear(new_x, new_y)) {
			x = new_x;
			y = new_y;
		}
	}

	public void fire() {
		mx = x;
		my = y;
		mdir = dir;
		mtime = 1000;
	}

	public void update(int dt) {
		mtime -= dt;
		if (mtime <0) {
			mtime += 1000;
			int new_x = mx;
			int new_y = my;
			switch (dir) {
				case 0: new_y += 1; break;
				case 1: new_x -= 1; break;
				case 2: new_y -= 1; break;
				case 3: new_x += 1; break;
			}
			if (battlefield.is_clear(new_x, new_y)) {
				mx = new_x;
				my = new_y;
			}
		}
	}

	public void draw(int offsetX, int offsetY, SpriteBatch batch) {
		batch.draw(tank, offsetX+x*16, offsetY+y*16, 8, 8, 16, 16, 1f, 1f, dir*90);
//		sprite.setPosition(x*16, y*16);
//		sprite.setRotation(dir*90);
//		sprite.draw(batch);
	}
}
