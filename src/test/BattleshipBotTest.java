package test;
import controller.BattleshipController;
import controller.BattleshipBot;
import controller.BattleshipBot.DifficultyEnum;
import model.BattleshipModel;
import model.OrientationEnum;
import model.ShipEnum;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Random;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Basic tests play an entire game from start to finish.
 * @author Gabriel Lopez
 */

class BattleshipBotTest {

	/** Controller used for testing. */
    private BattleshipController controller;
    /** Used for reproducibility in Bot actions. */
    private Random random = new Random(335);
    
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
     * Tests placing ships and declaring readiness.
     */
    @Test
    public void testPlacement() {
    	Random rand = new Random();
    	for(int i = 1; i <= 100; i++) {
    		rand.setSeed(i);
    		controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.EASY);
    	
	        placeFleet(1);
	        assertTrue(controller.isFleetComplete(1));
	        controller.setPlayerReady(1);
	
	        controller.botPlaceShips();
	
	        assertTrue(controller.isPlayerReady(2));
	        assertTrue(controller.isFleetComplete(2));
	        assertTrue(controller.didGameStart());
    	}
    	

    }
    
    /**
    * Tests shooting and retrieving game information.
    */
   @Test
   public void testShootingEasy() {
	   controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.EASY, random);	   
	   
	   placeFleet(1);
       assertTrue(controller.isFleetComplete(1));
       controller.setPlayerReady(1);

       controller.botPlaceShips();

       assertTrue(controller.isPlayerReady(2));
       assertTrue(controller.isFleetComplete(2));
       assertTrue(controller.didGameStart());
       
       assertTrue(controller.didGameStart());

       for (int i = 0; i < 10; i++) {
    	   for(int j = 0; j < 10; j++) {
    		   controller.makeShot(1, i, j);
    		   controller.botMakeShot();
    		   if(controller.isGameOver()) {
    			   return;
    		   }
    	   }
       }
       
   }
   
   /**
    * Tests shooting and retrieving game information.
    */
   @Test
   public void testShootingNormal() {
	   controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.NORMAL, random);	   
	   
	   placeFleet(1);
       assertTrue(controller.isFleetComplete(1));
       controller.setPlayerReady(1);

       controller.botPlaceShips();

       assertTrue(controller.isPlayerReady(2));
       assertTrue(controller.isFleetComplete(2));
       assertTrue(controller.didGameStart());
       
       assertTrue(controller.didGameStart());

       for (int i = 0; i < 10; i++) {
    	   for(int j = 0; j < 10; j++) {
    		   controller.makeShot(1, i, j);
    		   controller.botMakeShot();
    		   if(controller.isGameOver()) {
    			   return;
    		   }
    	   }
       }
       
   }
   
   /**
    * Tests shooting and retrieving game information.
    */
   @Test
   public void testShootingHard() {
	   controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.HARD, random);	   
	   
	   placeFleet(1);
       assertTrue(controller.isFleetComplete(1));
       controller.setPlayerReady(1);

       controller.botPlaceShips();

       assertTrue(controller.isPlayerReady(2));
       assertTrue(controller.isFleetComplete(2));
       assertTrue(controller.didGameStart());
       
       assertTrue(controller.didGameStart());

       for (int i = 0; i < 10; i++) {
    	   for(int j = 0; j < 10; j++) {
    		   controller.makeShot(1, i, j);
    		   controller.botMakeShot();
    		   if(controller.isGameOver()) {
    			   return;
    		   }
    	   }
       }
       
   }

}
