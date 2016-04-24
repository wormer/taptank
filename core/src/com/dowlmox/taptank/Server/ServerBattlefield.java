package com.dowlmox.taptank.Server;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.utils.TimeUtils;

import java.util.HashMap;
import java.util.Map;

/**
 * Created by wormer on 03.03.2016.
 */
public class ServerBattlefield extends Thread {
	int width, height;
	HashMap<Integer, ServerPlayer> players;
	LANServer server;
	int next_id;
	private boolean m_runing;
	private long m_timeBegin;
	private long m_timeDiff;
	private long m_sleepTime;
	private final static float FRAMERATE = 100f;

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

	@Override
	public void run() {
		m_runing = true;
		Gdx.app.log("logic", "Started");
		while (m_runing) {
			m_timeBegin = TimeUtils.millis();
			synchronized (server.battlefield) {
				update(1f / ServerBattlefield.FRAMERATE);
			}
			m_timeDiff = TimeUtils.millis() - m_timeBegin;
			m_sleepTime = (long) (1f / ServerBattlefield.FRAMERATE * 1000f - m_timeDiff);
			if (m_sleepTime > 0) {
				try {
					Thread.sleep(m_sleepTime);
				}
				catch (InterruptedException e) {
					Gdx.app.error("logic", "Couldn't sleep " + e.getStackTrace());
				}
			} else {
				Gdx.app.error("logic", "we are to slow! " + m_sleepTime); //meight create it dynamic so if you are to slow decrease the framerate till you are not to slow anymore
			}
		}
	}

	public void stopThread() {
		m_runing = false;
		boolean retry = true;
		while (retry) {
			try {
				this.join();
				retry = false;
			}
			catch (Exception e) {
				Gdx.app.error("logic", e.getMessage());
			}
		}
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
