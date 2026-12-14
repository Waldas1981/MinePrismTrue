package com.mineprismtrue.client.combat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Combat-related helpers. These are small and intentionally conservative.
 */
public final class CombatUtil {
	private CombatUtil() {
	}

	/**
	 * Distance from the player's eye position to the closest point on target's
	 * bounding box. More accurate than center-to-center for reach checks.
	 */
	public static double distanceToBoundingBox(Player player, Entity target) {
		Vec3 eye = player.getEyePosition();
		AABB box = target.getBoundingBox();
		return distancePointToAabb(eye, box);
	}

	public static double distancePointToAabb(Vec3 point, AABB box) {
		double dx = Math.max(Math.max(box.minX - point.x, 0.0), point.x - box.maxX);
		double dy = Math.max(Math.max(box.minY - point.y, 0.0), point.y - box.maxY);
		double dz = Math.max(Math.max(box.minZ - point.z, 0.0), point.z - box.maxZ);
		return Math.sqrt(dx * dx + dy * dy + dz * dz);
	}

	public static boolean isInMeleeRange(Player player, Entity target, double reach) {
		return distanceToBoundingBox(player, target) <= reach;
	}

	public static boolean isAttackReady(Player player, float threshold) {
		return player.getAttackStrengthScale(0.0f) >= threshold;
	}

	public static float healthOf(Entity entity) {
		if (entity instanceof LivingEntity living) {
			return living.getHealth();
		}
		return -1.0f;
	}

	public static boolean isAliveTarget(Entity entity) {
		if (entity == null) return false;
		if (entity.isRemoved()) return false;
		if (!entity.isAlive()) return false;
		if (!entity.isAttackable()) return false;
		return true;
	}

	public static String targetDisplayName(Entity entity) {
		if (entity == null) return "None";
		String name = entity.getName().getString();
		if (name != null && !name.isBlank()) return name;
		try {
			return entity.getType().toString();
		} catch (Exception e) {
			return "Unknown";
		}
	}
}
