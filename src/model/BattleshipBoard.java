package model;
import java.util.ArrayList;

public class BattleshipBoard {
	
	private static final int BOARD_WIDTH = 10;
	private static final int BOARD_HEIGHT = 10;
	
	
	private ArrayList<ArrayList<BattleshipShip>> shipGrid;
	
	private char[][] hitMap; 
	
	
	public BattleshipBoard() {
		
		this.shipGrid = this.createShipBoard();
		
	}
	
	private ArrayList<ArrayList<BattleshipShip>> createShipBoard() {
		
		ArrayList<ArrayList<BattleshipShip>> board = new ArrayList<>();
		
		// row
		for (int i = 0; i < BOARD_HEIGHT; ++i) {
			
			ArrayList<BattleshipShip> row = new ArrayList<>();
			
			// column
			for (int j = 0; j < BOARD_HEIGHT; ++j) {
				row.add(null);
			}
			board.add(row);
		}
		
		return board;
	}
	
	
	
	// Used only for testing
	public void printShipBoard() {
		
		
		// row
		for (int i = 0; i < BOARD_HEIGHT; ++i) {
			
			ArrayList<BattleshipShip> row = this.shipGrid.get(i);
			String rowStr = "";
			
			// column
			for (int j = 0; j < BOARD_HEIGHT; ++j) {
				
				rowStr += "[  ]";
				
				
			}
			System.out.println(rowStr);
		}
		

		
		
	}
	
  
}
