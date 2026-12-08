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
 * @version 3.0
 */
public class Server implements MessageSocket {
	/**
	 * Necessary to determine how to handle close connection.
	 */
	private boolean madeConnection;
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
		madeConnection = false;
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
		try {
			this.connectionSocket = this.serverSocketObj.accept();
		}
		catch (java.net.SocketException e) {
			System.out.println("Socket Exception in Server");
			//return;
		}
		
		// Create the input and output streams for the msg objects
		this.objOutputStream = new ObjectOutputStream(
									this.connectionSocket.getOutputStream());
		this.objInputStream = new ObjectInputStream(
									 this.connectionSocket.getInputStream());
		
		// Create the connection object for I/O
		this.connectionObj = new Connection(objInputStream, objOutputStream);
		
		madeConnection = true;
		this.serverSocketObj.close(); // close server socket to stop listening
	}
	
	/**
	 * Closes the socket.
	 * 
	 * <p>First it shuts down the output stream, then sends a _ENDSENDER message
	 * to the output thread to end the thread. Lastly, the socket and
	 * server socket is closed.
	 * 
	 * @author Daniel Shapiro
	 * @throws IOException When an error occurred while closing the socket
	 */
	public void closeConnection() throws IOException {
		if (madeConnection) {
			// send a local message to end output thread
			this.sendMessage(MessageType._ENDSENDER, -1, -1);
					
			this.connectionSocket.shutdownOutput(); // shutdown output stream
		}
		if (this.connectionSocket != null)
			this.connectionSocket.close(); // close the socket
		if (this.serverSocketObj != null)
			this.serverSocketObj.close(); // close the server socket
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
	 * Sends a Message object to the server.
	 * 
	 * <p>Calls the send message method from the connection object.</p>
	 * 
	 * @author Kevin Arguelles
	 * @param type a MessageType, for the type of message
	 */
	public void sendMessage(MessageType type) {
		this.connectionObj.sendMessage(new Message(type, -1, -1));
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