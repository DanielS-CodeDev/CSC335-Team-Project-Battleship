package controller;
import model.BattleshipModel.ShotResult;
import model.BattleshipShip;
import model.ShipEnum;
import model.OrientationEnum;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Random;

/**
 * Class defines the algorithms for single player bot opponent to place
 * its ships and make its shots.
 * 
 * There are three different algorithms for the bot to make a shot
 * depending on its given difficulty level, EASY, NORMAL, or HARD.
 * In easy mode the bot shoots at completely random locations and 
 * does neighbor hunting after a hit. In normal mode the bot shoots
 * in a random checkerboard pattern and does neighbor hunting after
 * a hit. In hard mode the bot cheats and only shoots at the player's
 * ships. For placing ships, the bot always just randomly places their
 * ships. In all methods, the bot is Player 2.
 * @author Gabriel Lopez
 */
public class BattleshipBot {
	
	/** Three difficulty levels. */
    public enum DifficultyEnum {
        EASY, NORMAL, HARD
    }
	
    // controller which bot shoots and places ships on
	private BattleshipController controller;
	// difficulty passed into bot from constructor
	private DifficultyEnum difficulty;
	
	// array of 5 ShipEnums used in game
	private ShipEnum[] shipArr = ShipEnum.values();
	// array of 4 OrientationEnums used for rotating ship
	private OrientationEnum[] orientationArr = OrientationEnum.values();
	
	// default random number generator
	private Random random = new Random();
	
	// minProbe is the length of the smallest ship remaining, starts at 2
	private int minProbe = 2;
	// list of coordinates to randomly hit when no ship is currently known
	private ArrayList<int[]> validProbes;
	// list of every coordinate holding a sunk ship
	private ArrayList<int[]> sunkCoords = new ArrayList<>();
	// size of rows and cols of board
	private static int BOARDSIZE = 10;
	// player number for bot - bot is always Player 2
	private static int BOTNUM = 2;
	
	// the coordinate of the first hit on a new found ship
	private int[] curOrigin = null;
	// the coordinate of the last shot made
	private int[] prevGuess = null;
	// the coordinate of the last hit registered
	private int[] prevHit = null;
	// if currently neighbor hunting and not probing, describes direction of neighbor hunting
	private OrientationEnum curDirection;
	// list of ship lengths which are still being hunted
	private ArrayList<Integer> remainingShipLengths = new ArrayList<>();
	
	/**
	 * Constructor sets controller, difficulty, and remainingShipLengths fields.
	 * 
	 * @param controller instance of BattleshipController which BattleshipBot will
	 * manipulate
	 * @param difficulty EASY, NORMAL, or HARD difficulty setting affects which
	 * squares the bot attacks
	 */
	protected BattleshipBot(BattleshipController controller, DifficultyEnum difficulty) {
		this.controller = controller;
		this.difficulty = difficulty;
		// add the lengths of every ship
		remainingShipLengths.add(2);
		remainingShipLengths.add(3);
		remainingShipLengths.add(3);
		remainingShipLengths.add(4);
		remainingShipLengths.add(5);
	}
	
	/**
	 * Constructor sets controller, difficulty, and remainingShipLengths fields,
	 * along with setting the random number generator to rand.
	 * 
	 * @param controller instance of BattleshipController which BattleshipBot will
	 * manipulate
	 * @param difficulty EASY, NORMAL, or HARD difficulty setting affects which
	 * squares the bot attacks
	 * @param rand an instance of Random used for unit testing
	 */
	public BattleshipBot(BattleshipController controller, DifficultyEnum difficulty, Random rand) {
		this(controller, difficulty);
		this.random = rand;
	}
	
	
	/**
	 * This method places all the bot's ships on its board using
	 * random placement.
	 * 
	 * Uses chooseRandomSquare() and chooseRandomDirection() helper methods
	 * for figuring out where to place its ships. When done, calls on 
	 * controller.setPlayerReady(2) to ready up in the game.
	 */
	protected void botPlaceShips() {
		int shipsPlaced = 0;
		int[] coord;
		ShipEnum ship;
		OrientationEnum orientation;
		
		while(shipsPlaced < shipArr.length) {
			coord = chooseRandomSquare();
			ship = shipArr[shipsPlaced];
			orientation = chooseRandomDirection();
			
			if(controller.placeShip(BOTNUM, ship, coord, orientation) == true) {
				shipsPlaced++;
			}
		}
		
		controller.setPlayerReady(BOTNUM);
		
	}
	
	/**
	 * Returns a randomly generated int[] array with an x and y value representing
	 * a coordinate on the board.
	 * @return an int array with an x and y value between 0 and 9 inclusive
	 */
	private int[] chooseRandomSquare() {
		int[] result = new int[2];
		result[0] = random.nextInt(BOARDSIZE);
		result[1] = random.nextInt(BOARDSIZE);
		return result;
	}
	
	/**
	 * Helper method to randomly select one of four OrientationEnums
	 * @return a random OrientationEnum
	 */
	private OrientationEnum chooseRandomDirection() {
		return orientationArr[random.nextInt(orientationArr.length)];
	}
	
	
	/**
	 * Main method for calling the bot to make a shot.
	 * 
	 * Can make two different types of shots: a randomProbe() or
	 * a followUpShot(). Probe updates validProbes and updates curOrigin.
	 * Both types of shots update prevGuess. For both, if
	 * a HIT is recorded prevHit is updated. For both, if a SUNK is
	 * recorded, the coordinates of the sunk ship are added to sunkCoords,
	 * minProbe is updated, and curOrigin is updated.
	 * 
	 * @return the ShotResult of the last shot made- MISS, HIT, SUNK, WIN
	 */
	protected ShotResult botMakeShot() {
		ShotResult result;
		
		// if no current damaged ships
		if(curOrigin == null) {
			// update list of valid random probes
			calculateProbes(difficulty);
			// make random shot, update prevGuess
			result = randomProbe();
			System.out.println("Just called randomProbe()");
			// updates curOrigin if HIT
			calculateCurOrigin();
		} else {
			// if curOrigin was just hit, set curDirection to null so followUpShot calculates new curDirection
			if(curOrigin[0] == prevHit[0] && curOrigin[1] == prevHit[1]) {
				curDirection = null;
			} 
			// uses curDirection and prevHit to make next shot on damaged ship
			result = followUpShot();
			System.out.println("Just called followUpShot()");
		}
		
		//System.out.println(controller.getBoard(BOTNUM).strHitMap());
		if(curOrigin == null) {
			System.out.println("curOrigin is null");
		} else {
			System.out.println("curOrigin is " + String.valueOf(curOrigin[0]) + ", " + String.valueOf(curOrigin[1]));
		}
		if(prevGuess == null) {
			System.out.println("prevGuess is null");
		} else {
			System.out.println("prevGuess is " + String.valueOf(prevGuess[0]) + ", " + String.valueOf(prevGuess[1]));
		}
		if(prevHit == null) {
			System.out.println("prevHit is null");
		} else {
			System.out.println("prevHit is " + String.valueOf(prevHit[0]) + ", " + String.valueOf(prevHit[1]));
		}
		if(curDirection == null) {
			System.out.println("curDirection is null");
		} else {
			System.out.println("curDirection is " + curDirection.name());
		}
		System.out.println("Shot Result is " + result.name());
		System.out.println();
		
		// update prevHit if needed
		if(result == ShotResult.HIT || result == ShotResult.SUNK) {
			prevHit = prevGuess;
		}
		// handle if a ship was just sunk
		if(result == ShotResult.SUNK) {
			// update remainingShipLengths, add the coords of sunk ship to sunkCoords
			addSunkCoords();
			System.out.println("These coordinates were just added to sunkCoords");
			for(int[] coord : sunkCoords) {
				System.out.println("(" + String.valueOf(coord[0]) + ", " + String.valueOf(coord[1]) + ")");
			}
			// update minProbe
			calculateMinProbe();
			// update curOrigin if another ship is currently damaged, null if no damaged ships
			calculateCurOrigin();
		}
		
		return result;
	}
	
	/**
	 * Picks a random coord from validProbes and makes a shot at those coords.
	 * 
	 * This method also sets prevGuess to the coords which were just shot.
	 * @return ShotResult of the random probe shot
	 */
	private ShotResult randomProbe() {
		int shotIndex = random.nextInt(validProbes.size());
		int[] shotCoords = validProbes.get(shotIndex);
		prevGuess = shotCoords;
		// CHECK X AND Y COORDS
		return controller.makeShot(BOTNUM, shotCoords[0], shotCoords[1]);
	}
	
	/**
	 * Sets validProbes list of coords based on difficulty field and current
	 * BattleshipBoard configuration
	 * 
	 * Calls on calculateProbesEasy(), calculateProbesNormal(), or calculateProbesHard()
	 * depending on the difficulty parameter passed in.
	 * @param level Difficutly of bot determines how it probes, can be EASY, NORMAL,
	 * or HARD
	 */
	private void calculateProbes(DifficultyEnum level) {
		if(level == DifficultyEnum.EASY) {
			calculateProbesEasy();
		}
		if(level == DifficultyEnum.NORMAL) {
			calculateProbesNormal();
		}
		
		if(level == DifficultyEnum.HARD) {
			calculateProbesHard();
		}
	}
	
	/**
	 * Updates validProbes for EASY BattleshipBot.
	 * 
	 * All squares which have not been guessed yet are added 
	 * to the validProbes list.
	 */
	private void calculateProbesEasy() {
		validProbes = new ArrayList<int[]>();
		for(int i = 0; i < BOARDSIZE; i++) {
			for(int j = 0; j < BOARDSIZE; j++) {
				// check is in bounds and unguessed
				if(squareIsUnguessed(i, j)) {
					int[] toAdd = {i, j};
					validProbes.add(toAdd);
				}
			}
		}
	}
	
	/**
	 * Updates validProbes for NORMAL BattleshipBot.
	 * 
	 * All squares which have not been guessed yet, are capable of holding
	 * a ship, and are a multiple of minProbe (aka follows Mark Rober checkerboard
	 * pattern) are added to the validProbes list.
	 */
	private void calculateProbesNormal() {
		validProbes = new ArrayList<int[]>();
		for(int[] coord : getCheckerboard()) {
			int x = coord[0];
			int y = coord[1];
			if(squareIsUnguessed(x, y) && probeIsPossible(x, y)) {
				int[] toAdd = {x, y};
				
				//System.out.println("index value: " + String.valueOf(index));
				//System.out.println("minProbe value: " + String.valueOf(minProbe));
				//System.out.println("index % minProbe = " + String.valueOf(index%minProbe));
				System.out.println("adding: " + String.valueOf(x) + ", " + String.valueOf(y));
				
				validProbes.add(toAdd);
			}
		}
		
		/*
		int index = 0;
		for(int i = 0; i < BOARDSIZE; i++) {
			for(int j = 0; j < BOARDSIZE; j++) {
				// check only for multiples of minProbe
				if(index % minProbe == 0) {
					// check is in bounds, unguessed, and could hold a ship in it
					if(squareIsUnguessed(i, j) && probeIsPossible(i, j)) {
						int[] toAdd = {i, j};
						
						//System.out.println("index value: " + String.valueOf(index));
						//System.out.println("minProbe value: " + String.valueOf(minProbe));
						//System.out.println("index % minProbe = " + String.valueOf(index%minProbe));
						System.out.println("adding: " + String.valueOf(i) + ", " + String.valueOf(j));
						
						validProbes.add(toAdd);
					}	
				}
				index++;
			}
		}
		*/
	}
	
	/**
	 * Updates validProbes of HARD BattleshipBot.
	 * 
	 * All squares which are unguessed and currently contain a ship in them
	 * are added to the validProbes list. 
	 */
	private void calculateProbesHard() {
		validProbes = new ArrayList<int[]>();
		for(int i = 0; i < BOARDSIZE; i++) {
			for(int j = 0; j < BOARDSIZE; j++) {
				// check square has ship in it and is unguessed
				// check that x and y coords work here!
				//UPDATE changing i and j order
				if(controller.getBoard(1).getShipGrid().get(j).get(i) != null &&
						controller.getTrackingBoard(BOTNUM)[j][i] == '-') {
					int[] toAdd = {i, j};
					validProbes.add(toAdd);
				}
			}
		}
	}
	
	/**
	 * Helper method which returns true/false depending on if the square
	 * at (x,y) could have a ship on it or not.
	 * 
	 * Using minProbe, checks if there are enough empty squares around
	 * (x,y) such that the smallest remaining ship could be placed over
	 * the square at (x,y).
	 * 
	 * @param x x coordinate of square to be probed
	 * @param y y coordinate of square to be probed
	 * @return true if square could contain a ship, false otherwise
	 */
	private boolean probeIsPossible(int x, int y) {
		int horizontalDistance = 1;
		int verticalDistance = 1;
		int i;
				
		//vertical check
		int newX = x;
		int newY = y-1;
		for(i = 1; i < minProbe; i++) {
			// this function checks for inbounds unguessed squares
			if(!squareIsUnguessed(newX, newY)) {
				break;
			}
			verticalDistance++;
			if(verticalDistance == minProbe) {
				return true;
			}
			newY--;
		}
		newY = y+1;
		for(i = 1; i < minProbe; i++) {
			if(!squareIsUnguessed(newX, newY)) {
				break;
			}
			verticalDistance++;
			if(verticalDistance == minProbe) {
				return true;
			}
			newY++;
		}
		
		// horizontal check
		newX = x-1;
		newY = y;
		for(i = 1; i < minProbe; i++) {
			if(!squareIsUnguessed(newX, newY)) {
				break;
			}
			horizontalDistance++;
			if(horizontalDistance == minProbe) {
				return true;
			}
			newX--;
		}
		newX = x+1;
		for(i = 1; i < minProbe; i++) {
			if(!squareIsUnguessed(newX, newY)) {
				break;
			}
			horizontalDistance++;
			if(horizontalDistance == minProbe) {
				return true;
			}
			newX++;
		}
		return false;
	}
	

	/**
	 * Picks a coord which is directly next to the square which was just hit then
	 * makes a shot at those coords.
	 * 
	 * This method sets prevGuess to the coords which were just shot. It also calls on
	 * getNextShot() which can reverse curDirection (e.g. NORTH becomes SOUTH). If
	 * getNextShot() returns null, this means that one or more ships were placed next
	 * to one another, and now a new direction starting from curOrigin needs to be made.
	 * @return ShotResult of the follow up shot
	 */
	private ShotResult followUpShot() {
		// curDirection null if curOrigin was the last square to be hit
		if(curDirection == null) {
			ArrayList<OrientationEnum> possibleDirections = getPossibleDirections(curOrigin[0], curOrigin[1]);
			curDirection = possibleDirections.get(random.nextInt(possibleDirections.size()));
		}
		// make shot in curDirection or opposite of curDirection in line with prevHit
		int [] coords = getNextShot(prevHit, curDirection);
		// if following curDirection lead to dead end, go back to curOrigin with new direction
		if(coords == null) {
			ArrayList<OrientationEnum> possibleDirections = getPossibleDirections(curOrigin[0], curOrigin[1]);
			curDirection = possibleDirections.get(random.nextInt(possibleDirections.size()));
			coords = getNextShot(curOrigin, curDirection);
		}
		// update prevGuess
		prevGuess = coords;
		// CHECK X AND Y AXIS
		return controller.makeShot(BOTNUM, coords[0], coords[1]);
	}
	
	
	/**
	 * Takes in an x and y coordinate, assumes there is a hit at that coordinate, and returns
	 * a list of possible directions (aka OrientationEnums) to attack next based on surrounding
	 * square availability and what the smallest ship remaining is.
	 * 
	 * @param x x coord of square which was previously hit
	 * @param y y coord of square which was previously hit
	 * @return ArrayList of OrientationEnums describing which directions to perform followUpAttacks
	 * in. NORTH means upward, SOUTH means downward, EAST means right, WEST means left
	 */
	private ArrayList<OrientationEnum> getPossibleDirections(int x, int y) {
		ArrayList<OrientationEnum> result = new ArrayList<OrientationEnum>();
		
		// distances start at 1 to include point at (x,y)
		int horizontalDistance = 1;
		int verticalDistance = 1;
		int i;
		
		// booleans keep track of directions to return
		boolean northPossible = false;
		boolean southPossible = false;
		boolean eastPossible = false;
		boolean westPossible = false;
		
		//vertical check
		int newX = x;
		int newY = y-1;
		for(i = 1; i < minProbe; i++) {
			// this function checks for inbounds unguessed squares
			if(!squareIsUnguessed(newX, newY)) {
				break;
			}
			
			// at least one unguessed square above (x,y) exists
			northPossible = true;
			
			verticalDistance++;
			// enough unguessed squares above (x,y) exist
			if(verticalDistance >= minProbe) {
				break;
			}
			
			// move north
			newY--;
		}
		

		newY = y+1;
		for(i = 1; i < minProbe; i++) {
			if(!squareIsUnguessed(newX, newY)) {
				break;
			}
			// at least one unguessed square below (x,y) exists
			southPossible = true; 
			
			verticalDistance++;
			// enough unguessed squares above/below (x,y) exist
			if(verticalDistance >= minProbe) {
				break;
			}
			// move south
			newY++;
		}
		
		// if ship could exist in north/south direction around (x,y)
		if(verticalDistance >= minProbe) {
			// add possible directions
			if(northPossible) {
				result.add(OrientationEnum.NORTH);
			}
			if(southPossible) {
				result.add(OrientationEnum.SOUTH);
			}
		}
		
		// horizontal check
		newX = x-1;
		newY = y;
		for(i = 1; i < minProbe; i++) {
			if(!squareIsUnguessed(newX, newY)) {
				break;
			}
			// at least one unguessed square left of (x,y) exists
			westPossible = true;
			
			horizontalDistance++;
			// enough unguessed squares left of (x,y) exist
			if(horizontalDistance >= minProbe) {
				break;
			}
			// move left
			newX--;
		}
		

		newX = x+1;
		for(i = 1; i < minProbe; i++) {
			if(!squareIsUnguessed(newX, newY)) {
				break;
			}
			// at least one unguessed square right of (x,y) exists
			eastPossible = true; 
			
			horizontalDistance++;
			// enough unguessed squares left/right of (x,y) exist
			if(horizontalDistance >= minProbe) {
				break;
			}
			// move right
			newX++;
		}
		
		// if ship could exist in east/west direction around (x,y)
		if(horizontalDistance >= minProbe) {
			// add possible directions
			if(westPossible) {
				result.add(OrientationEnum.WEST);
			}
			if(eastPossible) {
				result.add(OrientationEnum.EAST);
			}
		}
		
		return result;
	}
	
	/**
	 * Takes in a coordinate of a location which has been hit, as well as a direction
	 * to make the next shot in, then returns the coordinates of the next shot to make.
	 * 
	 * This method returns the coordinate which is directly next in the direction defined
	 * by the direction OrientationEnum parameter. If that next square is out of bounds or
	 * has been guessed already, curDirection is flipped (e.g. NORTH becomes SOUTH) and the 
	 * next available unguessed square in the new direction is returned. If no unguessed square
	 * is found which is connected to the line of previous guesses, null is returned.
	 * @returns integer array with x and y coord of location to make next shot
	 */
	private int[] getNextShot(int[] lastHit, OrientationEnum direction) {
		int[] result = {lastHit[0], lastHit[1]};
		
		if(direction == OrientationEnum.SOUTH) {
			// check square directly below lastHit
			if(squareIsUnguessed(result[0], result[1]+1)) {
				result[1]++;
				return result;
			}
			// square below lastHit unavailable, flip directions
			curDirection = OrientationEnum.NORTH;
			// find next available square to guess
			for(int i = result[1]-1; i >= 0; i--) {
				// a miss was found, dead end return null
				if(squareIsMissed(result[0], i)) {
					return null;
				}
				// return first available unguessed square
				if(squareIsUnguessed(result[0], i)) {
					result[1] = i;
					return result;
				}
			}
		}
		
		// repeat for other three directions!
		
		else if(direction == OrientationEnum.NORTH) {
			if(squareIsUnguessed(result[0], result[1]-1)) {
				result[1]--;
				return result;
			}
			curDirection = OrientationEnum.SOUTH;
			for(int i = result[1]+1; i < BOARDSIZE; i++) {
				if(squareIsMissed(result[0], i)) {
					return null;
				}
				if(squareIsUnguessed(result[0], i)) {
					result[1] = i;
					return result;
				}
			}
		}
		
		
		else if(direction == OrientationEnum.EAST) {
			if(squareIsUnguessed(result[0]+1, result[1])) {
				result[0]++;
				return result;
			}
			curDirection = OrientationEnum.WEST;
			for(int i = result[0]-1; i >= 0; i--) {
				if(squareIsMissed(i, result[1])) {
					return null;
				}
				if(squareIsUnguessed(i, result[1])) {
					result[0] = i;
					return result;
				}
			}
		}
		
		else if(direction == OrientationEnum.WEST) {
			if(squareIsUnguessed(result[0]-1, result[1])) {
				result[0]--;
				return result;
			}
			curDirection = OrientationEnum.EAST;
			for(int i = result[0]+1; i < BOARDSIZE; i++) {
				if(squareIsMissed(i, result[1])) {
					return null;
				}
				if(squareIsUnguessed(i, result[1])) {
					result[0] = i;
					return result;
				}
			}
		}
		
		// out of bounds was reached in one of the loops, return null
		return null;
	}
	
	/**
	 * Adds all the coordinates of the ship was just sunk and removes the sunk
	 * ship's length from remainingShipLengths list.
	 * 
	 * It is assumed that this method is called just after a ship has been sunk, so
	 * prevGuess will contain a coordinate where the most recently sunk ship was.
	 * This method adds all the coordinates of the sunk ship to the sunkCoords
	 * list.
	 */
	private void addSunkCoords() {	
		// get player 1's board to know info about their ships
		ArrayList<ArrayList<BattleshipShip>> grid = controller.getBoard(1).getShipGrid();
		
		// get the name and length of ship that was sunk last shot
		// UPDATE changing order of grid coords
		String sunkShip = grid.get(prevGuess[1]).get(prevGuess[0]).getShipName();
		int sunkShipLen = grid.get(prevGuess[1]).get(prevGuess[0]).getShipLen();
		
		// remove sunkShipLen from remainingShipLengths
		for(int index = 0; index < remainingShipLengths.size(); index++) {
			if(remainingShipLengths.get(index) == sunkShipLen) {
				remainingShipLengths.remove(index);
				break;
			}
		}
		
		// add all sunk coordinates to sunkCoords
		for(int i = 0; i < BOARDSIZE; i++) {
			for(int j = 0; j < BOARDSIZE; j++) {
				int[] coords = {i, j};
				// if coord belongs to sunk ship, add it to sunkCoords
				// TESTING UPDATE TO i and j order
				if(grid.get(j).get(i) != null && grid.get(j).get(i).getShipName().equals(sunkShip)) {
					sunkCoords.add(coords);
				}
			}
		}
		
	}
	
	/**
	 * Sets curOrigin to the first coordinates which have a confirmed hit on them
	 * which belongs to a ship which has not been sunk yet.
	 * 
	 * Returns null if no damaged unsunk ships exist. Uses sunkCoords to check
	 * if the ship is sunk yet or not.
	 */
	private void calculateCurOrigin() {
		if(difficulty == DifficultyEnum.HARD) {
			curOrigin = null;
			return;
		}
		
		char[][] trackingBoard = controller.getTrackingBoard(BOTNUM);
		for(int i = 0; i < BOARDSIZE; i++) {
			for(int j = 0; j < BOARDSIZE; j++) {
				int[] coords = {i, j};
				
				// check if square has been hit but not sunk
				// UPDATED i and j
				if(trackingBoard[j][i] == 'X') {
					//UPDATED contains compares by reference, use equals instead
					boolean isASunkCoord = false;
					for(int[] sunkCoord : sunkCoords) {
						if(Arrays.equals(sunkCoord, coords)) {
							isASunkCoord = true;
						}
					}
					// only make this curOrigin if it does not belong to a sunk ship
					if(isASunkCoord == false) {
						curOrigin = coords;
						return;
					}
				}
			}
		}
		// no damaged unsunk ship coords exist, enter probing stage
		curOrigin = null;
	}
	
	/**
	 * Updates minProbe to smallest ship length. 
	 * 
	 * Assumes that remainingShipLengths is updated and laid out in ascending order.
	 */
	private void calculateMinProbe() {
		minProbe = remainingShipLengths.get(0);
	}
	
	/**
	 * Helper method returns true if square at (x,y) has not been guessed
	 * yet and is in bounds.
	 * 
	 * @param x x coord on bot's tracking board
	 * @param y y coord on bot's tracking board
	 * @return true if square is unguessed, false otherwise
	 */
	private boolean squareIsUnguessed(int x, int y) {
		if(x >= 0 && x < BOARDSIZE && y >= 0 && y < BOARDSIZE) {
			// UPDATED x and y
			if(controller.getTrackingBoard(BOTNUM)[y][x] == '-') {
				return true;
			}
		}
		return false;
	}
	
	/**
	 * Helper method returns true if square at (x,y) has been guessed and
	 * marked as a miss and is in bounds.
	 * 
	 * @param x x coord on bot's tracking board
	 * @param y y coord on bot's tracking board
	 * @return true if square marked as missed, false otherwise
	 */
	private boolean squareIsMissed(int x, int y) {
		if(x >= 0 && x < BOARDSIZE && y >= 0 && y < BOARDSIZE) {
			// UPDATED x and y
			if(controller.getTrackingBoard(BOTNUM)[y][x] == 'O') {
				return true;
			}
		}
		return false;
	}
	
	private ArrayList<int[]> getCheckerboard() {
		ArrayList<int[]> result = new ArrayList<>();
		int[] curPoint = {0, 0};
		while(curPoint[0] < BOARDSIZE) {
			result.addAll(getDiagonalLine(curPoint[0], curPoint[1]));
			curPoint[0] += minProbe;
		}
		curPoint[0] = 0;
		curPoint[1] = minProbe;
		while(curPoint[1] < BOARDSIZE) {
			result.addAll(getDiagonalLine(curPoint[0], curPoint[1]));
			curPoint[1] += minProbe;
		}
		return result;
	}
	
	private ArrayList<int[]> getDiagonalLine(int x, int y) {
		ArrayList<int[]> result = new ArrayList<>();
		while(x < BOARDSIZE && y < BOARDSIZE) {
			int[] toAdd = {x, y};
			result.add(toAdd);
			x++;
			y++;
		}
		return result;
	}
	
}
