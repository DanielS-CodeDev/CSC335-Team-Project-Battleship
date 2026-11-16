package model;

/**
 * An enum class that defines the ship names along with the sizes of the ships
 * which can be retrieved by a simple getter method.
 * 
 * @author Daniel Shapiro
 * @version 1.0
 */
public enum ShipEnum {
	CARRIER(5),
	BATTLESHIP(4),
	CRUSIER(3),
	SUBMARINE(3),
	DESTROYER(2);
	
	/**
	 * Holds the ships length.
	 */
	private final int shipLength;
	
	/**
	 * Constructor of the ShipEnum class. 
	 * @author Daniel Shapiro
	 * @param len An integer that holds the ship's length.
	 */
	private ShipEnum(int len) {
		this.shipLength = len;
	}
	
	/**
	 * Retrieves the ships length
	 * @author Daniel Shapiro
	 * @return An integer that is the ship's length.
	 */
	public int getShipLen() {
		return this.shipLength;
	}
}