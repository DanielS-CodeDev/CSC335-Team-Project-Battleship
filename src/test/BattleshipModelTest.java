package test;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.BattleshipModel;
import model.OrientationEnum;
import model.ShipEnum;

/**
 * Tests the Battleship model, including setup, placement,
 * readiness, shooting, turns, sinking, victory, and reset.
 *
 * @author Ethan Semanko
 */

public class BattleshipModelTest {
	
	/** The model used for testing. */
    private BattleshipModel model;

    /**
     * Creates a new game before each test.
     */
    @BeforeEach
    public void setUp() {
        model = new BattleshipModel(true);
    }

    /**
     * Places all five ships on a player's board.
     *
     * @param player player receiving the ships
     */
    private void placeFleet(int player) {
        for (int i = 0; i < ShipEnum.values().length; i++) {
            assertTrue(model.placeShip(
                    player,
                    ShipEnum.values()[i],
                    new int[] {0, i},
                    OrientationEnum.EAST));
        }
    }

    /**
     * Places both fleets and starts the game.
     */
    private void startGame() {
        placeFleet(1);
        placeFleet(2);

        model.setPlayerReady(1);
        model.setPlayerReady(2);
    }

    /**
     * Tests the initial state of a new game.
     */
    @Test
    public void testInitialState() {
        assertNotSame(model.getBoard(1), model.getBoard(2));

        assertFalse(model.didGameStart());
        assertFalse(model.isGameOver());
        assertFalse(model.isFleetComplete(1));
        assertFalse(model.isPlayerReady(2));

        assertEquals(1, model.getCurrentPlayer());
        assertEquals(0, model.getWinner());
        assertNull(model.getLastShotResult());
    }

    /**
     * Tests invalid players and ship placement inputs.
     */
    @Test
    public void testInvalidInputs() {
        assertThrows(IllegalArgumentException.class,
                () -> model.getBoard(0));

        assertThrows(IllegalArgumentException.class,
                () -> model.isPlayerReady(3));

        assertThrows(IllegalArgumentException.class,
                () -> model.placeShip(1, null,
                        new int[] {0, 0}, OrientationEnum.NORTH));

        assertThrows(IllegalArgumentException.class,
                () -> model.placeShip(1, ShipEnum.CARRIER,
                        null, OrientationEnum.NORTH));

        assertThrows(IllegalArgumentException.class,
                () -> model.placeShip(1, ShipEnum.CARRIER,
                        new int[] {0}, OrientationEnum.NORTH));

        assertThrows(IllegalArgumentException.class,
                () -> model.placeShip(1, ShipEnum.CARRIER,
                        new int[] {0, 0}, null));

        assertFalse(model.placeShip(1, ShipEnum.CARRIER,
                new int[] {-1, 0}, OrientationEnum.NORTH));

        assertFalse(model.placeShip(1, ShipEnum.CARRIER,
                new int[] {10, 0}, OrientationEnum.NORTH));
    }

    /**
     * Tests fleet completeness and player readiness.
     */
    @Test
    public void testReadiness() {
        assertThrows(IllegalStateException.class,
                () -> model.setPlayerReady(1));

        placeFleet(1);

        assertTrue(model.isFleetComplete(1));

        model.setPlayerReady(1);

        assertTrue(model.isPlayerReady(1));
        assertFalse(model.didGameStart());

        placeFleet(2);
        model.setPlayerReady(2);

        assertTrue(model.didGameStart());
        assertEquals(1, model.getCurrentPlayer());
    }

    /**
     * Tests that ship placement is locked after readiness.
     */
    @Test
    public void testLockedPlacement() {
        placeFleet(1);
        model.setPlayerReady(1);

        assertThrows(IllegalStateException.class,
                () -> model.placeShip(1, ShipEnum.CARRIER,
                        new int[] {0, 6}, OrientationEnum.EAST));

        placeFleet(2);
        model.setPlayerReady(2);

        assertThrows(IllegalStateException.class,
                () -> model.placeShip(2, ShipEnum.CARRIER,
                        new int[] {0, 6}, OrientationEnum.EAST));

        assertThrows(IllegalStateException.class,
                () -> model.setPlayerReady(1));
    }

    /**
     * Tests that players cannot shoot before the game begins.
     */
    @Test
    public void testShotBeforeStart() {
        assertThrows(IllegalStateException.class,
                () -> model.makeShot(1, 0, 0));
    }

    /**
     * Tests hits, misses, and alternating turns.
     */
    @Test
    public void testShotsAndTurns() {
        startGame();

        assertEquals(BattleshipModel.ShotResult.HIT,
                model.makeShot(1, 0, 0));

        assertEquals(2, model.getCurrentPlayer());

        assertTrue(model.wasShotMade(1, 0, 0));
        assertTrue(model.wasHit(1, 0, 0));

        assertEquals('X', model.getTrackingBoard(1)[0][0]);
        assertTrue(model.getIncomingShots(2)[0][0]);

        assertEquals(BattleshipModel.ShotResult.MISS,
                model.makeShot(2, 9, 9));

        assertEquals(1, model.getCurrentPlayer());

        assertEquals('O', model.getTrackingBoard(2)[9][9]);
        assertFalse(model.wasHit(2, 9, 9));
    }

    /**
     * Tests out-of-turn actions and repeated shots.
     */
    @Test
    public void testInvalidShots() {
        startGame();

        assertThrows(IllegalStateException.class,
                () -> model.makeShot(2, 0, 0));

        assertThrows(IllegalArgumentException.class,
                () -> model.makeShot(1, -1, 0));

        assertThrows(IllegalArgumentException.class,
                () -> model.makeShot(1, 10, 0));

        assertEquals(1, model.getCurrentPlayer());

        model.makeShot(1, 0, 0);
        model.makeShot(2, 9, 9);

        assertThrows(IllegalStateException.class,
                () -> model.makeShot(1, 0, 0));

        assertEquals(1, model.getCurrentPlayer());
    }

    /**
     * Tests that an entire fleet can be sunk and a winner found.
     */
    @Test
    public void testVictory() {
        startGame();

        int[] shipLengths = {5, 4, 3, 3, 2};
        int shotCount = 0;

        for (int y = 0; y < shipLengths.length; y++) {
            for (int x = 0; x < shipLengths[y]; x++) {

                BattleshipModel.ShotResult result =
                        model.makeShot(1, x, y);

                shotCount++;

                if (shotCount == 17) {
                    assertEquals(BattleshipModel.ShotResult.WIN,
                            result);
                } else if (x == shipLengths[y] - 1) {
                    assertEquals(BattleshipModel.ShotResult.SUNK,
                            result);
                } else {
                    assertEquals(BattleshipModel.ShotResult.HIT,
                            result);
                }

                if (!model.isGameOver()) {
                    model.makeShot(2,
                            (shotCount - 1) % 10,
                            9 - (shotCount - 1) / 10);
                }
            }
        }

        assertTrue(model.isGameOver());
        assertEquals(1, model.getWinner());
        assertTrue(model.allShipsSunk(2));

        assertThrows(IllegalStateException.class,
                () -> model.makeShot(1, 9, 0));
    }

    /**
     * Tests resetting the model for a new game.
     */
    @Test
    public void testReset() {
        startGame();

        model.makeShot(1, 0, 0);
        model.resetGame(true);

        assertFalse(model.didGameStart());
        assertFalse(model.isGameOver());
        assertFalse(model.isFleetComplete(1));
        assertFalse(model.isPlayerReady(2));
        assertFalse(model.wasShotMade(1, 0, 0));

        assertEquals('-', model.getTrackingBoard(1)[0][0]);
        assertEquals(0, model.getWinner());
        assertEquals(1, model.getCurrentPlayer());
        assertNull(model.getLastShotResult());
    }
    
	/**
	 * Tests recording a hit on the Board's hit map.
	 *
	 * @author Ethan Semanko
	 */
	@Test
	public void testRecordHit() {
	    startGame();
	
	    assertEquals(BattleshipModel.ShotResult.HIT,
	            model.makeShot(1, 0, 0));
	
	    assertEquals('H', model.getBoard(1).getHitMap()[0][0]);
	    assertTrue(model.wasShotMade(1, 0, 0));
	    assertTrue(model.wasHit(1, 0, 0));
	}
	
	/**
	 * Tests recording a miss on the Board's hit map.
	 *
	 * @author Ethan Semanko
	 */
	@Test
	public void testRecordMiss() {
	    startGame();
	
	    assertEquals(BattleshipModel.ShotResult.MISS,
	            model.makeShot(1, 9, 9));
	
	    assertEquals('M', model.getBoard(1).getHitMap()[9][9]);
	    assertTrue(model.wasShotMade(1, 9, 9));
	    assertFalse(model.wasHit(1, 9, 9));
	}

    /**
     * 
     */
    @Test
    public void testMultiplayerConstructors() {
    	assertThrows(IllegalStateException.class, () -> {
    		new BattleshipModel(false);
    	});
    	assertThrows(IllegalStateException.class, () -> {
    		new BattleshipModel(true, 1);
    	});
    	model = new BattleshipModel(false, 1);
    }
    
    /**
     * 
     */
    @Test
    public void testAdvanceTurn() {
    	model = new BattleshipModel(false, 1);
    	assertEquals(1, model.getCurrentPlayer());
    	model.advanceTurn();
    	assertEquals(2, model.getCurrentPlayer());
    	model.advanceTurn();
    	assertEquals(1, model.getCurrentPlayer());
    }
}
  