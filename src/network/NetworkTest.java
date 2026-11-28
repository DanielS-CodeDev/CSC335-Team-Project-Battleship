package network;

import java.io.IOException;
import java.net.ConnectException;
import java.util.Scanner;

import network.Message.MessageType;

public class NetworkTest {
	
	/**
	 * Runs the basic network experiment. It is expected there is only one host
	 * and one client.
	 * 
	 * @author Kevin Arguelles
	 * @param args expects the 1st argument to be an integer:
	 * 	0 = host,
	 *  1 = client
	 */
	public static void main(String args[]) {
		if (args.length == 0) {
			System.out.println("Expected command line argument 0 for server or "
					+ "1 for client.");
		} 
		
		// forces the server to go first since they are the first player
		
		else if (args[0].strip().equals("0")) {
			// Server mode
			Server server = new Server(4000);
			
			try {
				
				// 1) First connect to the client with (blocking)     --- might have to put this on its own thread idk
				server.connectToClient();
				
				// get user input from stdin for testing
				Scanner userInput = new Scanner(System.in);
				boolean turnToTalk = true; // switch talking on and off
				
				while (true) {
					
					if (server.isConnectionDown()) {
						System.out.println("SERVER MAIN");
						break;
					}
					
					// sends a message to the client
					if (turnToTalk) {
						System.out.print("\nEnter message to send to the client: ");
						String messageString = userInput.nextLine();
						
						// 2) need to see if the server disconnected
						if (messageString.equals("exit")) {
							server.sendMessage(MessageType.DISCONNECT, null);
							System.out.println("I wanted to exit here");
							break;
						}
						else {
							server.sendMessage(MessageType.CHAT, messageString);
						}
						turnToTalk = false; // turns off turn to talk for testing
					}
						
					// Client response 
					Message response = server.readMessage();
					
					// 3) Check if they sent a response or not
					if (response != null) {
						
						// 4) Check to see if they wanted to disconnect 
						if (response.getType() == MessageType.DISCONNECT) {
							System.out.println("Client disconnected.");
							break;
						}
						
						System.out.println("Message from client: " + response.getData());
						
						turnToTalk = true; // turn server talk back on for testing
					}
					
					//else {
					//	System.out.println("SEVER NOT BLOCKED");
					//}
				}
				userInput.close();
				server.closeConnection();
			}
			
			// Catch-all safety net for connection or stream issues like: 
			// server not running yet, connection drops, port is busy
			catch (IOException e) {
				e.printStackTrace();
			} 
			
			// if a received serialized object type of a class that is not found
			catch (ClassNotFoundException e) {
				e.printStackTrace();
			}
		} 
		
		else if (args[0].strip().equals("1")) {
			Client client = new Client(4000); 	// Client mode
			
			// get user input from stdin for testing
			Scanner userInput = new Scanner(System.in);
			boolean turnToTalk = false; // switch talking on and off
			
			try {
				
				// 1) First connect to the server
				client.connectToServer("localhost");
				
				// Send and receive message loop
				while (true) {
					
					if (client.isConnectionDown()) {
						System.out.println("CLIENT MAIN");
						break;
					}
					
					// 2) Check the server message
					Message response = client.readMessage();
					if (response != null) {
						
						// 3) See if server wanted to disconnect
						if (response.getType() == MessageType.DISCONNECT) {
							System.out.println("Server disconnected.");
							break;
						}
						
						System.out.println("Message from server: " + response.getData());
						turnToTalk = true;
					}
					
					if (turnToTalk) {
					
						// 4) Send a message to the server
						System.out.print("\nEnter message to send to the server: ");
						String messageString = userInput.nextLine();
						
						// 5) Check if you want to disconnect
						if (messageString.equals("exit")) {
							client.sendMessage(MessageType.DISCONNECT, null);
							break;
						} 
						
						else {
							client.sendMessage(MessageType.CHAT, messageString);
						}
						turnToTalk = false;
					}
				}		
				userInput.close();
				client.closeConnection();
				System.out.println("CLIENT DONE?");
			} 
			
			catch (ConnectException e) {
				System.out.println("No server was found");
			}
			
			// Catch-all safety net for connection or stream issues like: 
			// server not running yet, connection drops, port is busy
			catch (IOException e) {
				e.printStackTrace();
			} 
			
			// if a received serialized object type of a class that is not found
			catch (ClassNotFoundException e) {
				e.printStackTrace();
			}
		} 
		
		else {
			System.out.println("Expected command line argument 0 for server or "
					+ "1 for client. Got: " + args[0]);
		}
		
		System.out.println(" DONE?");
	}

}
