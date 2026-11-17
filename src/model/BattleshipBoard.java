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
			for (int j = 0; j < BOARD_HEIGHT; ++j) {
				row.add(null);
			}
			board.add(row); // add row to the overall board
		}
		return board;
	}
	
	
	// Will need to make sure the ship is not already placed
	// return false when the ship is not placed?
	// Only equal by same name
	
	public boolean placeShip(ShipEnum shipType, int[] origin, OrientationEnum direction) {
		
		// Create the ship
		BattleshipShip newShip = new BattleshipShip(shipType, origin, direction);
		
		// First check if the ship is in the ship list if so remove curr ship and place it new
		if (this.allPlayerShips.contains(newShip)) {
			
			int sameTypeShipIndex = this.allPlayerShips.indexOf(newShip);
			BattleshipShip sameTypeShip = this.allPlayerShips.get(sameTypeShipIndex);
			
			// Remove the ship by placing null over references
			removeShip(sameTypeShip);
			
			// Remove ship from the allPlayerShips list
			this.allPlayerShips.remove(sameTypeShipIndex);
		}
		
		
		
		int newShipLen = newShip.getShipLen();
		
		ArrayList<int[]> shipCoordList = getCoordList(newShipLen, origin, direction);
		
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
	 * @param shipCoordList An {@code ArrayList<int[]>} of the possible coordinates
	 * on the board the ship will lay.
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
	
	private ArrayList<int[]> getCoordList(int shipLen, int[] origin, OrientationEnum direction) {
		ArrayList<int[]> shipCoordList = new ArrayList<>();
		
		// loop through ship len
		for (int i = 0; i < shipLen; ++i) {
			
			int[] newCoord = new int[2];
			
			if (direction.name().equals("NORTH")) {
				
				newCoord[0] = origin[0];
				newCoord[1] = origin[1] - i;
				
			}
			shipCoordList.add(newCoord); 
		}
		return shipCoordList;
	}
	
	private void removeShip(BattleshipShip ship) {
		
		int shipLen = ship.getShipLen();
		int[] origin = ship.getOriginPoint();
		OrientationEnum direction = ship.getShipOrientation();
		
		ArrayList<int[]> coordList = getCoordList(shipLen, origin, direction);
		setCells(shipLen, coordList, null); // set cells to null to remove ship
		
	}
	
	private void setCells(int shipLen, ArrayList<int[]> coordList, BattleshipShip ship) {
		
		// loop shipCoordList and place a reference for ship at each cell
		for (int i = 0; i < shipLen; ++i) {
			int[] shipCellCoord = coordList.get(i);
			
			int colInt = shipCellCoord[0];
			int rowInt = shipCellCoord[1];
			
			ArrayList<BattleshipShip> rowArr = this.shipGrid.get(rowInt);
			rowArr.set(colInt, ship);
		}
	}
	
	
	
	
	
	// Used only for testing
	public void printShipBoard() {
		
		
		// row
		for (int i = 0; i < BOARD_HEIGHT; ++i) {
			
			ArrayList<BattleshipShip> row = this.shipGrid.get(i);
			String rowStr = "";
			
			// column
			for (int j = 0; j < BOARD_HEIGHT; ++j) {
				
				BattleshipShip currCell = row.get(j);
				
				// Check if null 
				if (currCell == null) {
					rowStr += "[  ]";
				}
				
				else {
					
					int[] cellCoord = {j, i};
					rowStr += currCell.getCellStr(cellCoord);
				}
				
			}
			System.out.println(rowStr);
		}
		

		
		
	}
	
  
}
