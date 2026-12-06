package view;

import network.Client;
import network.Server;
import network.Message.MessageType;

import java.io.IOException;

import controller.BattleshipBot;
import controller.BattleshipBot.DifficultyEnum;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Class which extends JavaFX Application, when ran creates the GUI for the 
 * user to play Battleship.
 * 
 * Currently is capable of playing a multiplayer game, with graceful disconnects
 * and rematch capability.
 * 
 * Note that the original game logic was moved into a separate class
 * BattleshipGameView.java.
 * 
 * @version 2.0
 * @author Kevin Arguelles
 * @author Gabriel Lopez
 */

public class BattleshipView extends Application {
	
	private Stage stage;
	private BattleshipMenu mainMenu;
	private BattleshipMenu singleplayerMenu;
	private BattleshipMenu multiplayerMenu;
	private BattleshipMenu serverMenu;
	private BattleshipMenu clientMenu;
	// Game window (should be used for both single and multiplayer)
	BattleshipGameView gameView;
	
	// The constant dimensions of the GUI
	private static final int WINDOW_WIDTH = 650;
	private static final int WINDOW_HEIGHT = 650;
	
	// Network fields
	private Server server;
	private Client client;
	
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
		
		// The game window / view is treated as a menu for simplicity
		gameView = new BattleshipGameView(stage, WINDOW_WIDTH, WINDOW_HEIGHT);
		
		// Menus
		mainMenu = new BattleshipMenu(stage, "Battleship",
				WINDOW_WIDTH, WINDOW_HEIGHT);
		setupMainMenu();
		// Save the main switch for the game (used when exiting a match)
		gameView.setOnExit(() -> {mainMenu.switchTo();});
		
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
		
		// Start at main menu
		mainMenu.switchTo();
		
		stage.show();
	}
	
	/// All the methods below set up the UI for every menu aside from the game
	/// menu, which doesn't work the same way

	/**
	 * Sets up the controls for the main menu of the application.
	 * 
	 * @author Kevin Arguelles
	 */
	@SuppressWarnings("unused")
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
	@SuppressWarnings({ "unchecked", "unused" })
	private void setupSingleplayerMenu() {
		BorderPane borderPane = singleplayerMenu.getBorderPane();
		VBox buttons = new VBox();
		buttons.setSpacing(10);
		buttons.setAlignment(Pos.CENTER);
		borderPane.setCenter(buttons);
		
		@SuppressWarnings("rawtypes")
		ChoiceBox difficultyChoiceBox = new ChoiceBox();
		difficultyChoiceBox.getItems().addAll("Easy", "Normal", "Hard");
		
		Button startButton = new Button("Play");
		startButton.setOnAction((event) -> {
			// Allow the user to continue after a difficulty is selected
			if (difficultyChoiceBox.getValue() != null) {
				if (difficultyChoiceBox.getValue().equals("Easy"))
					gameView.startSingleplayer(DifficultyEnum.EASY);
				else if (difficultyChoiceBox.getValue().equals("Normal"))
					gameView.startSingleplayer(DifficultyEnum.NORMAL);
				else
					gameView.startSingleplayer(DifficultyEnum.HARD);
			}
		});
		Button backButton = new Button("Back");
		backButton.setOnAction((event) -> {
			mainMenu.switchTo();
		});
		
		buttons.getChildren().addAll(difficultyChoiceBox, startButton,
				backButton);
	}
	
	/**
	 * Sets up the controls for the multiplayer menu. This menu provides 
	 * the ability host a game or join a game.
	 * 
	 * @author Kevin Arguelles
	 */
	@SuppressWarnings("unused")
	private void setupMultiplayerMenu() {
		BorderPane borderPane = multiplayerMenu.getBorderPane();
		VBox buttons = new VBox();
		buttons.setSpacing(10);
		buttons.setAlignment(Pos.CENTER);
		borderPane.setCenter(buttons);
		
		Button hostButton = new Button("Host Game");
		hostButton.setOnAction((event) -> {
			serverMenu.switchTo();
			server = new Server(4000);
			new Thread(() -> {
				try {
					server.connectToClient();
					// We want to run this on FX event queue and not this thread
					Platform.runLater(() -> {
						gameView.startMultiplayer(server);
					});
				} catch (IOException e) {
					e.printStackTrace();
					// If something goes wrong return to the main menu
					Platform.runLater(() -> {
						mainMenu.switchTo();
					});
				}
			}).start();
			
		});
		Button joinButton = new Button("Join Game");
		joinButton.setOnAction((event) -> {
			clientMenu.switchTo();
		});
		Button backButton = new Button("Back");
		backButton.setOnAction((event) -> {
			mainMenu.switchTo();
		});
		
		buttons.getChildren().addAll(hostButton, joinButton, backButton);
	}
	
	/**
	 * Sets up the controls for the server menu. This menu prompts for a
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
		
		Label info = new Label("Waiting for client to connect.");
		info.setAlignment(Pos.CENTER);
		
		Button backButton = new Button("Back");
		backButton.setOnAction((event) -> {
			try {
				server.closeConnection();
			} catch (IOException e) {
				e.printStackTrace();
			}
			mainMenu.switchTo();
		});
		
		connectionFields.getChildren().addAll(info, backButton);
	}
	
	/**
	 * Sets up the controls for the client menu. This menu is used to connect
	 * to a host game by prompting for an IP address and a hosting password.
	 * When connect is pressed an connection to the server is attempted and
	 * if it succeeds authentication is attempted with the provided password.
	 * 
	 * @author Kevin Arguelles
	 */
	@SuppressWarnings("unused")
	private void setupClientMenu() {
		BorderPane borderPane = clientMenu.getBorderPane();
		VBox connectionFields = new VBox();
		connectionFields.setSpacing(10);
		connectionFields.setAlignment(Pos.CENTER);
		borderPane.setCenter(connectionFields);
		
		client = new Client(4000); // Port hard coded, doesn't really matter
		
		HBox ipField = new HBox();
		TextField ipInput = new TextField();
		ipField.getChildren()
			.addAll(new Label("IP Address: "), ipInput);
		ipField.setAlignment(Pos.CENTER);
		
		Button connectButton = new Button("Connect");
		connectButton.setOnAction((event) -> {
			if (ipInput.getText().length() == 0) {
				 return;
			}
			
			try {
				client.connectToServer(ipInput.getText());
				gameView.startMultiplayer(client);
			} catch (IOException e) {
				Alert ipError = new Alert(AlertType.ERROR, "Could not connect "
						+ "to: " + ipInput.getText());
				ipError.show();
			}

		});
		
		Button backButton = new Button("Back");
		backButton.setOnAction((event) -> {
			try {
				client.closeConnection();
			} catch (IOException e) {
				e.printStackTrace();
			}
			mainMenu.switchTo();
		});
		
		connectionFields.getChildren().addAll(ipField, connectButton,
				backButton);
	}
}