package com.dowlmox.taptank.Client;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

/**
 * Created by wormer on 03.03.2016.
 */
public class Player {
	Battlefield battlefield;
	TextureRegion tank, tank_paint, missile, missile_paint, death;
	Sound fire, die;
	int x, y, dir;
	public int score;
	int mx, my, mdir;
	boolean fired, dead;
	public Color color;

	public Player(Battlefield battlefield, TextureRegion tank, TextureRegion tank_paint, TextureRegion missile, TextureRegion missile_paint, TextureRegion death, Color color, Sound fire, Sound die) {
		this.battlefield = battlefield;
		this.tank = tank;
		this.tank_paint = tank_paint;
		this.missile = missile;
		this.missile_paint = missile_paint;
		this.death = death;
		this.fire = fire;
		this.die = die;
		this.dir = 0;
		Gdx.app.log("color", "color: r"+String.valueOf(color.r)+", g"+String.valueOf(color.g)+", b"+String.valueOf(color.b)+", a"+String.valueOf(color.a));
		this.color = color;
		this.dead = false;
		this.score = 0;
	}

	public void move_to(int x, int y){
		this.dead = false;
		this.x = x;
		this.y = y;
	}

	public void move_to(int x, int y, int dir){
		move_to(x, y);
		this.dir = dir;
	}

	public void fire(int x, int y, int dir){
		// todo: use these vars for audio pan or flash animation
		fire.play();
	}

	public void move_missile_to(int mx, int my, int mdir){
		this.fired = true;
		this.mx = mx;
		this.my = my;
		this.mdir = mdir;
	}

	public void destroy_missile() {
		this.fired = false;
	}

	public void die(int x, int y) {
		move_to(x, y);
		dead = true;
		die.play();
	}

	public void draw(int offsetX, int offsetY, SpriteBatch batch) {
		if (dead) {
			batch.setColor(1, 1, 1, 1);
			batch.draw(death, offsetX + x * 16, offsetY + y * 16, 8, 8, 16, 16, 1f, 1f, dir * 90);
		} else {
			batch.setColor(1, 1, 1, 1);
			batch.draw(tank, offsetX + x * 16, offsetY + y * 16, 8, 8, 16, 16, 1f, 1f, dir * 90);
			batch.setColor(color);
			batch.draw(tank_paint, offsetX + x * 16, offsetY + y * 16, 8, 8, 16, 16, 1f, 1f, dir * 90);
		}
		if (fired) {
			batch.setColor(1, 1, 1, 1);
			batch.draw(missile, offsetX+mx*16, offsetY+my*16, 8, 8, 16, 16, 1f, 1f, mdir*90);
			batch.setColor(color);
			batch.draw(missile_paint, offsetX+mx*16, offsetY+my*16, 8, 8, 16, 16, 1f, 1f, mdir*90);
		}
//		sprite.setPosition(x*16, y*16);
//		sprite.setRotation(dir*90);
//		sprite.draw(batch);
	}
}
