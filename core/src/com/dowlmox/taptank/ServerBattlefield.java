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
	LANServer server;

	public ServerBattlefield(LANServer server, int width, int height) {
		this.server = server;
		this.width = width;
		this.height = height;
		players = new Array<ServerPlayer>();
	}

	public ServerPlayer add_player(Color color) {
		ServerPlayer player = new ServerPlayer(this, color);
		player.spawn();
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
		for (int i=0; i<players.size; i++) {
			ServerPlayer player = players.get(i);
			for (int j=0; j<players.size; j++) {
				if (i == j) continue;
				ServerPlayer player2 = players.get(j);
				if (player.fired && !player2.dead && player.mx == player2.x && player.my == player2.y) {
					player.destroy_missile();
					server.broadcast("missile " + players.indexOf(player, true) + " -");
					player2.die();
					server.broadcast("die " + players.indexOf(player2, true) + " " + player2.x + " " + player2.y);
					player.score += 1;
					server.broadcast("score " + players.indexOf(player, true) + " " + player.score);
				}
			}
			if (player.update_missile(delta)) {
				int index = players.indexOf(player, true);
				if (player.fired) {
					server.broadcast("missile " + index + " " + player.mx + " " + player.my + " " + player.mdir);
				} else {
					server.broadcast("missile " + index + " -");
				}
			}
			if (player.update(delta)) {
				server.broadcast("position " + players.indexOf(player, true) + " " + player.x + " " + player.y + " " + player.dir);
			}
		}
	}

}
