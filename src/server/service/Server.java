package server.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import server.model.ServerFrame;

public class Server {
	static int serverPort = 9999;
	static ServerSocket serverSocket;
	
	private static boolean isServerRunning;
	private static Thread serverThread;
	private static List<Socket> clients = Collections.synchronizedList(new ArrayList<>());
	
	public Server() throws IOException {
		isServerRunning = false;
		serverSocket = new ServerSocket(serverPort);
	}

	public static void start() {
		serverThread = new Thread(() -> {
			try {
				serverSocket = new ServerSocket(serverPort);
				isServerRunning = true;
				ServerFrame.printText(String.format("Listening on port %d", serverPort));

				while (isServerRunning) {
					Socket clientSocket = serverSocket.accept();
					clients.add(clientSocket);
					ServerFrame.printText("ID[" + clients.indexOf(clientSocket) + "] IP[" + clientSocket.getInetAddress().getHostAddress() + "] Connected to the server");

					new Thread(() -> {
						try {
							handleClient(clientSocket);
						} catch (IOException e) {
							e.printStackTrace();
						}
					}).start();
				}
			} catch (IOException e) {
				ServerFrame.printText(String.format("%s", e.getMessage()));
				isServerRunning = false;
			}
		});
		serverThread.start();
	}

	public static void stop() {
		isServerRunning = false;
		if (serverSocket != null && !serverSocket.isClosed()) {
			try {
				serverSocket.close();
			} catch (IOException e) {
				e.printStackTrace();
			}
		}
	}

	public static void changePort(int newPort) {
		new Thread(() -> {
			stop();
			
			synchronized (clients) {
			    for (Socket client : clients) {
			        try {
			            client.close();
			        } catch (IOException e) {
			        	ServerFrame.printText("Error occurred, before changing the port " + e.getMessage());
			        }
			    }
			    clients.clear();
			}
			
			try {
				try {
					Thread.sleep(500);
				} catch (InterruptedException e) {
					e.printStackTrace();
				}

				serverPort = newPort;
				ServerFrame.printText("Port has been changed to " + newPort);
				start();
			} catch (Exception e) {
				ServerFrame.printText(String.format("Error occurred while changing port %s", e.getMessage()));
			}
		}).start();
	}

	private static void handleClient(Socket socket) throws IOException {
		int clientId = 0;
		
		synchronized (clients) {
	    	clientId = clients.indexOf(socket);
	    }
		
		try {
			BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
			String message;
			
	        while ((message = in.readLine()) != null) {
	        	message = "ID[" + clientId + "] " + message;
	            ServerFrame.printText(message);
	            sendToClients(message, socket);
	        }
		} catch (IOException e) {
			ServerFrame.printText("ID[" + clientId + "] IP[" + socket.getInetAddress().getHostAddress() + "] Disconnected from the server");
		} finally {
			socket.close();
			clients.remove(socket);
		}
	}
	
	private static void sendToClients(String message, Socket sender) throws IOException {
		if (clients.size() > 0) {
			synchronized (clients) {
		        for (Socket client : clients) {
		            if (client != sender && !client.isClosed()) {
		                try {
		                    PrintWriter out = new PrintWriter(client.getOutputStream(), true);
		                    out.println(message);
		                } catch (IOException e) {
		                    ServerFrame.printText("Failed to send to client: " + client.getInetAddress().getHostAddress());
		                }
		            }
		        }
		    }
		}
	}
	
	public static void serverSay(String message) throws IOException {
		if (clients.size() > 0) {
			String messageFormatted = String.format("PORT[%d] Server: %s", serverPort, message);
			
			ServerFrame.printText(messageFormatted);
			
			synchronized (clients) {
				for (Socket client : clients) {
					if (!client.isClosed()) {
						PrintWriter out = new PrintWriter(client.getOutputStream(), true);
						out.println(messageFormatted);
					}
				}
			}
		} else {
			ServerFrame.printText("There are no users connected to text to");
		}
	}
	
	public static boolean canPrintClients() {
		if (clients.size() > 0) {
			ServerFrame.printText("List of connected clients:\n");
			
			for (Socket client : clients) {
				String info = String.format("ID[%d] IP[%s] PORT[%d]", clients.indexOf(client), client.getInetAddress().getHostAddress(), client.getPort());
				ServerFrame.printText(info);
			}
			
			return true;
		}
		
		return false;
	}
	
	public static void kickClient(int clientId) {
		Socket client;

	    synchronized (clients) {
	        if (clientId < 0 || clientId >= clients.size()) {
	            ServerFrame.printText("You inserted Invalid client id");
	            return;
	        }
	        
	        client = clients.get(clientId);
	        clients.remove(clientId);
	    }
	    
	    try {
	        String message = String.format("Client with ID[%d] was kicked", clientId);
	        
	        ServerFrame.printText(message);
	        sendToClients(message, client);
	    } catch (IOException e) {
	        ServerFrame.printText("Failed to send message while kicking: " + e.getMessage());
	    }

	    try {
	        PrintWriter out = new PrintWriter(client.getOutputStream(), true);
	        
	        out.println("PORT[" + serverPort + "] Server: You were kicked");
	    } catch (IOException ignored) {}

	    try {
	        client.close();
	    } catch (IOException e) {
	        ServerFrame.printText(String.format("Failed to close client ID[%d]: %s", clientId, e.getMessage()));
	    }
	}
}