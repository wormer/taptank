package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.Color;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by User on 03.03.2016.
 */
public class ServerBattlefield {
	int width, height;
	HashMap<Integer, ServerPlayer> players;
	LANServer server;
	int next_id;

	public ServerBattlefield(LANServer server, int width, int height) {
		this.server = server;
		this.width = width;
		this.height = height;
		this.next_id = 0;
		players = new HashMap<Integer, ServerPlayer>();
	}

	synchronized public Integer add_player(Color color) {
		ServerPlayer player = new ServerPlayer(this, color);
		player.spawn();
		Integer new_id = new Integer(next_id);
		players.put(new_id, player);
		next_id ++;
		return new_id;
	}

	public void remove_player(Integer id) {
		if (id == null) return;
		server.broadcast("bye " + id);
		players.remove(id);
	}

	public boolean is_clear(int x, int y) {
		if (x < 0 || x >= width || y < 0 || y >= height) {
			return false;
		}
		return true;
	}

	public void update(float delta) {
		for (Map.Entry<Integer, ServerPlayer> entry: players.entrySet()) {
			ServerPlayer player = entry.getValue();
			Integer id = entry.getKey();
			for (Map.Entry<Integer, ServerPlayer> entry2: players.entrySet()) {
				ServerPlayer player2 = entry2.getValue();
				Integer id2 = entry2.getKey();
				if (entry == entry2) continue;
				if (player.fired && !player2.dead && player.mx == player2.x && player.my == player2.y) {
					player.destroy_missile();
					server.broadcast("missile " + id + " -");
					player2.die();
					server.broadcast("die " + id2 + " " + player2.x + " " + player2.y);
					player.score += 1;
					server.broadcast("score " + id + " " + player.score);
				}
			}
			if (player.update_missile(delta)) {
				int index = id;
				if (player.fired) {
					server.broadcast("missile " + index + " " + player.mx + " " + player.my + " " + player.mdir);
				} else {
					server.broadcast("missile " + index + " -");
				}
			}
			if (player.update(delta)) {
				server.broadcast("position " + id + " " + player.x + " " + player.y + " " + player.dir);
			}
		}
	}

}
