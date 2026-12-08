package model;

/**
 * Ship object. Uses the {@link model.ShipEnum} class to know the name and
 * length of the ship. Class has many simple getters and a method to hit the
 * ship at a valid coordinate.
 * 
 * @author Daniel Shapiro
 * @verion 2.0
 */
public class BattleshipShip {
	
	/**
	 * Holds the name of the ship.
	 */
	private String shipName;
	
	/**
	 * Length of the ship.
	 */
	private int shipLen;
	
	/**
	 * Hold's the single point 'origin' that the ship is anchored at.
	 * 
	 * <p>The origin point is always mapped to the 0th index of the
	 * {@link #spotsHit} array. The origin should always be an end of a ship and
	 * never the middle of a ship.</p>
	 */
	private int[] originPoint;
	
	/**
	 * Boolean array: True ship was hit at the index spot, false it was not.
	 */
	private boolean[] spotsHit;
	
	/**
	 * Hold's the ships orientation: NORTH, EAST, SOUTH, WEST from the origin
	 */
	private OrientationEnum direction;

	/**
	 * Constructor of the ship class that defines the fields of the class.
	 * 
	 * @author Daniel Shapiro
	 * @param shipType A ShipEnum that hold's the ships name and length.
	 * @param origin An integer array of length 2 which should represent one end
	 * of the ship.
	 * @param direction A OrientationEnum, NORTH, EAST, SOUTH, WEST to denote
	 * the direction of the ship from the origin. 
	 */
	public BattleshipShip(ShipEnum shipType, int[] origin, 
													OrientationEnum direction) {
		this.shipName = shipType.name();
		this.shipLen = shipType.getShipLen();
		this.originPoint = origin;
		this.spotsHit = new boolean[this.shipLen];
		this.direction = direction;
	}
	
	/**
	 * Mutates the {@link #spotsHit} field and updates the correct index of the
	 * field to be true for the ship being hit.
	 * 
	 * <p>The method assumes that the coordinate is of length 2 and that it is a
	 * valid coordinate that hits the ship.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param coord An integer array that represents the coordinate on the board
	 * that a fire was shot.
	 */
	public void hitShip(int[] coord) {
		
		int x = coord[0]; int y = coord[1]; // x and y coord of the shot
		int origX = originPoint[0]; int origY = originPoint[1];
		int hitIndex; // index of the array that the ship is shot
		
		// If the origin y is the same as the coord y, means ship horiz
		if ( origY == y ) {
			
			// Get the distance from the origin and the hit coord x value
			hitIndex = Math.abs(origX - x);
		}
		
		// Means the ship is vertical 
		else {
			// Get the distance from the origin and the hit coord y value
			hitIndex = Math.abs(origY - y);
		}
		
		spotsHit[hitIndex] = true; // Update the array to be hit in that spot
	}
	
	/**
	 * Determines if the ship is sunk or not.
	 * 
	 * <p>Loops through the {@link #spotsHit} array and determines if there is
	 * still a false element in the array.</p>
	 * 
	 * @author Daniel Shapiro
	 * @return A boolean, true when the ship's {@link #spotsHit} array contains
	 * all true. False otherwise.
	 */
	public boolean isSunk() {
		
		for (int i = 0; i < this.shipLen; ++i) {
			
			if (!this.spotsHit[i]) {
				return false; // return false when there is still a non hit spot
			}
		}	
		return true;
	}
	
	/**
	 * Get's the ships name.
	 * 
	 * @author Daniel Shapiro 
	 * @return A String of the ship's name in all CAPs.
	 */
	public String getShipName() {
		return this.shipName;
	}
	
	/**
	 * Getter of the ship's length.
	 * 
	 * @author Daniel Shapiro
	 * @return An integer of the ship's length.
	 */
	public int getShipLen() {
		return this.shipLen;
	}
	
	/**
	 * Getter of the ship's orientation.
	 * 
	 * @author Daniel Shapiro
	 * @return An OrientationEnum of the ship's orientation, either NORTH, EAST
	 * SOUTH, WEST.
	 */
	public OrientationEnum getShipOrientation() {
		return this.direction;
	}
	
	/**
	 * Get's the [x, y] coordinate of the origin of the ship.
	 * 
	 * @author Daniel Shapiro
	 * @return An integer array of length 2 that returns the [x, y] coordinate
	 * origin of the ship.
	 */
	public int[] getOriginPoint() {
		return this.originPoint;
	}
	
	/**
	 * Creates a String representation of the current state of the ship.
	 * 
	 * <p>Loops through the ship's {@link #spotsHit} array and prints the ship
	 * with the first 2 letters of the ship's name in between []. If the ship is
	 * hit at an index then [**] replaces the ship's name between the []. This
	 * method is used for debugging purposes. The start of the array is always
	 * the origin.</p>
	 * 
	 * @author Daniel Shapiro
	 * @return A String representation of the ship's current state.
	 */
	public String toString() {
		String shipStr = "";
		String shipAbbrev = this.shipName.substring(0, 2);
		
		for (int i = 0; i < this.shipLen; ++i) {
			
			if (this.spotsHit[i]) {
				shipStr += "[**]"; // when the bool is true, its hit
			}
			
			else {
				shipStr += "[" + shipAbbrev + "]"; // when ship is not hit
			}
		}
		return shipStr;
	}
	
	/**
	 * Determines if two ship's are equal by testing if they have the same name.
	 * 
	 * @author Daniel Shapiro
	 * @param obj An Object that is used to test for equality.
	 * @return A boolean, false if object is not a {@link #BattleshipShip} or
	 * it does not have the same name of the current instance. True if both
	 * have the same name.
	 */
	public boolean equals(Object obj) {
		
		if (!(obj instanceof BattleshipShip)) {
			return false;
		}
		
		// Cast the object to a BattleshipShip
		BattleshipShip otherShipObj = (BattleshipShip) obj;
		
		// Determine if both ships have the same name
		return this.getShipName().equals(otherShipObj.getShipName());
	}
	
	/**
	 * Generates a String of the current state of the ship at a current cell on
	 * the board.
	 * 
	 * <p>Method assumes that the coordinate that is inputed is a correct
	 * coordinate of the ship that is on the board. Method is used for testing
	 * and debugging.</p>
	 * 
	 * @author Daniel Shapiro
	 * @param coord A {@code int[]} of length 2, [x, y] coordinate of a specific
	 * cell that the ship lays over.
	 * @return A String representation of the ship at the specific cell.
	 */
	public String getCellStr(int[] coord) {
		
		int x = coord[0]; int y = coord[1]; // x and y coord of the shot
		int origX = originPoint[0]; int origY = originPoint[1];
		int hitIndex; // index of the array that the ship is shot
		
		// If the origin y is the same as the coord y, means ship horiz
		if ( origY == y ) {
			
			// Get the distance from the origin and the hit coord x value
			hitIndex = Math.abs(origX - x);
		}
		
		// Means the ship is vertical 
		else {
			// Get the distance from the origin and the hit coord y value
			hitIndex = Math.abs(origY - y);
		}
		
		if (spotsHit[hitIndex]) {
			return "[**]"; // when the cell has been hit
		}
		return "[" + this.shipName.substring(0, 2) + "]";	
	}
}