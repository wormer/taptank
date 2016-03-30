package com.dowlmox.taptank;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Array;

/**
 * Created by User on 03.03.2016.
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
	Array<Player> players;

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
		players = new Array<Player>();
	}

	public Player add_player(Color color) {
		Player player = new Player(this, tank, tank_paint, missile, missile_paint, death, color);
		players.add(player);
		return player;
	}

	public void draw(SpriteBatch batch) {
		batch.setColor(1, 1, 1, 1);
		batch.draw(map, x, y);
		for (Player player: players) {
			player.draw(x, y, batch);
		}
	}

	public void client_received(LANClient client, String message) {
		String command = message.split(" ")[0];
		if (command.equals("joined")) {
			Color color = new Color(Integer.valueOf(message.split(" ")[1]));
			Player player = add_player(color);
			int x = Integer.valueOf(message.split(" ")[2]);
			int y = Integer.valueOf(message.split(" ")[3]);
			int dir = Integer.valueOf(message.split(" ")[4]);
			player.move_to(x, y, dir);
		} else if (command.equals("position")) {
			int index = Integer.valueOf(message.split(" ")[1]);
			int x = Integer.valueOf(message.split(" ")[2]);
			int y = Integer.valueOf(message.split(" ")[3]);
			int dir = Integer.valueOf(message.split(" ")[4]);
			players.get(index).move_to(x, y, dir);
		} else if (command.equals("missile")) {
			int index = Integer.valueOf(message.split(" ")[1]);
			if (message.split(" ")[2].equals("-")) {
				players.get(index).destroy_missile();
			} else {
				int mx = Integer.valueOf(message.split(" ")[2]);
				int my = Integer.valueOf(message.split(" ")[3]);
				int mdir = Integer.valueOf(message.split(" ")[4]);
				players.get(index).move_missile_to(mx, my, mdir);
			}
		} else if (command.equals("die")) {
			int index = Integer.valueOf(message.split(" ")[1]);
			int x = Integer.valueOf(message.split(" ")[2]);
			int y = Integer.valueOf(message.split(" ")[3]);
			players.get(index).die(x, y);
		} else if (command.equals("score")) {
			int index = Integer.valueOf(message.split(" ")[1]);
			int score = Integer.valueOf(message.split(" ")[2]);
			players.get(index).score = score;
		} else if (command.equals("bye")) {
			int index = Integer.valueOf(message.split(" ")[1]);
			players.get(index).disconnect();
		}
	}

}
