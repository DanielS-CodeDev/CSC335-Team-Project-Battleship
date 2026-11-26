package network;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;

import network.Message.MessageType;

/**
 * Represents a client using java.net.Socket. When start is called, the client
 * will have to enter the address to the server and the correct password. If 
 * the client successfully connects to the server and enters the correct
 * password, it will enter a message loop with the server until either side
 * disconnects.
 * 
 * @author Kevin Arguelles
 */
public class ClientBeta {
	private int port;
	private Socket server;
	private ObjectOutputStream output;
	private ObjectInputStream input;
	
	/**
	 * Instantiates a new client to communicate through a specified server port.
	 * 
	 * @author Kevin Arguelles
	 * @param port the port the server uses
	 */
	public ClientBeta(int port) {
		this.port = port;
	}
	
	/**
	 * Attempts to connect to a server by prompting the client with an IP and
	 * then a password to authenticate the connection. Once valid details are
	 * provided, it will enter a message loop with the server until  either side
	 * disconnects.
	 * 
	 * @author Kevin Arguelles
	 * @throws IOException occurs if the client is unable to connect to the
	 * server or any other undefined IO issues occur
	 * @throws ClassNotFoundException if a received serialized object references
	 * a class that is not found
	 */
	public void start() throws IOException, ClassNotFoundException {
		// Get server address
		Scanner userInput = new Scanner(System.in);
		System.out.print("Enter server address: ");
		String serverAddress = userInput.nextLine().strip();
		
		// Connect to the server and authenticate connection
		connectToServer(serverAddress);
		
		System.out.println("Send the message (exit) to close the program.\n");
		
		boolean clientQuit = !authenticate(userInput);
		if (clientQuit) {
			userInput.close();
			server.close();
			return;
		}
		
		// Read the initial greeting from the server
		Message response = readMessage(); 
		System.out.println(response.getData());
		
		// Send and receive message loop
		while (true) {
			// Send a message as the client
			System.out.print("\nEnter message to send to the server: ");
			String messageString = userInput.nextLine();
			if (messageString.equals("exit")) {
				sendMessage(MessageType.DISCONNECT, null);
				break;
			} else {
				sendMessage(MessageType.CHAT, messageString);
			}
			
			// Server response
			System.out.println("Waiting for server to respond.");
			response = readMessage();
			if (response.getType() == MessageType.DISCONNECT) {
				System.out.println("Server disconnected.");
				break;
			}
			
			System.out.println("Message from server: " + response.getData());
		}		
		userInput.close();
		server.close();
	}
	
	/**
	 * Attempts to connect to the server using the provided address string and
	 * from the port field. If the client successfully connects to the server
	 * userInput is read for a password to send to the server and returns true
	 * if the password is correct.
	 * 
	 * @author Kevin Arguelles
	 * @param address the expected IP address of the server
	 * @throws IOException occurs if the client is unable to connect to the
	 * server or any other undefined IO issues occur
	 * @throws ClassNotFoundException if a received serialized object references
	 * a class that is not found
	 */
	private void connectToServer(String address)
			throws IOException, ClassNotFoundException {
		server = new Socket(address, port);
		
		output = new ObjectOutputStream(server.getOutputStream());
		input = new ObjectInputStream(server.getInputStream());
	}
	
	/**
	 * Prompts the client to enter a password to authenticate their connection
	 * with the server. The prompt will loop until the password is correct
	 * or the client decides to close the connection.
	 * 
	 * @author Kevin Arguelles
	 * @param userInput a scanner that reads System.in
	 * @return true if the client was properly authenticated and false if the
	 * client exits early.
	 * @throws IOException if undefined IO errors occur
	 * @throws ClassNotFoundException if a received serialized object references
	 * a class that is not found
	 */
	private boolean authenticate(Scanner userInput)
			throws IOException, ClassNotFoundException {
		boolean incorrectPassword;
		do {
			System.out.print("Enter password: ");
			String passwordString = userInput.nextLine();
					
			if (passwordString.equals("exit")) {
				sendMessage(MessageType.DISCONNECT, null);
				return false;
			}
					
			sendMessage(MessageType.PASSWORD, passwordString);
					
			Message connectionStatus = readMessage();
			incorrectPassword = 
					connectionStatus.getType() == MessageType.INVALID_PASSWORD;
					
			if (incorrectPassword)
				System.out.println("Invalid password. Please try again.");
					
		} while (incorrectPassword);
		return true;
	}
	
	/**
	 * Sends a Message to the server with the MessageType type and a string
	 * of data.
	 * 
	 * @author Kevin Arguelles
	 * @param type the type of message sent to the server
	 * @param data any data associated with the message (may be null)
	 * @throws IOException if an I/O error occurs when sending the message to
	 * the server
	 */
	private void sendMessage(MessageType type, String data) throws IOException {
		output.writeObject(new Message(type, data));
		output.flush();
	}
	
	/**
	 * Reads a Message from the server. 
	 * 
	 * @author Kevin Arguelles
	 * @return a message from the server
	 * @throws IOException if an I/O error occurs when receiving a message from
	 * the server
	 * @throws ClassNotFoundException if a received serialized object references
	 * a class that is not found
	 * @throws ClassCastException if the received object cannot be casted to a
	 * Message
	 */
	private Message readMessage() throws ClassNotFoundException, IOException {
		return (Message) input.readObject();
	}
}
