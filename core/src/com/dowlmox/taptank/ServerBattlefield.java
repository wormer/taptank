package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

import java.util.ArrayList;
import java.util.List;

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

	public List<Integer> update(float delta) {
		List<Integer> list = new ArrayList<Integer>();
		for (ServerPlayer player: players) {
			if (player.update(delta)) {
				list.add(players.indexOf(player, true));
			}
		}
		return list;
	}

}
