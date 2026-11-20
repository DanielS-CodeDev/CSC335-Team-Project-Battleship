import javafx.application.Application;
import view.BattleshipView;

public class Battleship {
	public static void main(String[] args) {
		Application.launch(BattleshipView.class, args);
	}
}

/*

Click on ship
	currentlyPlacing updates

Click on Grid Square

Call Controller placeShip(), check if valid

Place Ship on that grid square

Rotate image, place again

*/

