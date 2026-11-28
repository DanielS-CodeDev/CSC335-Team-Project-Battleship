package network;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import network.Message.MessageType;

/**
 * Server (first player) that has methods to connect to the client, close
 * connection, read and send messages.
 * 
 * @author Kevin Arguelles
 * @author Daniel Shapiro
 * @version 2.0
 */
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
	 * Instantiates a new server that uses the specified port.
	 * 
	 * @author Kevin Arguelles
	 * @param port An integer number that is the port the server uses.
	 */
	public Server(int port) {
		this.portNum = port;
	}
	
	/**
	 * Set's up the connection between the server and client.
	 * 
	 * <p>Creates a server socket that waits for a client to request a
	 * connection to the server and then accepts their connection along with
	 * creating the I/O streams and the Connection object.</p>
	 * 
	 * @author Kevin Arguelles
	 * @author Daniel Shapiro
	 * @throws IOException occurs if the client is unable to connect to the
	 * server or any other undefined IO errors occur
	 */
	public void connectToClient() throws IOException {
		
		// Create the server socket
		this.serverSocketObj = new ServerSocket(this.portNum);
		
		// Accept a possible connection with a client
		this.connectionSocket = this.serverSocketObj.accept();
		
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
	 * Once the threads are finished then both sockets are closed.
	 * 
	 * @author Daniel Shapiro
	 * @throws IOException When an error occurred while closing the socket
	 */
	public void closeConnection() throws IOException {
		
		// Turn off the infinite loops for the threads
		//this.connectionObj.turnThreadsOff();
		
		
		
		// Loop until the atomic boolean is set to true
		//while (!this.connectionObj.getIsThreadsDone()) {}
		
		this.connectionSocket.shutdownOutput(); // close the socket
		System.out.println("After shut down");
		
		sendMessage(MessageType._ENDSENDER, -1, -1);

		this.serverSocketObj.close(); // close the server socket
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