package test;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import network.Message;
import network.Message.MessageType;

/**
 * Test Suite for the Message class. 
 * 
 * <p>Tests both methods of the class and achieves 100% code coverage.</p>
 * 
 * @author Daniel Shapiro
 * @version 1.0
 */
public class MessageTest {
	
	/**
	 * Test Case 1: Test's the getType method for every type of message.
	 * @author Daniel Shapiro
	 */
	@Test
	public void test1() {
		
		Message m1 = new Message(MessageType.FIRE, 1, 1);
		assertEquals(MessageType.FIRE, m1.getType());
		
		Message m2 = new Message(MessageType.MISS, -1, -1);
		assertEquals(MessageType.MISS, m2.getType());
		
		Message m3 = new Message(MessageType.HIT, -1, -1);
		assertEquals(MessageType.HIT, m3.getType());
		
		Message m4 = new Message(MessageType.SUNK, -1, -1);
		assertEquals(MessageType.SUNK, m4.getType());
		
		Message m5 = new Message(MessageType.DONE, -1, -1);
		assertEquals(MessageType.DONE, m5.getType());
		
		Message m6 = new Message(MessageType.DISCONNECT, -1, -1);
		assertEquals(MessageType.DISCONNECT, m6.getType());
	}
	
	/**
	 * Test Case 2: Test's the getCoordinate method for (1, 1) and (-1, -1).
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2() {
		
		// Test when fire coordinate is (1, 1)
		Message m1 = new Message(MessageType.FIRE, 1, 1);
		int[] trueCoord1 = {1, 1};
		int[] outputCoord1 = m1.getCoordinate();
		
		// Loop through to see if output coord is correct
		for (int i = 0; i < 2; ++i) {
			
			if (trueCoord1[i] != outputCoord1[i]) {
				assertEquals(true, false); // When the coordinate is incorrect
			}
		}
		assertEquals(true, true); // When the coordinate is correct
		
		
		// Test when fire coordinate is (-1, -1)
		Message m2 = new Message(MessageType.FIRE, -1, -1);
		int[] trueCoord2 = {-1, -1};
		int[] outputCoord2 = m2.getCoordinate();
		
		// Loop through to see if output coord is correct
		for (int i = 0; i < 2; ++i) {
			
			if (trueCoord2[i] != outputCoord2[i]) {
				assertEquals(true, false); // When the coordinate is incorrect
			}
		}
		assertEquals(true, true); // When the coordinate is correct
	}
}