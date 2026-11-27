package network;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.BlockingQueue;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;

public class Connection {
	
	private BlockingQueue<Message> inputQueue;
	private BlockingQueue<Message> outputQueue;
	
	public Connection(ObjectInputStream inputStream, ObjectOutputStream objOutputStream) {
		
		this.inputQueue = new ArrayBlockingQueue<>(5); // size of the queue
		this.outputQueue = new ArrayBlockingQueue<>(5); // size of the queue
		
		
		Thread outputThread = new Thread(() -> {
			
			while (true) {
				try {
					// If there is nothing to take then the thread blocks
					
					objOutputStream.writeObject(this.outputQueue.take());
					System.out.println("OUTPUT");
					objOutputStream.flush();
				} 
				
				catch (InterruptedException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
			}
			
		});
		outputThread.start();
		
		
		Thread inputThread = new Thread(() -> {
			
			while (true) {
				try {
					// Blocks on the reading of the object
					this.inputQueue.offer((Message) inputStream.readObject());
					System.out.print("Input");
				} 
				
				catch (ClassNotFoundException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
				}
				
				catch (IOException e) {
					// TODO Auto-generated catch block
					e.printStackTrace();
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
	
	

}
