package network;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import network.Message.MessageType;

/**
 * Client (second player) that has methods to connect to the server, close
 * connection, read and send messages.
 * 
 * @author Kevin Arguelles
 * @author Daniel Shapiro
 * @version 2.0
 */
public class Client {
	
	/**
	 * The Port number
	 */
	private int portNum;
	
	/**
	 * The socket that is connected to the server.
	 */
	private Socket connectionSocket;
	
	/**
	 * Object that handles the I/O for the networking
	 */
	private Connection connectionObj;
	
	/**
	 * The object input stream for message objects
	 */
	private ObjectInputStream objInputStream;
	
	/**
	 * The object output stream for message objects
	 */
	private ObjectOutputStream objOutputStream;
	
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
	 * Set's up the connection between the client and server.
	 * 
	 * <p>Attempts to connect to the server using the provided address string
	 * and from the port field. The I/O streams are created and also the
	 * Connection object is created that coordinates the I/O.</p>
	 * 
	 * @author Kevin Arguelles
	 * @author Daniel Shapiro
	 * @param address a String of the expected IP address of the server
	 * @throws IOException occurs if the client is unable to connect to the
	 * server or any other undefined IO issues occur
	 */
	public void connectToServer(String address) throws IOException {
		
		// Create the socket for the client
		this.connectionSocket = new Socket(address, this.portNum);
		
		// Create the input and output streams for the msg objects
		this.objOutputStream = new ObjectOutputStream(
									this.connectionSocket.getOutputStream());
		this.objInputStream = new ObjectInputStream(
									 this.connectionSocket.getInputStream());
		
		// Create the connection object for I/O
		this.connectionObj = new Connection(objInputStream, objOutputStream);
	}
	
	/**
	 * Closes the socket.
	 * 
	 * <p>Turns off the infinite loops for the threads by calling the
	 * {@link Connection#turnThreadsOff()} method. Then loops till the threads
	 * are finished by calling {@link Connection#getIsThreadsDone()} method.
	 * Once the threads are finished then the socket is closed.
	 * 
	 * @author Daniel Shapiro
	 * @throws IOException When an error occurred while closing the socket
	 */
	public void closeConnection() throws IOException {
		
		// Turn off the infinite loops for the threads
		//this.connectionObj.turnThreadsOff();
		
		// Loop until the atomic boolean is set to true
		//while (!this.connectionObj.getIsThreadsDone()) {}
		
		//this.connectionSocket.close(); // close the socket
		
		this.connectionSocket.shutdownOutput(); // close the socket
		System.out.println("After shut down");
		
		sendMessage(MessageType._ENDSENDER, -1, -1);
		
		
		this.connectionSocket.close(); // close the socket
	}
	
	/**
	 * Used to check if the connection for I/O is down or not.
	 * 
	 * <p>If the threads are down then the connection between the client and
	 * server has to be down</p>
	 * 
	 * @author Daniel Shapiro
	 * @return A boolean true that the connection between server and client is
	 * down, false otherwise.
	 */ 
	public boolean isConnectionDown() {
		return this.connectionObj.getIsThreadsDone();
	}
	
	/**
	 * Sends a Message object to the server.
	 * 
	 * <p>Calls the send message method from the connection object.</p>
	 * 
	 * @author Kevin Arguelles
	 * @author Daniel Shapiro
	 * @param type a MessageType, for the type of message
	 * @param x an integer for the x coordinate
	 * @param y an integer for the y coordinate
	 */
	public void sendMessage(MessageType type, int x, int y) {
		this.connectionObj.sendMessage(new Message(type, x, y));
	}
	
	/**
	 * Reads a Message from the server. 
	 * 
	 * @author Kevin Arguelles
	 * @author Daniel Shapiro
	 * @return A Message object from the server or null when there is no message
	 * that was received.
	 */
	public Message readMessage() {
		return this.connectionObj.readMessage();
	}
}