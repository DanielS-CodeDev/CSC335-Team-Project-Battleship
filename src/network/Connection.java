package network;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import network.Message.MessageType;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.SocketException;

/**
 * Used for both the client and server classes used to coordinate input and
 * output between them using threading.
 * 
 * @author Daniel Shapiro
 * @version 2.0
 */
public class Connection {
	
	/**
	 * Queue used to store the incoming Message objects too that can be polled
	 * from one at a time.
	 */
	private BlockingQueue<Message> inputQueue;
	
	/**
	 * Queue used to store the out going Message object too before being sent
	 * out one at a time.
	 */
	private BlockingQueue<Message> outputQueue;
	
	/**
	 * Refers to the output thread.
	 */
	private Thread outputThread;
	
	
	/**
	 * Constructor of the Connection class that defines field for the class and
	 * creates and starts the input and output threads.
	 * 
	 * @author Daniel Shapiro
	 * @param objInputStream a ObjectInputStream that the input thread read's
	 * objects from.
	 * @param objOutputStream a ObjectOutputStream that the messages from a
	 * blocking queue is written too within the output thread.
	 */ 
	public Connection(ObjectInputStream objInputStream, 
										ObjectOutputStream objOutputStream) {
		
		// make the size generous as to not drop any messages
		this.inputQueue = new ArrayBlockingQueue<>(10);
		this.outputQueue = new ArrayBlockingQueue<>(10);
		
		// Create the output thread (sending to other player)
		 this.outputThread = new Thread(() -> {
			this.outputThreadRun(objOutputStream);
		});
		outputThread.start();
		
		// Create the input thread (receiving from other player)
		Thread inputThread = new Thread(() -> {
			inputThreadRun(objInputStream);
		});
		inputThread.start();
	}
	
	/**
	 * The helper method that will be put into the lambda for the output thread.
	 * 
	 * <p>This is the run() for the thread. Loops infinitely until a break. This
	 * thread blocks on the .take() method for the blocking queue. Once a object
	 * is in the queue it is then taken and written to the output stream. The
	 * stream is flushed so the message does not stay in the buffer before being
	 * sent out. If the message in the queue was an _ENDSENDER that means the
	 * main thread sent a message on the local side that the connection is
	 * going down so the thread must break. If the thread breaks after a
	 * socket exception that means something was sent to the queue after
	 * connection went down so it could not write anymore so it breaks.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param objOutputStream is a ObjectOutputStream that the messages from the
	 * blocking queue is written too.
	 */
	private void outputThreadRun(ObjectOutputStream objOutputStream) {
		
		while (true) {
			
			try {
				// Will block on .take() waiting for a message
				Message msg = this.outputQueue.take();

				// Check to see if main thread says we are shutting down
				if (msg.getType() == MessageType._ENDSENDER) {
					break;
				}
				
				// Write the message to the stream and flush it
				objOutputStream.writeObject(msg);
				objOutputStream.flush();
			} 
			
			// When a socket disconnects which kills the stream
			catch (SocketException e) {
				this.inputQueue.offer(new Message(MessageType._DROPOUT, -1, -1));
				// In test example got blocked on input, the input when through
				// after connection dropped with a CTRL-C so the .writeObject
				// failed and caused the exception
				break;
			}
			
			// Interrupt: when an interrupt is sent, telling thread to 
			// stop waiting for .take()
			// IOException: When socket/stream I/O failure, disconnected or 
			// closing when blocked on write
			catch (InterruptedException | IOException e) {
				e.printStackTrace(); // Do not expect to get these exceptions
				break;
			}
		}	
	}
	
	/**
	 * The helper method that will be put into the lambda for the input thread.
	 * 
	 * <p>This is the run() for the thread. Loops infinitely until a break. This
	 * thread blocks on the .readObject() method for input stream. Once an
	 * object can be read in then it puts the object message into the input
	 * queue. If the input stream occurred an EOF from the other side by
	 * shutting down its output thread then break since it means we are
	 * disconnecting. If a SocketException occurs that means the other side
	 * dropped out so locally a _DROPOUT message is sent up to main through the
	 * input queue notifying the main thread that the other side dropped
	 * out.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param objInputStream is a ObjectInputStream that read's objects from.
	 */
	private void inputThreadRun(ObjectInputStream objInputStream) {
		while (true) {
			
			try {
				// Will block on .readObject() waiting for a message
				Message msg = (Message) objInputStream.readObject();
				System.out.println("INPUT THREAD got: " + msg.getType());

				// Put message into the input blocking queue
				this.inputQueue.offer(msg);
			} 
			
			// ClassNotFound: Rebuild of object from bytes cannot find .class 
			// for the name given
			// ClassCast: Occurs when cast to message object from readObject is
			// incorrect
			catch (ClassNotFoundException | ClassCastException e) {
				e.printStackTrace(); // don't expect this exception here
				break;
			}
			
			// When sender shuts down the output stream with EOF
			catch (EOFException e) {
				// The previous message was a DISCONNECT so we are fine
				// Output stream only shuts down when main thread 
				// reads DISCONNECT
				this.inputQueue.offer(new Message(MessageType._DROPOUT, -1,-1));
				break;
			}

			// When other side CTRL-C'd so socket disconnected
			catch (SocketException e) {
				// Send a local message to the input queue so main knows that
				// the other side dropped out
				this.inputQueue.offer(new Message(MessageType._DROPOUT, -1,-1));
				break;
			}
			
			// When socket/stream I/O failure, disconnected or closing when
			// blocked on read
			catch (IOException e) {
				e.printStackTrace(); // don't expect this exception here
				break;	
			}
		}
	}
	
	/**
	 * Drops the message object into the output queue.
	 * 
	 * <p>If the message type is DISCONNECT then it forces the main thread to
	 * wait at least a second so the output thread has time to flush the
	 * message.</p> 
	 * 
	 * @author Daniel Shapiro
	 * @param msg a Message object of the message that needs to be sent out.
	 */
	public void sendMessage(Message msg) {	
		this.outputQueue.offer(msg); // drop into queue
		
		// Check if the message that was dropped into the queue was DISCONNECT
		if (msg.getType() == MessageType.DISCONNECT) {
			
			// Before we dropped it into the queue and the main thread closed
			// the stream to fast before it could flush so .join forces main to
			// wait at least a second for output thread to flush the stream
			try {
				this.outputThread.join(1000);
			}
			
			catch (InterruptedException e) {
				e.printStackTrace(); // don't expect to get this exception
			} 
		}
	}
	
	/**
	 * Read's a message from the input queue.
	 * 
	 * @author Daniel Shapiro
	 * @return A Message object if there is an object in the input queue, else
	 * it returns null that there is no message object.
	 */
	public Message readMessage() {
		return this.inputQueue.poll();
	}
}