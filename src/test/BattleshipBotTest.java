package test;
import controller.BattleshipController;
import controller.BattleshipBot;
import controller.BattleshipBot.DifficultyEnum;
import model.BattleshipModel;
import model.BattleshipModel.ShotResult;
import model.OrientationEnum;
import model.ShipEnum;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.Test;

/**
 * Test suite tests bot's placement, bot's probing, bot's neighbor hunting,
 * and thousands of complete games to check for any errors in the bot code.
 * @author Gabriel Lopez
 */

public class BattleshipBotTest {

	/** Controller used for testing. */
    private BattleshipController controller;
    /** Used for reproducibility in Bot actions. */
    private Random random = new Random(335);
    
    /**
     * Places all five ships for a player.
     *
     * @param player player receiving the ships
     * @author Ethan
     */
    private void placeFleetTogether(int player) {
        for (int i = 0; i < ShipEnum.values().length; i++) {
            assertTrue(controller.placeShip(
                    player,
                    ShipEnum.values()[i],
                    new int[] {0, i},
                    OrientationEnum.EAST));
        }
    }
    
    /**
     * Places all five ships for a player in random locations
     * 
     * Note this is the same code the bot uses to place a ship.
     * @param player the player whose board is being set (ie 1)
     * @param seed seed from Random number generator
     */
    private void placeFleetRandom(int player, int seed) {
    	Random rand = new Random();
    	rand.setSeed(seed);
    	
		int shipsPlaced = 0;
		int[] coord;
		ShipEnum ship;
		OrientationEnum orientation;
		
		// place all 5 ships
		while(shipsPlaced < ShipEnum.values().length) {
			coord = new int[2];
			coord[0] = rand.nextInt(10);
    		coord[1] = rand.nextInt(10);
			// get ship in shipArr to place
			ship = ShipEnum.values()[shipsPlaced];
			orientation = OrientationEnum.values()[rand.nextInt(OrientationEnum.values().length)];
			
			// check if a valid placement, if so place
			if(controller.placeShip(1, ship, coord, orientation) == true) {
				shipsPlaced++;
			}
		}
		// ready player after placing all ships
		controller.setPlayerReady(1);
	}
    
    /**
     * Tests placing ships and declaring readiness.
     * 
     * Also tests that all placements (in this test) are different.
     */
    @Test
    public void testPlacement() {
    	ArrayList<String> loggedBoards = new ArrayList<>();
    	
    	Random rand = new Random();
    	for(int i = 1; i <= 100; i++) {
    		rand.setSeed(i);
    		controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.NORMAL, rand);
    	
	        placeFleetTogether(1);
	        assertTrue(controller.isFleetComplete(1));
	        controller.setPlayerReady(1);
	
	        controller.botPlaceShips();
	        String curBoard = controller.getBoard(2).strShipBoard();
	        for(String board : loggedBoards) {
	        	assertFalse(board.equals(curBoard));
	        }
	        loggedBoards.add(curBoard);
	
	        assertTrue(controller.isPlayerReady(2));
	        assertTrue(controller.isFleetComplete(2));
	        assertTrue(controller.didGameStart());
    	}
    	

    }
    
    /**
     * Tests checkerboard helper functions for Mark Rober's Algorithm
     */
    @Test
    public void testCheckerboards() {
    	controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.NORMAL, random);
    	BattleshipBot bot = controller.getBot();
    	
    	String twoCheckerboard = "X-X-X-X-X-\n-X-X-X-X-X\n" +
    			"X-X-X-X-X-\n-X-X-X-X-X\n" + "X-X-X-X-X-\n-X-X-X-X-X\n" +
    			"X-X-X-X-X-\n-X-X-X-X-X\n" + "X-X-X-X-X-\n-X-X-X-X-X";
    	String threeCheckerboard = "X--X--X--X\n-X--X--X--\n--X--X--X-\n" +
    			"X--X--X--X\n-X--X--X--\n--X--X--X-\n" + "X--X--X--X\n-X--X--X--\n--X--X--X-\n" +
    			"X--X--X--X";
    	String fourCheckerboard = "X---X---X-\n-X---X---X\n--X---X---\n---X---X--\n" +
    			"X---X---X-\n-X---X---X\n--X---X---\n---X---X--\n" + "X---X---X-\n-X---X---X";
    	String fiveCheckerboard = "X----X----\n-X----X---\n--X----X--\n---X----X-\n----X----X\n" +
    			"X----X----\n-X----X---\n--X----X--\n---X----X-\n----X----X";
    	
    	assertEquals(bot.testGetCheckerboard(2), twoCheckerboard);
    	assertEquals(bot.testGetCheckerboard(3), threeCheckerboard);
    	assertEquals(bot.testGetCheckerboard(4), fourCheckerboard);
    	assertEquals(bot.testGetCheckerboard(5), fiveCheckerboard);
    }
    
    /**
     * Tests random probe calculations in a brand new game
     */
    @Test
    public void testProbes() {
    	controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.NORMAL, random);
    	BattleshipBot bot = controller.getBot();
    	
    	placeFleetTogether(1);
    	controller.setPlayerReady(1);
    	controller.botPlaceShips();
    	
    	String easyProbes = "XXXXXXXXXX\nXXXXXXXXXX\n" + "XXXXXXXXXX\nXXXXXXXXXX\n" +
    			"XXXXXXXXXX\nXXXXXXXXXX\n" + "XXXXXXXXXX\nXXXXXXXXXX\n" + "XXXXXXXXXX\nXXXXXXXXXX";
    	
    	String normalProbes = "X-X-X-X-X-\n-X-X-X-X-X\n" +
    			"X-X-X-X-X-\n-X-X-X-X-X\n" + "X-X-X-X-X-\n-X-X-X-X-X\n" +
    			"X-X-X-X-X-\n-X-X-X-X-X\n" + "X-X-X-X-X-\n-X-X-X-X-X";
    	
    	String hardProbes = "XXXXX-----\n" + "XXXX------\n" + "XXX-------\n" + 
    	"XXX-------\n" + "XX--------\n" +
    			"----------\n----------\n----------\n----------\n----------";
    	
    	assertEquals(bot.testValidProbes(DifficultyEnum.EASY),easyProbes);
    	assertEquals(bot.testValidProbes(DifficultyEnum.NORMAL),normalProbes);
    	assertEquals(bot.testValidProbes(DifficultyEnum.HARD),hardProbes);
    }
    
    /**
     * Tests in 200 games that after the first hit the bot always neighbor hunts
     * for at least 2 more shots after (unless a ship is sunk)
     */
    @Test
    public void testNeighborHunting() {
    	Random rand = new Random();
    	for(int gameSeed = 1; gameSeed <= 200; gameSeed++) {
    		rand.setSeed(gameSeed);
    		controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.NORMAL, rand);
    		BattleshipBot bot = controller.getBot(); 
    	
	        placeFleetRandom(1, gameSeed);	
	        controller.botPlaceShips();
	        int[] firstHit = null;
	        int[] followShot = null;
	        ShotResult followShotResult = null;
	        
	        boolean stopTest = false;
	        
	        for(int i = 0; i < 10; i++) {
	        	for(int j = 0; j < 10; j++) {
	        		controller.makeShot(1, i, j);
	        		ShotResult botResult = controller.botMakeShot();
	        		if(botResult == ShotResult.SUNK) {
	        			stopTest = true;
	        		}
	        		
	        		else if(followShot != null) {
	        			int[] nextFollowShot = bot.testGetPrevGuess();
	        			
	        			if(followShotResult == ShotResult.HIT) {
	        				int[] up1 = {followShot[0], followShot[1]-1};
		        			int[] down1 = {followShot[0], followShot[1]+1};
		        			int[] left1 = {followShot[0]-1, followShot[1]};
		        			int[] right1 = {followShot[0]+1, followShot[1]};
		        			
		        			int[] up2 = {bot.testGetCurOrigin()[0], bot.testGetCurOrigin()[1]-1};
		        			int[] down2 = {bot.testGetCurOrigin()[0], bot.testGetCurOrigin()[1]+1};
		        			int[] left2 = {bot.testGetCurOrigin()[0]-1, bot.testGetCurOrigin()[1]};
		        			int[] right2 = {bot.testGetCurOrigin()[0]+1, bot.testGetCurOrigin()[1]};
	        				
	        				assertTrue(Arrays.equals(nextFollowShot, up1) || Arrays.equals(nextFollowShot, down1) ||
	        					Arrays.equals(nextFollowShot, left1) || Arrays.equals(nextFollowShot, right1) ||
	        							Arrays.equals(nextFollowShot, up2) || Arrays.equals(nextFollowShot, down2) ||
	    	        					Arrays.equals(nextFollowShot, left2) || Arrays.equals(nextFollowShot, right2));
	        			} 
	        			else if(followShotResult == ShotResult.MISS) {
	        				int[] up = {bot.testGetCurOrigin()[0], bot.testGetCurOrigin()[1]-1};
		        			int[] down = {bot.testGetCurOrigin()[0], bot.testGetCurOrigin()[1]+1};
		        			int[] left = {bot.testGetCurOrigin()[0]-1, bot.testGetCurOrigin()[1]};
		        			int[] right = {bot.testGetCurOrigin()[0]+1, bot.testGetCurOrigin()[1]};
		        			
		        			assertTrue(Arrays.equals(nextFollowShot, up) || Arrays.equals(nextFollowShot, down) ||
		        					Arrays.equals(nextFollowShot, left) || Arrays.equals(nextFollowShot, right));
	        			}
	        			
	        			
	        			stopTest = true;
	        		}
	        		
	        		else if(firstHit != null) {
	        			followShot = bot.testGetPrevGuess();
	        			followShotResult = botResult;
	        			int[] up = {firstHit[0], firstHit[1]-1};
	        			int[] down = {firstHit[0], firstHit[1]+1};
	        			int[] left = {firstHit[0]-1, firstHit[1]};
	        			int[] right = {firstHit[0]+1, firstHit[1]};
	        			
	        			assertTrue(Arrays.equals(followShot, up) || Arrays.equals(followShot, down) ||
	        					Arrays.equals(followShot, left) || Arrays.equals(followShot, right));
	        			
	        			if(followShotResult == ShotResult.SUNK) {
	        				stopTest = true;
	        			}
	        		}
	        		
	        		else if(botResult == ShotResult.HIT) {
	        			firstHit = bot.testGetPrevGuess();
	        			assertTrue(Arrays.equals(bot.testGetPrevGuess(), bot.testGetCurOrigin()));
	        			assertTrue(Arrays.equals(bot.testGetPrevGuess(), bot.testGetPrevHit()));
	        		}
	        		
	        		if(stopTest) {
	        			break;
	        		}
	        	}
	        	if(stopTest) {
	        		break;
	        	}
	        }
	

    	}
    }
   
   /**
    * Tests 3000 games of each difficulty level to check for any 
    * crashes.
    * 
    * Note: this test was responsible for finding many bugs that have
    * since been fixed!
    */
   @Test
   public void testManyGames() {
	   Random rand = new Random();
	   for(int gameSeed = 1; gameSeed <= 3000; gameSeed++) {
		   rand.setSeed(gameSeed);
		   controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.EASY, rand);
		   BattleshipBot bot = controller.getBot();
		   
		   placeFleetRandom(1, gameSeed);
	       assertTrue(controller.isFleetComplete(1));
	       controller.botPlaceShips();
	       assertTrue(controller.isPlayerReady(2));
	       assertTrue(controller.isFleetComplete(2));
	       assertTrue(controller.didGameStart());
	       
	       boolean stopGame = false;
	       	       
	       for (int i = 0; i < 10; i++) {
	    	   for(int j = 0; j < 10; j++) {
	    		   ShotResult playerResult = controller.makeShot(1, i, j);
	    		   if(controller.isGameOver()) {
	    			   assertEquals(playerResult, ShotResult.WIN);
	    			   assertEquals(controller.getWinner(), 1);
	    			   stopGame = true;
	    			   break;
	    		   }
	    		   
	    		   ShotResult botResult = controller.botMakeShot();
	    		   if(botResult == ShotResult.HIT || botResult == ShotResult.SUNK || botResult == ShotResult.WIN) {
	    			   assertTrue(controller.wasHit(2, bot.testGetPrevGuess()[0], bot.testGetPrevGuess()[1]));
	    		   }
	    		   
	    		   if(controller.isGameOver()) {
	    			   assertEquals(botResult, ShotResult.WIN);
	    			   assertEquals(controller.getWinner(), 2);
	    			   stopGame = true;
	    			   break;
	    		   }
	    		   
	    	   }
	    	   if(stopGame) {
	    		   break;
	    	   }
	       }

	       assertTrue(controller.isGameOver());
		   
	   }
	   
	   for(int gameSeed = 1; gameSeed <= 3000; gameSeed++) {
		   rand.setSeed(gameSeed);
		   controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.NORMAL, rand);
		   BattleshipBot bot = controller.getBot();
		   
		   placeFleetRandom(1, gameSeed);
	       assertTrue(controller.isFleetComplete(1));
	       controller.botPlaceShips();
	       assertTrue(controller.isPlayerReady(2));
	       assertTrue(controller.isFleetComplete(2));
	       assertTrue(controller.didGameStart());
	       
	       boolean stopGame = false;
	       
	       for (int i = 0; i < 10; i++) {
	    	   for(int j = 0; j < 10; j++) {
	    		   ShotResult playerResult = controller.makeShot(1, i, j);
	    		   if(controller.isGameOver()) {
	    			   assertEquals(playerResult, ShotResult.WIN);
	    			   assertEquals(controller.getWinner(), 1);
	    			   stopGame = true;
	    			   break;
	    		   }
	    		   
	    		   ShotResult botResult = controller.botMakeShot();
	    		   if(botResult == ShotResult.HIT || botResult == ShotResult.SUNK || botResult == ShotResult.WIN) {
	    			   assertTrue(controller.wasHit(2, bot.testGetPrevGuess()[0], bot.testGetPrevGuess()[1]));
	    		   }
	    		   
	    		   if(controller.isGameOver()) {
	    			   assertEquals(botResult, ShotResult.WIN);
	    			   assertEquals(controller.getWinner(), 2);
	    			   stopGame = true;
	    			   break;
	    		   }
	    		   
	    	   }
	    	   if(stopGame) {
	    		   break;
	    	   }
	       }

	       assertTrue(controller.isGameOver());
		   
	   }
	   
	   for(int gameSeed = 1; gameSeed <= 3000; gameSeed++) {
		   rand.setSeed(gameSeed);
		   controller = new BattleshipController(new BattleshipModel(true), DifficultyEnum.HARD, rand);	   
		   BattleshipBot bot = controller.getBot();
		   
		   placeFleetRandom(1, gameSeed);
	       assertTrue(controller.isFleetComplete(1));
	       controller.botPlaceShips();
	       assertTrue(controller.isPlayerReady(2));
	       assertTrue(controller.isFleetComplete(2));
	       assertTrue(controller.didGameStart());
	       
	       int turnCount = 0;
	       boolean stopGame = false;
	       
	       for (int i = 0; i < 10; i++) {
	    	   for(int j = 0; j < 10; j++) {
	    		   ShotResult playerResult = controller.makeShot(1, i, j);
	    		   if(controller.isGameOver()) {
	    			   assertEquals(playerResult, ShotResult.WIN);
	    			   assertEquals(controller.getWinner(), 1);
	    			   stopGame = true;
	    			   break;
	    		   }
	    		   
	    		   ShotResult botResult = controller.botMakeShot();
	    		   if(botResult == ShotResult.HIT || botResult == ShotResult.SUNK || botResult == ShotResult.WIN) {
	    			   assertTrue(controller.wasHit(2, bot.testGetPrevGuess()[0], bot.testGetPrevGuess()[1]));
	    		   }
	    		   
	    		   turnCount++;
	    		   if(controller.isGameOver()) {
	    			   assertEquals(botResult, ShotResult.WIN);
	    			   assertEquals(controller.getWinner(), 2);
	    			   stopGame = true;
	    			   break;
	    		   }
	    		   
	    	   }
	    	   if(stopGame) {
	    		   break;
	    	   }
	       }
	       
	       assertEquals(turnCount, 17);
	       assertTrue(controller.isGameOver());
	   }
	  
   }

}
