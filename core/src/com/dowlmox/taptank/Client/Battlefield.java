package com.dowlmox.taptank.Client;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.HashMap;

/**
 * Created by wormer on 03.03.2016.
 */
public class Battlefield implements LANCaller {
	int x, y;
	int width, height;
	Texture map;
	TextureRegion tank;
	TextureRegion tank_paint;
	TextureRegion missile;
	TextureRegion missile_paint;
	TextureRegion death;
	Sound sound_fire, sound_die;
	public HashMap<Integer, Player> players;

	public Battlefield(int x, int y, int width, int height, Texture map, TextureRegion tank, TextureRegion tank_paint, TextureRegion missile, TextureRegion missile_paint, TextureRegion death) {
		this.map = map;
		this.tank = tank;
		this.tank_paint = tank_paint;
		this.missile = missile;
		this.missile_paint = missile_paint;
		this.death = death;
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.sound_fire = Gdx.audio.newSound(Gdx.files.internal("sounds/fire.mp3"));
		this.sound_die = Gdx.audio.newSound(Gdx.files.internal("sounds/die.mp3"));
		players = new HashMap<Integer, Player>();
	}

	public Player add_player(Integer id, Color color) {
		Player player = new Player(this, tank, tank_paint, missile, missile_paint, death, color, sound_fire, sound_die);
		players.put(id, player);
		return player;
	}

	public void draw(SpriteBatch batch) {
		batch.setColor(1, 1, 1, 1);
		batch.draw(map, x, y);
		for (Player player: players.values()) {
			player.draw(x, y, batch);
		}
	}

	public void client_received(LANClient client, String message) {
		String[] parts = message.split(" ");
		String command = parts[0];
		Integer id = Integer.valueOf(parts[1]);
		Player player = players.get(id);
		if (player == null && !(command.equals("joined") || command.equals("bye"))) {
			return;
		}
		if (command.equals("joined")) {
			Color color = new Color(Integer.valueOf(parts[2]));
			player = add_player(id, color);
			int x = Integer.valueOf(parts[3]);
			int y = Integer.valueOf(parts[4]);
			int dir = Integer.valueOf(parts[5]);
			player.move_to(x, y, dir);
		} else if (command.equals("position")) {
			int x = Integer.valueOf(parts[2]);
			int y = Integer.valueOf(parts[3]);
			int dir = Integer.valueOf(parts[4]);
			player.move_to(x, y, dir);
		} else if (command.equals("fire")) {
			int x = Integer.valueOf(parts[2]);
			int y = Integer.valueOf(parts[3]);
			int dir = Integer.valueOf(parts[4]);
			player.fire(x, y, dir);
		} else if (command.equals("missile")) {
			if (parts[2].equals("-")) {
				player.destroy_missile();
			} else {
				int mx = Integer.valueOf(parts[2]);
				int my = Integer.valueOf(parts[3]);
				int mdir = Integer.valueOf(parts[4]);
				player.move_missile_to(mx, my, mdir);
			}
		} else if (command.equals("die")) {
			int x = Integer.valueOf(parts[2]);
			int y = Integer.valueOf(parts[3]);
			player.die(x, y);
		} else if (command.equals("score")) {
			int score = Integer.valueOf(parts[2]);
			player.score = score;
		} else if (command.equals("bye")) {
			players.remove(id);
		}
	}

}
