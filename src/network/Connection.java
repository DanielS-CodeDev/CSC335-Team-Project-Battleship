package network;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import network.Message.MessageType;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.SocketException;

public class Connection {
	
	private BlockingQueue<Message> inputQueue;
	private BlockingQueue<Message> outputQueue;
	private boolean isThreadsOn = true;
	private AtomicBoolean isThreadsDone = new AtomicBoolean(false);
	
	public Connection(ObjectInputStream inputStream, ObjectOutputStream objOutputStream) {
		
		this.inputQueue = new ArrayBlockingQueue<>(5); // size of the queue
		this.outputQueue = new ArrayBlockingQueue<>(5); // size of the queue
	
		
		
		Thread outputThread = new Thread(() -> {
			
			while (this.isThreadsOn) {
				
				try {
					
					// Check the the message being sent in a DISCONNECT
					Message msg = this.outputQueue.take();
					
					// If there is nothing to take then the thread blocks
					objOutputStream.writeObject(msg);
					objOutputStream.flush();
					System.out.println("FLUSHED THE MESSAGE");
					
					if (msg.getType() == MessageType.DISCONNECT) {
						System.out.println("WRITE WANTS TO DISCONNECT");
						isThreadsDone.set(true);
						break;
					}
				} 
				
				// When it was sent an interrupt and told it to stop waiting for write object
				catch (InterruptedException e) {
					// If the threads are closing just break, no error
					if (isThreadsDone.get()) {
						System.out.println("IN WRITE IO BREAK OUT");
						break;
					}
					
					// If the threads are not closing it is an error
					else {
						e.printStackTrace(); 
						break;
					}
				}
				
				// When the stream dies due to the socket disconnected 
				catch (SocketException e) {
					System.out.println("DISCCONECTED! WRITE");
					isThreadsDone.set(true);
					break;
				}

				
				// When socket/stream I/O failure, disconnected or closing when blocked on write
				catch (IOException e) {
					e.printStackTrace();
					break;
				}
			}
			System.out.println("DONE WITH OUTPUT THREAD");
			
		});
		outputThread.start();
		
		
		Thread inputThread = new Thread(() -> {
			
			while (this.isThreadsOn) {
				
				try {
					
					Message msg = (Message) inputStream.readObject();

					// Blocks on the reading of the object
					this.inputQueue.offer(msg);
					System.out.println("PUT READ MSG INTO QUEUE");
					
					if (msg.getType() == MessageType.DISCONNECT) {
						System.out.println("READ WANTS TO DISCONNECT");
						isThreadsDone.set(true);
						outputThread.interrupt(); // wake up the writer to stop waiting for a message
						break;
					}
				} 
				
				// When the rebuild of the object from bytes cannot find the .class for it
				catch (ClassNotFoundException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				// Occurs when the cast to message is incorrect
				catch (ClassCastException e) {
					e.printStackTrace(); // shouldn't occur with just passing the message object
				}
				
				catch (SocketException e) {
					System.out.println("DISCCONECTED! READ");
					isThreadsDone.set(true);
					outputThread.interrupt(); // wake up the writer to stop waiting for a message
					break;
				}
				
				// When socket/stream I/O failure, disconnected or closing when blocked on read
				catch (IOException e) {
					
					// If the threads are closing just break, no error
					if (isThreadsDone.get()) {
						System.out.println("IN READ IO BREAK OUT");
						break;
					}
					
					// If the threads are not closing it is an error
					else {
						e.printStackTrace(); 
						break;
					}
				}
				
			}
			
		});
		inputThread.start();
	}
	
	public void sendMessage(Message msg) {	
		System.out.println("OFFER");
		this.outputQueue.offer(msg); // drop into queue
	}
	
	public Message readMessage() {
		return this.inputQueue.poll();
	}
	
	public void turnThreadsOff() {
		this.isThreadsOn = false;
	}
	
	public boolean getIsThreadsDone() {
		return this.isThreadsDone.get();
	}
	
	

}
