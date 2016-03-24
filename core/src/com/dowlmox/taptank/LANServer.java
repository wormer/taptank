package com.dowlmox.taptank;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Net.Protocol;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.net.ServerSocket;
import com.badlogic.gdx.net.ServerSocketHints;
import com.badlogic.gdx.net.Socket;
import com.badlogic.gdx.net.SocketHints;
import com.badlogic.gdx.utils.GdxRuntimeException;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by User on 12.03.2016.
 */
public class LANServer {
	private ServerSocket server;
	private String name;
	private List<Socket> clients;
	private ServerBattlefield battlefield;
	private Map<String, ServerPlayer> remotes;

	public LANServer() {
		server = null;
		clients = new ArrayList<Socket>();
		battlefield = new ServerBattlefield(16, 16);
		remotes = new HashMap<String, ServerPlayer>();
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
		new Thread(new Runnable() {
			@Override
			public void run() {
				ServerSocketHints hints = new ServerSocketHints();
				hints.acceptTimeout = 0;
				server = Gdx.net.newServerSocket(Protocol.TCP, 9999, hints);
				register_new_clients();
			}
		}).start();
	}

	public void update(float delta) {
		if (is_running()) {
			List<Integer> players_updated =	battlefield.update(delta);
			for (Integer index: players_updated) {
				ServerPlayer player = battlefield.players.get(index);
				if (player.fired) {
					broadcast("missile " + index + " " + player.mx + " " + player.my + " " + player.mdir);
				} else {
					broadcast("missile " + index + " -");
				}
			}
		}
	}

	public void stop() {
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

	private void broadcast(String message) {
		for (Socket socket: clients) {
			send(socket, message);
		}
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
						String remote = client.getRemoteAddress();
						String command = message.split(" ")[0];
						if (command.equals("ping")) {
							send(client, name);
						} else if (command.equals("hello")) {
							Color color = new Color(Integer.valueOf(message.split(" ")[1]));
							ServerPlayer new_player = battlefield.add_player(color);
							remotes.put(remote, new_player);
							for (ServerPlayer player: battlefield.players) {
								send(client, "joined " + String.valueOf(Color.rgba8888(player.color)));
							}
							send(client, "id " + battlefield.players.indexOf(new_player, true));
							for (Socket other: clients) {
								if (other != client) {
									send(other, "joined "+String.valueOf(Color.rgba8888(new_player.color)));
								}
							}
						} else if (command.equals("move")) {
							int direction = Integer.valueOf(message.split(" ")[1]);
							Gdx.app.log("lan", String.valueOf(direction));
							remotes.get(remote).move(direction);
							int index = battlefield.players.indexOf(remotes.get(remote), true);
							broadcast("position "+index+" "+remotes.get(remote).x+" "+remotes.get(remote).y+" "+remotes.get(remote).dir);
						} else if (command.equals("fire")) {
							remotes.get(remote).fire();
						}
					}
				} catch (IOException e) {
					Gdx.app.log("lan", "server in error:", e);
				}
				Gdx.app.log("lan", "listened to client: " + client.getRemoteAddress());
				clients.remove(client);
			}
		}).start();
	}
}
