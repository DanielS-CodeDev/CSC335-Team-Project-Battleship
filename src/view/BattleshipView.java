package view;

import java.util.HashMap;

import controller.BattleshipController;
import model.ShipEnum;
import model.OrientationEnum;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class BattleshipView extends Application {
	
	// This is the top level container for all components of GUI
	private Stage stage;
	
	// B used for interacting with model, game logic, and loading BattleshipBoard
	private BattleshipController controller;
	
	// Upper GridPane which holds player hit attempts at opponent
	private GridPane hitMap;
	// Center GridPane which holds player's fleet
	private GridPane board;
	
	// Bottom HBox that holds player's ships before fleet placement
	private HBox shipBox;
	
	// this is the Canvas Node on top of board, used for drawing ships
	private Canvas drawingBoard;
	
	private static int BOARDSIZE = 10;
	private static int SHIPWIDTH = 22;
	
	// array of 5 ShipEnums used in game
	ShipEnum[] shipArr = ShipEnum.values();
	
	// HashMap describing current orientation of every ShipEnum
	HashMap<ShipEnum, OrientationEnum> shipOrientations = new HashMap<>();
	
	// HashMap describing origin point of every ShipEnum
	HashMap<ShipEnum, int[]> shipOrigins = new HashMap<>();
	
	// HashMap describing Image of every ShipEnum
	HashMap<ShipEnum, Image> shipImages = new HashMap<>();
	
	// HashMap describing rotation amount for every OrientationEnum
	HashMap<OrientationEnum, Integer> rotationAmounts = new HashMap<>();
	
	// Are ships being placed right now? This is set to true automatically in startNewGame() method
	boolean placementPhase;
	// ShipEnum which is currently being placed by player
	ShipEnum curPlace = null;
	int curPlaceIndex = 0;
	
	// record two points picked by player during placement
	int[] curOrigin = null;
	int[] curEnd = null;
	
	Canvas[][] boardCanvases = new Canvas[BOARDSIZE][BOARDSIZE];

	@Override
	public void start(Stage stage) {
		// set stage as field to be accessed by other methods, set only once
		this.stage = stage;
		this.stage.setTitle("CSC335 Battleship");
		
		// create Controller, as well as set grid and components to the stage
		startNewGame();
		
		// Reveal the stage right after Application starts up
		stage.show();
	}
	
	private void startNewGame() {
		// start new game logic
		this.controller = new BattleshipController();
		
		// set to the stage's scene the GridPanes, and HBox of ships
		setStage();	
		
		// TODO if loading in a saved game, this may not be true!
		placementPhase = true;
	}
	
	private void setStage() {
		// BorderPane will be which holds the GridPane and other components
		BorderPane mainPane = new BorderPane();
		mainPane.setTop(makeHitMap());
		
		// same size as board grid + offsets
		this.drawingBoard = new Canvas(260, 260);
		drawingBoard.setMouseTransparent(true);
		Pane board = makeBoard();
		
		// add Canvas on top to allow for drawing ships
		board.getChildren().add(drawingBoard);
		mainPane.setCenter(board);
		mainPane.setBottom(makeShips());
		
		// if setStage() was called from start(), this will set Scene to new stage
		if (stage.getScene() == null) {
			// place mainPane as this new Scene's root
			stage.setScene(new Scene(mainPane, 650, 650));
		} 
		// setStage() called multiple times in same Application run
		else {
			// place mainPane as the root of stage's Scene which already exists
			stage.getScene().setRoot(mainPane);
		}
	}
	
	private Pane makeHitMap() {
		// this board could be brand new or contain an old saved configuration
		// BattleshipBoard curBoard = controller.getTrackingBoard(1);
		
		GridPane grid = new GridPane();		
		// loop through the 10x10 game board
		for(int rowIndex = 0; rowIndex < BOARDSIZE; rowIndex++) {
			for(int colIndex = 0; colIndex < BOARDSIZE; colIndex++) {
				// sp will hold the grid cell border and circular piece
				StackPane sp = new StackPane();
				// 24x24 (2 px for line borders, 20 px for circle, 2 px for insets)
				Canvas myGridCell = new Canvas(24, 24);
				
				GraphicsContext gc = myGridCell.getGraphicsContext2D();
				// draw thin black outline for cell
				gc.setStroke(Color.BLACK);
				gc.setLineWidth(1);
				// start at 0.5 because line is 1 thick and lines draw from their midpoint, 
				// 0.5 of line width on each side
				gc.strokeRect(0.5, 0.5, 23, 23);
				
				// set color of circle piece based on what is currently in BattleshipBoard
				// if...
				// gc.setFill(Color.colorHere);
				
				gc.setFill(Color.TRANSPARENT);
				
				// start at 6 to give 5 px inset and account for 1px line. Make a smaller aesthetic circle
				gc.fillOval(6, 6, 12, 12);
				sp.getChildren().add(myGridCell);
				
				// save x and y to store in event handler for this grid cell StackPane
				int x = rowIndex;
				int y = colIndex;
				
				// create event handler for editable square
				sp.setOnMouseClicked((event) -> {
					// event handler for handling shots goes here
				});
				
				grid.add(sp, colIndex, rowIndex);
			}
		}
		
		// 20 px for insets, (24*10=240) px for GridPane
		Canvas gridBackground = new Canvas(260, 260);
		GraphicsContext gb = gridBackground.getGraphicsContext2D();
		gb.setFill(Color.BLUE);
		gb.fillRect(0, 0, 260, 260);
		
		// center grid inside of gridBackground
		grid.setPadding(new Insets(10));
		// save grid so any update functions can call on it
		this.hitMap = grid;

		// put gridBackground and grid in the same Pane
		Pane gridRoot = new Pane(gridBackground, grid);
		return gridRoot;
	}
	
	private Pane makeBoard() {
		// this board could be brand new or contain an old saved configuration
		// BattleshipBoard curBoard = controller.getBoard(1);
		
		GridPane grid = new GridPane();		
		// loop through the 10x10 game board
		for(int rowIndex = 0; rowIndex < BOARDSIZE; rowIndex++) {
			for(int colIndex = 0; colIndex < BOARDSIZE; colIndex++) {
				// sp will hold the grid cell border and circular piece
				StackPane sp = new StackPane();
				// 24x24 (2 px for line borders, 20 px for circle, 2 px for insets)
				Canvas myGridCell = new Canvas(24, 24);
				
				GraphicsContext gc = myGridCell.getGraphicsContext2D();
				// draw thin black outline for cell
				gc.setStroke(Color.BLACK);
				gc.setLineWidth(1);
				// start at 0.5 because line is 1 thick and lines draw from their midpoint, 
				// 0.5 of line width on each side
				gc.strokeRect(0.5, 0.5, 23, 23);
				
				// set color of circle piece based on what is currently in BattleshipBoard
				// if...
				// gc.setFill(Color.colorHere);
				
				gc.setFill(Color.TRANSPARENT);
				
				// start at 6 to give 5 px inset and account for 1px line. Make a smaller aesthetic circle
				gc.fillOval(6, 6, 12, 12);
				
				// save x and y to store in event handler for this grid cell StackPane
				int y = rowIndex;
				int x = colIndex;
				
				// add Canvas to boardCanvases for easy manipulation later
				boardCanvases[x][y] = myGridCell;
				
				sp.getChildren().add(myGridCell);
				
				// create event handler for editable square
				sp.setOnMouseClicked((event) -> {
					// event handler for handling shots goes here
					if (placementPhase == true) {
						if (curOrigin == null) {
							curOrigin = new int[2];
							curOrigin[0] = x;
							curOrigin[1] = y;
							
							if(controller.getBoard(1).getShipGrid().get(y).get(x) != null) {
								curOrigin = null;
								return;
							}
							
							gc.setFill(Color.RED);
							gc.fillRect(1.5, 1.5, 21.5, 21.5);
							return;
						}
						
						if (curEnd == null) {
							curEnd = new int[2];
							curEnd[0] = x;
							curEnd[1] = y;
							gc.setFill(Color.RED);
							gc.fillRect(1.5, 1.5, 21.5, 21.5);
							/*
							System.out.println(curOrigin[0]);
							System.out.println(curOrigin[1]);
							System.out.println(curEnd[0]);
							System.out.println(curEnd[1]);
							System.out.println(curPlace);
							System.out.println(calculateOrientation());
							*/
							// check valid ship length
							if(!validLengthPlacement()) {
								illegalPlaceCleanup();
								return;
							}
							
							if(controller.placeShip(1, curPlace, curOrigin, calculateOrientation())) {
								//System.out.println("Entered if statement");
								
								rotateShip();
								
								//System.out.println("Rotated.");
								
								int[] drawingPoint = getDrawingGridPoint();
								double drawXCoord = getCanvasXCoord(drawingPoint[0]);
								double drawYCoord = getCanvasYCoord(drawingPoint[1]);
								
								GraphicsContext boardGc = drawingBoard.getGraphicsContext2D();
								
								boardGc.save();
								
								int[] translationInts = getTranslatedCoordsAndRotation((int)drawXCoord, (int)drawYCoord);

								boardGc.translate(translationInts[0], translationInts[1]);
								boardGc.rotate(translationInts[2]);
								boardGc.drawImage(shipImages.get(curPlace), 0, 0, SHIPWIDTH, getShipPixelLength(curPlace));

								boardGc.restore();
								
								/*
								boardGc.rotate(rotationAmounts.get(shipOrientations.get(curPlace)));
								boardGc.drawImage(shipImages.get(curPlace), drawXCoord, drawYCoord, 
										SHIPWIDTH, getShipPixelLength(curPlace));
								*/
								placeCleanup();
								return;
							}
							
							illegalPlaceCleanup();
							
						}
					}
				});
				
				grid.add(sp, colIndex, rowIndex);
			}
		}
		
		// 20 px for insets, (24*10=240) px for GridPane
		Canvas gridBackground = new Canvas(260, 260);
		GraphicsContext gb = gridBackground.getGraphicsContext2D();
		gb.setFill(Color.BLUE);
		gb.fillRect(0, 0, 260, 260);
		
		// center grid inside of gridBackground
		grid.setPadding(new Insets(10));
		// save grid so any update functions can call on it
		this.hitMap = grid;

		// put gridBackground and grid in the same Pane
		Pane gridRoot = new Pane(gridBackground, grid);
		return gridRoot;
	}
	
	private int[] getTranslatedCoordsAndRotation(int x, int y) {
		int rotate = rotationAmounts.get(shipOrientations.get(curPlace));
		
		int[] result = new int[3];
		result[2] = rotate;
		
		if(rotate == 0) {
			result[0] = x;
			result[1] = y;
			return result;
		}
		
		if(rotate == 90) {
			result[0] = x + getShipPixelLength(curPlace);
			result[1] = y;
			return result;
		}
		
		if(rotate == 180) {
			result[0] = x + SHIPWIDTH;
			result[1] = y + getShipPixelLength(curPlace);
			return result;
		}
		
		if(rotate == 270) {
			result[0] = x;
			result[1] = y + SHIPWIDTH;
			return result;
		}
		
		return null;
	}
	
	private void rotateShip() {
		shipOrientations.put(curPlace, calculateOrientation());		
	}
	
	private void placeCleanup() {
		Canvas origin = boardCanvases[curOrigin[0]][curOrigin[1]];
		Canvas end = boardCanvases[curEnd[0]][curEnd[1]];
		
		GraphicsContext gc = origin.getGraphicsContext2D();
		gc.clearRect(1.5, 1.5, 21.5, 21.5);
		
		gc = end.getGraphicsContext2D();
		gc.clearRect(1.5, 1.5, 21.5, 21.5);
		
		curPlaceIndex += 1;
		if(curPlaceIndex >= 5) {
			curPlaceIndex = -1;
			curPlace = null;
			placementPhase = false;
			
			shipBox.setSpacing(25);
			shipBox.setPadding(new Insets(10, 0, 0, 10));
			shipBox.getChildren().addAll(makeResetPlacementButton(), makeConfirmPlacementButton());
		} else {
			curPlace = shipArr[curPlaceIndex];
		}
		
		if (!shipBox.getChildren().isEmpty()) {
		    shipBox.getChildren().remove(0);

		    if (!shipBox.getChildren().isEmpty()) {
		        shipBox.getChildren().get(0).setVisible(true);
		    }
		}
		
		curOrigin = null;
		curEnd = null;
	}
	
	private void illegalPlaceCleanup() {
		Canvas origin = boardCanvases[curOrigin[0]][curOrigin[1]];
		Canvas end = boardCanvases[curEnd[0]][curEnd[1]];
		
		GraphicsContext cleanGc = origin.getGraphicsContext2D();
		cleanGc.clearRect(1.5, 1.5, 21.5, 21.5);
		
		cleanGc = end.getGraphicsContext2D();
		cleanGc.clearRect(1.5, 1.5, 21.5, 21.5);
		
		curOrigin = null;
		curEnd = null;
	}
	
	private OrientationEnum calculateOrientation() {
		if(curOrigin == null || curEnd == null) {
			return null;
		}
		
		// is vertical
		if(curOrigin[0] == curEnd[0]) {
			if(curOrigin[1] > curEnd[1]) {
				return OrientationEnum.NORTH;
			} 
			return OrientationEnum.SOUTH;
		}
		
		// is horizontal
		if(curOrigin[1] == curEnd[1]) {
			if(curOrigin[0] < curEnd[0]) {
				return OrientationEnum.EAST;
			}
			return OrientationEnum.WEST;
		}
		
		return null;
	}
	
	private HBox makeShips() {
		rotationAmounts.put(OrientationEnum.NORTH, 180);
		rotationAmounts.put(OrientationEnum.EAST, 270);
		rotationAmounts.put(OrientationEnum.SOUTH, 0);
		rotationAmounts.put(OrientationEnum.WEST, 90);
		
		HBox ships = new HBox();
		
		String[] links = new String[5];
		links[0] = "file:src/view/ShipCarrierHull.png";
		links[1] = "file:src/view/ShipBattleshipHull.png";
		links[2] = "file:src/view/ShipCruiserHull.png";
		links[3] = "file:src/view/ShipSubMArineHull.png";
		links[4] = "file:src/view/ShipDestroyerHull.png";
		
		for(int i = 0; i<shipArr.length; i++) {
			ships.getChildren().add(makeShip(shipArr[i], links[i]));
		}
		
		ships.setPrefSize(260, 130);
		ships.setSpacing(26);
		ships.setPadding(new Insets(6, 26, 6, 26));
		
		this.shipBox = ships;
		
		// start ship placement
		curPlaceIndex = 0;
		curPlace = ShipEnum.values()[curPlaceIndex];
		
		return ships;
	}
	
	private Canvas makeShip(ShipEnum ship, String link) {
		shipOrientations.put(ship, OrientationEnum.SOUTH);
		shipOrigins.put(ship, null);
		
		Image shipImage = new Image(link, false);
		
		shipImages.put(ship, shipImage);
		
		Canvas canvas = new Canvas(SHIPWIDTH, getShipPixelLength(ship));
		GraphicsContext gc = canvas.getGraphicsContext2D();
		gc.drawImage(shipImage, 0, 0, SHIPWIDTH, getShipPixelLength(ship));
		
		if(ship != ShipEnum.CARRIER) {
			canvas.setVisible(false);
		}
		
		return canvas;
	}
	
	private boolean validLengthPlacement() {
		int shipLength = curPlace.getShipLen();
		
		if(curOrigin[0] == curEnd[0]) {
			if(Math.abs(curOrigin[1] - curEnd[1]) + 1 == shipLength) {
				return true;
			}
		}
		
		if(curOrigin[1] == curEnd[1]) {
			if(Math.abs(curOrigin[0] - curEnd[0]) + 1 == shipLength) {
				return true;
			}
		}
		
		return false;
	}
	
	private int[] getDrawingGridPoint() {
		if(curOrigin == null || curEnd == null) {
			return null;
		}
		
		int curOriginSum = curOrigin[0] + curOrigin[1];
		int curEndSum = curEnd[0] + curEnd[1];
		
		if(curOriginSum < curEndSum) {
			return curOrigin;
		}
		return curEnd;
	}
	
	private int getCanvasXCoord(int gridXCoord) {
		// 10 px for inset + 1 px for first line
		int canvasXCoord = 11;
		
		// 23 px for square, 1 px for next square beginning
		for (int i = 0; i < gridXCoord; i++) {
			canvasXCoord += 24;
		}
		return canvasXCoord;
	}
	
	private int getCanvasYCoord(int gridYCoord) {
		// 10 px for inset + 1 px for first line
		int canvasYCoord = 11;
		
		// 23 px for square, 1 px for next square beginning
		for (int i = 0; i < gridYCoord; i++) {
			canvasYCoord += 24;
		}
		return canvasYCoord;
	}
	
	private int getShipPixelLength(ShipEnum ship) {
		int shipLength = ship.getShipLen();
		
		int totalPixels = 23 + 23;
		
		int middleCells = shipLength - 2;
		
		totalPixels += middleCells * 24;
		
		return totalPixels;
	}
	
	private Button makeResetPlacementButton() {
		Button resetButton = new Button("Reset Ships");
		resetButton.setOnAction((event) -> {
			// temporary event handler!
			// Need to take ships of board and refill shipBox, also clear board in
			// backend
			startNewGame();
		});
		return resetButton;
	}
	
	private Button makeConfirmPlacementButton() {
		Button confirmButton = new Button("Confirm Fleet Placement");
		confirmButton.setOnAction((event) -> {
			controller.setPlayerReady(1);
			shipBox.getChildren().clear();
		});
		return confirmButton;
	}
	
}