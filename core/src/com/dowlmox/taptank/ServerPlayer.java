package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Created by User on 03.03.2016.
 */
public class ServerPlayer {
	ServerBattlefield battlefield;
	int x, y, dir;
	int score;
	int mx, my, mdir;
	float mtime;
	float MISSILE_DELAY = 0.1f;
	boolean fired;
	Color color;

	public ServerPlayer(ServerBattlefield battlefield, Color color) {
		this.color = color;
		this.battlefield = battlefield;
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
		if (fired) return;
		mx = x;
		my = y;
		mdir = dir;
		mtime = MISSILE_DELAY;
		fired = true;
	}

	public boolean update(float delta) {
		if (fired) {
			mtime -= delta;
			if (mtime < 0) {
				mtime += MISSILE_DELAY;
				int new_x = mx;
				int new_y = my;
				switch (mdir) {
					case 0:
						new_y += 1;
						break;
					case 1:
						new_x -= 1;
						break;
					case 2:
						new_y -= 1;
						break;
					case 3:
						new_x += 1;
						break;
				}
				if (battlefield.is_clear(new_x, new_y)) {
					mx = new_x;
					my = new_y;
				} else {
					fired = false;
				}
				return true;
			}
		}
		return false;
	}

}
