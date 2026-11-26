package network;

import java.io.IOException;

/**
 * Used as a basic network connection experiment between two instances /
 * machines.
 * 
 * @author Kevin Arguelles
 */
public class NetworkTestBasic {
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
			ServerBeta server = new ServerBeta(4000);
			
			try {
				server.start();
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
			ClientBeta client = new ClientBeta(4000);
			try {
				client.start();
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
