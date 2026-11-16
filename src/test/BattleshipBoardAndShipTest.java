package test;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.fail;
import org.junit.Test;

import model.BattleshipShip;
import model.OrientationEnum;
import model.ShipEnum;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

public class BattleshipBoardAndShipTest {
	
	/**
	 * Test Case 1: Test's the getter method of the Ship Enum class for
	 * all 6 ship enum lengths.
	 * @author Daniel Shapiro
	 */
	@Test
	public void test1() {
		
		assertEquals(5, ShipEnum.CARRIER.getShipLen());
		assertEquals(4, ShipEnum.BATTLESHIP.getShipLen());
		assertEquals(3, ShipEnum.CRUSIER.getShipLen());
		assertEquals(3, ShipEnum.SUBMARINE.getShipLen());
		assertEquals(2, ShipEnum.DESTROYER.getShipLen());
	}
	
	/**
	 * Test Case 2: Test's the {@link model.BattleshipShip#isSunk()} method when
	 * the ship has not been hit yet.
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2() {
		
		int[] origin = {0, 0};

		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin);
		System.out.println("TEST CASE 1:\n" + testShip.toString());
		assertEquals(false, testShip.isSunk());
	}
	
	/**
	 * Test Case 2.1: Test's the {@link model.BattleshipShip#isSunk()} method
	 * when the ship is horizontal and has been hit both ends and the center.
	 * 
	 * </p>At the end the hit should look like: [**][CA][**][CA][**]
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_1() {
		
		int[] origin = {0, 0};
		int[] hit1 = {0, 0}; int[] hit2 = {4, 0}; int[] hit3 = {2, 0};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin);
		System.out.println("TEST CASE 2.1:\n" + testShip.toString());
		
		testShip.hitShip(hit1);
		System.out.println(testShip.toString());
		
		testShip.hitShip(hit2);
		System.out.println(testShip.toString());
		
		testShip.hitShip(hit3);
		System.out.println(testShip.toString());
		
		assertEquals(false, testShip.isSunk());
	}
	
	/**
	 * Test Case 2.2: Test's the {@link model.BattleshipShip#isSunk()} method
	 * when the whole ship is hit.
	 * 
	 * </p>At the end the hit should look like: [**][**][**][**][**]
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_2() {
		
		int[] origin = {0, 0};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin);
		System.out.println("TEST CASE 2.2:\n" + testShip.toString());
		
		for (int i = 0; i < 5; ++i) {
			
			int[] hit = new int[2];
			hit[0] = 0; hit[1] = i;
			
			testShip.hitShip(hit);
			System.out.println(testShip.toString());
		}
		assertEquals(true, testShip.isSunk());
	}

}
  