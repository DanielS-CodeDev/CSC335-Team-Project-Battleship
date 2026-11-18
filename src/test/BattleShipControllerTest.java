package test;

import static org.junit.jupiter.api.Assertions.*;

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
        controller = new BattleshipController();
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

        BattleshipModel model = new BattleshipModel();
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
    public void testReset() {
        placeFleet(1);
        controller.setPlayerReady(1);

        controller.resetGame();

        assertFalse(controller.isPlayerReady(1));
        assertFalse(controller.isFleetComplete(1));

        assertEquals(1, controller.getCurrentPlayer());
        assertEquals(0, controller.getWinner());
    }
}
  