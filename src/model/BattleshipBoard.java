package model;
import java.util.ArrayList;

public class BattleshipBoard {
	
	private static final int BOARD_WIDTH = 10;
	private static final int BOARD_HEIGHT = 10;
	
	// References to the board, curr player board
	private ArrayList<ArrayList<BattleshipShip>> shipGrid;
	
	private char[][] hitMap; 
	
	private ArrayList<BattleshipShip> allPlayerShips;
	
	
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
	
	public boolean placeShip(ShipEnum shipType, int[] origin, OrientationEnum direction) {
		
		// First check if the ship is in the ship list if so remove curr ship and place it new
		
		
		// If not in ship list place it at origin following the direction
		
		// Create the ship
		
		BattleshipShip newShip = new BattleshipShip(shipType, origin);
		
		int newShipLen = newShip.getShipLen();
		
		ArrayList<int[]> shipCoord = new ArrayList<>();
		
		// loop through ship len
		for (int i = 0; i < newShipLen; ++i) {
			
			int[] newCoord = new int[2];
			
			if (direction.name().equals("NORTH")) {
				
				newCoord[0] = origin[0];
				newCoord[1] = origin[1] - i;
				
			}
			shipCoord.add(newCoord); 
		}
		
		// -- remove later prints coordinates
		for (int i = 0; i < newShipLen; ++i) {
			int[] test = shipCoord.get(i);
			System.out.println(test[0] + ", " + test[1]);
		}
		
		// Have a look to see if a ship is already in place yet
		if (isShipInTheWay(newShipLen, shipCoord)) {
			
			System.out.println("SHIP IN THE WAY");
			return false; // a ship was in the way
		}
		
		
		
		// loop through the coord array to add ship references
		for (int i = 0; i < newShipLen; ++i) {
			int[] shipCellCoord = shipCoord.get(i);
			
			int colInt = shipCellCoord[0];
			int rowInt = shipCellCoord[1];
			
			ArrayList<BattleshipShip> rowArr = this.shipGrid.get(rowInt);
			rowArr.set(colInt, newShip);
		}
		
		
		return true; // ship was successfully placed
	}
	
	
	/**
	 * Determines if a ship will be in the way when the new ships is placed
	 * based on the new possible coordinates. 
	 * 
	 * @author Daniel Shapiro
	 * @param shipLen
	 * @param shipCoord
	 * @return
	 */
	private boolean isShipInTheWay(int shipLen, ArrayList<int[]> shipCoord) {
		
		// Loop through the list of possible coordinate placements
		for (int i = 0; i < shipLen; ++i) {
			
			// Get the row and col of the cell
			int[] shipCellCoord = shipCoord.get(i);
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
