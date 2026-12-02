package dev.golfgti.entity;

/**
 * The arithmetic of two bodies meeting. Momentum decides who loses how much speed: the lighter one nearly all of
 * the closing speed, the heavier one little. How badly each is crushed goes with the energy it has to take up,
 * given as the speed into a wall that would do the same.
 */
final class Impact {
	/** Steel and flesh are not elastic: only a little of the closing speed comes back. */
	static final double RESTITUTION = 0.1;

	private Impact() {
	}

	/** The share of the closing speed that a body of this mass loses to the other. */
	static double share(double mine, double theirs) {
		return theirs / (mine + theirs);
	}

	/** The speed (m/s) taken out of a body of this mass. */
	static double loss(double mine, double theirs, double closing) {
		return (1 + RESTITUTION) * share(mine, theirs) * closing;
	}

	/** The speed into a wall that would crush a body of this mass as much as meeting the other does. */
	static double barrierSpeed(double mine, double theirs, double closing) {
		return closing * Math.sqrt(share(mine, theirs));
	}

	/** The closing speed that a barrier speed came from. */
	static double closing(double mine, double theirs, double barrierSpeed) {
		return barrierSpeed / Math.sqrt(share(mine, theirs));
	}

	/**
	 * What a creature weighs, from the room it takes up: some 85 kg for a player, 150 for a cow, 400 for a horse,
	 * a tonne for a ravager. One that cannot be knocked back stands like so much more.
	 */
	static double bodyMass(double width, double height, double knockbackResistance) {
		double mass = Math.max(3.0, Math.min(1500.0, 130.0 * width * width * height));
		return mass / Math.max(0.08, 1.0 - knockbackResistance);
	}
}
