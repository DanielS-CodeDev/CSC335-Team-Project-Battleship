package network;

import java.io.IOException;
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
		
		else if (args[0].strip().equals("0")) {
			// Server mode
			Server server = new Server(4000);
			
			// forces the server to go first since they are the first player
			
			try {
				
				// 1) First connect to the client with (blocking)     --- might have to put this on its own thread idk
				server.connectToClient();
				
				// (This is for testing purposes)
				Scanner userInput = new Scanner(System.in);
				boolean turnToTalk = true;
				
				while (true) {
					
					if (turnToTalk) {
						
						// Send message from server to the client
						System.out.print("\nEnter message to send to the client: ");
						String messageString = userInput.nextLine();
						
						if (messageString.equals("exit")) {
							server.sendMessage(MessageType.DISCONNECT, null);
							break;
						}
						else {
							server.sendMessage(MessageType.CHAT, messageString);
						}
						turnToTalk = false;
					}
					

						
					// Client response
					Message response = server.readMessage();
					
					if (server.readMessage() != null) {
						System.out.println("Message from client: " + response.getData());
						
						if (response.getType() == MessageType.DISCONNECT) {
							System.out.println("Client disconnected.");
							break;
						}
						
						turnToTalk = true;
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
			// Client mode
			Client client = new Client(4000);
			try {
				
				// First connect to the server (could block)
				client.connectToServer("localhost");
				
				Scanner userInput = new Scanner(System.in);
				
				// Send and receive message loop
				while (true) {
					
					// Server response
					System.out.println("Waiting for server to respond.");
					Message response = client.readMessage();
					
					
					if (response.getType() == MessageType.DISCONNECT) {
						System.out.println("Server disconnected.");
						break;
					}
					
					System.out.println("Message from server: " + response.getData());
					
					
					// Send a message as the client
					System.out.print("\nEnter message to send to the server: ");
					String messageString = userInput.nextLine();
					
					if (messageString.equals("exit")) {
						client.sendMessage(MessageType.DISCONNECT, null);
						break;
					} 
					
					else {
						client.sendMessage(MessageType.CHAT, messageString);
					}
					
				}		
				userInput.close();
				client.closeConnection();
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
	}

}
