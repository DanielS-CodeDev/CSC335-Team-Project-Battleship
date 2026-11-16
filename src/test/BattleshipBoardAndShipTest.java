package test;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.fail;
import org.junit.Test;

import model.ShipEnum;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class BattleshipBoardAndShipTest {
	
	/**
	 * Test Case 1: Test's the getter method of the Ship Enum class for
	 * all 6 ship enum lengths.
	 * 
	 */
	@Test
	public void test1() {
		
		assertEquals(5, ShipEnum.CARRIER.getShipLen());
		assertEquals(4, ShipEnum.BATTLESHIP.getShipLen());
		assertEquals(3, ShipEnum.CRUSIER.getShipLen());
		assertEquals(3, ShipEnum.SUBMARINE.getShipLen());
		assertEquals(2, ShipEnum.DESTROYER.getShipLen());
	}

}
  