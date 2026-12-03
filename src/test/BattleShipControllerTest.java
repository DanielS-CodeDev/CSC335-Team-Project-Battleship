package test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Observable;
import java.util.Observer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import controller.BattleshipController;
import model.BattleshipModel;
import model.OrientationEnum;
import model.ShipEnum;

/**
 * Tests controller construction, placement, readiness,
 * shooting, game information, and resetting.
 *
 * @author Ethan Semanko
 */
public class BattleShipControllerTest {

    /** Controller used for testing. */
    private BattleshipController controller;

    /**
     * Creates a new controller before each test.
     */
    @BeforeEach
    public void setUp() {
        controller = new BattleshipController(true);
    }

    /**
     * Places all five ships for a player.
     *
     * @param player player receiving the ships
     */
    private void placeFleet(int player) {
        for (int i = 0; i < ShipEnum.values().length; i++) {
            assertTrue(controller.placeShip(
                    player,
                    ShipEnum.values()[i],
                    new int[] {0, i},
                    OrientationEnum.EAST));
        }
    }

    /**
     * Tests both controller constructors.
     */
    @Test
    public void testConstructors() {
        assertThrows(IllegalArgumentException.class,
                () -> new BattleshipController(null));

        BattleshipModel model = new BattleshipModel(true);
        BattleshipController existing =
                new BattleshipController(model);

        assertEquals(1, existing.getCurrentPlayer());
        assertNotNull(existing.getBoard(1));
    }

    /**
     * Tests placing ships and declaring readiness.
     */
    @Test
    public void testPlacementAndReadiness() {
        assertFalse(controller.didGameStart());

        placeFleet(1);

        assertTrue(controller.isFleetComplete(1));

        controller.setPlayerReady(1);

        assertTrue(controller.isPlayerReady(1));
        assertFalse(controller.didGameStart());

        placeFleet(2);
        controller.setPlayerReady(2);

        assertTrue(controller.didGameStart());
    }

    /**
     * Tests shooting and retrieving game information.
     */
    @Test
    public void testShootingAndQueries() {
        placeFleet(1);
        placeFleet(2);

        controller.setPlayerReady(1);
        controller.setPlayerReady(2);

        assertEquals(BattleshipModel.ShotResult.HIT,
                controller.makeShot(1, 0, 0));

        assertEquals(BattleshipModel.ShotResult.HIT,
                controller.getLastShotResult());

        assertTrue(controller.wasShotMade(1, 0, 0));
        assertTrue(controller.wasHit(1, 0, 0));

        assertEquals('X', controller.getTrackingBoard(1)[0][0]);
        assertTrue(controller.getIncomingShots(2)[0][0]);

        assertEquals(2, controller.getCurrentPlayer());

        assertFalse(controller.isGameOver());
        assertEquals(0, controller.getWinner());

        assertThrows(IllegalStateException.class,
                () -> controller.makeShot(1, 1, 0));
    }

    /**
     * Tests that the controller can reset a game.
     */
    @Test
    public void testResetGameSingleplayer() {
        placeFleet(1);
        controller.setPlayerReady(1);

        controller.resetGame(true);

        assertFalse(controller.isPlayerReady(1));
        assertFalse(controller.isFleetComplete(1));

        assertEquals(1, controller.getCurrentPlayer());
        assertEquals(0, controller.getWinner());
    }
    
    /**
     * Tests the new controllers constructors made for multiplayer.
     * 
     * @author Kevin Arguelles
     */
    @Test
    public void testConstructors2() {
    	assertThrows(IllegalStateException.class, () -> {
    		new BattleshipController(false);
    	});
    	// The turn should always start at one regardless of which ever player
    	// the controller represents
    	controller = new BattleshipController(false, 1);
    	assertEquals(1, controller.getCurrentPlayer());
    	controller = new BattleshipController(false, 2);
    	assertEquals(1, controller.getCurrentPlayer());
    }
    
    /**
     * 
     */
    @Test
    public void testRestGameMultiplayer() {
    	controller = new BattleshipController(false, 1);
    	placeFleet(1);
        controller.setPlayerReady(1);
        assertTrue(controller.isFleetComplete(2));
        
        controller.resetGame(false, 1);

        assertFalse(controller.isPlayerReady(1));
        assertFalse(controller.isPlayerReady(2));
        assertFalse(controller.isFleetComplete(1));
        assertTrue(controller.isFleetComplete(2));
        assertEquals(1, controller.getCurrentPlayer());
        assertEquals(0, controller.getWinner());
    }
    
    /**
     * 
     */
    @Test
    public void testAdvanceTurn() {
    	controller = new BattleshipController(false, 1);
    	assertEquals(1, controller.getCurrentPlayer());
    	controller.advanceTurn();
    	assertEquals(2, controller.getCurrentPlayer());
    	controller.advanceTurn();
    	assertEquals(1, controller.getCurrentPlayer());
    }
    
    /**
     * Used to test the controller can be observed (or its internal model)
     * 
     * @author Kevin Arguelles
     */
    @SuppressWarnings("deprecation")
	private class TestObserver implements Observer {
    	/**
    	 * Changes changeMe to 1
    	 * 
    	 * @author Kevin Arguelles
    	 * @param o unused
    	 * @param arg unused
    	 */
		@Override
		public void update(Observable o, Object arg) {
			changeMe = 1;
		}
    }
    
    private int changeMe = 0;
    
    /**
     * Tests that the controller's internal model can be monitored for change
     * by adding an observer.
     * 
     * @author Kevin Arguelles
     */
    @Test
    public void testAddObserver() {
    	TestObserver observer = new TestObserver();
    	controller.addObserver(observer);
    	placeFleet(1);
    	assertEquals(1, changeMe);
    }
}
  