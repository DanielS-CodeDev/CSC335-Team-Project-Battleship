package view;

import java.io.IOException;
import java.util.HashMap;

import controller.BattleshipBot;
import controller.BattleshipController;
import java.util.Observable;
import java.util.Observer;
import java.util.Optional;

import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.util.Duration;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import javafx.animation.PauseTransition;
import javafx.scene.Scene;
import javafx.scene.image.ImageView;
import model.BattleshipModel;
import model.BattleshipModel.ShotResult;
import model.OrientationEnum;
import model.ShipEnum;
import network.Message;
import network.Message.MessageType;
import network.MessageSocket;
import network.Server;


/**
 * Represents the Battleship game when the user is playing in singleplayer or
 * multiplayer.
 * 
 * Note that the singleplayer functionality does not work yet.
 * 
 * @author Kevin Arguelles
 * @author Gabriel Lopez
 * @author Ethan Semanko
 */
@SuppressWarnings("deprecation")
public class BattleshipGameView implements Observer {
	// This is the top level container for all components of GUI
		
	// used for interacting with model, game logic, and loading BattleshipBoard
	private BattleshipController controller;
		
	// Bottom HBox that holds player's ships before fleet placement
	private StackPane shipBox;
		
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
		
	// record the two points picked by player during placemen
	int[] curOrigin = null;
	int[] curEnd = null;
		
	// This stores the board canvases for easy hit marker event handling
	Canvas[][] boardCanvases = new Canvas[BOARDSIZE][BOARDSIZE];
	// This stores the hitMap canvases for easy hit marker event handling
	Canvas[][] hitMapCanvases = new Canvas[BOARDSIZE][BOARDSIZE];

	// Game fields
	private Stage stage;
	
	private BattleshipMenu gameMenu;
	
	// Turn display
	boolean isUserReady;
	boolean isOpponentReady;
	Label turnText;

	// Represents the player 1 or 2 for the current instance of the program
	private int userPlayer;
	
	// Multiplayer
	private boolean multiplayer;
	private boolean host;
	
	private MessageSocket socket;
	
	private Timeline poller;
	
	// Menuing
	private boolean userWantsRematch;
	private boolean opponentWantsRematch;
	
	private boolean disconnectHandled;
	
	// Functional interface to return to a menu "on exiting a game"
	private Runnable onExit;
	
	/**
	 * Sets the action performed by the upon leaving a match. Expected to be
	 * some sort of main menu.
	 * 
	 * @author Kevin Arguelles
	 * @param onExit
	 */
	public void setOnExit(Runnable onExit) {
		this.onExit = onExit;
	}
	
	/**
	 * Updates the turn indicator using the state of the game.]
	 * 
	 * @author Kevin Arguelles
	 */
	public void updateTurnIndicator() {
		if (placementPhase)
			return;
		if (!isUserReady) {
			turnText.setVisible(false);
			return;
		}
		turnText.setVisible(true);
		if (!isOpponentReady)
			turnText.setText("Waiting for opponent...");
		else if (controller.getCurrentPlayer() == userPlayer)
			turnText.setText("Your turn");
		else
			turnText.setText("Opponent's turn");
		return;
	}
	/**
	 * Updates the board of the player who received a change by drawing white
	 * and red pegs.
	 * 
	 * @author Kevin Arguelles
	 * @param o unused
	 * @param arg expected to be either the integer 1 or 2 indicating player 1
	 * or player 2
	 */
	@Override
	public void update(Observable o, Object arg) {
		// Filter out all updates that aren't indicating one of the two players
		if (!(arg instanceof Integer)) {
			return;
		}
		
		// Updates to the board pegs don't happen during placement
		if (placementPhase)
			return;
		
		int curPlayer = (int) arg;
		
		// Note: The hit map and board canvases are stored in opposite order
		// so they have to be transposed when drawing to work correctly
		
		// Hit map updates
		if (curPlayer == userPlayer) {
			char[][] trackingBoard = controller.getTrackingBoard(curPlayer);
			for (int i = 0; i < 10; i++) {
				for (int j = 0; j < 10; j++) {
					if (trackingBoard[i][j] != '-') {
						boolean wasHit = trackingBoard[i][j] == 'X';
						drawHitMarker(hitMapCanvases[j][i], wasHit);
					}
				}
			}
		}
		// Incoming shot updates
		if (curPlayer != userPlayer) {
			char[][] trackingBoard = controller.getTrackingBoard(curPlayer);
			for (int i = 0; i < 10; i++) {
				for (int j = 0; j < 10; j++) {
					if (trackingBoard[i][j] != '-') {
						boolean wasHit = trackingBoard[i][j] == 'X';
						drawHitMarker(boardCanvases[j][i], wasHit);
					}
				}
			}
		}
		
	}
	
	/**
	 * Initializes the GUI view for the battleship game. Note that the game
	 * is only supported for multiplayer currently.
	 * 
	 * @author Kevin Arguelles
	 * @param primaryStage the root stage used by the program
	 * @param width the width of the game view in pixels
	 * @param height the height of the game view in pixels
	 */
	@SuppressWarnings("unused")
	public BattleshipGameView(Stage primaryStage, int width, int height) {
		stage = primaryStage;
		gameMenu = new BattleshipMenu(stage, "Game window",
				width, height);
		socket = null;
		multiplayer = false; // Default value for close request
		stage.setOnCloseRequest((event) -> {
			if (!multiplayer) 
				return;
			try {
				socket.closeConnection();
			} catch (IOException e) {
				e.printStackTrace();
			}
		});
	}
	
	/**
	 * Starts a singleplayer game.
	 * 
	 * @author Kevin Arguelles
	 * 
	 */
	public void startSingleplayer(BattleshipBot.DifficultyEnum difficulty) {
		boolean singleplayer = true;
		multiplayer = !singleplayer;
		userPlayer = 1;
		
		BattleshipModel model = new BattleshipModel(true);
		controller = new BattleshipController(model, difficulty);
		controller.addObserver(this);
		
		// Game UI setup
		curOrigin = null;
		curEnd = null;
		setupGameMenu();
			    
		gameMenu.switchTo();
	}
	
	/**
	 * Starts the multiplayer game for a server or client.
	 * 
	 * @author Kevin Arguelles
	 * @param userSocket either a Server socket or a Client socket
	 */
	public void startMultiplayer(MessageSocket userSocket) {
		// Game logic setup
		boolean singleplayer = false;
		socket = userSocket;
		host = userSocket instanceof Server;
		userPlayer = host ? 1 : 2;
		controller = new BattleshipController(singleplayer, userPlayer);
		multiplayer = !singleplayer;
		controller.addObserver(this);

		isUserReady = false;
		isOpponentReady = false;
		userWantsRematch = false;
		opponentWantsRematch = false;
		
		disconnectHandled = false;
		// Game UI setup
		curOrigin = null;
	    curEnd = null;
	    setupGameMenu();
	    
	    gameMenu.switchTo();
	    
	    // Very important, this reads messages from the network for the game
	    // and acts like a game loop
		startGamePoller();
	}
	
	/**
	 * Checks if both players want a rematch and starts a new game if they do
	 * 
	 * @author Kevin Arguelles
	 */
	private void checkRematch() {
		if (userWantsRematch && opponentWantsRematch) {
			userWantsRematch = false;
	        opponentWantsRematch = false;
			controller.resetGame(!multiplayer, userPlayer);
			disconnectHandled = false;
			curOrigin = null;
		    curEnd = null;
		    setupGameMenu();
		}
	}
	
	/**
	 * Starts the timeline that reads from the blocking queue.
	 * 
	 * @author Kevin Arguelles
	 */
	@SuppressWarnings("unused")
	private void startGamePoller() {
		
		// Setup consumer for the blocking queue
		poller = new Timeline(new KeyFrame(Duration.millis(50), (event) -> {
			Message message;
			
			// Should we close socket
			boolean otherside_dropped_out = false;
			while ((message = socket.readMessage()) != null) {
				System.out.println("Read message: " + message.getType().name());
				
				switch (message.getType()) {
				case MessageType.READY:
					controller.setPlayerReady(opponentOf(userPlayer));
					isOpponentReady = true;
					updateTurnIndicator();
					break;
				case MessageType.FIRE:
					// Register the opponent shot and send back the result
					int[] coords = message.getCoordinate();
					// This case blocks multiple valid shots get sent in short
					processOpponentShot(coords);
					break;
				// Received result of shooting on opponent's board
				case MessageType.HIT:
					processShotResult(message, true);
					break;
				case MessageType.MISS:
					processShotResult(message, false);
					break;
				case MessageType.SUNK:
					processShotResult(message, true);
					// Notify player they sunk a ship
					playAnimation("explosion_sprite_animated.gif", 2.0, () -> {
                        enemySinkAlert();
                    });
					break;
				case MessageType.DONE: // Player win
					processShotResult(message, true);
					// Game over menu
					gameOverAlert("You won!");
					break;
				case MessageType.REMATCH:
					opponentWantsRematch = true;
					checkRematch();
					break;
					
				// Side still alive gets a TCP Fin message (EOF)
				// Need to shut down but nothing to disconnect
				case MessageType._DROPPED_DISCONNECT:
					otherside_dropped_out = true;
					// intentional dropthrough to next case
					
				case MessageType.DISCONNECT:	
					if (disconnectHandled)
						return;
					disconnectHandled = true;
					
					if (!otherside_dropped_out) {
						multiplayerDisconnect();
					}
					// Put the exit code in the event queue to it runs on the
					// right thread
					Platform.runLater(() -> {
						Alert disconnectAlert = 
						    new Alert(AlertType.INFORMATION,
						    		"Your opponent left the game.");
						disconnectAlert.setOnHidden(e -> {
							if (onExit != null) {
								onExit.run();
							}
							});
						disconnectAlert.show();
					});
					break;
					
				default:
					break;
				}
			}
		}));
		
		poller.setCycleCount(Animation.INDEFINITE);
		poller.play();
	}
	
	/**
	 * Makes a shot by sending a message over the server to the opposing player.
	 * Note that this method only sends a message, it doesn't update the state
	 * of the game on either instance of the program.
	 * 
	 * @author Kevin Arguelles
	 * @param event the event generated by clicking a cell on the hit map
	 * @param cell the canvas that represents a cell
	 * @param col the column index of the cell
	 * @param row the row index of the cell
	 */
	private void makeShot(MouseEvent event, Canvas cell, int col, 
			int row) {
		// Return early if game is not ready or player is not current user / bot
		if (placementPhase || controller.getCurrentPlayer() != userPlayer)
			return;
		// Attempt multiplayer shot
		if (multiplayer)
			socket.sendMessage(MessageType.FIRE, col, row);
		// Singleplayer valid shot
		else {
			// Return early if shot was already made or the game isn't active
			if (!controller.didGameStart() ||
					controller.wasShotMade(userPlayer, col, row))
				return;
			controller.makeShot(userPlayer, col, row);
			switch(controller.getLastShotResult()) {
			case ShotResult.HIT:
				break;
			case ShotResult.MISS:
				break;
			case ShotResult.SUNK:
				playAnimation("explosion_sprite_animated.gif", 2.0, () -> {
                    enemySinkAlert();
                });
				break;
			case ShotResult.WIN:
				gameOverAlert("You won!");
				return;
			}
			controller.botMakeShot();
			switch(controller.getLastShotResult()) {
			case ShotResult.HIT:
				break;
			case ShotResult.MISS:
				break;
			case ShotResult.SUNK:
				playAnimation("explosion_sprite_animated.gif", 2.0, null);
				break;
			case ShotResult.WIN:
				gameOverAlert("You lost!");
				return;
			}
		}
	}
	
	/**
	 * Processes the result of a user;s shot made at the coordinates coords.
	 * 
	 * Note: Indented for multiplayer
	 * 
	 * @author Kevin Arguelles
	 * @param message a message sent from the opponent
	 * @param isHit true if hit false if miss
	 */
	private void processShotResult(Message message,
			boolean isHit) {
		int[] coords = message.getCoordinate();
		drawHitMarker(hitMapCanvases[coords[0]][coords[1]], isHit);
		controller.advanceTurn();
		updateTurnIndicator();
	}
	/**
	 * Processes an opponent's shot made at the coordinates coords.
	 * 
	 * Note: Indented for multiplayer
	 * 
	 * @author Kevin Arguelles
	 * @param coords coordinates specified by {col, row}
	 */
	private void processOpponentShot(int coords[]) {
		if (controller.getCurrentPlayer() != opponentOf(userPlayer))
			return;
		if (controller.wasShotMade(opponentOf(userPlayer), coords[0], coords[1]))
			return;
				
		controller.makeShot(opponentOf(userPlayer), coords[0], coords[1]);
		updateTurnIndicator();
		
		switch (controller.getLastShotResult()) {
		case ShotResult.HIT:
			socket.sendMessage(MessageType.HIT, coords[0], coords[1]);
			break;
		case ShotResult.MISS:
			socket.sendMessage(MessageType.MISS, coords[0], coords[1]);
			break;
		case ShotResult.SUNK:
			socket.sendMessage(MessageType.SUNK, coords[0], coords[1]);
			playAnimation("explosion_sprite_animated.gif", 2.0, null);
			break;
		case ShotResult.WIN: // Player loss
			socket.sendMessage(MessageType.DONE, coords[0], coords[1]);
			gameOverAlert("You lost!");
			break;
		}
	}
	
	/**
	 * Disconnects a player from a multiplayer game.
	 * 
	 * @author Kevin Arguelles
	 */
	private void multiplayerDisconnect() {
		if (!multiplayer)
			return;
		poller.stop();
		multiplayer = false;
		try {
			socket.closeConnection();
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
	/**
	 * Alerts the player when they sink an enemy ship. Should not be used on
	 * the last ship, and should instead indicate with a gameOverAlert().
	 * 
	 * @author Kevin Arguelles
	 */
	private void enemySinkAlert() {
		Alert shipSunkAlert = new Alert(AlertType.INFORMATION, "You "
				+ "sunk an enemy ship!");
		shipSunkAlert.show();
	}
	/**
	 * Alerts the player with a game over message and asks them if they want to
	 * rematch or quit the game.
	 * 
	 * @author Kevin Arguelles
	 * @param message a message string displayed by the alert.
	 */
	private void gameOverAlert(String message) {
		turnText.setVisible(false);
		ButtonType rematch = new ButtonType("Rematch", ButtonData.OK_DONE);
		ButtonType quit = new ButtonType("Quit", ButtonData.CANCEL_CLOSE);
		Alert overAlert = new Alert(AlertType.INFORMATION, message,
				rematch, quit);
		// Singleplayer handler
		if (!multiplayer) {
			Platform.runLater(() -> {
				Optional<ButtonType> result = overAlert.showAndWait();
				if (result.isPresent() && result.get() == rematch) {
					controller.resetGame(!multiplayer, userPlayer);
					isUserReady = false;
					isOpponentReady = false;
					curOrigin = null;
				    curEnd = null;
				    setupGameMenu();
				} else { // QUIT
					if (onExit != null) {
						onExit.run();
					}
				}
			});
			return;
		}
		// Multiplayer handler
		Platform.runLater(() -> {
			Optional<ButtonType> result = overAlert.showAndWait();
			if (result.isPresent() && result.get() == rematch) {
				userWantsRematch = true;
				socket.sendMessage(MessageType.REMATCH);
				checkRematch();
			} else { // QUIT
				multiplayerDisconnect();
				if (onExit != null) {
					onExit.run();
				}
			}
		});
	}
	
	/**
	 * Returns the opponent of the provided player.
	 * 
	 * @author Kevin Arguelles
	 * @param player a player 1 or 2
	 * @return the opposing player 2 or 1
	 */
	private int opponentOf(int player) {
		return (player % 2) + 1;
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
	 * 
	 * @author Gabriel Lopez
	 */
	private void setStage() {
		// BorderPane will be which holds the GridPane and other components
		BorderPane mainPane = gameMenu.getBorderPane();
		
		Pane hitMap = makeHitMap();
		mainPane.setTop(hitMap);
		
		// same size as board grid + insets
		this.drawingBoard = new Canvas(260, 260);
		// mouse clicks will activate the GridPane beneath this canvas
		drawingBoard.setMouseTransparent(true);
		Pane board = makeBoard();
		// add Canvas on top to allow for drawing ships
		board.getChildren().add(drawingBoard);
		board.getChildren().get(1).toFront(); // Move cell canvases on top
		mainPane.setCenter(board);
		
		StackPane bottomControls = new StackPane();
		
		turnText = new Label();
		turnText.setAlignment(Pos.BOTTOM_CENTER);
		turnText.setVisible(false);
		
		turnText.setText("Waiting for opponent...");
		
		StackPane ships = makeShips();
		ships.setAlignment(Pos.BOTTOM_LEFT);
		bottomControls.getChildren().addAll(turnText, ships);
		// HBox of ships, only first ship set to visible
		mainPane.setBottom(bottomControls);
		
		// Center the board
		hitMap.translateXProperty().bind(mainPane.widthProperty()
				.subtract(260).divide(2));
		board.translateXProperty().bind(mainPane.widthProperty()
				.subtract(260).divide(2));
	}
	
	/**
	 * This method creates a new BattleshipController, sets the placementPhase
	 * flag to true, then sets the GridPanes and HBox to the application's stage.
	 * 
	 * This method calls on setStage() to create the actual components and set
	 * them. This method can be called on by start() when the application is
	 * first created, or by a "New Game"/"Rematch" button event handler.
	 * 
	 * @author Gabriel Lopez
	 */
	public void setupGameMenu() {
		// set to the stage's scene the GridPanes, and HBox of ships
		setStage();
		
		// if loading in a saved game, this may not be true!
		placementPhase = true;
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
	 * @author Gabriel Lopez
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
				int y = rowIndex;
				int x = colIndex;
				
				// add Canvas to hitMapCanvases for easy manipulation later
				hitMapCanvases[x][y] = myGridCell;
				
				// add Canvas to the outer StackPane
				sp.getChildren().add(myGridCell);
				
				// create event handler for editable square
				sp.setOnMouseClicked((event) -> {
					makeShot(event, myGridCell, x, y);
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
	 * @author Gabriel Lopez
	 * @return a Pane containing the GridPane which holds StackPanes which
	 * hold Canvas Nodes, and containing a Canvas Node which has the blue
	 * background color.
	 */
	@SuppressWarnings("unused")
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
							// the current client is always player 1
							if(controller.placeShip(userPlayer, curPlace, curOrigin, calculateOrientation())) {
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
	 * @author Gabriel Lopez
	 * @return HBox of Ship Images
	 */
	private StackPane makeShips() {
		// set values to be used later by other methods
		rotationAmounts.put(OrientationEnum.NORTH, 180);
		rotationAmounts.put(OrientationEnum.EAST, 270);
		rotationAmounts.put(OrientationEnum.SOUTH, 0);
		rotationAmounts.put(OrientationEnum.WEST, 90);
		
		StackPane ships = new StackPane();
		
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
		ships.setPadding(new Insets(6, 26, 6, 26));
		// save shipBox to be easily manipulated by other methods later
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
	 * @author Gabriel Lopez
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
	 * @author Gabriel Lopez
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
	 * @author Gabriel Lopez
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
	 * 
	 * @author Gabriel Lopez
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
	 * 
	 * @author Gabriel Lopez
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
	 * 
	 * @author Gabriel Lopez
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
	 * @author Gabriel Lopez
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
	 * 
	 * @author Gabriel Lopez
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
	 * 
	 * @author Gabriel Lopez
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
	 * 
	 * @author Gabriel Lopez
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
			HBox buttons = new HBox();
			buttons.setSpacing(10);
			buttons.setAlignment(Pos.CENTER);
			buttons.getChildren().add(makeResetPlacementButton());
			buttons.getChildren().add(makeConfirmPlacementButton());
			shipBox.getChildren().add(buttons);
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
	 * 
	 * @author Gabriel Lopez
	 * @return the reset button to be stored in shipBox
	 */
	@SuppressWarnings("unused")
	private Button makeResetPlacementButton() {
		Button resetButton = new Button("Restart");
		resetButton.setOnAction((event) -> {
			GraphicsContext boardGc = drawingBoard.getGraphicsContext2D();
			boardGc.clearRect(0, 0, drawingBoard.getWidth(),
					drawingBoard.getHeight());
			
			StackPane bottomControls = new StackPane();
			StackPane ships = makeShips();
			ships.setAlignment(Pos.BOTTOM_LEFT);
			bottomControls.getChildren().addAll(turnText, ships);
			// HBox of ships, only first ship set to visible
			gameMenu.getBorderPane().setBottom(bottomControls);
			
			if (multiplayer) {
				userPlayer = host ? 1 : 2;
				controller.resetGame(!multiplayer, userPlayer);
			} else {
				userPlayer = 1;
				controller.resetGame(!multiplayer);
			}
			curOrigin = null;
			curEnd = null;
			placementPhase = true;
		});
		resetButton.setAlignment(Pos.CENTER);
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
	 * 
	 * @author Gabriel Lopez
	 * @return the confirm button to be stored in shipBox
	 */
	@SuppressWarnings("unused")
	private Button makeConfirmPlacementButton() {
		Button confirmButton = new Button("Confirm");
		confirmButton.setOnAction((event) -> {
			// ready Player's fleet in model
		    controller.setPlayerReady(userPlayer);
		    if (multiplayer) {
		    	socket.sendMessage(MessageType.READY);
		    	isUserReady = true;
		    	updateTurnIndicator();
			} else {
		    	controller.botPlaceShips();
			}
			// clear buttons from shipBox
			shipBox.getChildren().clear();
		});
		confirmButton.setAlignment(Pos.CENTER);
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
	 * 
	 * @author Gabriel Lopez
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
	/**
	 * Displays an animation before performing an additional action.
	 *
	 * @author Ethan Semanko
	 * @param fileName name of the animation file
	 * @param seconds duration of the animation
	 * @param onFinished action performed after the animation
	 */
	private void playAnimation(String fileName, double seconds,
	                           Runnable onFinished) {

	    Image gif = new Image("file:src/view/" + fileName);

	    if (gif.isError()) {
	        gif.getException().printStackTrace();

	        if (onFinished != null) {
	            onFinished.run();
	        }

	        return;
	    }

	    ImageView image = new ImageView(gif);

	    image.setFitWidth(stage.getWidth());
	    image.setFitHeight(stage.getHeight());
	    image.setPreserveRatio(true);

	    Stage popup = new Stage();
	    popup.initOwner(stage);
	    popup.initStyle(javafx.stage.StageStyle.UNDECORATED);

	    StackPane root = new StackPane(image);

	    popup.setScene(new Scene(root, stage.getWidth(),
	            stage.getHeight()));

	    popup.setX(stage.getX());
	    popup.setY(stage.getY());
	    popup.show();

	    PauseTransition pause =
	            new PauseTransition(Duration.seconds(seconds));

	    pause.setOnFinished(event -> {
	        popup.close();

	        if (onFinished != null) {
	            onFinished.run();
	        }
	    });

	    pause.play();
	}
}
