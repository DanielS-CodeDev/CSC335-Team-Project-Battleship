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
		if (args.length == 0){
			System.out.println("Expected command line argument 0 for server or "
					+ "1 for client.");
		} else if (args[0].strip().equals("0")) {
			// Server mode
			Server server = new Server(4000);
			try {
				server.start();
			} catch (IOException e) {
				e.printStackTrace();
			} catch (ClassNotFoundException e) {
				e.printStackTrace();
			}
			
		} else if (args[0].strip().equals("1")) {
			// Client mode
			Client client = new Client(4000);
			try {
				client.start();
			} catch (IOException e) {
				e.printStackTrace();
			} catch (ClassNotFoundException e) {
				e.printStackTrace();
			}
		} else {
			System.out.println("Expected command line argument 0 for server or "
					+ "1 for client. Got: " + args[0]);
		}
	}
}
