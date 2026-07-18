package client.model;

import main.model.BaseConsoleUI;
import client.service.Client;

public class ClientFrame extends BaseConsoleUI {
	private static final long serialVersionUID = 1L;
	private static final String WINDOW_TITLE = "CLIENT CONSOLE";
	private Client client;
	
	public ClientFrame() {
		client = new Client();
		setTitle(WINDOW_TITLE);
		titleLabel.setText(WINDOW_TITLE);
	}
	
	@Override
	protected void printAvailableCommands() {
		printText("Client commands are:\n\n" + 
				"[Command] /help\n[Description] Shows all available commands and their descriptions\n\n" +
				"[Command] /nickname\n[Description] Changes the name of the client\n[Usage] /nickname <nickname>\n\n" +
				"[Command] /connect\n[Description] Changes the ip to which this client will connect\n[Usage] /connect <ip address> <port>\n\n" +
				"[Command] /disconnect\n[Description] Disconnect from the current connected server\n\n" +
				"[Command] /say\n[Description] Sends message to all clients from the server side\n[Usage] /say <message>\n");
		//kick - player-ите
	}
	
	@Override
	protected void processCommands(String input) {
		String[] parts = input.split(" ");
		String command = parts[0];
		
		if (command.equals("/help")) {
			printAvailableCommands();
		} else if (command.equals("/connect")) {
			if (parts.length > 2) {
		        String ip = parts[1];
		        int port = Integer.parseInt(parts[2]);
		        
		        client.connectToServer(ip, port);
		    } else {
		        printText("[Usage] /connect <ip address> <port>");
		    }
		} else if (command.equals("/say")) {
			if (parts.length > 1) {
				String message = "";
				
				for (int i = 1; i < parts.length; i++) {
					message += String.format(parts[i] + " ");
				}
				
				if (!message.isEmpty()) {
					client.sendMessage(String.format("%s", message));
				}
			} else {
				printText("[Usage] /say <message>");
			}
		} else if (command.equals("/disconnect")) {
			if (client.isConnected) {
				client.sendMessage("Disconnected from the server");
				client.disconnect();
			}
		} else if (command.equals("/nickname")) {
			if (parts.length > 1) {
				String name = parts[1];
				client.clientName = name;
				printText("Username was succesfully changed to " + name);
			} else {
				printText("[Usage] /nickname <nickname>");
			}
		} else {
			printText("You tried to input invalid command");
		}
		
		textField.setText("");
	}
}