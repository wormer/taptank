package com.dowlmox.taptank;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Net.Protocol;
import com.badlogic.gdx.net.ServerSocket;
import com.badlogic.gdx.net.ServerSocketHints;
import com.badlogic.gdx.net.Socket;
import com.badlogic.gdx.net.SocketHints;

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
 * Created by User on 12.03.2016.
 */
public class LANServer {

	public void run() {
		// setup a server thread where we wait for incoming connections
		// to the server
		new Thread(new Runnable() {
			@Override
			public void run() {
				ServerSocketHints hints = new ServerSocketHints();
				hints.acceptTimeout = 0;
				ServerSocket server = Gdx.net.newServerSocket(Protocol.TCP, 9999, hints);
				// wait for the next client connection
				Socket client = server.accept(null);
				// read message and send it back
				try {
					String message = new BufferedReader(new InputStreamReader(client.getInputStream())).readLine();
					Gdx.app.log("PingPongSocketExample", "got client message: " + message);
					client.getOutputStream().write("welcome\n".getBytes());
				} catch (IOException e) {
					Gdx.app.log("PingPongSocketExample", "an error occured", e);
				}
			}
		}).start();
	}

	public void listen() {
		new Thread(new Runnable(){
			@Override
			public void run() {
				ServerSocketHints serverSocketHint = new ServerSocketHints();
				// 0 means no timeout.  Probably not the greatest idea in production!
				serverSocketHint.acceptTimeout = 0;
				// Create the socket server using TCP protocol and listening on 9021
				// Only one app can listen to a port at a time, keep in mind many ports are reserved
				// especially in the lower numbers ( like 21, 80, etc )
				ServerSocket serverSocket = Gdx.net.newServerSocket(Protocol.TCP, 9021, serverSocketHint);
				// Loop forever
				while(true){
					// Create a socket
					Socket socket = serverSocket.accept(null);
					// Read data from the socket into a BufferedReader
					BufferedReader buffer = new BufferedReader(new InputStreamReader(socket.getInputStream()));
					try {
						// Read to the next newline (\n) and display that text on labelMessage
						Gdx.app.debug("socket", buffer.readLine());
					} catch (IOException e) {
						e.printStackTrace();
					}
				}
			}
		}).start(); // And, start the thread running
	}

	public void send() {
		// When the button is clicked, get the message text or create a default string value
		String textToSend = new String();
		textToSend = "Doesn't say much but likes clicking buttons\n";
		SocketHints socketHints = new SocketHints();
		// Socket will time our in 4 seconds
		socketHints.connectTimeout = 4000;
		//create the socket and connect to the server entered in the text box ( x.x.x.x format ) on port 9021
		String ipaddress = "127.0.0.1";
		Socket socket = Gdx.net.newClientSocket(Protocol.TCP, ipaddress, 9021, socketHints);
		try {
			// write our entered message to the stream
			socket.getOutputStream().write(textToSend.getBytes());
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
