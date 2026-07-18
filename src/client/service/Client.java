package client.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;

import client.model.ClientFrame;

public class Client {
	public boolean isConnected;
	public String clientName;
	
	private Thread listenerThread;
	private Socket socket;
	private BufferedReader in;
	private PrintWriter out;

	public Client() {
		isConnected = false;
		clientName = "User";
	}

	public Socket getSocket() {
		return socket;
	}

	public void connectToServer(String ip, int port) {
		disconnect();

		try {
			Socket newSocket = new Socket();
			newSocket.connect(new InetSocketAddress(ip, port), 3000);
			
			socket = newSocket;

			in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
	        out = new PrintWriter(socket.getOutputStream(), true);
	        isConnected = true;
	        startListening();
	            
			ClientFrame.printText(String.format("Connected to %s:%d", ip, port));
		} catch (IOException e) {
			ClientFrame.printText(String.format("Error occured. You tried to input invalid ip/port pair: %s", e.getMessage()));
		}
	}

	private void startListening() {
		listenerThread = new Thread(() -> {
            try {
                String message;

                while ((message = in.readLine()) != null) {
                    ClientFrame.printText(message);
                }
                
                ClientFrame.printText("The server has stopped the connection");
            } catch (IOException e) {
            	ClientFrame.printText("The connection to server was terminated");
            } finally {
                disconnect();
            }
        });

        listenerThread.start();
	}

	public void disconnect() {
		try {
			isConnected = false;

			if (socket != null && !socket.isClosed()) {
				socket.close();
			}
			
			if (in != null) {
				in.close();
			}

			if (out != null) {
				out.close();
			}
			
			if (listenerThread != null && listenerThread.isAlive()) {
				listenerThread.interrupt();
			}

			socket = null;
		} catch (IOException e) {
			ClientFrame.printText("Error occured while disconnecting: " + e.getMessage());
		}
	}
	
	public void sendMessage(String message) {
        if (out != null && isConnected) {
        	String formattedMessage = String.format("%s: %s", clientName, message);
    		ClientFrame.printText(formattedMessage);
            out.println(formattedMessage);
            
            if (out.checkError()) {
                ClientFrame.printText("Failed to send message");
                disconnect();
            }
        } else {
            ClientFrame.printText("Not connected to a server");
        }
    }
}