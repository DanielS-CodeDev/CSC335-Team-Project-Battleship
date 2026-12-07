import javafx.application.Application;
import view.BattleshipView;

/**
 * Starts the Battleship JavaFX application. There is both a singleplayer mode
 * with three difficulties (as mentioned in README.md) and online play through
 * a server and client.
 * 
 * @author Kevin Arguelles
 * @author Daniel Shapiro
 * @author Gabriel Lopez
 * @author Ethan Semanko
 */
public class Battleship {
	/**
	 * Starts the Battleship JavaFX application
	 * 
	 * @author Gabriel Lopez
	 * @param args unused
	 */
	public static void main(String[] args) {
		Application.launch(BattleshipView.class, args);
	}
}
