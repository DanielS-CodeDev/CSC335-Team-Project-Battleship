package model;
import java.util.ArrayList;

public class BattleshipBoard {
	
	private static final int BOARD_WIDTH = 10;
	private static final int BOARD_HEIGHT = 10;
	
	// References to the board, curr player board
	private ArrayList<ArrayList<BattleshipShip>> shipGrid;
	
	private char[][] hitMap; 
	
	private ArrayList<BattleshipShip> allPlayerShips = new ArrayList<>();
	
	
	public BattleshipBoard() {
		
		this.shipGrid = this.createShipBoard();
		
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
	
	
	// Will need to make sure the ship is not already placed
	// return false when the ship is not placed?
	// Only equal by same name
	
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
	 * <p>Does the math based on the origin point.</p>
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
	 * Prints out the {@link #shipGrid} board to the terminal, this method is
	 * used for debugging and unit testing.
	 * 
	 * <p>Calls the {@link model.BattleShipship#getCellStr} to get the current
	 * cell of the ship's String.</p>
	 * 
	 * @author Daniel Shapiro
	 */
	public void printShipBoard() {
		
		// row - Loop through shipGrid
		for (int i = 0; i < BOARD_HEIGHT; ++i) {
			
			// Get the ith row
			ArrayList<BattleshipShip> row = this.shipGrid.get(i);
			String rowStr = "";
			
			// column - Loop through shipGrid
			for (int j = 0; j < BOARD_HEIGHT; ++j) {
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
			System.out.println(rowStr); // Print the row
		}
	}
}