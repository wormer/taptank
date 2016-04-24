package com.dowlmox.taptank.Client;

import com.dowlmox.taptank.Utils.Triplet;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

/**
 * Created by wormer on 21.03.2016.
 */
public class LANScanner implements LANCaller {
	List<LANClient> clients;
	List<Triplet<String, String, Integer>> servers;

	public LANScanner() {
		clients = new ArrayList<LANClient>();
		servers = new ArrayList<Triplet<String, String, Integer>>();
	}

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

	private void try_ip(final String ip) {
		final LANScanner me = this;
		new Thread(new Runnable() {
			@Override
			public void run() {
				LANClient lan_client = new LANClient();
				if (lan_client.connect(ip)) {
					lan_client.listen(me);
					lan_client.send("ping");
					lan_client.start_timer();
					clients.add(lan_client);
				}
			}
		}).start();
	}

	public void scan_lan() {
		new Thread(new Runnable() {
			@Override
			public void run() {
				List<String> base_ips = get_ip();
				clients.clear();
				servers.clear();
				for (String base_ip : base_ips) {
					if (base_ip.equals("127.0.0.1") || base_ip.equals("localhost")) {
						try_ip(base_ip);
						continue;
					}
					String[] parts = base_ip.split("[.]");
					for (int b = 0; b <= 255; b++) {
						String ip = parts[0] + "." + parts[1] + "." + parts[2] + "." + String.valueOf(b);
						try_ip(ip);
					}
				}
			}
		}).start();
	}

	public List<Triplet<String, String, Integer>> get_servers() {
		return servers;
	}

	public void client_received(LANClient client, String message) {
		//servers.add(message + " " + client.client.getRemoteAddress());
		String ip = client.client.getRemoteAddress().split(":")[0].replace("/","");
		String label = message;
		Integer latency = (int) Math.round(client.get_timer());
		if (!servers.contains(label)) {
			Triplet<String, String, Integer> server_info = new Triplet<String, String, Integer>(ip, label, latency);
			servers.add(server_info);
		}
		client.dispose();
	}
}
