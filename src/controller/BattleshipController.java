package controller;

import model.BattleshipModel;
import model.BattleshipModel.ShotResult;

import java.util.Observer;
import java.util.Random;

import controller.BattleshipBot.DifficultyEnum;
import model.BattleshipBoard;
import model.OrientationEnum;
import model.ShipEnum;

/**
 * Connects player actions from the view or authoritative network host
 * to the Battleship model. 
 *
 * @author Ethan Semanko
 * @author Gabriel Lopez
 */
public class BattleshipController {

    /** The game model. */
    private final BattleshipModel model;
    
    /** The bot opponent for single player games */
    private BattleshipBot bot = null;
    /** The difficulty for the bot opponent in single player games */
    private DifficultyEnum difficulty = null;

    /**
     * Creates a controller with a new game starting as a singleplayer or 
     * multiplayer game.
     * 
     * @param singleplayer specifies if the model starts as a single player game
     */
    public BattleshipController(boolean singleplayer) {
        this(new BattleshipModel(singleplayer));
    }
    
    /**
     * Creates a controller with a new game starting as a singleplayer or 
     * multiplayer game.
     * 
     * @param singleplayer specifies if the model starts as a single player game
     */
    public BattleshipController(boolean singleplayer, int player) {
        this(new BattleshipModel(singleplayer, player));
    }
    
    /**
     * Creates a controller for an existing game.
     *
     * @param model existing game
     * @throws IllegalArgumentException if model is null
     */
    public BattleshipController(BattleshipModel model) {
        if (model == null) {
            throw new IllegalArgumentException("Model cannot be null.");
        }

        this.model = model;
    }
    
    /**
     * Creates a controller for an existing game against a bot opponent.
     * 
     * Pass in a brand new BattleshipModel to start a new game.
     * 
     * @param model existing game
     * @param difficulty the level of difficulty the bot will be
     * @throws IllegalArgumentException if model is null
     */
    public BattleshipController(BattleshipModel model, DifficultyEnum difficulty) {
    	this(model);
    	this.bot = new BattleshipBot(this, difficulty);
    	this.difficulty = difficulty;
    }
    
    /**
     * Creates a controller for an existing game against a bot opponent.
     * 
     * Pass in a brand new BattleshipModel to start a new game. Use rand to set seed
     * of Bot's random decisions. 
     * 
     * @param model existing game
     * @param difficulty the level of difficulty the bot will be
     * @param rand the Random object that bot will use to generate ints
     * @throws IllegalArgumentException if model is null
     */
    public BattleshipController(BattleshipModel model, BattleshipBot.DifficultyEnum difficulty, Random rand) {
    	this(model);
    	this.bot = new BattleshipBot(this, difficulty, rand);
    	this.difficulty = difficulty;
    }
    
    /**
     * Advances the game turn in multiplayer only. Also notifies observers with
     * a signal of 3 indicating a turn change.
     * 
     * @author Kevin Arguelles
     */
    public void advanceTurn() {
    	model.advanceTurn();
    }
    
    @SuppressWarnings("deprecation")
	public void addObserver(Observer observer) {
    	model.addObserver(observer);
    }

    /**
     * Attempts to place or reposition a ship.
     *
     * @param player board owner
     * @param type ship type
     * @param origin starting [x, y] coordinate
     * @param orientation ship direction
     * @return true if placement succeeded
     */
    public boolean placeShip(int player, ShipEnum type, int[] origin,
                             OrientationEnum orientation) {
        return model.placeShip(player, type, origin, orientation);
    }
    
    /**
     * Places all five of bot's ships in random locations.
     */
    public void botPlaceShips() {
    	bot.botPlaceShips();
    }

    /**
     * Marks a player ready after completing placement.
     *
     * @param player player number
     */
    public void setPlayerReady(int player) {
        model.setPlayerReady(player);
    }

    /**
     * Shoots at the other player's board.
     *
     * @param player shooter
     * @param x column
     * @param y row
     * @return outcome of the shot
     */
    public BattleshipModel.ShotResult makeShot(int player, int x, int y) {
        return model.makeShot(player, x, y);
    }
    
    /**
     * Makes bot shoot at this player's board.
     * 
     * @return outcome of the shot
     */
    public BattleshipModel.ShotResult botMakeShot() {
    	ShotResult result = bot.botMakeShot();
    	model.notifyBotChanged();
    	return result;
    }

    /**
     * Checks whether the player's complete fleet is on the board.
     *
     * @param player board owner
     * @return true if all five ships are placed
     */
    public boolean isFleetComplete(int player) {
        return model.isFleetComplete(player);
    }

    /**
     * Checks whether a player is ready.
     *
     * @param player player number
     * @return true if ready
     */
    public boolean isPlayerReady(int player) {
        return model.isPlayerReady(player);
    }

    /**
     * Checks whether both players are ready.
     *
     * @return true if the game has started
     */
    public boolean didGameStart() {
        return model.didGameStart();
    }

    /**
     * Returns whose turn it is.
     *
     * @return 1 or 2
     */
    public int getCurrentPlayer() {
        return model.getCurrentPlayer();
    }

    /**
     * Checks whether the game has ended.
     *
     * @return true if a player won
     */
    public boolean isGameOver() {
        return model.isGameOver();
    }

    /**
     * Returns the winner.
     *
     * @return winning player or 0
     */
    public int getWinner() {
        return model.getWinner();
    }

    /**
     * Returns the most recent shot result.
     *
     * @return shot result or null before any shot
     */
    public BattleshipModel.ShotResult getLastShotResult() {
        return model.getLastShotResult();
    }

    /**
     * Returns the outgoing shot tracking board.
     *
     * @param player shooter
     * @return tracking grid
     */
    public char[][] getTrackingBoard(int player) {
        return model.getTrackingBoard(player);
    }

    /**
     * Returns incoming shots on a player's own board.
     *
     * @param player board owner
     * @return defensive shot grid
     */
    public boolean[][] getIncomingShots(int player) {
        return model.getIncomingShots(player);
    }

    /**
     * Returns a player's board for trusted host-side display.
     * Never transmit this object to the opponent.
     *
     * @param player board owner
     * @return player's ship board
     */
    public BattleshipBoard getBoard(int player) {
        return model.getBoard(player);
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
        return model.wasShotMade(player, x, y);
    }

    /**
     * Checks whether a previous shot hit a ship.
     *
     * @param player shooter
     * @param x column
     * @param y row
     * @return true if the shot hit
     */
    public boolean wasHit(int player, int x, int y) {
        return model.wasHit(player, x, y);
    }

    /**
     * Resets the game for a new match.
     * Only call after both clients agree to a rematch.
     * 
     * @author Kevin Arguelles
     * @author Ethan Semanko
     * @param singleplayer true if singleplayer false if multiplayer
     */
    public void resetGame(boolean singleplayer) {
        model.resetGame(singleplayer);
    }
    
    /**
     * Resets the game for a new match.
     * Only call after both clients agree to a rematch.
     * 
     * @author Kevin Arguelles
     * @author Gabriel
     * @param true if singleplayer false if multiplayer
     */
    public void resetGame(boolean singleplayer, int player) {
        model.resetGame(singleplayer, player);
        // create new bot to play against for singleplayer
        if(singleplayer) {
        	this.bot = new BattleshipBot(this, difficulty);
        }
    }
    
    /**
     * Getter for controller bot field.
     * @returns Returns this controller's instance of the singleplayer bot it
     * is using. Null if not in singleplayer.
     */
    public BattleshipBot getBot() {
    	return this.bot;
    }
}
