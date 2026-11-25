package view;

import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

/**
 * Represents a menu in the Battleship application by creating JavaFX Scene
 * paired some additional features. Provides the ability to switch the title and
 * scene of the Stage provided into the constructor by calling switchTo(). The
 * Scene in the menu contains a BorderPane.
 * 
 * @author Kevin Arguelles
 */
class BattleshipMenu {
	private Stage stage;
	private String title;
	private Scene scene;
	private BorderPane borderPane;
	
	/**
	 * Initializes the menu by storing the associated stage, title, and window
	 * width and height.
	 * 
	 * @author Kevin Arguelles
	 * @param primaryStage the stage the menu can access to switch the scene
	 * @param menuTitle the title the menu can switch the stage title to
	 * @param width the width in pixels of the created scene
	 * @param height the height in pixels of the created scene
	 */
	BattleshipMenu(Stage primaryStage, String menuTitle, int width, int height){
		stage = primaryStage;
		title = menuTitle;
		borderPane = new BorderPane();
		scene = new Scene(borderPane, width, height);
	}
	
	/**
	 * Switches the stage's title and scene to the menu's title and scene.
	 * 
	 * @author Kevin Arguelles
	 */
	void switchTo() {
		stage.setTitle(title);
		stage.setScene(scene);
	}
	
	/**
	 * Returns the Scene that represents the menu
	 * 
	 * @author Kevin Arguelles
	 * @return the scene used by the menu
	 */
	Scene getScene() {
		return scene;
	}
	
	/**
	 * Returns the BorderPane that is the root node of the menu scene.
	 * 
	 * @author Kevin Arguelles
	 * @return the border pane used by the menu
	 */
	BorderPane getBorderPane() {
		return borderPane;
	}
}
