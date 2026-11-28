package network;
import java.io.IOException;
import java.net.BindException;
import java.net.ConnectException;
import java.util.NoSuchElementException;
import java.util.Scanner;
import network.Message.MessageType;

/**
 * Basic network test between a client and a server utilizing threads for I/O.
 * 
 * <p>This class is an adaptation of Kevin Arguelles NetworkTestBasic.java code.
 * This class is used as a example/ testing of the networking and threading
 * between the client and server. Within this class there is documentation on
 * what to implement into a view class and what not.
 * 
 * The testing for input just passes coordinates around. This test program
 * assumes that the coordinates that the form "# #" with a single space in the
 * middle of the two integers. You can write "exit" to disconnect which the
 * program sets the write type for the message and the coordinate is
 * (-1, -1).</p>
 *
 * @author Daniel Shapiro
 * @author Kevin Arguelles
 * @version 2.0
 */
public class NetworkTest {
	
	/**
	 * Runs a example of the network connection between the server and a client.
	 * 
	 * <p>It is expected there is only one host and one client. Within the
	 * documentation/ comments there are instructions on the order of what to
	 * implement and why.</p>
	 * 
	 * @author Daniel Shapiro
	 * @author Kevin Arguelles
	 * @param args expects the 1st argument to be an integer:
	 * 	0 = host,
	 *  1 = client
	 */
	public static void main(String args[]) {
		
		// (Testing only) -- Check cmd args count
		if (args.length == 0) {
			System.out.println("Expected command line argument 0 for server or "
					+ "1 for client.");
		} 
		
		// -- Server section -- 
		else if (args[0].strip().equals("0")) {
			try {
				// 1) Create the server
				Server server = createServer();
					
				// get user input from stdin (for testing)
				Scanner userInput = new Scanner(System.in);
				boolean turnToTalk = true; // switch talking on and off
				
				// 2) Infinite loop for server I/O
				serverLoop(server, turnToTalk, userInput);
				
				userInput.close(); // Close keyboard input
				
				// 3) Close the connection once out of the loop and do try/ catch
			
				server.closeConnection();
			} 
			
			// When an error occurred while closing the socket
			catch (IOException e) {
				e.printStackTrace();
			} 
			
			// When the connection (CTRL-C) scanner can't read anymore
			catch (NoSuchElementException e) {
				return;
			}
		}
		 
		// -- Client Section --
		else if (args[0].strip().equals("1")) {
			
			// 1) Create the client object
			Client client = new Client(4000);
			
			// get user input from stdin (for testing)
			Scanner userInput = new Scanner(System.in);
			boolean turnToTalk = false; // switch talking on and off
			
			try {
				
				// 2) Connect to the server
				client.connectToServer("localhost");
				
				// 3) Send and receive message loop
				clientLoop(client, turnToTalk, userInput);
				
				userInput.close();
				
				// 4) Close the socket once loop is done
				client.closeConnection();
			} 
			
			// 5) Exception occurs when the server was not found
			catch (ConnectException e) {
				System.out.println("No server was found");
			}
			
			// 6) Catch-all safety net for connection or stream issues like: 
			// server not running yet, connection drops, port is busy
			catch (IOException e) {
				e.printStackTrace();
			} 
			
			// When the connection (CTRL-C) scanner can't read anymore
			catch (NoSuchElementException e) {
				return;
			}
		} 
		
		// (Testing only) -- When cmd arguments are not correct
		else {
			System.out.println("Expected command line argument 0 for server or "
					+ "1 for client. Got: " + args[0]);
		}
	}
	
	/**
	 * Creates the server and connects to the client.
	 * 
	 * <p>Steps to implement:
	 * 1) Create the Server class, prompt what IP address you want.
	 * 2) Try/ catch with the connectToClient to connect to the client.
	 * 3) Catch BindException, this occurs when the address is already in use
	 * 4) Then Catch IO Exception, this is a blanket catch for connection
	 * issues.</p>
	 * 
	 * @author Daniel Shapiro
	 * @return A Server object that is connected to a client.
	 */
	public static Server createServer() {
		// 1) Create the Server
		Server server = new Server(4000);
		
		try {
			
			// 2) Connect to the client (blocking)
			System.out.println("Waiting for client to connect...");
			server.connectToClient();
		}
			
		// 3) Catch this exception, address is already in use
		catch (BindException e) {
			System.out.println("Address is already in use.");
			System.exit(1);
		}
			
		// 4) Catch-all safety net for connection or stream issues like: 
		// server not running yet, connection drops, port is busy
		catch (IOException e) {
			e.printStackTrace();
		} 
		return server;
	}
	
	/**
	 * I/O loop for the server.
	 * 
	 * <p>First implement the {@link #createServer()} method.
	 * Steps to implement:
	 * 1) Always check before you do anything if the connection is down
	 * (Here its basic/ not perfect in the example). This ensures that the
	 * connection did not drop before you do something.
	 * 2) The server always goes first so they talk first
	 * 3) After a message is sent check to see if it was a disconnect if so
	 * stop your loop.
	 * 4) Read client message
	 * 5) Check if message is null. If so then there was no message, if its an
	 * object then the server got a message.
	 * 6) Check to see if the client wants to disconnect. If so then break out
	 * of the loop.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param server A Server object that represents the server
	 * @param turnToTalk A boolean flag, true that its the servers turn to talk,
	 * false that it is not (used for testing only)
	 * @param userInput A Scanner object used to read the next line of input
	 * (used for testing only).
	 */
	public static void serverLoop(Server server, boolean turnToTalk, 
														Scanner userInput) {
		// Send and receive message loop 
		while (true) {
			
			// 1) Before you do anything always check this.
			if (server.isConnectionDown()) {
				System.out.println(
							"SERVER (MAIN CODE) -- CONNECTION DOWN");
				break;
			}
			
			// 2) Send a message to client
			if (turnToTalk) {
				System.out.print("\nEnter message to send to the client: ");
				String messageString = userInput.nextLine();
				
				// 3) need to see if the server disconnected
				if (messageString.equals("exit")) {
					server.sendMessage(MessageType.DISCONNECT, -1, -1);
					System.out.println("I wanted to exit here");
					break;
				}
				
				else {
					String[] strCoord = messageString.strip().split(" ");
					int x = Integer.valueOf(strCoord[0]);
					int y = Integer.valueOf(strCoord[1]);
					
					server.sendMessage(MessageType.FIRE, x, y);
				}
				turnToTalk = false; // turns off turn to talk for testing
			}
				
			// 4) Read Client response 
			Message response = server.readMessage();
			
			// 5) Check if they sent a response or not
			if (response != null) {
				
				// 6) Check to see if they wanted to disconnect 
				if (response.getType() == MessageType.DISCONNECT) {
					System.out.println("Client disconnected.");
					break;
				}
				
				else if (response.getType() == MessageType._DROPOUT) {
					System.out.println("Client dropped out.");
					break;
				}
				
				// Read the response from the client (testing only)
				int[] responseCoord = response.getCoordinate();
				System.out.println("Message from client: (" + 
						responseCoord[0] + ", " + responseCoord[1] + ")");
				
				turnToTalk = true; // turn server talk back on for testing
			}
			
			// Can comment or uncomment to see threads not blocking
			//else {
			//	System.out.println("SEVER NOT BLOCKED");
			//}
		}
	}
	
	/**
	 * I/O loop for the server.
	 * 
	 * <p>Steps to implement:
	 * 1) Always check before you do anything if the connection is down
	 * (Here its basic/ not perfect in the example). This ensures that the
	 * connection did not drop before you do something.
	 * 2) Check if message is null. If so then there was no message, if its an
	 * object then the server got a message. Server always goes first so the
	 * client needs to always read first.
	 * 3) Check to see if the server wants to disconnect. If so then break out
	 * of the loop.
	 * 4) Send a message to the server
	 * 5) After a message is sent check to see if it was a disconnect if so
	 * stop your loop.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param client A Client object that represents the client
	 * @param turnToTalk A boolean flag, true that its the servers turn to talk,
	 * false that it is not (used for testing only)
	 * @param userInput A Scanner object used to read the next line of input
	 * (used for testing only).
	 */
	public static void clientLoop(Client client, boolean turnToTalk, 
															Scanner userInput) {
		// receive and send message loop
		while (true) {
			
			// 1) Before you do anything always check this.
			if (client.isConnectionDown()) {
				System.out.println("CLIENT (MAIN CODE) -- CONNECTION DOWN");
				break;
			}
			
			// 2) Check if the server sent a message
			Message response = client.readMessage();
			if (response != null) {
				
				// 3) See if server wanted to disconnect
				if (response.getType() == MessageType.DISCONNECT) {
					System.out.println("Server disconnected.");
					
					break;
				}
				
				else if (response.getType() == MessageType._DROPOUT) {
					System.out.println("Server dropped out.");
					break;
				}
				
				// Read the response from the server (testing only)
				int[] responseCoord = response.getCoordinate();
				System.out.println("Message from server: (" + 
						responseCoord[0] + ", " + responseCoord[1] + ")");
				turnToTalk = true;
			}
			
			if (turnToTalk) {
			
				// 4) Send a message to the server
				System.out.print("\nEnter message to send to the server: ");
				String messageString = userInput.nextLine();
				
				// 5) Check if you want to disconnect
				if (messageString.equals("exit")) {
					client.sendMessage(MessageType.DISCONNECT, -1, -1);
					break;
				} 
				
				else {
					String[] strCoord = messageString.strip().split(" ");
					int x = Integer.valueOf(strCoord[0]);
					int y = Integer.valueOf(strCoord[1]);
					
					client.sendMessage(MessageType.FIRE, x, y);
				}
				turnToTalk = false;
			}
			// Can comment or uncomment to see threads not blocking
			//else {
			//	System.out.println("CLIENT NOT BLOCKED");
			//}
		}
	}
}