package view;

import controller.BattleshipController;
import model.ShipEnum;
import model.BattleshipBoard;
import model.OrientationEnum;

import java.util.HashMap;
import java.util.Observable;
import java.util.Observer;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/**
 * Class which extends JavaFX Application, when ran creates the GUI for the 
 * user to play Battleship. Note this class does not implement Observer yet.
 * 
 * Currently is only capable of handling the initial placement of ships. The user 
 * must click the first square the ship will go on (the origin point), then the square 
 * which is 1, 2, 3, or 4 squares away  from the origin depending on the size of the 
 * ship. Error handling and out of bounds are handled.
 * 
 * @version 1.1
 * @author Gabriel Lopez
 * @author Kevin Arguelles
 */

public class BattleshipView extends Application implements Observer {
	
	// This is the top level container for all components of GUI
	private Stage stage;
	
	// used for interacting with model, game logic, and loading BattleshipBoard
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
	// index of shipArr that curPlace is currently on
	int curPlaceIndex = 0;
	
	// record the two points picked by player during placement
	int[] curOrigin = null;
	int[] curEnd = null;
	
	// This stores the board canvases for easy hit marker event handling
	Canvas[][] boardCanvases = new Canvas[BOARDSIZE][BOARDSIZE];
	// This stores the hitMap canvases for easy hit marker event handling
	Canvas[][] hitMapCanvases = new Canvas[BOARDSIZE][BOARDSIZE];
	
	// Navigating menus
	private BattleshipMenu mainMenu;
	private BattleshipMenu singleplayerMenu;
	private BattleshipMenu multiplayerMenu;
	private BattleshipMenu serverMenu;
	private BattleshipMenu clientMenu;
	// Game window (should be used for both single and multiplayer)
	private BattleshipMenu gameMenu;
	
	// The constant dimensions of the GUI
	private static final int WINDOW_WIDTH = 650;
	private static final int WINDOW_HEIGHT = 650;
	
	@Override
	public void update(Observable o, Object arg) {
		// Filter out all updates that aren't received as the board (not relevant)
		if (!(arg instanceof BattleshipBoard))
			return;
		
		BattleshipBoard board = (BattleshipBoard) arg;
	}
	
	/**
	 * This method is called once by Battleship.java to initialize the application
	 * and create the stage for the user to see.
	 * 
	 * This method calls on startNewGame() to create a new controller and create
	 * and set all the components to the stage.
	 * @param stage is the command line arg from Battleship.java, not used
	 * @author Gabriel Lopez
	 * @author Kevin Arguelles
	 */
	@Override
	public void start(Stage primaryStage) {
		// Stage
		stage = primaryStage;
		
		// Menus
		mainMenu = new BattleshipMenu(stage, "Battleship",
				WINDOW_WIDTH, WINDOW_HEIGHT);
		setupMainMenu();
		
		singleplayerMenu = new BattleshipMenu(stage, "Difficulty selection",
				WINDOW_WIDTH, WINDOW_HEIGHT);
		setupSingleplayerMenu();
		
		multiplayerMenu = new BattleshipMenu(stage, "Multiplayer client-host",
				WINDOW_WIDTH, WINDOW_HEIGHT);
		setupMultiplayerMenu();
		
		serverMenu = new BattleshipMenu(stage, "Server setup",
				WINDOW_WIDTH, WINDOW_HEIGHT);
		setupServerMenu();
		
		clientMenu = new BattleshipMenu(stage, "Client setup",
				WINDOW_WIDTH, WINDOW_HEIGHT);
		setupClientMenu();
		
		gameMenu = new BattleshipMenu(stage,
				"Game window", WINDOW_WIDTH, WINDOW_HEIGHT);
		setupGameMenu();
		
		// Start at main menu
		mainMenu.switchTo();

		stage.show();
	}
	
	/**
	 * Sets up the controls for the main menu of the application.
	 * 
	 * @author Kevin Arguelles
	 */
	private void setupMainMenu() {
		BorderPane borderPane = mainMenu.getBorderPane();
		VBox buttons = new VBox();
		buttons.setSpacing(10);
		buttons.setAlignment(Pos.CENTER);
		borderPane.setCenter(buttons);
		
		Button singleplayerButton = new Button("Singleplayer");
		singleplayerButton.setOnAction((event) -> {
			singleplayerMenu.switchTo();
		});
		
		Button multiplayerButton = new Button("Multiplayer");
		multiplayerButton.setOnAction((event) -> {
			multiplayerMenu.switchTo();
		});
		
		buttons.getChildren().addAll(singleplayerButton, multiplayerButton);
	}
	
	/**
	 * Sets up the controls for the singleplayer menu. This menu provides 
	 * difficulty selection for the computer player.
	 * 
	 * @author Kevin Arguelles
	 */
	@SuppressWarnings("unchecked")
	private void setupSingleplayerMenu() {
		BorderPane borderPane = singleplayerMenu.getBorderPane();
		VBox buttons = new VBox();
		buttons.setSpacing(10);
		buttons.setAlignment(Pos.CENTER);
		borderPane.setCenter(buttons);
		
		@SuppressWarnings("rawtypes")
		ChoiceBox difficultyChoiceBox = new ChoiceBox();
		difficultyChoiceBox.getItems().addAll("Easy", "Normal");
		
		Button startButton = new Button("Play");
		startButton.setOnAction((event) -> {
			// Allow the user to continue after a difficulty is selected
			if (difficultyChoiceBox.getValue() != null)
				gameMenu.switchTo();
		});
		
		buttons.getChildren().addAll(difficultyChoiceBox, startButton);
	}
	
	/**
	 * Sets up the controls for the multiplayer menu. This menu provides 
	 * the ability host a game or join a game.
	 * 
	 * @author Kevin Arguelles
	 */
	private void setupMultiplayerMenu() {
		BorderPane borderPane = multiplayerMenu.getBorderPane();
		VBox buttons = new VBox();
		buttons.setSpacing(10);
		buttons.setAlignment(Pos.CENTER);
		borderPane.setCenter(buttons);
		
		Button singleplayerButton = new Button("Host Game");
		singleplayerButton.setOnAction((event) -> {
			serverMenu.switchTo();
		});
		
		Button multiplayerButton = new Button("Join Game");
		multiplayerButton.setOnAction((event) -> {
			clientMenu.switchTo();
		});
		
		buttons.getChildren().addAll(singleplayerButton, multiplayerButton);
	}
	
	/**
	 * Sets up the controls for the  server menu. This menu prompts for a
	 * hosting password.
	 * 
	 * @author Kevin Arguelles
	 */
	private void setupServerMenu() {
		BorderPane borderPane = serverMenu.getBorderPane();
		VBox connectionFields = new VBox();
		connectionFields.setSpacing(10);
		connectionFields.setAlignment(Pos.CENTER);
		borderPane.setCenter(connectionFields);
		
		Label info = new Label("Please provide a password for the game room.");
		info.setAlignment(Pos.CENTER);
		
		HBox passwordField = new HBox();
		TextField passwordInput = new TextField();
		passwordField.getChildren()
			.addAll(new Label("Password: "), passwordInput);
		passwordField.setAlignment(Pos.CENTER);	
		
		Button continueButton = new Button("Continue");
		continueButton.setOnAction((event) -> {
			// ATTEMPT A NETWORK CONNECTION
		});
		
		connectionFields.getChildren().addAll(info, passwordField,
				continueButton);
	}
	
	/**
	 * Sets up the controls for the client menu. This menu is used to connect
	 * to a host game by prompting for an IP address and a hosting password.
	 * When connect is pressed an connection to the server is attempted and
	 * if it succeeds authentication is attempted with the provided password.
	 * 
	 * @author Kevin Arguelles
	 */
	private void setupClientMenu() {
		BorderPane borderPane = clientMenu.getBorderPane();
		VBox connectionFields = new VBox();
		connectionFields.setSpacing(10);
		connectionFields.setAlignment(Pos.CENTER);
		borderPane.setCenter(connectionFields);
		
		
		HBox ipField = new HBox();
		TextField ipInput = new TextField();
		ipField.getChildren()
			.addAll(new Label("IP Address: "), ipInput);
		ipField.setAlignment(Pos.CENTER);
		
		
		HBox roomPasswordField = new HBox();
		TextField passwordInput = new TextField();
		roomPasswordField.getChildren()
			.addAll(new Label("Room Password: "), passwordInput);
		roomPasswordField.setAlignment(Pos.CENTER);
		
		Button connectButton = new Button("Connect");
		connectButton.setOnAction((event) -> {
			// ATTEMPT A NETWORK CONNECTION
		});
		
		connectionFields.getChildren().addAll(ipField, roomPasswordField,
				connectButton);
	}
	/**
	 * This method creates a new BattleshipController, sets the placementPhase
	 * flag to true, then sets the GridPanes and HBox to the application's stage.
	 * 
	 * This method calls on setStage() to create the actual components and set
	 * them. This method can be called on by start() when the application is
	 * first created, or by a "New Game"/"Rematch" button event handler.
	 * 
	 * @Author Gabriel Lopez
	 */
	private void setupGameMenu() {
		// start new game logic
		// TODO not true if loading in a saved game!
		this.controller = new BattleshipController();
		
		// set to the stage's scene the GridPanes, and HBox of ships
		setStage();	
		
		// TODO if loading in a saved game, this may not be true!
		placementPhase = true;
	}
	
	/**
	 * This method sets a BorderPane to the root of the scene, places a
	 * GridPane on the top and center, and places an HBox of the ship
	 * images on the bottom. 
	 * 
	 * This method calls on makeHitMap() and makeBoard() to get the respective
	 * GridPane components. It calls on makeShips() to create the HBox of images
	 * on the bottom. 
	 * One thing to note is that a Canvas node of identical size to the board
	 * GridPane is placed directly on top of the board GridPane. This is to allow
	 * for ships to be drawn directly on top of the grid - the GridPane does
	 * not actually store the ships in it at all!
	 * 
	 * This method sets to stage's one Scene and assumes it only has one Scene.
	 * If you were to latter add multiple Scenes, this method may need to be 
	 * revised. While it could make sense to assign multiple Scenes to stage,
	 * for example one Scene for the main menu and one for the game, the same
	 * one Scene can always just be overwritten with new graphics content which
	 * could be a much simpler solution. 
	 */
	private void setStage() {
		// BorderPane will be which holds the GridPane and other components
		BorderPane mainPane = gameMenu.getBorderPane();
		
		mainPane.setTop(makeHitMap());
		
		// same size as board grid + insets
		this.drawingBoard = new Canvas(260, 260);
		// mouse clicks will activate the GridPane beneath this canvas
		drawingBoard.setMouseTransparent(true);
		Pane board = makeBoard();
		// add Canvas on top to allow for drawing ships
		board.getChildren().add(drawingBoard);
		mainPane.setCenter(board);
		
		// HBox of ships, only first ship set to visible
		mainPane.setBottom(makeShips());
		
		// if setStage() was called from start(), this will set stage to a new Scene
		if (stage.getScene() == null) {
			// place mainPane as this new Scene's root
			stage.setScene(gameMenu.getScene());
		} 
		// setStage() called multiple times in same Application run
		else {
			// place mainPane as the root of stage's Scene which already exists
			stage.getScene().setRoot(mainPane);
		}
	}
	
	/**
	 * Creates and returns a Pane containing the upper hitMap GridPane
	 * and Canvas background.
	 * 
	 * This method is used to create the hitMap and its corresponding
	 * event handlers. The main event handler to make is, if it is this
	 * player's turn to shoot, adding Mouse Click Events to each StackPane
	 * in the GridPane and drawing a red or white circle in the StackPane's
	 * Canvas depending on if it was a hit or miss. 
	 * Note this hard codes pixel sizes, would have to update a lot if changed.
	 * 
	 * @return a Pane containing the GridPane which holds StackPanes which
	 * hold Canvas Nodes, and containing a Canvas Node which has the blue
	 * background color.
	 */
	private Pane makeHitMap() {
		// this board could be brand new or contain an old saved configuration
		// use controller.getTrackingBoard(int player) to retrieve their hitMap
		
		// stores StackPanes holding Canvases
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
				int x = rowIndex;
				int y = colIndex;
				
				// add Canvas to hitMapCanvases for easy manipulation later
				hitMapCanvases[x][y] = myGridCell;
				
				// add Canvas to the outer StackPane
				sp.getChildren().add(myGridCell);
				
				// create event handler for editable square
				sp.setOnMouseClicked((event) -> {
					// event handler for handling shots goes here
				});
				// add this one grid cell to the GridPane at specified coordinates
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
	
	/**
	 * Creates and returns a Pane containing the center board GridPane
	 * and Canvas background.
	 * 
	 * This method is used to create the board and its corresponding
	 * event handlers. The main event handler to make is, if it is
	 * this player's turn to place their ships, record the squares the
	 * user clicks on then draw the currently being placed ship to
	 * the recorded coordinates on drawingBoard. Note that handling events 
	 * for the opponent making shots at your board and their shots appearing 
	 * on your board does not need to happen here! Because that just involves
	 * observing the model for changes and simply drawing one circle into
	 * a grid cell, that can easily be handled by the update() Observer method
	 * (especially easy to implement since every Canvas in the grid is stored
	 * in an array you can access easily by board coordinate!) 
	 * Note this hard codes pixel sizes, would have to update a lot if changed.
	 * 
	 * @return a Pane containing the GridPane which holds StackPanes which
	 * hold Canvas Nodes, and containing a Canvas Node which has the blue
	 * background color.
	 */
	private Pane makeBoard() {
		// this board could be brand new or contain an old saved configuration
		// use controller.getBoard(int player) to retrieve their board
		
		// stores StackPanes holding Canvases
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
				
				// add Canvas to the outer StackPane
				sp.getChildren().add(myGridCell);
				
				// create event handler for individual board squares here
				sp.setOnMouseClicked((event) -> {
					// check that player is currently placing ships
					if (placementPhase == true) {
						// check if they have not yet selected an origin point
						if (curOrigin == null) {
							curOrigin = new int[2];
							// record coordinates on board they just clicked
							curOrigin[0] = x;
							curOrigin[1] = y;
							
							// if a ship already at spot they clicked, reset origin back to null
							// currently hard coded for Player 1 only!!!
							if(controller.getBoard(1).getShipGrid().get(y).get(x) != null) {
								curOrigin = null;
								return;
							}
							
							// color a red square to mark where they made their origin point
							gc.setFill(Color.RED);
							gc.fillRect(1.5, 1.5, 21.5, 21.5);
							return;
						}
						
						// check if they have selected an origin but not and end point yet
						if (curEnd == null) {
							curEnd = new int[2];
							// record coordinates on board they just clicked
							curEnd[0] = x;
							curEnd[1] = y;
							// add red square to the end point
							gc.setFill(Color.RED);
							gc.fillRect(1.5, 1.5, 21.5, 21.5);
							
							// check placement matches valid ship length
							if(!validLengthPlacement()) {
								// remove all squares and resets curOrigin and curEnd
								illegalPlaceCleanup();
								return;
							}
							
							// curOrigin/curEnd are selected, check if a valid move
							// currently hard coded for player 1 only!!!
							if(controller.placeShip(1, curPlace, curOrigin, calculateOrientation())) {
								// updates the shipOrientations HashMap
								rotateShip();
											
								// returns curOrigin or curEnd, depending on which is more upper left on board
								int[] drawingPoint = getDrawingGridPoint();
								// find the exact points on drawingBoard corresponding to drawingPoint to draw Image
								double drawXCoord = getCanvasCoord(drawingPoint[0]);
								double drawYCoord = getCanvasCoord(drawingPoint[1]);
								// we are drawing Image to the Canvas on top of the board GridPane
								GraphicsContext boardGc = drawingBoard.getGraphicsContext2D();
								
								// save the coordinate system of drawingBoard before rotation/translation
								boardGc.save();
								
								// get the coordinates to draw to based on ship's OrientationEnum
								int[] translationInts = getTranslatedCoordsAndRotation((int)drawXCoord, (int)drawYCoord);
								// move the drawingBoard's origin (0,0) to the point where we are drawing ship
								boardGc.translate(translationInts[0], translationInts[1]);
								// rotate drawingBoard and Image based on ship's OrientationEnum
								boardGc.rotate(translationInts[2]);
								// draw the ship onto board
								boardGc.drawImage(shipImages.get(curPlace), 0, 0, SHIPWIDTH, getShipPixelLength(curPlace));

								// restore coordinate system of drawingBoard to normal rotation/translation
								boardGc.restore();
								
								// remove red squares, update shipBox
								placeCleanup();
								return;
							}
							// handle any other types of placement errors
							illegalPlaceCleanup();	
						}
					}
				});
				
				// add this one grid cell to the GridPane at specified coordinates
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
		this.board = grid;

		// put gridBackground and grid in the same Pane
		Pane gridRoot = new Pane(gridBackground, grid);
		return gridRoot;
	}
	
	/**
	 * This method is called by startNewGame() to create the bottom shipBox,
	 * as well as set some fields.
	 * 
	 * This method sets the key-value pairs of rotationAmounts to be used
	 * later, creates each ship Canvas using makeShip(), and sets
	 * the curPlaceIndex to 0 and curPlace to the first ship (Carrier).
	 * 
	 * @return HBox of Ship Images
	 */
	private HBox makeShips() {
		// set values to be used later by other methods
		rotationAmounts.put(OrientationEnum.NORTH, 180);
		rotationAmounts.put(OrientationEnum.EAST, 270);
		rotationAmounts.put(OrientationEnum.SOUTH, 0);
		rotationAmounts.put(OrientationEnum.WEST, 90);
		
		HBox ships = new HBox();
		
		String[] links = new String[5];
		links[0] = "file:src/view/ShipCarrierHull.png";
		links[1] = "file:src/view/ShipBattleshipHull.png";
		links[2] = "file:src/view/ShipCruiserHull.png";
		links[3] = "file:src/view/ShipSubMarineHull.png";
		links[4] = "file:src/view/ShipDestroyerHull.png";
		
		// add each ship to the HBox
		for(int i = 0; i<shipArr.length; i++) {
			ships.getChildren().add(makeShip(shipArr[i], links[i]));
		}
		
		// 260px wide to match board width, 130px because 118 is height of Carrier
		ships.setPrefSize(260, 130);
		// space each ship evenly from one another
		ships.setSpacing(26);
		ships.setPadding(new Insets(6, 26, 6, 26));
		// save shipBox to be eaisly manipulated by other methods later
		this.shipBox = ships;
		
		// starting ship placement settings
		curPlaceIndex = 0;
		curPlace = ShipEnum.values()[curPlaceIndex];
		
		return ships;
	}
	
	/**
	 * This method takes in a ShipEnum and file link and creates the 
	 * ship Image and stores it into a Canvas node.
	 * 
	 * This method is called by makeShips() to create all the ships stored
	 * in shipBox. This method also sets some other fields needed by other
	 * methods.
	 * 
	 * @param ship the type of ship being made
	 * @param link the link to the ship's Image
	 * @return Canvas node containing the ship Image
	 */
	private Canvas makeShip(ShipEnum ship, String link) {
		// SOUTH is the default orientation for all ships
		shipOrientations.put(ship, OrientationEnum.SOUTH);
		// each unplaced ship has a null origin point
		shipOrigins.put(ship, null);
		
		Image shipImage = new Image(link, false);
		// store the shipImage to be drawn onto drawingBoard later
		shipImages.put(ship, shipImage);
		
		// set proper width and height of the ship
		Canvas canvas = new Canvas(SHIPWIDTH, getShipPixelLength(ship));
		GraphicsContext gc = canvas.getGraphicsContext2D();
		gc.drawImage(shipImage, 0, 0, SHIPWIDTH, getShipPixelLength(ship));
		
		// only show the carrier, which is the first ship to be placed
		if(ship != ShipEnum.CARRIER) {
			canvas.setVisible(false);
		}
		
		return canvas;
	}
	
	/**
	 * Returns the length in pixels that a ship's Image should be.
	 * 
	 * Note that if the size of grid cells in the player's board is changed,
	 * the hard coded pixel values here will also need to be changed. 
	 * 
	 * @param ship ShipEnum of the ship, its length field is used to determine
	 * how long the ship's Image should be
	 * @return length in pixels of the ship's Image
	 */
	private int getShipPixelLength(ShipEnum ship) {
		// returns 2, 3, 4, or 5
		int shipLength = ship.getShipLen();
		
		// the front and back of ship, 24-1 pixels so ship doesn't overlap the line
		int totalPixels = 23 + 23;
		
		// how many extra grid squares does ship take up that aren't front or end?
		int middleCells = shipLength - 2;
		
		// 24 px for each middle cell because these should overlap the grid lines
		totalPixels += middleCells * 24;
		return totalPixels;
	}
	
	/**
	 * Method used by board event handler when placing ships to see if the distance
	 * from curOrigin to curEnd are valid for the ship being currently placed.
	 * 
	 * Uses curPlace for the ShipEnum, curOrigin and curEnd for the points on the board.
	 * 
	 * @return true if a valid placement length and false otherwise.
	 */
	private boolean validLengthPlacement() {
		int shipLength = curPlace.getShipLen();
		
		// vertical check
		if(curOrigin[0] == curEnd[0]) {
			if(Math.abs(curOrigin[1] - curEnd[1]) + 1 == shipLength) {
				return true;
			}
		}
		
		// horizontal check
		if(curOrigin[1] == curEnd[1]) {
			if(Math.abs(curOrigin[0] - curEnd[0]) + 1 == shipLength) {
				return true;
			}
		}
		
		return false;
	}
	
	/**
	 * Looks at the curOrigin and curEnd points, then based on how curEnd is located
	 * returns the OrientationEnum that the ship being placed is.
	 * 
	 * This method is a helper method called by the board event handler
	 * and other related helper functions. 
	 * @return the new OrientationEnum of the ship currently being placed, null
	 * if an error occurs
	 */
	private OrientationEnum calculateOrientation() {
		// return null if points not defined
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
		
		// other error occurred
		return null;
	}
	
	/**
	 * Simple helper method to update the OrientationEnum of the ship
	 * being currently placed, updates shipOrientations HashMap. 
	 */
	private void rotateShip() {
		shipOrientations.put(curPlace, calculateOrientation());		
	}
	
	/**
	 * This method looks at curOrigin and curEnd and returns the point where
	 * a ship being placed should be drawn.
	 * 
	 * This is a helper method called in the board event handler during ship
	 * placement.
	 * @return curOrigin or curEnd depending on which represents the "upper left" corner
	 * of where the Image should be drawn on the grid, returns null  if either curOrigin
	 * or curEnd are not defined
	 */
	private int[] getDrawingGridPoint() {
		// return null, this will probably lead to exception in board event handler
		if(curOrigin == null || curEnd == null) {
			return null;
		}
		
		int curOriginSum = curOrigin[0] + curOrigin[1];
		int curEndSum = curEnd[0] + curEnd[1];
		
		// return the point which is higher and more to the left
		if(curOriginSum < curEndSum) {
			return curOrigin;
		}
		return curEnd;
	}
	
	/**
	 * This method is used in the board placement event handler to translate
	 * a grid coordinate (e.g. (1,2) or (8,10)) to a coordinate on the Canvas
	 * which is directly above the GridPane.
	 * 
	 * This helper method is necessary for retrieving the coordinates of a ship
	 * which is about to be drawn onto drawingBoard. This method works the same
	 * for both X and Y grid coordinates which are passed in. 
	 * 
	 * @param gridCoord x or y coordinate from grid
	 * @return corresponding x or y coordinate on Canvas to draw to
	 */
	private int getCanvasCoord(int gridCoord) {
		// 10 px for inset + 1 px for first line
		int canvasCoord = 11;
		
		// 23 px for square, 1 px for next square beginning
		for (int i = 0; i < gridCoord; i++) {
			canvasCoord += 24;
		}
		return canvasCoord;
	}
	
	/**
	 * This method takes in the x and y coordinates of the Canvas where a ship Image
	 * is about to be drawn, and returns an int array of the x and y coordinates.
	 * 
	 * There is also an extra 3rd int in the return - the amount to rotate the Canvas by
	 * before drawing a rotated ship. This method is called from the board placement
	 * event handler just before drawing a ship in order to get the right coordinates
	 * and rotation amount to draw with. This method correctly translates the x and y
	 * coordinates of the drawing based on the ship's rotation.
	 * @param x the x coordinate of the Canvas being drawn to
	 * @param y the y coordinate of the Canvas being drawn to
	 * @return int[3] where int[0] is the translated x coord, int[1]
	 * is the translated y coord, and int[2] is the amount to rotate the 
	 * Canvas by based on the OrientationEnum of the ship being placed
	 */
	private int[] getTranslatedCoordsAndRotation(int x, int y) {
		// look at shipOrientations to get the rotation amount of curPlace
		int rotate = rotationAmounts.get(shipOrientations.get(curPlace));
		
		int[] result = new int[3];
		// set result[2] to the rotation amount (0, 90, 180, or 270)
		result[2] = rotate;
		
		// perform pixel rotation math to get new coordinates to draw rotated ship at
		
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
		
		// an invalid rotation was found, hopefully this doesn't run ever
		return null;
	}
	
	/**
	 * Method to erase the red grid squares from the player board when 
	 * an illegal placement is attempted.
	 * 
	 * Called by placement event handler after the user tries to make
	 * an invalid placement. This method uses hard coded pixels amounts
	 * which must be changed if the grid sizes change.
	 */
	private void illegalPlaceCleanup() {
		// get the origin and end point saved canvases
		Canvas origin = boardCanvases[curOrigin[0]][curOrigin[1]];
		Canvas end = boardCanvases[curEnd[0]][curEnd[1]];
		
		// remove all red squares from the player board
		GraphicsContext cleanGc = origin.getGraphicsContext2D();
		cleanGc.clearRect(1.5, 1.5, 21.5, 21.5);
		
		cleanGc = end.getGraphicsContext2D();
		cleanGc.clearRect(1.5, 1.5, 21.5, 21.5);
		
		// reset curOrigin and curEnd to make new placement
		curOrigin = null;
		curEnd = null;
	}
	
	/**
	 * Method to erase red squares from the player board after a placement
	 * is made, then handle if the last ship has just been placed.
	 * 
	 * Called by placement event handler after the user places a ship. This method
	 * removes all red squares from placement board, updates curPlace to the 
	 * next ship being placed, removes the most recently placed ship Canvas from
	 * shipBox and makes the next ship visible, then if the last ship was the ship
	 * just placed sets placementPhase to false and adds new buttons to shipBox.
	 * There is one button to confirm fleet placement and one to reset fleet placement.
	 * This method uses hard coded pixels amounts which must be changed if the grid 
	 * sizes change.
	 */
	private void placeCleanup() {
		// get the origin and end point saved canvases
		Canvas origin = boardCanvases[curOrigin[0]][curOrigin[1]];
		Canvas end = boardCanvases[curEnd[0]][curEnd[1]];
		
		// remove all red squares from the player board
		GraphicsContext gc = origin.getGraphicsContext2D();
		gc.clearRect(1.5, 1.5, 21.5, 21.5);
		
		gc = end.getGraphicsContext2D();
		gc.clearRect(1.5, 1.5, 21.5, 21.5);
		
		// reset curOrigin and curEnd to make new placement
		curOrigin = null;
		curEnd = null;
		
		// remove ship that was just placed
		if (!shipBox.getChildren().isEmpty()) {
		    shipBox.getChildren().remove(0);
		    // make next ship visible to player
		    if (!shipBox.getChildren().isEmpty()) {
		        shipBox.getChildren().get(0).setVisible(true);
		    }
		}
		
		curPlaceIndex += 1;
		// check if last ship was just placed
		if(curPlaceIndex >= 5) {
			// set all placement fields to sentinel values
			curPlaceIndex = -1;
			curPlace = null;
			// end the placementPhase of the game
			placementPhase = false;
			
			// fill shipBox which held ships with two new buttons
			shipBox.setSpacing(25);
			shipBox.setPadding(new Insets(10, 0, 0, 10));
			shipBox.getChildren().addAll(makeResetPlacementButton(), makeConfirmPlacementButton());
		} else {  // update curPlace to the next ShipEnum being placed
			curPlace = shipArr[curPlaceIndex];
		}

	}
	
	/**
	 * Method to make the "reset" button after ships have been placed,
	 * including its event handler.
	 * 
	 * Note in its current state the event handler needs to be updated.
	 * When this button is clicked, it has to do four things.
	 * 1. Clear the drawingBoard of all ship Images
	 * 2. Clear shipBox of all buttons currently in it
	 * 3. call makeShips() to fill shipBox with ships and begin placementPhase
	 * 4. Clear the BattleshipBoard via the controller (controller has not
	 * implemented this method yet)
	 * @return the reset button to be stored in shipBox
	 */
	private Button makeResetPlacementButton() {
		Button resetButton = new Button("Reset Ships");
		resetButton.setOnAction((event) -> {
			/**
			 * Temporary event handler!
			 * Will not work when two players are involved.
			 * However, it does work perfectly fine for single player
			 * mode against the bot.
			 */
			setupGameMenu();
		});
		return resetButton;
	}
	
	/**
	 * Method to make the "confirm" button after ships have been placed,
	 * including its event handler.
	 * 
	 * The event handler for this button clears shipBox of all buttons then
	 * calls on the controller to set the player's fleet as ready and fully
	 * placed. 
	 * Note this event handler may need to be revised. In its current state,
	 * it is hard coded to only work for Player 1's ship placement. Player 2's
	 * placement logic in the method (as well as the rest of the application) is
	 * not yet implemented. 
	 * I believe it calls on the correct controller method to lock in the fleet 
	 * placement,but there may be another method intended to serve this purpose?
	 * @return the confirm button to be stored in shipBox
	 */
	private Button makeConfirmPlacementButton() {
		Button confirmButton = new Button("Confirm Fleet Placement");
		confirmButton.setOnAction((event) -> {
			// ready Player 1's fleet in model
			controller.setPlayerReady(1);
			// clear buttons from shipBox
			shipBox.getChildren().clear();
		});
		return confirmButton;
	}
	
	/**
	 * This method is used to add a hitmarker to the hitMap or board grids!
	 * 
	 * This method takes in the Canvas which is stored in the StackPanes which
	 * is stored in the hitMap and board GridPanes, then adds either a white
	 * or red circle to the gird cell depending on if there was a hit or not.
	 * Note that the size of the hitmarker can be changed, but I personally
	 * found this size to be best. Larger sizes took up too much of the cell and
	 * too many of them became overwhelming to the eye. Note these values are 
	 * hard coded in but would only have to be changed here and nowhere else
	 * in the program.
	 * @param cell the Canvas stored in a grid cell from either the hitMap or board
	 * @param isAHit true if a ship was hit by the shot, false otherwise
	 */
	private void drawHitMarker(Canvas cell, boolean isAHit) {
		GraphicsContext gc = cell.getGraphicsContext2D();
		
		if(isAHit) {
			gc.setFill(Color.RED);
		} else {
			gc.setFill(Color.WHITE);
		}
		
		// start at 6 to give 5 px inset and account for 1px line. Make a smaller aesthetic circle
		gc.fillOval(6, 6, 12, 12);
		
	}
}