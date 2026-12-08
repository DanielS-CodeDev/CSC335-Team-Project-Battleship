package network;
import java.io.Serializable;

import model.OrientationEnum;
import model.ShipEnum;

/**
 * A Serializable message that is sent between server and client that has a
 * type and x/y coordinates.
 * 
 * @author Daniel Shapiro
 * @author Kevin Arguelles
 * @version 3.0
 */
public class Message implements Serializable {
	
	/**
	 * A unique version stamp for a class that is Serializable.
	 */
	private static final long serialVersionUID = 1L;
	
	/**
	 * Type of message.
	 */
	private final MessageType type;
	
	/**
	 * The x coordinate.
	 */
	private final int x;
	
	/**
	 * The y coordinate.
	 */
	private final int y;
	
	/**
	 * Represents the type of message sent.
	 * 
	 * @author Daniel Shapiro
	 * @author Kevin Arguelles
	 */
	public enum MessageType {
		FIRE,		// Assumes x/y coord are set within a valid range
		HIT,
		MISS,
		
		// All below ignore x/y values

		READY,      // Indicates the other player is ready
		SUNK,		// both a HIT and the ship sunk
		DONE,		//  both HIT, SUNK and game over
		REMATCH,
		DISCONNECT, // a server/ client disconnected, a player sends this
		
		// NON-USER sent messages, only for the I/O threads
		
		_DROPOUT,	// Occurs when connection dropped (CTRL-C)
		_ENDSENDER,	// send to output thread to end the output thread
		_DROPPED_DISCONNECT
	}
	
	/**
	 * Constructs a message with a type and the x and y coordinates.
	 * 
	 * @author Kevin Arguelles
	 * @author Daniel Shapiro
	 * @param A MessageType which is the type of message.
	 * @param x an integer for the x coordinate
	 * @param y an integer for the y coordinate
	 */
	public Message(MessageType type, int x, int y) {
		this.type = type;
		this.x = x;
		this.y = y;
	}
	
	
	/**
	 * Retrieves the type of message.
	 * 
	 * @author Kevin Arguelles
	 * @return A MessageType which is the type of message.
	 */
	public MessageType getType() {
		return type;
	}
	
	/**
	 * Retrieves the x and y coordinates.
	 * 
	 * @author Daniel Shapiro
	 * @return An integer array of length 2. Index 0 is the x coordinate and
	 * index 1 is the y coordinate.
	 */
	public int[] getCoordinate() {
		int[] coordinate = {this.x, this.y};
		return coordinate;
	}
}