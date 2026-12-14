package com.mineprismtrue.client.util;

/**
 * Small pure-math helpers used by aiming and decision logic.
 * No Minecraft imports so this can be unit tested outside the game.
 */
public final class MathUtil {
	private MathUtil() {
	}

	public static double clamp(double value, double min, double max) {
		if (Double.isNaN(value)) return min;
		if (value < min) return min;
		if (value > max) return max;
		return value;
	}

	public static float clamp(float value, float min, float max) {
		if (Float.isNaN(value)) return min;
		if (value < min) return min;
		if (value > max) return max;
		return value;
	}

	public static double lerp(double a, double b, double t) {
		return a + (b - a) * clamp(t, 0.0, 1.0);
	}

	/** Wrap degrees to (-180, 180]. */
	public static float wrapDegrees(float degrees) {
		float v = degrees % 360.0f;
		if (v >= 180.0f) v -= 360.0f;
		if (v < -180.0f) v += 360.0f;
		return v;
	}

	/**
	 * Steps current angle toward target by at most maxStep degrees.
	 */
	public static float stepAngle(float current, float target, float maxStep) {
		float delta = wrapDegrees(target - current);
		if (delta > maxStep) delta = maxStep;
		if (delta < -maxStep) delta = -maxStep;
		return current + delta;
	}

	public static double horizontalDistanceSq(double ax, double az, double bx, double bz) {
		double dx = ax - bx;
		double dz = az - bz;
		return dx * dx + dz * dz;
	}
}
