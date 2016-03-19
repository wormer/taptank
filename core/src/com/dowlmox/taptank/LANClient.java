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
public class LANClient {
	Socket client;
	public List<String> get_ip() {
		// The following code loops through the available network interfaces
		// Keep in mind, there can be multiple interfaces per device, for example
		// one per NIC, one per active wireless and the loopback
		// In this case we only care about IPv4 address ( x.x.x.x format )
		List<String> addresses = new ArrayList<String>();
		try {
			Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
			for(NetworkInterface ni : Collections.list(interfaces)){
				for(InetAddress address : Collections.list(ni.getInetAddresses()))
				{
					if(address instanceof Inet4Address){
						addresses.add(address.getHostAddress());
					}
				}
			}
		} catch (SocketException e) {
			e.printStackTrace();
		}
		return addresses;
	}

	public List<String> scan_lan() {
		List<String> servers = new ArrayList<String>();
		for (String base_ip: this.get_ip()) {
			if (base_ip.equals("127.0.0.1") || base_ip.equals("localhost")) {
				if (this.connect(base_ip)) {
					listen();
					this.send("ping");
					servers.add(base_ip);
				}
				continue;
			}
//			String[] parts = base_ip.split("[.]");
//			for (int b=0; b<=255; b++) {
//				String ip = parts[0] + "." + parts[1] + "." + parts[2] + "." + String.valueOf(b);
//				if (this.connect(ip)) {
//					this.send("ping");
//					servers.add(ip);
//				}
//			}
		}
		return servers;
	}
	public boolean connect(String ip) {
		SocketHints hints = new SocketHints();
		if (client != null && client.isConnected()) {
			client.dispose();
		}
		client = null;
		hints.connectTimeout = 10;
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
	public void listen() {
		Gdx.app.log("lan", "listening to server: " + client.getRemoteAddress());
		new Thread(new Runnable() {
			@Override
			public void run() {
				BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
				String message;
				try {
					while ((message = in.readLine()) != null) {
						Gdx.app.log("lan", "client in: " + message);
					}
				} catch (IOException e) {
					Gdx.app.log("lan", "client closed");
				}
			}
		}).start();
	}
}
