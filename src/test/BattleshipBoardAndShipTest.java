package test;
import java.util.ArrayList;
import static org.junit.Assert.assertEquals;
import org.junit.Test;

import model.BattleshipBoard;
import model.BattleshipShip;
import model.OrientationEnum;
import model.ShipEnum;

/**
 * Test's the {@link model.BattleshipBoard} & {@link model.BattleshipShip}
 * classes.
 * 
 * <p>Both classes have 100% code coverage as of 11/17/26.</p>
 * 
 * @author Daniel Shapiro
 * @version 1.0
 */
public class BattleshipBoardAndShipTest {
	
	/**
	 * Constant for the board's width.
	 */
	private static final int BOARD_WIDTH = 10;
	
	/**
	 * Constant for the board's height.
	 */
	private static final int BOARD_HEIGHT = 10;
	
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
	 * 
	 * <p>Orientation of the ship does not affect test case.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2() {
		
		int[] origin = {0, 0};

		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin, 
														OrientationEnum.NORTH );
		System.out.println("TEST CASE 1:\n" + testShip.toString());
		assertEquals(false, testShip.isSunk());
	}
	
	/**
	 * Test Case 2.1: Test's the {@link model.BattleshipShip#isSunk()} method
	 * when the ship is horizontal and has been hit both ends and the center.
	 * 
	 * <p>At the end the hit should look like: [**][CA][**][CA][**].
	 * Ship hit from left to right when the origin is at the left.
	 * Orientation of the ship does not affect test case.</p>
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_1() {
		
		int[] origin = {0, 0};
		int[] hit1 = {0, 0}; int[] hit2 = {4, 0}; int[] hit3 = {2, 0};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin,
														OrientationEnum.NORTH);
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
	 * Ship hit from left to right when origin is at the left.
	 * Orientation of the ship does not affect test case.</p>
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_2() {
		
		int[] origin = {0, 0};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin,
														OrientationEnum.NORTH);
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
	 * Ship hit from top to bottom when origin is at the top.
	 * Orientation of the ship does not affect test case.</p>
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_3() {
		
		int[] origin = {0, 0};
		int[] hit1 = {0, 0}; int[] hit2 = {0, 2}; int[] hit3 = {0, 4};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin,
														OrientationEnum.NORTH);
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
	 * Ship hit from top to bottom when origin is at the top.
	 * Orientation of the ship does not affect test case.</p>
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_4() {
		
		int[] origin = {0, 0};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin,
														OrientationEnum.NORTH);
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
	 * bottom when the origin is at the bottom. [**][**][**][**][**]
	 * Orientation of the ship does not affect test case.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_5() {
		
		int[] origin = {4, 7};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin,
														OrientationEnum.NORTH);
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
	 * to right when the origin is at the right. [**][**][**][**][**]
	 * Orientation of the ship does not affect test case.</p>
	 * @author Daniel Shapiro
	 */
	@Test
	public void test2_6() {
		
		int[] origin = {8, 7};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin,
														OrientationEnum.NORTH);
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
	 * 
	 * <p>Orientation of the ship does not affect test case.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test3() {
		
		int[] origin = {0, 0};
		BattleshipShip testShip1 = new BattleshipShip(ShipEnum.CARRIER, origin, 
														OrientationEnum.NORTH);
		BattleshipShip testShip2 = new 
									BattleshipShip(ShipEnum.BATTLESHIP, origin, 
														OrientationEnum.NORTH);
		BattleshipShip testShip3 = new BattleshipShip(ShipEnum.CRUSIER, origin, 
														OrientationEnum.NORTH);
		BattleshipShip testShip4 = 
								 new BattleshipShip(ShipEnum.SUBMARINE, origin, 
										 				OrientationEnum.NORTH);
		BattleshipShip testShip5 = 
								 new BattleshipShip(ShipEnum.DESTROYER, origin, 
										 				OrientationEnum.NORTH);

		assertEquals("CARRIER", testShip1.getShipName());
		assertEquals("BATTLESHIP", testShip2.getShipName());
		assertEquals("CRUSIER", testShip3.getShipName());
		assertEquals("SUBMARINE", testShip4.getShipName());
		assertEquals("DESTROYER", testShip5.getShipName());
	}
	
	/**
	 * Test Case 4: Test's {@link model.BattleshipShip#getOriginPoint()} method.
	 * 
	 * <p>Orientation of the ship does not affect test case.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test4() {
		
		int[] origin = {2,3};
		BattleshipShip testShip = new BattleshipShip(ShipEnum.CARRIER, origin, 
														OrientationEnum.NORTH);
		assertEquals(origin, testShip.getOriginPoint());
	}
	
	/**
	 * Test Case 5: Test's the equal's method for the
	 * {@link model.BattleshipShip} class when the object's passed in are 
	 * a {@link model.BattleshipShip} objects.
	 * 
	 * <p>Orientation of the ship does not affect test case.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test5() {
		
		int[] origin = {2,3};
		BattleshipShip testShip1 = new BattleshipShip(ShipEnum.CARRIER, origin, OrientationEnum.NORTH);
		BattleshipShip testShip2 = new BattleshipShip(ShipEnum.CARRIER, origin, OrientationEnum.NORTH);
		BattleshipShip testShip3 = new BattleshipShip(ShipEnum.BATTLESHIP, origin, OrientationEnum.NORTH);
		
		assertEquals(true, testShip1.equals(testShip2));
		assertEquals(true, testShip2.equals(testShip1));
		assertEquals(false, testShip2.equals(testShip3));
	}
	
	/**
	 * Test Case 5.1: Test's the equal's method for the
	 * {@link model.BattleshipShip} class when the object's passed in are NOT
	 * a {@link model.BattleshipShip} objects.
	 * 
	 * <p>Orientation of the ship does not affect test case.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	@SuppressWarnings("unlikely-arg-type")
	@Test
	public void test5_1() {
		
		int[] origin = {2,3};
		BattleshipShip testShip1 = new BattleshipShip(ShipEnum.CARRIER, origin,
														OrientationEnum.NORTH);
		String str = "NOT A SHIP";
		
		assertEquals(false, testShip1.equals(str));
		assertEquals(false, testShip1.equals(null));
	}
	
	
	/**
	 * Test Case 6: Test's the
	 * {@link model.BattleShipBoard#placeShip(ShipEnum, int[], direction}
	 * method when a new ship wants to be placed on top of another.
	 * @author Daniel Shapiro
	 */
	@Test
	public void test6() {
		
		BattleshipBoard testBoard = new BattleshipBoard();
		
		System.out.println("TEST CASE 6: ");
		System.out.println(testBoard.strShipBoard());
		System.out.println();
		
		int[] origin1 = {9, 8};
		boolean placed1 = testBoard.placeShip(ShipEnum.DESTROYER, origin1,
													OrientationEnum.NORTH); 
		assertEquals(true, placed1); // first ship placement
		System.out.println(testBoard.strShipBoard());
		System.out.println();
		
		int[] origin2 = {9, 9};
		boolean placed2 = testBoard.placeShip(ShipEnum.BATTLESHIP, origin2,
													OrientationEnum.NORTH); 
		assertEquals(false, placed2); // second ship placed
		System.out.println(testBoard.strShipBoard());
	}
	
	/**
	 * Test Case 6.1:Test's the
	 * {@link model.BattleShipBoard#placeShip(ShipEnum, int[], direction}
	 * method when a ship of the same name wants to be placed somewhere new.
	 * @author Daniel Shapiro
	 */
	@Test
	public void test6_1() {
		
		BattleshipBoard testBoard = new BattleshipBoard();
		
		System.out.println("TEST CASE 6.1: ");
		System.out.println(testBoard.strShipBoard());
		System.out.println();
		
		int[] origin1 = {9, 8};
		boolean placed1 = testBoard.placeShip(ShipEnum.DESTROYER, origin1,
													OrientationEnum.NORTH); 
		assertEquals(true, placed1);
		System.out.println(testBoard.strShipBoard());
		System.out.println();
		
		int[] origin2 = {5, 5}; // New origin to move the ship to
		boolean placed2 = testBoard.placeShip(ShipEnum.DESTROYER, origin2,
													OrientationEnum.NORTH); 
		assertEquals(true, placed2);
		System.out.println(testBoard.strShipBoard());
	}
	
	/**
	 * Test Case 6.2:Test's the
	 * {@link model.BattleShipBoard#placeShip(ShipEnum, int[], direction}
	 * method when 5 different ships do not overlap and are different.
	 * @author Daniel Shapiro
	 */
	@Test
	public void test6_2() {
		
		BattleshipBoard testBoard = new BattleshipBoard();
		
		System.out.println("TEST CASE 6.2: ");
		
		int[] origin1 = {0, 9};
		boolean placed1 = testBoard.placeShip(ShipEnum.CARRIER, origin1,
													OrientationEnum.NORTH); 
		assertEquals(true, placed1);

		int[] origin2 = {1, 9}; // New origin to move the ship to
		boolean placed2 = testBoard.placeShip(ShipEnum.BATTLESHIP, origin2,
													OrientationEnum.NORTH); 
		assertEquals(true, placed2);
		
		int[] origin3 = {2, 9}; // New origin to move the ship to
		boolean placed3 = testBoard.placeShip(ShipEnum.CRUSIER, origin3,
													OrientationEnum.NORTH); 
		assertEquals(true, placed3);
		
		int[] origin4 = {3, 9}; // New origin to move the ship to
		boolean placed4 = testBoard.placeShip(ShipEnum.SUBMARINE, origin4,
													OrientationEnum.NORTH); 
		assertEquals(true, placed4);
		
		int[] origin5 = {4, 9}; // New origin to move the ship to
		boolean placed5 = testBoard.placeShip(ShipEnum.DESTROYER, origin5,
													OrientationEnum.NORTH); 
		assertEquals(true, placed5);
		System.out.println(testBoard.strShipBoard());
	}
	
	/**
	 * Test Case 6.3:Test's the
	 * {@link model.BattleShipBoard#placeShip(ShipEnum, int[], direction}
	 * with all 4 directions and all ships are placed on the board.
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test6_3() {
		
		BattleshipBoard testBoard = new BattleshipBoard();
		
		System.out.println("TEST CASE 6.3: ");
		
		int[] origin1 = {0, 0};
		boolean placed1 = testBoard.placeShip(ShipEnum.CARRIER, origin1,
													OrientationEnum.SOUTH); 
		assertEquals(true, placed1);

		int[] origin2 = {0, 9}; // New origin to move the ship to
		boolean placed2 = testBoard.placeShip(ShipEnum.BATTLESHIP, origin2,
													OrientationEnum.EAST); 
		assertEquals(true, placed2);
		
		int[] origin3 = {9, 8}; // New origin to move the ship to
		boolean placed3 = testBoard.placeShip(ShipEnum.CRUSIER, origin3,
													OrientationEnum.NORTH); 
		assertEquals(true, placed3);
		
		int[] origin4 = {9, 5}; // New origin to move the ship to
		boolean placed4 = testBoard.placeShip(ShipEnum.SUBMARINE, origin4,
													OrientationEnum.WEST); 
		assertEquals(true, placed4);
		
		int[] origin5 = {4, 4}; // New origin to move the ship to
		boolean placed5 = testBoard.placeShip(ShipEnum.DESTROYER, origin5,
													OrientationEnum.EAST); 
		assertEquals(true, placed5);
		System.out.println(testBoard.strShipBoard());
	}
	
	/**
	 * Test Case 6.4:Test's the
	 * {@link model.BattleShipBoard#placeShip(ShipEnum, int[], direction}
	 * when collision is tested, same ship name moves and a ship moves where an
	 * old ship was. 
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test6_4() {
		
		BattleshipBoard testBoard = new BattleshipBoard();
		
		System.out.println("TEST CASE 6.4: ");
		
		int[] origin1 = {0, 0};
		boolean placed1 = testBoard.placeShip(ShipEnum.CARRIER, origin1,
													OrientationEnum.SOUTH); 
		assertEquals(true, placed1);

		int[] origin2 = {0, 2}; // Collide with CARRIER
		boolean placed2 = testBoard.placeShip(ShipEnum.BATTLESHIP, origin2,
													OrientationEnum.EAST); 
		assertEquals(false, placed2);
		
		int[] origin3 = {9, 8}; // Initial placement of CRUSIER
		boolean placed3 = testBoard.placeShip(ShipEnum.CRUSIER, origin3,
													OrientationEnum.NORTH); 
		assertEquals(true, placed3);
		
		int[] origin4 = {9, 5}; // Move crusier
		boolean placed4 = testBoard.placeShip(ShipEnum.CRUSIER, origin4,
													OrientationEnum.WEST); 
		assertEquals(true, placed4);
		
		int[] origin5 = {9, 7}; // put destroyer where cruiser was
		boolean placed5 = testBoard.placeShip(ShipEnum.DESTROYER, origin5,
													OrientationEnum.WEST); 
		assertEquals(true, placed5);
		System.out.println(testBoard.strShipBoard());
	}
	
	/**
	 * Test Case 7:Test's the {@link model.BattleShipBoard#printHitMap()} when
	 * there have been no guesses made towards the opponents board.
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test7() {
		
		BattleshipBoard testBoard = new BattleshipBoard();
		String trueStr = "----------\n----------\n----------\n----------"
				+ "\n----------\n----------\n----------\n----------"
				+ "\n----------\n----------\n";
		assertEquals(trueStr, testBoard.strHitMap());
	}
	
	/**
	 * Test Case 8:Test's the {@link model.BattleShipBoard#getHitMap()} when
	 * there have been no guesses made towards the opponents board.
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test8() {
		
		BattleshipBoard testBoard = new BattleshipBoard();
		char[][] testRader = testBoard.getHitMap();
			
			// row of the board
			for (int i = 0; i < BOARD_HEIGHT; ++i) {
				// column of the board
				for (int j = 0; j < BOARD_WIDTH; ++j) {
					if (testRader[i][j] != '-') {
						assertEquals(false, true); // not correct
					}
				}
			}
			assertEquals(true, true); // is correct
	}
	
	/**
	 * Test Case 9: Test's the {@link model.BattleShipBoard#getShipGrid()} when
	 * there have been no ships placed on the board.
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test9() {
		
		BattleshipBoard testBoard = new BattleshipBoard();
		ArrayList<ArrayList<BattleshipShip>> testGrid = testBoard.getShipGrid();
			
			// row of the board
			for (int i = 0; i < BOARD_HEIGHT; ++i) {
				
				// Get the row
				ArrayList<BattleshipShip> row = testGrid.get(i);
				
				// column of the board
				for (int j = 0; j < BOARD_WIDTH; ++j) {
					if (row.get(j) != null) {
						assertEquals(false, true); // not correct
					}
				}
			}
			assertEquals(true, true); // is correct
	}
	
	/**
	 * Test Case 10: Test's the {@link model.BattleShipBoard#getCellStr(int[])} 
	 * when a hit occurs at that coordinate.
	 * 
	 * <p>Orientation of the ship does not affect test case.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test10() {
		
		int[] origin = {0, 0};
		int[] hit1 = {0, 0}; 
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin, 
														OrientationEnum.NORTH);
		
		testShip.hitShip(hit1);
		assertEquals("[**]", testShip.getCellStr(origin));
	}
	
	/**
	 * Test Case 10.1: Test's the
	 * {@link model.BattleShipBoard#getCellStr(int[])} when a cell has not be
	 * hit yet.
	 * 
	 * <p>Orientation of the ship does not affect test case.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	@Test
	public void test10_1() {
		
		int[] origin = {0, 0};
		BattleshipShip testShip =  new BattleshipShip(ShipEnum.CARRIER, origin, 
														OrientationEnum.NORTH);
		assertEquals("[CA]", testShip.getCellStr(origin));
	}
	
	// Note I have not tested getCellStr from the ship class with the 
	// strShipBoard method from the board class. I think it works but I have
	// yet to test it out
}