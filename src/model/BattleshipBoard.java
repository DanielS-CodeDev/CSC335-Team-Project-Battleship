package model;
import java.util.ArrayList;

/**
 * Place's ships onto a board and has the player's radar for the guesses
 * against another player.
 * 
 * @author Daniel Shapiro
 * @version 1.0
 */
public class BattleshipBoard {
	
	/**
	 * Constant for the board's width.
	 */
	private static final int BOARD_WIDTH = 10;
	
	/**
	 * Constant for the board's height.
	 */
	private static final int BOARD_HEIGHT = 10;
	
	/**
	 * Hold's references to {@link model.BattleshipShip} objects as the user's
	 * board.
	 * 
	 * <p>If a ship is not placed then null is in the cell of the board. If a
	 * ship is in a cell and spans many cells. Those cells that the ship spans
	 * will all have reference's to the same ship object.
	 */
	private ArrayList<ArrayList<BattleshipShip>> shipGrid;
	
	/**
	 * Hold's the player's rader: '-' means nothing sent, 'M' means miss and
	 * 'H' means hit.  				(HAVE YET TO IMPLEMENT THE LOGIC FOR THIS) ---
	 */
	private char[][] hitMap; 
	
	/**
	 * Hold's all of the currently placed {@link model.BattleshipShip} objects
	 * that are on the {@link #shipGrid} board.
	 */
	private ArrayList<BattleshipShip> allPlayerShips = new ArrayList<>();
	
	/**
	 * Constructor of the board class. 
	 * 
	 * <p>Defines the player's ship board by calling the
	 * {@link #createShipBoard()} method and the hit map by calling the
	 * {@link #createHitMap()}.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	public BattleshipBoard() {	
		this.shipGrid = this.createShipBoard();
		this.hitMap = this.createHitMap();
	}
	
	/**
	 * Get's a {@code #shipGrid} field. 
	 * 
	 * @author Daniel Shapiro
	 * @return A {@code ArrayList<ArrayList<BattleshipShip>>} where a cell
	 * either contains null when no ship is present or a cell contains a
	 * reference to the ship object that is laid over it.
	 */
	public ArrayList<ArrayList<BattleshipShip>> getShipGrid() {
		return this.shipGrid;
	}
	
	/**
	 * Get's a {@code #hitMap} field. 
	 * 
	 * @author Daniel Shapiro
	 * @return A {@code char[][]} where a cell either contains '-' means nothing
	 * sent, 'M' means miss and 'H' means hit. 
	 */
	public char[][] getHitMap() {
		return this.hitMap;
	}
	
	/**
	 * Create's a 2D array of character's that each element defaults to '-'.
	 * 
	 * @author Daniel Shapiro
	 * @return A 2D array of character's that each element defaults to '-'.
	 */
	private char[][] createHitMap() {
		char[][] radarMap = new char[BOARD_HEIGHT][BOARD_WIDTH];
		
		// row of the board
		for (int i = 0; i < BOARD_HEIGHT; ++i) {
			
			// column of the board
			for (int j = 0; j < BOARD_WIDTH; ++j) {
				radarMap[i][j] = '-';
			}
		}
		return radarMap;
	}
	
	/**
	 * Create's a 2D array of {@link model.BattleshipShip} reference's all
	 * spaces are default to null for a blank board.
	 * 
	 * @author Daniel Shapiro
	 * @return An {@code ArrayList<ArrayList<BattleshipShip>>}, all elements are
	 * set to null for a cleared board before ships are placed.
	 */
	private ArrayList<ArrayList<BattleshipShip>> createShipBoard() {
		ArrayList<ArrayList<BattleshipShip>> board = new ArrayList<>();
		
		// row of the board
		for (int i = 0; i < BOARD_HEIGHT; ++i) {
			ArrayList<BattleshipShip> row = new ArrayList<>();
			
			// column of the board
			for (int j = 0; j < BOARD_WIDTH; ++j) {
				row.add(null);
			}
			board.add(row); // add row to the overall board
		}
		return board;
	}
	
	/**
	 * Place's a ship type onto the {@link #shipGrid} based on an origin and
	 * a direction.
	 * 
	 * <p>First checks to see if the ship of the same name was already placed
	 * onto the board. If so then the ship is removed first by calling the
	 * {@link #removeShip(BattleshipShip)} method and removing the ship from the
	 * {@link #allPlayerShips} field. Next a list of coordinates of were the
	 * ship will lay on the board is retrieved by calling the
	 * {@link #getCoordList(int, int[], OrientationEnum)} method. Next it
	 * checks if the ship would collide with another ship already placed by
	 * calling the {@link #isShipInTheWay(int, ArrayList<int[]>)} method. If the
	 * ship is not in the way then the ship is added to the {@link #shipGrid}
	 * board by calling the
	 * {@link #setCells(int, ArrayList<int[]>, BattleshipShip)} method. Then the
	 * ship object is added to the {@link #allPlayerShips} field list.
	 * Method assumes that the origin, direction and length will allow for the
	 * ship to fit perfectly on the board.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param shipType A ShipEnum to denote the type of ship.
	 * @param origin A int[] of length 2, [x, y] coordinate for the origin.
	 * @param direction A OrientationEnum, NORTH, EAST, SOUTH, WEST to denote
	 * the direction of the ship from the origin.
	 * @return A boolean, true if the ship was placed. False if the ship could
	 * not be placed due to a ship colliding with another.
	 */
	public boolean placeShip(ShipEnum shipType, int[] origin, 
													OrientationEnum direction) {
		// Create the ship
		BattleshipShip newShip= new BattleshipShip(shipType, origin, direction);
		
		// Check if new ship has same name ship already in use if so remove it
		if (this.allPlayerShips.contains(newShip)) {
			
			// Get the index of the ship of same name already on the board obj
			int sameTypeShipIndex = this.allPlayerShips.indexOf(newShip);
			BattleshipShip sameTypeShip = 
									this.allPlayerShips.get(sameTypeShipIndex);
			
			// Remove the ship by placing null over references
			removeShip(sameTypeShip); 
			
			// Remove ship from the allPlayerShips list
			this.allPlayerShips.remove(sameTypeShipIndex);
		}
		
		int newShipLen = newShip.getShipLen(); // Get the ship length
		
		// Get the coordinates of where the ship will lay
		ArrayList<int[]> shipCoordList = getCoordList(newShipLen, origin, 
															direction);
		
		// Ensure that there is no ship in the way
		if (isShipInTheWay(newShipLen, shipCoordList)) {
			return false; // a ship was in the way
		}
		
		// Add ship reference to each coordinate cell 
		setCells(newShipLen, shipCoordList, newShip);
		
		// Add Ship to the list of currently placed ships
		this.allPlayerShips.add(newShip);
		return true; // ship was successfully placed
	}
	
	/**
	 * Determines if a ship will be in the way when the new ships is placed
	 * based on the new possible coordinates. 
	 * 
	 * @author Daniel Shapiro
	 * @param shipLen An integer that is the length of the ship.
	 * @param shipCoordList An {@code ArrayList<int[]>} of the possible
	 * coordinates on the board the ship will lay.
	 * @return A boolean, true that a ship is in the way of the new possible
	 * placement, false otherwise.
	 */
	private boolean isShipInTheWay(int shipLen, ArrayList<int[]> shipCoordList) {
		
		// Loop through the list of possible coordinate placements
		for (int i = 0; i < shipLen; ++i) {
			
			// Get the row and col of the cell
			int[] shipCellCoord = shipCoordList.get(i);
			int colInt = shipCellCoord[0]; int rowInt = shipCellCoord[1];
			
			// Get the specific row
			ArrayList<BattleshipShip> rowArr = this.shipGrid.get(rowInt);
			
			// Check that if the cell is not null then a ship is in the way
			if (rowArr.get(colInt) != null) {
				return true; // Ship is in the way
			}
		}
		return false; // A ship is not in the way
	}
	
	/**
	 * Remove's a ship from the {@link #shipGrid} board.
	 * 
	 * <p>Gets the length of the ship by calling the
	 * {@link model.BattleshipShip#getShipLen()}, the origin by calling the
	 * {@link model.BattleshipShip#getOriginPoint()} and the direction from the
	 * {@link model.BattleshipShip#getShipOrientation()} method. Next the method
	 * get's a list of coordinates from the 
	 * {@link #getCoordList(int, int[], OrientationEnum)} method. Lastly, calls
	 * the {@link #setCells(int, ArrayList<int[]>, BattleshipShip)} method to
	 * set the cells that the ship's reference to null to remove the ship.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param ship A BattleshipShip that will be removed from the 
	 * {@link #shipGrid} board.
	 */
	private void removeShip(BattleshipShip ship) {
		
		int shipLen = ship.getShipLen();
		int[] origin = ship.getOriginPoint();
		OrientationEnum direction = ship.getShipOrientation();
		
		ArrayList<int[]> coordList = getCoordList(shipLen, origin, direction);
		setCells(shipLen, coordList, null); // set cells to null to remove ship
	}
	
	/**
	 * Generates an {@code ArrayList<int[]>} where the {@code int[]} is of
	 * length 2 for [x, y] coordinates of where the ship will lay.
	 * 
	 * <p>Does the math based on the origin point and uses the direction to
	 * draw the ship at the angle of direction from the origin.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param shipLen An integer, length of the ship.
	 * @param origin A {@code int[]} of length 2, [x, y] coordinates.
	 * @param direction A OrientationEnum, NORTH, EAST, SOUTH, WEST were the
	 * ship points from the origin like an arrow.
	 * @return {@code ArrayList<int[]>} where the {@code int[]} is of length 2
	 * for [x, y] coordinates of where the ship will lay.
	 */
	private ArrayList<int[]> getCoordList(int shipLen, int[] origin, 
													OrientationEnum direction) {
		ArrayList<int[]> shipCoordList = new ArrayList<>();
		
		// loop through by the ship len
		for (int i = 0; i < shipLen; ++i) {
			
			int[] newCoord = new int[2];
			
			if (direction.name().equals("NORTH")) {
				newCoord[0] = origin[0];
				newCoord[1] = origin[1] - i;
			}
			
			if (direction.name().equals("SOUTH")) {
				newCoord[0] = origin[0];
				newCoord[1] = origin[1] + i;
			}
			
			if (direction.name().equals("EAST")) {
				newCoord[0] = origin[0] + i;
				newCoord[1] = origin[1];
			}
			
			if (direction.name().equals("WEST")) {
				newCoord[0] = origin[0] - i;
				newCoord[1] = origin[1];
			}
			
			shipCoordList.add(newCoord); // Add the coordinate to the list
		}
		return shipCoordList;
	}
	
	/**
	 * Loops through the {@link #shipGrid} field and set's each cell based on
	 * the coordinate list to ship.
	 * 
	 * <p>Used to either set a cell in the {@link #shipGrid} to reference a ship
	 * or to remove a ship by placing null at the cell.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param shipLen An integer the length of the ship.
	 * @param coordList A {@code ArrayList<int[]>} list of coordinates.
	 * @param ship A BattleshipShip object that will be placed on the
	 * {@link #shipGrid} board.
	 */
	private void setCells(int shipLen, ArrayList<int[]> coordList, 
														BattleshipShip ship) {
		// loop coordList and place a ship at each cell
		for (int i = 0; i < shipLen; ++i) {
			
			// Get the row and column coordinates
			int[] shipCellCoord = coordList.get(i);
			int colInt = shipCellCoord[0]; int rowInt = shipCellCoord[1];
			
			ArrayList<BattleshipShip> rowArr = this.shipGrid.get(rowInt);
			rowArr.set(colInt, ship); // Set cell to ship
		}
	}
	
	/**
	 * Creates a String representation of the {@link #shipGrid} board to the
	 * terminal, this method is used for debugging and unit testing.
	 * 
	 * <p>Calls the {@link model.BattleShipship#getCellStr} to get the current
	 * cell of the ship's String.</p>
	 * 
	 * @author Daniel Shapiro
	 * @return A String representation of the current state of the
	 * {@link #shipGrid} field.
	 */
	public String strShipBoard() {
		
		String shipBoardStr = "";
		
		// row - Loop through shipGrid
		for (int i = 0; i < BOARD_HEIGHT; ++i) {
			
			// Get the ith row
			ArrayList<BattleshipShip> row = this.shipGrid.get(i);
			String rowStr = "";
			
			// column - Loop through shipGrid
			for (int j = 0; j < BOARD_WIDTH; ++j) {
				BattleshipShip currCell = row.get(j);
				
				// Check if null 
				if (currCell == null) {
					rowStr += "[  ]";
				}
				
				else {
					// Get's text from the ship's cell
					int[] cellCoord = {j, i};
					rowStr += currCell.getCellStr(cellCoord);
				}
			}
			shipBoardStr += rowStr + "\n";
		}
		return shipBoardStr;
	}
	
	/**
	 * Creates a String representation of the {@link #hitMap} board to the
	 * terminal, this method is used for debugging and unit testing.
	 * 
	 * @author Daniel Shapiro
	 * @return A String representation of the current state of the 
	 * {@link #hitMap} field.
	 */
	public String strHitMap() {
		
		String hitStr = "";
		
		// row of the board
		for (int i = 0; i < BOARD_HEIGHT; ++i) {
			String row = "";
			
			// column of the board
			for (int j = 0; j < BOARD_WIDTH; ++j) {
				row+= this.hitMap[i][j];
			}
			hitStr += row + "\n";
		}
		return hitStr;
	}
	
	/**
	 * Checks whether a coordinate has already been targeted.
	 *
	 * @author Ethan Semanko
	 * @param x column of the shot
	 * @param y row of the shot
	 * @return true if a shot was already recorded
	 */
	public boolean wasShotMade(int x, int y) {
	    checkShotCoordinates(x, y);
	    return hitMap[y][x] != '-';
	}
	
	/**
	 * Records a shot on this player's outgoing hit map.
	 * A hit is marked H and a miss is marked M.
	 *
	 * @author Ethan Semanko
	 * @param x column of the shot
	 * @param y row of the shot
	 * @param hit true if the shot hit an opposing ship
	 */
	public void recordShot(int x, int y, boolean hit) {
	    checkShotCoordinates(x, y);
	
	    if (wasShotMade(x, y)) {
	        throw new IllegalStateException(
	                "That coordinate was already targeted.");
	    }
	
	    if (hit) {
	        hitMap[y][x] = 'H';
	    } else {
	        hitMap[y][x] = 'M';
	    }
	}
	
	/**
	 * Checks whether shot coordinates are on the board.
	 *
	 * @author Ethan Semanko
	 * @param x column
	 * @param y row
	 */
	private void checkShotCoordinates(int x, int y) {
	    if (x < 0 || x >= BOARD_WIDTH ||
	            y < 0 || y >= BOARD_HEIGHT) {
	        throw new IllegalArgumentException(
	                "Shot coordinates are outside the board.");
	    }
	}

}