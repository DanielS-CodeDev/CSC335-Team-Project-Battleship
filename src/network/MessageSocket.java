package network;

import java.io.IOException;

import network.Message.MessageType;

/**
 * Represents a socket for sending messages.
 * 
 * @author Kevin Arguelles
 */
public interface MessageSocket {
	public void closeConnection() throws IOException;
	public void sendMessage(MessageType type, int x, int y);
	public void sendMessage(MessageType type);
	public Message readMessage();
}
