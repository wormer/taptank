package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/**
 * Created by User on 03.03.2016.
 */
public class Battlefield {
	int width, height;
	Array<Player> players;

	public Battlefield(int width, int height, TextureRegion tank) {
		this.width = width;
		this.height = height;
		players = new Array<Player>();
		Player player = new Player(this, tank);
		player.move_to(10, 10);
		players.add(player);

	}

	public boolean is_clear(int x, int y) {
		if (x < 0 || x >= width || y < 0 || y >= height) {
			return false;
		}
		return true;
	}

	public void draw(SpriteBatch batch) {
		for (Player player: players) {
			player.draw(batch);
		}
	}
}
