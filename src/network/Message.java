package network;

import java.io.Serializable;

/**
 * Represents a standardized message that can be sent between a server and a
 * client.
 * 
 * @author Kevin Arguelles
 */
public class Message implements Serializable {
	private static final long serialVersionUID = 1L;
	private final MessageType type;
	private final String data;
	
	/**
	 * Represents the type of message sent.
	 * 
	 * @author Kevin Arguelles
	 */
	public enum MessageType {
		PASSWORD,
		VALID_PASSWORD,   // data should be null
		INVALID_PASSWORD, // data should be null
		CHAT,
		DISCONNECT        // data should be null
	}
	
	/**
	 * Constructs a message with a type and a string data associated with it.
	 * 
	 * @author Kevin Arguelles
	 * @param type the type of message sent
	 * @param data any data associated with the message (may be null)
	 */
	public Message(MessageType type, String data) {
		this.type = type;
		this.data = data;
	}
	
	/**
	 * Returns the type of message
	 * 
	 * @author Kevin Arguelles
	 * @return the message type
	 */
	public MessageType getType() {
		return type;
	}
	
	/**
	 * Returns the data associated with the Message
	 * 
	 * @author Kevin Arguelles
	 * @return the message data or null
	 */
	public String getData() {
		return data;
	}
}
