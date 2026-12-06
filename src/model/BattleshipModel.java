package model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Observable;
import java.util.Set;

/**
 * Stores the authoritative state and rules for a two-player Battleship game.
 * Board handles ship placement; this class handles readiness, shots and turns.
 * Coordinates are [x, y], where x is the column and y is the row.
 *
 * @author Ethan Semanko
 */
@SuppressWarnings("deprecation")
public class BattleshipModel extends Observable{
	
	/** Results of a legal shot. */
    public enum ShotResult {
        MISS, HIT, SUNK, WIN
    }

    private static final int SIZE = 10;
    
    private boolean singleplayer;
    private int userPlayer;
 
    private BattleshipBoard player1Board;
    private BattleshipBoard player2Board;

    private boolean[][] player1Shots;
    private boolean[][] player2Shots;

    private boolean player1Ready;
    private boolean player2Ready;
    
    private boolean gameStarted;
    private boolean gameOver;
    
    private int currentPlayer;
    private int winner;

    private ShotResult lastShotResult;

    /**
     * Creates an empty game.
     * 
     * @param singleplayer specifies if the model starts as a single player game
     */
    public BattleshipModel(boolean singleplayer) {
    	if (!singleplayer)
    		throw new IllegalStateException("This constructor is meant for "
    				+ "singleplayer games.");
        resetGame(singleplayer);
    }
    
    /**
     * Creates an empty game.
     * 
     * @param singleplayer specifies if the model starts as a single player game
     */
    public BattleshipModel(boolean singleplayer, int player) {
        resetGame(singleplayer, player);
    }
    
    /**
     * Advances the game to the next turn (in multiplayer only).
     * 
     * @author Kevin Arguelles
     * @throws IllegalStateException if this method is called in singleplayer
     */
    public void advanceTurn() {
    	if (singleplayer)
    		throw new IllegalStateException("This method is meant for "
    				+ "multiplayer games.");
    	currentPlayer = (currentPlayer % 2) + 1;
    }
    
    /**
     * Returns a player's board for trusted code only.
     * Do not send this to the opponent.
     *
     * @param player player number (1 or 2)
     * @return the player's board
     * @throws IllegalArgumentException if the player is invalid
     */
    public BattleshipBoard getBoard(int player) {
        checkPlayer(player);
        return player == 1 ? player1Board : player2Board;
    }

    /**
     * Validates a player number.
     *
     * @param player number to check
     * @throws IllegalArgumentException if not 1 or 2
     */
    private void checkPlayer(int player) {
        if (player != 1 && player != 2) {
            throw new IllegalArgumentException("Player must be 1 or 2.");
        }
    }

    /**
     * Validates board coordinates.
     *
     * @param x column
     * @param y row
     * @throws IllegalArgumentException if outside the board
     */
    private void checkCoordinate(int x, int y) {
        if (x < 0 || x >= SIZE || y < 0 || y >= SIZE) {
            throw new IllegalArgumentException(
                    "Coordinates must be 0 through 9.");
        }
    }

    /**
     * Checks whether a coordinate is on the board.
     *
     * @param x column
     * @param y row
     * @return true if the coordinate is valid
     */
    private boolean isOnBoard(int x, int y) {
        return x >= 0 && x < SIZE && y >= 0 && y < SIZE;
    }

    /**
     * Places or repositions a ship before the player is ready.
     * The Board class validates placement and overlap.
     *
     * @param player board owner
     * @param shipType ship type
     * @param origin starting [x, y] coordinate
     * @param direction ship orientation
     * @return true if placement succeeded
     * @throws IllegalArgumentException if arguments are invalid
     * @throws IllegalStateException if placement is locked
     */
    public boolean placeShip(int player, ShipEnum shipType,
                             int[] origin, OrientationEnum direction) {
        BattleshipBoard board = getBoard(player);

        if (gameStarted || isPlayerReady(player)) {
            throw new IllegalStateException("Ship placement is locked.");
        }

        if (shipType == null || direction == null
                || origin == null || origin.length != 2) {
            throw new IllegalArgumentException("Invalid ship placement.");
        }

        if (!validShipPlacement(shipType, origin, direction)) {
            return false;
        }

        boolean placed = board.placeShip(
                shipType, origin.clone(), direction);

        if (placed) {
            changed(player);
        }

        return placed;
    }

    /**
     * Checks whether all five different ship types are on a board.
     *
     * @param player board owner
     * @return true if the fleet is complete
     */
    public boolean isFleetComplete(int player) {
    	if (!singleplayer && player != userPlayer)
    		return true;
    	
        Set<String> types = new HashSet<>();

        ArrayList<ArrayList<BattleshipShip>> grid =
                getBoard(player).getShipGrid();

        for (ArrayList<BattleshipShip> row : grid) {
            for (BattleshipShip ship : row) {
                if (ship != null) {
                    types.add(ship.getShipName());
                }
            }
        }

        for (ShipEnum type : ShipEnum.values()) {
            if (!types.contains(type.name())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Marks a player ready after all five ships are placed.
     * The game starts when both players are ready.
     *
     * @param player player declaring readiness
     * @throws IllegalStateException if the fleet is incomplete
     *                               or gameplay has started
     */
    public void setPlayerReady(int player) {
        checkPlayer(player);

        if (gameStarted) {
            throw new IllegalStateException(
                    "The game has already started.");
        }
        
        if (!isFleetComplete(player)) {
            throw new IllegalStateException(
                    "Place all five ships first.");
        }

        if (player == 1) {
            player1Ready = true;
        } else {
            player2Ready = true;
        }

        if (player1Ready && player2Ready) {
            gameStarted = true;
            currentPlayer = 1;
        }

        changed();
    }

    /**
     * Checks whether a player is ready.
     *
     * @param player player to check
     * @return true if ready
     */
    public boolean isPlayerReady(int player) {
        checkPlayer(player);
        return player == 1 ? player1Ready : player2Ready;
    }

	/**
	 * Fires a shot at the opposing player's board.
	 * Checks for invalid shots, hits, misses, sunk ships,
	 * and victory. Changes turns after each valid shot.
	 *
	 * @author Ethan Semanko
	 * @param player the player firing the shot
	 * @param x the column being targeted
	 * @param y the row being targeted
	 * @return the result of the shot
	 */
	public ShotResult makeShot(int player, int x, int y) {
	    checkPlayer(player);
	    
	
	    if (!gameStarted || gameOver) {
	        throw new IllegalStateException("The game is not active.");
	    }
	
	    if (player != currentPlayer) {
	        throw new IllegalStateException("It is not your turn.");
	    }
	
	    checkCoordinate(x, y);
	
	    int defender = player == 1 ? 2 : 1;
	
	    BattleshipBoard attackingBoard = getBoard(player);
	    BattleshipBoard defendingBoard = getBoard(defender);
	
	    
	    if (attackingBoard.wasShotMade(x, y)
	            || shotsAgainst(defender)[y][x]) {
	        throw new IllegalStateException(
	                "That square was already shot.");
	    }
	
	    BattleshipShip ship =
	            defendingBoard.getShipGrid().get(y).get(x);
	
	    
	    ShotResult result;
	
	    if (ship == null) {
	        result = ShotResult.MISS;
	    } else {
	        ship.hitShip(new int[] {x, y});
	
	        if (ship.isSunk()) {
	            if (allShipsSunk(defender)) {
	                result = ShotResult.WIN;
	                gameOver = true;
	                winner = player;
	            } else {
	                result = ShotResult.SUNK;
	            }
	        } else {
	            result = ShotResult.HIT;
	        }
	    }
	
	    attackingBoard.recordShot(x, y, ship != null);
	
	    shotsAgainst(defender)[y][x] = true;
	
	    lastShotResult = result;
	
	    if (!gameOver) {
	        currentPlayer = defender;
	    }
	
	    changed(player);
	    changed();
	    
	    return result;
	}
   
    /**
     * Returns the shot history received by one board.
     *
     * @param player board owner
     * @return internal shot history
     */
    private boolean[][] shotsAgainst(int player) {
        checkPlayer(player);
        return player == 1 ? player1Shots : player2Shots;
    }

    /**
     * Checks whether a player already fired at a coordinate.
     *
     * @param player shooter
     * @param x column
     * @param y row
     * @return true if already targeted
     */
    public boolean wasShotMade(int player, int x, int y) {
        checkPlayer(player);
        checkCoordinate(x, y);

        int defender = player == 1 ? 2 : 1;
        return shotsAgainst(defender)[y][x];
    }

    /**
     * Checks whether a previous shot hit an opposing ship.
     *
     * @param player shooter
     * @param x column
     * @param y row
     * @return true if the coordinate was shot and contained a ship
     */
    public boolean wasHit(int player, int x, int y) {
        checkPlayer(player);
        checkCoordinate(x, y);

        int defender = player == 1 ? 2 : 1;

        return shotsAgainst(defender)[y][x]
                && getBoard(defender).getShipGrid().get(y).get(x) != null;
    }

    /**
     * Checks whether every ship in a player's fleet is sunk.
     *
     * @param player owner of the fleet
     * @return true if the complete fleet is sunk
     */
    public boolean allShipsSunk(int player) {
        if (!isFleetComplete(player)) {
            return false;
        }

        Set<BattleshipShip> ships = new HashSet<>();

        for (ArrayList<BattleshipShip> row :
                getBoard(player).getShipGrid()) {
            for (BattleshipShip ship : row) {
                if (ship != null) {
                    ships.add(ship);
                }
            }
        }

        for (BattleshipShip ship : ships) {
            if (!ship.isSunk()) {
                return false;
            }
        }

        return true;
    }

    /**
     * Returns a player's outgoing shot tracking board.
     * A dash is untried, O is a miss, and X is a hit.
     *
     * @param player shooter
     * @return a new 10 by 10 tracking board
     */
    public char[][] getTrackingBoard(int player) {
        checkPlayer(player);

        char[][] result = new char[SIZE][SIZE];

        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                if (!wasShotMade(player, x, y)) {
                    result[y][x] = '-';
                } else if (wasHit(player, x, y)) {
                    result[y][x] = 'X';
                } else {
                    result[y][x] = 'O';
                }
            }
        }

        return result;
    }

    /**
     * Returns a copy of shots received on a player's board.
     *
     * @param player board owner
     * @return a new boolean shot grid
     */
    public boolean[][] getIncomingShots(int player) {
        boolean[][] source = shotsAgainst(player);
        boolean[][] copy = new boolean[SIZE][SIZE];

        for (int y = 0; y < SIZE; y++) {
            copy[y] = source[y].clone();
        }

        return copy;
    }

    /**
     * Returns the current player.
     *
     * @return 1 or 2
     */
    public int getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Checks whether both players are ready.
     *
     * @return true if the game has started
     */
    public boolean didGameStart() {
        return gameStarted;
    }

    /**
     * Checks whether the match has ended.
     *
     * @return true if the game is over
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Returns the winning player.
     *
     * @return 1 or 2, or 0 if no one has won
     */
    public int getWinner() {
        return winner;
    }

    /**
     * Returns the result of the last legal shot.
     *
     * @return shot result or null before the first shot
     */
    public ShotResult getLastShotResult() {
        return lastShotResult;
    }

    /**
     * Resets both boards for a new match.
     * 
     * @author Ethan Semanko
     * @author Kevin Arguelles
     * @param multiplayer
     * @param player 
     */
    public void resetGame(boolean singleplayer, int player) {
    	this.singleplayer = singleplayer;
    	this.userPlayer = player;
    	
    	player1Board = new BattleshipBoard();
        player2Board = new BattleshipBoard();

        player1Shots = new boolean[SIZE][SIZE];
        player2Shots = new boolean[SIZE][SIZE];

        player1Ready = false;
        player2Ready = false;
        gameStarted = false;
        gameOver = false;

        currentPlayer = 1;
        winner = 0;
        lastShotResult = null;

        changed();
    }
    
    /**
     * Resets both boards for a new match.
     * 
     * @author Ethan Semanko
     * @author Kevin Arguelles
     * @param singleplayer
     * @param player 
     * @throws IllegalStateException if this method is called in multiplayer
     */
    public void resetGame(boolean singleplayer) {
        if (!singleplayer)
        	throw new IllegalStateException("This method is meant for "
        			+ "singleplayer.");
        resetGame(true, -1);
    }

    /**
     * Notifies observers of a model change.
     * 
     * @author Ethan Semanko
     */
    private void changed() {
        setChanged();
        notifyObservers();
    }
    
    /**
     * Notifies observers of a model change. The change reflects one of the two
     * player boards 1 or 2.
     * 
     * @author Kevin Arguelles
     * @param player the player whose board got updated
     */
    private void changed(int player) {
        checkPlayer(player);
    	setChanged();
        notifyObservers(player);
    }
    
    /**
     * Necessary for the bot to notify observers it made a shot.
     * 
     * @author Kevin Arguelles
     */
    public void notifyBotChanged() {
    	setChanged();
        notifyObservers(2);
    }
    
	/**
	 * Checks whether the entire ship fits on the board. 
	 *
	 * @author Ethan Semanko
	 * @param type the type of ship
	 * @param origin the starting coordinate
	 * @param direction the ship's orientation
	 * @return true if the entire ship fits
	 */
	private boolean validShipPlacement(ShipEnum type, int[] origin,
	                                   OrientationEnum direction) {
	    int x = origin[0];
	    int y = origin[1];
	    int length = type.getShipLen();
	
	    switch (direction) {
	        case NORTH:
	            return x >= 0 && x < SIZE
	                    && y >= length - 1 && y < SIZE;
	        case SOUTH:
	            return x >= 0 && x < SIZE
	                    && y >= 0 && y + length <= SIZE;
	        case EAST:
	            return y >= 0 && y < SIZE
	                    && x >= 0 && x + length <= SIZE;
	        case WEST:
	            return y >= 0 && y < SIZE
	                    && x >= length - 1 && x < SIZE;
	        default:
	            return false;
	    }
	}

} 
