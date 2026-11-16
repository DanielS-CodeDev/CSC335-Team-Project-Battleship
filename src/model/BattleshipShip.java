package model;



public class BattleshipShip {
	
	/**
	 * Holds the name of the ship.
	 */
	private String shipName;
	
	/**
	 * Length of the ship
	 */
	private int shipLen;
	
	/**
	 * Hold's the single point 'origin' that the ship is anchored at.
	 */
	private int[] originPoint;
	
	/**
	 * Boolean array: True ship was hit at the index spot, false it was not.
	 */
	private boolean[] spotsHit;

	
	public BattleshipShip(ShipEnum shipType, int[] origin) {
		this.shipName = shipType.name();
		this.shipLen = shipType.getShipLen();
		this.originPoint = origin;
		this.spotsHit = new boolean[this.shipLen];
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
		int origX = originPoint[0]; int origY = originPoint[0];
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
	
	public String getShipName() {
		return this.shipName;
	}
	
	public int[] getOriginPoint() {
		return this.originPoint;
	}
	
	public String toString() {
		String shipStr = "";
		String shipAbbrev = this.shipName.substring(0, 2);
		
		for (int i = 0; i < this.shipLen; ++i) {
			
			if (this.spotsHit[i]) {
				shipStr += "[**]"; // when the bool is true, its hit
			}
			
			else {
				shipStr += "[" + shipAbbrev + "]";
			}
		}
		return shipStr;
	}
}