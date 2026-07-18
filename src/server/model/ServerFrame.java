package server.model;

import java.io.IOException;

import main.model.BaseConsoleUI;
import server.service.Server;

public class ServerFrame extends BaseConsoleUI {
	private static final long serialVersionUID = 1L;
	private static final String WINDOW_TITLE = "SERVER CONSOLE";
	
	public ServerFrame() {
		setTitle(WINDOW_TITLE);
		titleLabel.setText(WINDOW_TITLE);
	}
	
	@Override
	protected void printAvailableCommands() {
		printText("Server commands are:\n\n" + 
				"[Command] /help\n[Description] Shows all available commands and their descriptions\n\n" +
				"[Command] /who\n[Description] Shows all currently connected clients\n\n" +
				"[Command] /port\n[Description] Changes the server port\n[Usage] /port <port>\n\n" + 
				"[Command] /kick\n[Description] Kicks a client out of the server by their id\n[Usage] /kick <client id>\n\n" +
				"[Command] /say\n[Description] Sends message to all clients from the server side\n[Usage] /say <message>\n");
	}
	
	@Override
	protected void processCommands(String input) {
		String[] parts = input.split(" ");
		String command = parts[0];
		
		if (command.equals("/help")) {
			printAvailableCommands();
		} else if (command.equals("/port")) {
			if (parts.length > 1) {
				try {
					int port = Integer.parseInt(parts[1]);
					Server.changePort(port);
				} catch (NumberFormatException e) {
					printText(String.format("Error occured. You tried to input invalid port number: %s", parts[1]));
				}
			} else {
				printText("[Usage] /port <port>");
			}
		} else if (command.equals("/say")) {
			if (parts.length > 1) {
				try {
					String message = "";
					
					for (int i = 1; i < parts.length; i++) {
						message += String.format(parts[i] + " ");
					}
					
					if (!message.isEmpty()) {
						Server.serverSay(message);
					}
				} catch (IOException e) {
					printText(String.format("Error occured while trying to send message: %s", e.getMessage()));
				}
			} else {
				printText("[Usage] /say <message>");
			}
		} else if (command.equals("/who")) {
			if (Server.canPrintClients()) {
			} else {
				printText("No clients connected to the server");
			}
		} else if (command.equals("/kick")) {
			if (parts.length > 1) {
				try {
					int clientId = Integer.parseInt(parts[1]);
					Server.kickClient(clientId);
				} catch (NumberFormatException e) {
					printText(String.format("Error occured. You tried to input invalid client id: %s", parts[1]));
				}
			} else {
				printText("[Usage] /kick <client id>");
			}
		} else {
			printText("You tried to input invalid server command");
		}
		
		textField.setText("");
	}
}