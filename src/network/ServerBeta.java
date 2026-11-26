package network;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

import network.Message.MessageType;

/**
 * Represents a server using java.net.Socket. When start is called, the server
 * will wait for the client to connect and ask for the password that it expects
 * the client to send. If  the client successfully connects to the server and
 * enters the correct password, it will enter a message loop with the client
 * until either side disconnects.
 * 
 * @author Kevin Arguelles
 */
public class ServerBeta {
	private int port;
	private ServerSocket server;
	private Socket connection;
	private ObjectOutputStream output;
	private ObjectInputStream input;
	
	/**
	 * Instantiates a new server that uses the specified port.
	 * 
	 * @author Kevin Arguelles
	 * @param port the port the server uses
	 */
	public ServerBeta(int port) {
		this.port = port;
	}
	
	/**
	 * Attempts to connect to a client by prompting the client with an IP and
	 * then a password to authenticate the connection. Once valid details are
	 * provided, it will enter a message loop with the server until either side
	 * disconnects.
	 * 
	 * @author Kevin Arguelles
	 * @throws IOException occurs if the client is unable to connect to the
	 * server or any other undefined IO issues occur
	 * @throws ClassNotFoundException if a received serialized object references
	 * a class that is not found
	 */
	public void start() throws IOException, ClassNotFoundException {
		// Wait for client connection
		connectToClient();
		
		// Set server password
		Scanner userInput = new Scanner(System.in);
		System.out.print("Enter hosting password: ");
		String expectedPassword = userInput.nextLine();
		
		boolean failure = !authenticateClient(expectedPassword);
		if (failure) {
			userInput.close();
			connection.close();
			return;
		}
		
		// Send and receive message loop
		System.out.println("Send the message (exit) to close the program.");
		while (true) {
			// Client response
			System.out.println("Waiting for the client to respond.");
			Message response = readMessage();
			
			if (response.getType() == MessageType.DISCONNECT) {
				System.out.println("Client disconnected.");
				break;
			}
			
			System.out.println("Message from client: " + response.getData());
			
			// Send message from server
			System.out.print("\nEnter message to send to the client: ");
			String messageString = userInput.nextLine();
			if (messageString.equals("exit")) {
				sendMessage(MessageType.DISCONNECT, null);
				break;
			} else {
				sendMessage(MessageType.CHAT, messageString);
			}
		}
		userInput.close();
		connection.close();
	}
	
	/**
	 * Waits for the client to request a connection to the server and then
	 * accepts their connection.
	 * 
	 * @author Kevin Arguelles
	 * @throws IOException occurs if the client is unable to connect to the
	 * server or any other undefined IO errors occur
	 */
	private void connectToClient() throws IOException {
		server = new ServerSocket(port);
		System.out.println("Waiting for client to connect...");
		connection = server.accept();
		
		// Create the input and output streams
		output = new ObjectOutputStream(connection.getOutputStream());
		input = new ObjectInputStream(connection.getInputStream());
	}
	
	/**
	 * Waits for the client to provide the correct password for authentication
	 * and returns true if they provide the correct password. Returns false
	 * if the client disconnects during the process.
	 * 
	 * @author Kevin Arguelles
	 * @param password the password used for authentication
	 * @return true if the client provides the correct password
	 * @throws IOException if any undefined IO errors occur
	 * @throws ClassNotFoundException if a received serialized object references
	 * a class that is not found
	 */
	private boolean authenticateClient(String password)
			throws IOException, ClassNotFoundException {
		boolean incorrectPassword;
		do {
			Message clientMessage = (Message) input.readObject();
					
			if (clientMessage.getType() == MessageType.DISCONNECT) {
				System.out.println("Client disconnected.");
				return false;
			}
					
			String clientPassword = clientMessage.getData();
					
			incorrectPassword = !password.equals(clientPassword);
			if (incorrectPassword) {
				sendMessage(MessageType.INVALID_PASSWORD, null);
				System.out.println("Wrong password received: "
						+ clientPassword);
			}
		} while (incorrectPassword);
				
		sendMessage(MessageType.VALID_PASSWORD, null);
		System.out.println("Received the correct password.\n");
				
		sendMessage(MessageType.CHAT, "Hello from the server.");
		return true;
	}
	/**
	 * Sends a Message to the client with the MessageType type and a string
	 * of data.
	 * 
	 * @author Kevin Arguelles
	 * @param type the type of message sent to the client
	 * @param data any data associated with the message (may be null)
	 * @throws IOException if an I/O error occurs when sending the message to
	 * the client
	 */
	private void sendMessage(MessageType type, String data) throws IOException {
		output.writeObject(new Message(type, data));
		output.flush(); // Send out the object
	}
	
	/**
	 * Reads a Message from the client. 
	 * 
	 * @author Kevin Arguelles
	 * @return a message from the client
	 * @throws IOException if an I/O error occurs when receiving a message from
	 * the server
	 * @throws ClassNotFoundException if a received serialized object references
	 * a class that is not found
	 */
	private Message readMessage() throws ClassNotFoundException, IOException { // need to edit and add another throw
		return (Message) input.readObject();
	}
}
