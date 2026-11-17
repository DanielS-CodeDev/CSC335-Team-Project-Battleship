package test;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.fail;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import org.junit.Test;

import model.BattleshipBoard;
import model.BattleshipShip;
import model.OrientationEnum;
import model.ShipEnum;

/**
 * Test's the {@link model.BattleshipBoard} & {@link model.BattleshipShip}
 * classes.
 * 
 * @author Daniel Shapiro
 * @version 1.0
 */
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
	 * <p>At the end the hit should look like: [**][CA][**][CA][**].
	 * Ship hit from left to right when the origin is at the left.</p>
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
	 * when the whole ship is hit horizontally.
	 * 
	 * <p>At the end the hit should look like: [**][**][**][**][**]
	 * Ship hit from left to right when origin is at the left.</p>
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_2() {
		
		int[] origin = {0, 0};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin);
		System.out.println("TEST CASE 2.2:\n" + testShip.toString());
		
		for (int i = 0; i < 5; ++i) {
			
			int[] hit = new int[2];
			hit[0] = i; hit[1] = 0;
			
			testShip.hitShip(hit);
			System.out.println(testShip.toString());
		}
		assertEquals(true, testShip.isSunk());
	}
	
	/**
	 * Test Case 2.3: Test's the {@link model.BattleshipShip#isSunk()} method
	 * when the ship is vertically and has been hit both ends and the center.
	 * 
	 * <p>At the end the hit should look like: [**][CA][**][CA][**]
	 * Ship hit from top to bottom when origin is at the top..</p>
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_3() {
		
		int[] origin = {0, 0};
		int[] hit1 = {0, 0}; int[] hit2 = {0, 2}; int[] hit3 = {0, 4};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin);
		System.out.println("TEST CASE 2.3:\n" + testShip.toString());
		
		testShip.hitShip(hit1);
		System.out.println(testShip.toString());
		
		testShip.hitShip(hit2);
		System.out.println(testShip.toString());
		
		testShip.hitShip(hit3);
		System.out.println(testShip.toString());
		
		assertEquals(false, testShip.isSunk());
	}
	
	/**
	 * Test Case 2.4: Test's the {@link model.BattleshipShip#isSunk()} method
	 * when the whole ship is hit vertically.
	 * 
	 * <p>At the end the hit should look like: [**][**][**][**][**]
	 * Ship hit from top to bottom when origin is at the top.</p>
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_4() {
		
		int[] origin = {0, 0};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin);
		System.out.println("TEST CASE 2.4:\n" + testShip.toString());
		
		for (int i = 0; i < 5; ++i) {
			
			int[] hit = new int[2];
			hit[0] = 0; hit[1] = i;
			
			testShip.hitShip(hit);
			System.out.println(testShip.toString());
		}
		assertEquals(true, testShip.isSunk());
	}
	
	/**
	 * Test Case 2.5: Test's the {@link model.BattleshipShip#isSunk()} method
	 * when the whole ship is hit vertically.
	 * 
	 * <p>Test when the ship origin is not [0,0] and the ship is hit from top to
	 * bottom when the origin is at the bottom. [**][**][**][**][**]</p>
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_5() {
		
		int[] origin = {4, 7};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin);
		System.out.println("TEST CASE 2.5:\n" + testShip.toString());
		
		for (int i = 3; i < 8; ++i) {
			
			int[] hit = new int[2];
			hit[0] = 4; hit[1] = i;
			
			testShip.hitShip(hit);
			System.out.println(testShip.toString());
		}
		assertEquals(true, testShip.isSunk());
	}
	
	/**
	 * Test Case 2.6: Test's the {@link model.BattleshipShip#isSunk()} method
	 * when the whole ship is hit horizontal.
	 * 
	 * <p>Test when the ship origin is not [0,0] and the ship is hit from left
	 * to right when the origin is at the right. [**][**][**][**][**]</p>
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_6() {
		
		int[] origin = {8, 7};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin);
		System.out.println("TEST CASE 2.6:\n" + testShip.toString());
		
		for (int i = 4; i < 9; ++i) {
			
			int[] hit = new int[2];
			hit[0] = i; hit[1] = 7;
			
			testShip.hitShip(hit);
			System.out.println(testShip.toString());
		}
		assertEquals(true, testShip.isSunk());
	}
	
	/**
	 * Test Case 3: Test's {@link model.BattleshipShip#getShipName()} method.
	 * @author Daniel Shapiro
	 */
	@Test
	public void test3() {
		
		int[] origin = {0, 0};
		BattleshipShip testShip1 = new BattleshipShip(ShipEnum.CARRIER, origin);
		BattleshipShip testShip2 = new 
									BattleshipShip(ShipEnum.BATTLESHIP, origin);
		BattleshipShip testShip3 = new BattleshipShip(ShipEnum.CRUSIER, origin);
		BattleshipShip testShip4 = 
								 new BattleshipShip(ShipEnum.SUBMARINE, origin);
		BattleshipShip testShip5 = 
								 new BattleshipShip(ShipEnum.DESTROYER, origin);

		assertEquals("CARRIER", testShip1.getShipName());
		assertEquals("BATTLESHIP", testShip2.getShipName());
		assertEquals("CRUSIER", testShip3.getShipName());
		assertEquals("SUBMARINE", testShip4.getShipName());
		assertEquals("DESTROYER", testShip5.getShipName());
	}
	
	/**
	 * Test Case 4: Test's {@link model.BattleshipShip#getOriginPoint()} method.
	 * @author Daniel Shapiro
	 */
	@Test
	public void test4() {
		
		int[] origin = {2,3};
		BattleshipShip testShip = new BattleshipShip(ShipEnum.CARRIER, origin);
		assertEquals(origin, testShip.getOriginPoint());
	}
	
	
	/**
	 * Test Case 5: 
	 */
	@Test
	public void test5() {
		
		BattleshipBoard testBoard = new BattleshipBoard();
		
		testBoard.printShipBoard();
		
		int[] origin1 = {9, 8};
		
		boolean placed1 = testBoard.placeShip(ShipEnum.DESTROYER, origin1, OrientationEnum.NORTH); 
		
		assertEquals(true, placed1);
		testBoard.printShipBoard();
		
		int[] origin2 = {9, 9};
		boolean placed2 = testBoard.placeShip(ShipEnum.BATTLESHIP, origin2, OrientationEnum.NORTH); 
		
		assertEquals(false, placed2);
		
		testBoard.printShipBoard();
	}
}