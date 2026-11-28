package network;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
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
 * @version 1.0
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
	 * Flag: true that the thread loops are on infinitely, else the threads
	 * loops are turned off.
	 */
	private AtomicBoolean isThreadsOn = new AtomicBoolean(true);
	
	/**
	 * Flag: false that the threads have stopped, true that the threads have
	 * stopped.
	 * 
	 * <p>Only one thread can read or write to it at a time.</p>
	 */
	private AtomicBoolean isOutputThreadDone = new AtomicBoolean(false);
	
	/**
	 * Flag: false that the threads have stopped, true that the threads have
	 * stopped.
	 * 
	 * <p>Only one thread can read or write to it at a time.</p>
	 */
	private AtomicBoolean isInputThreadDone = new AtomicBoolean(false);
	
	
	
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
		
		this.inputQueue = new ArrayBlockingQueue<>(5); // (5) size of the queue
		this.outputQueue = new ArrayBlockingQueue<>(5); // (5) size of the queue
		
		// Create the output thread (sending to other player)
		 this.outputThread = new Thread(() -> {
			this.outputThreadRun(objOutputStream);
		});
		outputThread.start();
		
		// Create the input thread (receiving from other player)
		Thread inputThread = new Thread(() -> {
			inputThreadRun(objInputStream, outputThread);
		});
		inputThread.start();
	}
	
	/**
	 * The helper method that will be put into the lambda for the output thread.
	 * 
	 * <p>This is the run() for the thread. It loops infinitely until an
	 * exception is hit or the loop is turned off with isThreadOn field. This
	 * thread blocks on the .take() method for the blocking queue. Once a object
	 * is in the queue it is then taken and written to the output stream. The
	 * stream is flushed so the message does not stay in the buffer before being
	 * sent out. Once flushed it checks to see if the message a DISCONNECT. If
	 * so then the atomic boolean is set to true to shut down both threads. The
	 * method does handle two exceptions. The InterruptedException occurs if the
	 * input thread sends an interrupt to this thread. This tells the thread to
	 * not wait on .take() any more and the exception occurs. If the threads
	 * are going down then it just breaks otherwise it prints a stack trace to
	 * the terminal.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param objOutputStream is a ObjectOutputStream that the messages from the
	 * blocking queue is written too.
	 */
	private void outputThreadRun(ObjectOutputStream objOutputStream) {
		
		// Loop only while the thread is on
		while (this.isThreadsOn.get()) {
			
			try {
				// Will block on .take() waiting for a message
				Message msg = this.outputQueue.take();
				
				if (msg.getType() == MessageType._ENDSENDER) {
				//	this.isOutputThreadDone.set(true);
					break;
				}
				
				// Write the message to the stream and flush it
				objOutputStream.writeObject(msg);
				objOutputStream.flush();
				
				// Check if the message being sent in a DISCONNECT
				if (msg.getType() == MessageType.DISCONNECT) {
				//	this.isOutputThreadDone.set(true);
					//break;
				}
				

			} 
			
			// When interrupt is sent, tells thread to stop waiting for .take()
			catch (InterruptedException e) {
				
				// If the threads are closing just break, no error
				if (this.isInputThreadDone.get()) {
				//	this.isOutputThreadDone.set(true);
					break;
				}
				
				// If the threads are not closing it is an error
				else {
					e.printStackTrace(); 
					break;
				}
			}
			
			// When socket/stream I/O failure, disconnected or 
						// closing when blocked on write
			catch (IOException e) {
				e.printStackTrace(); // don't expect this exception here
				break; 
			} 
		}	
	}
	
	/**
	 * The helper method that will be put into the lambda for the input thread.
	 * 
	 * <p>This is the run() for the thread. It loops infinitely until an
	 * exception is hit or the loop is turned off with isThreadOn field. This
	 * thread blocks on the .readObject() method waiting for an object from the
	 * input stream. Once a object is received then it is put into the input
	 * queue. Once added to the queue it checks to see if the received message 
	 * was a DISCONNECT. If so then the atomic boolean is set to true to shut
	 * down both threads and an interrupt is sent to the output thread to stop
	 * waiting on .take(). The method does handle four exceptions. The
	 * SocketException occurs when the socket is closed or forced to close due
	 * to a terminal window closing which kills the stream the thread is blocked
	 * waiting on. It turns the atomic boolean true and also sends an interrupt
	 * to the output thread to stop waiting on the .take(). If the closer of the
	 * streams occurs because of the output thread, calling interrupt on it will
	 * not cause an issue it just sends an interrupt to a finished thread. The
	 * other exceptions print stack traces.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param objInputStream is a ObjectInputStream that read's objects from.
	 * @param outputThread is a Thread that is the output thread, used to send
	 * interrupts that tells the thread to stop waiting on .take().
	 */
	private void inputThreadRun(ObjectInputStream objInputStream,
													Thread outputThread) {
		// Loop only while the thread is on
		while (this.isThreadsOn.get()) {
			
			try {
				// Will block on .readObject() waiting for a message
				Message msg = (Message) objInputStream.readObject();


				
				
				// Put message into the input blocking queue
				this.inputQueue.offer(msg);
				
				// Check if the message being received in a DISCONNECT
				if (msg.getType() == MessageType.DISCONNECT) {
					System.out.println("GOT THE MESSAGE");
					//this.isInputThreadDone.set(true);
					
					// Wake up output thread to stop waiting at .take()
					//outputThread.interrupt();
					//break;
				}
			} 
			
			//Rebuild of object from bytes cannot find .class for the name given
			catch (ClassNotFoundException e) {
				e.printStackTrace(); // don't expect this exception here
				break;
			}
			
			// Occurs when cast to message from readObject is incorrect
			catch (ClassCastException e) {
				e.printStackTrace(); // don't expect this exception here
				break;
			}
			
			// From the sender shutdown of output thread
			// When the sender shuts down the output thread with EOF
			catch (EOFException e) {
				
				// The previous message was a DISCONNECT so we are fine
				System.out.println("IN EOF EXCEPTION");
				break;
				
			}
			
			// When a socket disconnects which kills the stream
			// More specific than the IO exception
			catch (SocketException e) {
				
				this.inputQueue.offer(new Message(MessageType._DROPOUT, -1, -1));
				
				// Set true, when force quit/ set again after a normal 
				// termination (no need to but exception covers both cases).
				//this.isInputThreadDone.set(true);
				
				// Wake up output thread to stop waiting at .take()
				//outputThread.interrupt();
				//e.printStackTrace();
				break;
			}
			
			// When socket/stream I/O failure, disconnected or 
			// closing when blocked on read
			catch (IOException e) {
				e.printStackTrace(); // don't expect this exception here
				break;	
			}
		}
	}
	
	/**
	 * Props the message object into the output queue.
	 * 
	 * @author Daniel Shapiro
	 * @param msg a Message object of the message that needs to be sent out.
	 */
	public void sendMessage(Message msg) {	
		this.outputQueue.offer(msg); // drop into queue
		
		if (msg.getType() == MessageType.DISCONNECT) {
			
			try {
				this.outputThread.join(1000); // give the output thread up to a second do do a flush
			} catch (InterruptedException e) {
				// TODO Auto-generated catch block
				e.printStackTrace();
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
	
	/**
	 * Turn's off the loops for both of the threads to stop them from being
	 * infinite.
	 * 
	 * @author Daniel Shapiro
	 */
	public void turnThreadsOff() {
		this.isThreadsOn.set(false);
	}
	
	/**
	 * Receives a flag if the threads have stopped or not.
	 * 
	 * @author Daniel Shapiro
	 * @return A boolean, true that the threads are stopped, false otherwise.
	 */
	public boolean getIsThreadsDone() {
		return this.isOutputThreadDone.get() && this.isInputThreadDone.get();
	}
}