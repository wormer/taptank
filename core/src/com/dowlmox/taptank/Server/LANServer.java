package com.dowlmox.taptank.Server;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net.Protocol;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.net.ServerSocket;
import com.badlogic.gdx.net.ServerSocketHints;
import com.badlogic.gdx.net.Socket;
import com.badlogic.gdx.utils.GdxRuntimeException;
import com.dowlmox.taptank.Server.ServerPlayer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by wormer on 12.03.2016.
 */
public class LANServer {
	private ServerSocket server;
	private String name;
	private List<Socket> clients;
	com.dowlmox.taptank.Server.ServerBattlefield battlefield;
	private Map<String, Integer> remotes;

	public LANServer() {
		server = null;
		clients = new ArrayList<Socket>();
		remotes = new HashMap<String, Integer>();
	}

	public boolean is_running() {
		return server != null;
	}

	public List<String> get_clients() {
		List<String> names = new ArrayList<String>();
		for (Socket client: clients) {
			names.add(client.getRemoteAddress());
		}
		return names;
	}

	public void run(String server_name) {
		this.name = server_name;
		if (server != null) return;
		battlefield = new com.dowlmox.taptank.Server.ServerBattlefield(this, 16, 16);
		new Thread(new Runnable() {
			@Override
			public void run() {
				battlefield.start();
				ServerSocketHints hints = new ServerSocketHints();
				hints.acceptTimeout = 0;
				server = Gdx.net.newServerSocket(Protocol.TCP, 9999, hints);
				register_new_clients();
			}
		}).start();
	}

	public void stop() {
		battlefield.stopThread();
		clients.clear();
		server.dispose();
		server = null;
	}

	private void register_new_clients(){
		Socket client;
		while(is_running()) {
			client = null;
			try {
				client = server.accept(null);
			} catch (GdxRuntimeException e) {
				Gdx.app.log("lan", "server is dead");
			}
			if (client != null) {
				add_client(client);
			}
		}
	}

	private void add_client(Socket client) {
		clients.add(client);
		listen_to_client(client);
	}

	private void send(Socket client, String message) {
		try {
			client.getOutputStream().write((message + "\n").getBytes());
		} catch (IOException e) {
			Gdx.app.log("lan", "server out error:", e);
			e.printStackTrace();
		}
	}

	public void broadcast(String message) {
		for (Socket socket: clients) {
			send(socket, message);
		}
	}

	private void parse(final Socket client, final String message) {
		new Thread(new Runnable() {
			@Override
			public void run() {
				String remote = client.getRemoteAddress();
				String[] parts = message.split(" ");
				String command = parts[0];
				if (command.equals("ping")) {
					send(client, name);
				} else if (command.equals("hello")) {
					Color color = new Color(Integer.valueOf(parts[1]));
					Integer new_id = battlefield.add_player(color);
					remotes.put(remote, new_id);
					for (Map.Entry<Integer, com.dowlmox.taptank.Server.ServerPlayer> entry: battlefield.players.entrySet()) {
						Integer id = entry.getKey();
						com.dowlmox.taptank.Server.ServerPlayer player = entry.getValue();
						send(client, "joined " + id + " " + String.valueOf(Color.rgba8888(player.color))+" "+player.x+" "+player.y+" "+player.dir);
					}
					send(client, "id " + new_id);
					com.dowlmox.taptank.Server.ServerPlayer new_player = battlefield.players.get(new_id);
					for (Socket other: clients) {
						if (other != client) {
							send(other, "joined " + new_id + " " + String.valueOf(Color.rgba8888(new_player.color))+" "+new_player.x+" "+new_player.y+" "+new_player.dir);
						}
					}
				} else if (command.equals("move")) {
					int direction = Integer.valueOf(parts[1]);
					Gdx.app.log("lan", String.valueOf(direction));
					Integer id = remotes.get(remote);
					com.dowlmox.taptank.Server.ServerPlayer player = battlefield.players.get(id);
					if (player == null || player.dead) return;
					player.move(direction);
					broadcast("position "+id+" "+player.x+" "+player.y+" "+player.dir);
				} else if (command.equals("fire")) {
					Integer id = remotes.get(remote);
					ServerPlayer player = battlefield.players.get(id);
					if (player == null || player.dead) return;
					if (player.fire()) {
						broadcast("fire "+id+" "+player.x+" "+player.y+" "+player.dir);
					}
				}
			}
		}).start();
	}

	private void listen_to_client(final Socket client) {
		Gdx.app.log("lan", "listening to client: " + client.getRemoteAddress());
		new Thread(new Runnable() {
			@Override
			public void run() {
				BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
				String message;
				try {
					while((message = in.readLine()) != null) {
						Gdx.app.log("lan", "server in: " + message);
						parse(client, new String(message));
					}
				} catch (IOException e) {
					Gdx.app.log("lan", "server in error:", e);
				}
				Gdx.app.log("lan", "listened to client: " + client.getRemoteAddress());
				battlefield.remove_player(remotes.get(client.getRemoteAddress()));
				clients.remove(client);
			}
		}).start();
	}
}
