package com.dowlmox.taptank;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net.Protocol;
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
import java.util.List;

/**
 * Created by User on 13.03.2016.
 */
interface LANCaller {
	void client_received(LANClient client, String message);
}

public class LANClient {
	Socket client;

	public boolean connect(String ip) {
		SocketHints hints = new SocketHints();
		if (client != null && client.isConnected()) {
			client.dispose();
		}
		client = null;
		hints.connectTimeout = 1000;
		try {
			client = Gdx.net.newClientSocket(Protocol.TCP, ip, 9999, hints);
		} catch (GdxRuntimeException e) {
			return false;
		}
		return true;
	}
	public void send(String line) {
		if (client != null && client.isConnected()) {
			try {
				client.getOutputStream().write((line + "\n").getBytes());
			} catch (IOException e) {
				Gdx.app.log("lan", "client out error:", e);
			}
		}
	}
	public void listen(final LANCaller caller) {
		Gdx.app.log("lan", "listening to server: " + client.getRemoteAddress());
		final LANClient me = this;
		new Thread(new Runnable() {
			@Override
			public void run() {
				BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
				String message;
				try {
					while ((message = in.readLine()) != null) {
						caller.client_received(me, message);
						Gdx.app.log("lan", "client in: " + message);
					}
				} catch (IOException e) {
					Gdx.app.log("lan", "client closed");
				}
			}
		}).start();
	}

	public void dispose() {
		client.dispose();
	}
}
