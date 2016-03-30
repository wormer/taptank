package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.Color;

import java.util.Random;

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
	float DEATH_DURATION = 1f;
	boolean active, fired, dead;
	float death_time;
	Color color;

	public ServerPlayer(ServerBattlefield battlefield, Color color) {
		this.active = true;
		this.color = color;
		this.battlefield = battlefield;
		this.dir = 0;
		this.fired = false;
		this.dead = false;
		this.score = 0;
	}

	public void move_to(int x, int y){
		if (dead) return;
		this.x = x;
		this.y = y;
	}

	public void spawn() {
		Random random = new Random();
		x = random.nextInt(16);
		y = random.nextInt(16);
	}

	public void move(int direction) {
		if (dead) return;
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
		if (dead) return;
		if (fired) return;
		mx = x;
		my = y;
		mdir = dir;
		mtime = MISSILE_DELAY;
		fired = true;
	}

	public void destroy_missile() {
		fired = false;
	}

	public void die() {
		dead = true;
		death_time = 0;
	}

	public void disconnect() {
		active = false;
	}

	public boolean update(float delta) {
		if (!active) return false;
		if (dead) {
			death_time += delta;
			if (death_time > DEATH_DURATION) {
				dead = false;
				spawn();
				return true;
			}
		}
		return false;
	}

	public boolean update_missile(float delta) {
		if (!active) return false;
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
					destroy_missile();
				}
				return true;
			}
		}
		return false;
	}

}
