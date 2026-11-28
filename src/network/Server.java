package network;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;

import network.Message.MessageType;

public class Server {
	
	/**
	 * The port number.
	 */
	private int portNum;
	
	/**
	 * The server socket to listen for and accept incoming connection
	 */
	private ServerSocket serverSocketObj;
	
	/**
	 * The socket for the actual connection with the client
	 */
	private Socket connectionSocket;
	
	/**
	 * The object input stream
	 */
	private ObjectInputStream objInputStream;
	
	/**
	 * The object output stream
	 */
	private ObjectOutputStream objOutputStream;
	
	private Connection connectionObj;
	
	/**
	 * Instantiates a new server that uses the specified port.
	 * 
	 * @author Kevin Arguelles
	 * @param port the port the server uses
	 */
	public Server(int port) {
		this.portNum = port;
		
	}
	
	/**
	 * Waits for the client to request a connection to the server and then
	 * accepts their connection.
	 * 
	 * @author Kevin Arguelles
	 * @throws IOException occurs if the client is unable to connect to the
	 * server or any other undefined IO errors occur
	 */
	public void connectToClient() throws IOException {
		this.serverSocketObj = new ServerSocket(this.portNum);
		System.out.println("Waiting for client to connect...");
	
		this.connectionSocket = this.serverSocketObj.accept();
		
		// Create the input and output streams for the msg objects
		this.objOutputStream = new ObjectOutputStream(
									this.connectionSocket.getOutputStream());
		this.objInputStream = new ObjectInputStream(
									 this.connectionSocket.getInputStream());
		
		this.connectionObj = new Connection(objInputStream, objOutputStream);
	}
	
	public void closeConnection() throws IOException {
		
		this.connectionObj.turnThreadsOff();
		
		// Loop until the atomic boolean is set to true
		while (!this.connectionObj.getIsThreadsDone()) {}
		
		this.connectionSocket.close();

	}
	
	public boolean isConnectionDown() {
		return this.connectionObj.getIsThreadsDone();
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
	public void sendMessage(MessageType type, String data) throws IOException {
		
		connectionObj.sendMessage(new Message(type, data));
		//this.objOutputStream.writeObject(new Message(type, data));
		//this.objOutputStream.flush(); // Send out the object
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
	public Message readMessage() throws ClassNotFoundException, IOException {
		
		return connectionObj.readMessage();
		//return (Message) this.objInputStream.readObject();
	}

}
