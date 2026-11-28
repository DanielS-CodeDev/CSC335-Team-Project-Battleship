package network;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ConnectException;
import java.net.Socket;

import network.Message.MessageType;

public class Client {
	
	/**
	 * The Port number
	 * 
	 */
	private int portNum;
	
	/**
	 * 
	 */
	private Socket connectionSocket;
	
	/**
	 * The object input stream for message objects
	 */
	private ObjectInputStream objInputStream;
	
	/**
	 * The object output stream for message objects
	 */
	private ObjectOutputStream objOutputStream;
	
	private Connection connectionObj;
	
	/**
	 * Instantiates a new client to communicate through a specified server port.
	 * 
	 * @author Kevin Arguelles
	 * @param portNum An integer the port number the server uses
	 */
	public Client(int port) {
		this.portNum = port;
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
	 */
	public void connectToServer(String address)
			throws IOException, ConnectException {
		this.connectionSocket = new Socket(address, this.portNum);
		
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
	 * Sends a Message to the server with the MessageType type and a string
	 * of data.
	 * 
	 * @author Kevin Arguelles
	 * @param type the type of message sent to the server
	 * @param data any data associated with the message (may be null)
	 * @throws IOException if an I/O error occurs when sending the message to
	 * the server
	 */
	public void sendMessage(MessageType type, String data) throws IOException {
		connectionObj.sendMessage(new Message(type, data));
		
		//this.objOutputStream.writeObject(new Message(type, data));
		//this.objOutputStream.flush(); // Send out the object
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
	public Message readMessage() throws ClassNotFoundException, IOException {
		
		return connectionObj.readMessage();
		//return (Message) this.objInputStream.readObject();
	}

}
