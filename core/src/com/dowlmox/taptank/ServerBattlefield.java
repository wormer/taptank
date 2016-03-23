package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/**
 * Created by User on 03.03.2016.
 */
public class ServerBattlefield {
	int width, height;
	Array<ServerPlayer> players;

	public ServerBattlefield(int width, int height) {
		this.width = width;
		this.height = height;
		players = new Array<ServerPlayer>();
	}

	public ServerPlayer add_player(Color color) {
		ServerPlayer player = new ServerPlayer(this, color);
		player.move_to(10, 10);
		players.add(player);
		return player;
	}
	public boolean is_clear(int x, int y) {
		if (x < 0 || x >= width || y < 0 || y >= height) {
			return false;
		}
		return true;
	}

	public void update(float delta) {
		for (ServerPlayer player: players) {
			player.update(delta);
		}
	}

}
