package com.mineprismtrue.client.ai;

/**
 * Lightweight, evidence-based opponent model.
 * <p>
 * This does NOT claim mind reading. It records observable motion patterns and
 * exposes simple tendencies with confidence based on sample count.
 */
public final class OpponentModel {
	private int samples;
	private double lastX;
	private double lastZ;
	private double lastDistance;
	private int strafeLeftCount;
	private int strafeRightCount;
	private int retreatCount;
	private int approachCount;
	private long lastUpdateTick;

	public void reset() {
		samples = 0;
		strafeLeftCount = 0;
		strafeRightCount = 0;
		retreatCount = 0;
		approachCount = 0;
		lastUpdateTick = 0;
	}

	/**
	 * Update from observed relative motion.
	 *
	 * @param dx           target delta X this tick
	 * @param dz           target delta Z this tick
	 * @param distance     current distance to us
	 * @param toUsX        unit-ish vector X from target to us
	 * @param toUsZ        unit-ish vector Z from target to us
	 * @param gameTick     current client tick
	 */
	public void update(double dx, double dz, double distance, double toUsX, double toUsZ, long gameTick) {
		if (samples > 0) {
			// classify approach/retreat relative to us
			double speedTowardUs = dx * toUsX + dz * toUsZ;
			if (speedTowardUs > 0.01) {
				approachCount++;
			} else if (speedTowardUs < -0.01) {
				retreatCount++;
			}

			// classify strafe (perpendicular to direction to us)
			double perpX = -toUsZ;
			double perpZ = toUsX;
			double strafe = dx * perpX + dz * perpZ;
			if (strafe > 0.01) {
				strafeRightCount++;
			} else if (strafe < -0.01) {
				strafeLeftCount++;
			}
		}
		samples++;
		lastX = dx;
		lastZ = dz;
		lastDistance = distance;
		lastUpdateTick = gameTick;
	}

	public int getSamples() {
		return samples;
	}

	public double confidence() {
		// 0..1, ramps up with samples; 20+ samples ~ 1.0
		return Math.max(0.0, Math.min(1.0, samples / 20.0));
	}

	public String preferredStrafe() {
		if (samples < 6) return "unknown";
		if (strafeLeftCount > strafeRightCount + 2) return "left";
		if (strafeRightCount > strafeLeftCount + 2) return "right";
		return "mixed";
	}

	public String rangeTendency() {
		if (samples < 6) return "unknown";
		if (approachCount > retreatCount + 2) return "approaching";
		if (retreatCount > approachCount + 2) return "retreating";
		return "mixed";
	}

	public long getLastUpdateTick() {
		return lastUpdateTick;
	}

	public double getLastDistance() {
		return lastDistance;
	}

	public String summary() {
		if (samples < 4) return "insufficient data";
		return "strafe=" + preferredStrafe() + ", range=" + rangeTendency() + ", conf=" + String.format("%.2f", confidence());
	}
}
