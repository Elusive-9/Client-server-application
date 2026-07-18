package main;

import client.model.ClientFrame;
import server.model.ServerFrame;
import server.service.Server;

public class MainEntry {
	public static void main(String[] args) {
		if (args.length > 0 && args[0].equals("server")) {
			new ServerFrame();
            Server.start();
        } else if (args.length > 0 && args[0].equals("client")) {
        	new ClientFrame();
        }
	}
}