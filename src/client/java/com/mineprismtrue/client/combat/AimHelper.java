package com.mineprismtrue.client.combat;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import com.mineprismtrue.client.util.MathUtil;

/**
 * Smooth aim assistance. This does NOT perform OS-level mouse movement; it
 * adjusts the player rotation using Minecraft's own fields.
 *
 * <p>The server remains authoritative for hit registration; this only aims the
 * client.
 */
public final class AimHelper {
	private AimHelper() {
	}

	public static void lookAtEntity(Player player, Entity target, double lerp, float maxDegreesPerTick, boolean humanized) {
		if (player == null || target == null) return;

		// Aim at upper body / head area for better melee reliability.
		double targetY = target.getY() + target.getBbHeight() * (humanized ? 0.72 : 0.65);
		lookAtPoint(player, target.getX(), targetY, target.getZ(), lerp, maxDegreesPerTick, humanized);
	}

	public static void lookAtPoint(Player player, double tx, double ty, double tz, double lerp, float maxDegreesPerTick, boolean humanized) {
		Vec3 eye = player.getEyePosition();
		double dx = tx - eye.x;
		double dy = ty - eye.y;
		double dz = tz - eye.z;
		double horiz = Math.sqrt(dx * dx + dz * dz);

		float desiredYaw = (float) (Mth.atan2(dz, dx) * (180.0 / Math.PI)) - 90.0f;
		float desiredPitch = (float) (-(Mth.atan2(dy, horiz) * (180.0 / Math.PI)));
		desiredPitch = MathUtil.clamp(desiredPitch, -90.0f, 90.0f);

		float currentYaw = player.getYRot();
		float currentPitch = player.getXRot();

		float yawDelta = MathUtil.wrapDegrees(desiredYaw - currentYaw);
		float pitchDelta = desiredPitch - currentPitch;

		float maxStep = maxDegreesPerTick;
		if (humanized) {
			// Slow down when close to target to avoid robotic snapping.
			float dist = Math.abs(yawDelta) + Math.abs(pitchDelta);
			float scale = (float) MathUtil.clamp(dist / 45.0, 0.15, 1.0);
			maxStep = maxDegreesPerTick * scale;
			// Small minimum to actually finish the aim.
			maxStep = Math.max(maxStep, 0.6f);
		}

		float newYaw;
		float newPitch;
		if (humanized) {
			newYaw = currentYaw + MathUtil.clamp(yawDelta, -maxStep, maxStep);
			newPitch = currentPitch + MathUtil.clamp(pitchDelta, -maxStep, maxStep);
			// Optional small lerp blend for smoothness.
			newYaw = MathUtil.stepAngle(currentYaw, newYaw, maxStep);
		} else {
			// Faster but still bounded.
			newYaw = MathUtil.stepAngle(currentYaw, desiredYaw, maxStep);
			newPitch = MathUtil.stepAngle(currentPitch, desiredPitch, maxStep);
		}

		newPitch = MathUtil.clamp(newPitch, -90.0f, 90.0f);

		player.setYRot(newYaw);
		player.setXRot(newPitch);
		// Keep head in sync.
		player.setYHeadRot(newYaw);
	}

	public static double flatDistance(Entity a, Entity b) {
		double dx = a.getX() - b.getX();
		double dz = a.getZ() - b.getZ();
		return Math.sqrt(dx * dx + dz * dz);
	}
}
