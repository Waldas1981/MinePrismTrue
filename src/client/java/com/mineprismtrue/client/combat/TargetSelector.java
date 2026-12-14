package com.mineprismtrue.client.combat;

import java.util.Comparator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import com.mineprismtrue.client.config.MinePrismConfig;

/**
 * Selects a target from entities visible to the client.
 * Conservative: only LivingEntity targets, respects range/LOS/config.
 */
public final class TargetSelector {
	private TargetSelector() {
	}

	public static LivingEntity selectTarget(Minecraft mc, MinePrismConfig cfg) {
		Player self = mc.player;
		ClientLevel level = mc.level;
		if (self == null || level == null) return null;

		double range = cfg.targetRange;
		AABB box = self.getBoundingBox().inflate(range);
		List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, box, e -> isCandidate(self, e, cfg));

		return candidates.stream()
				.min(Comparator.comparingDouble(e -> CombatUtil.distanceToBoundingBox(self, e)))
				.orElse(null);
	}

	private static boolean isCandidate(Player self, LivingEntity entity, MinePrismConfig cfg) {
		if (entity == null) return false;
		if (entity == self) return false;
		if (!CombatUtil.isAliveTarget(entity)) return false;
		if (entity instanceof Player player) {
			if (!cfg.targetPlayers) return false;
			if (player.isSpectator() || player.isCreative()) return false;
			// Never target self (already checked) or teammates? No team info here; conservative.
		} else {
			if (!cfg.targetMobs) return false;
			// Only target mobs/monsters by default when mobs enabled.
			if (!(entity instanceof Mob)) return false;
			// Allow monsters and optionally any mob when configured; we keep it simple.
		}

		double dist = CombatUtil.distanceToBoundingBox(self, entity);
		if (dist > cfg.targetRange) return false;

		if (cfg.requireLineOfSight && !self.hasLineOfSight(entity)) return false;

		return true;
	}
}
