package com.mineprismtrue.client.ai;

/**
 * Rule-based/utility-style decision engine.
 * <p>
 * This is intentionally transparent: it uses explicit priorities and thresholds
 * rather than an opaque model. It does NOT claim optimal play; it aims for a
 * safe, testable baseline that can be extended.
 *
 * Priority order (highest first):
 * 1. Survive immediate hazards (lava) / disengage when critically low.
 * 2. Recover (eat) when safe enough.
 * 3. Fight with cooldown-aware melee.
 * 4. Approach or reposition.
 */
public final class DecisionEngine {

	public static final float ATTACK_READY_THRESHOLD = 0.90f;
	public static final float ATTACK_MIN_THRESHOLD = 0.70f;

	public ActionPlan decide(CombatSnapshot s, boolean strafeLeft) {
		// Hazard: lava - get out (no target logic, just move forward + jump)
		if (s.inLava) {
			return ActionPlan.builder(ActionPlan.Intent.RETREAT, "In lava: escape")
					.moveForward(true)
					.sprint(true)
					.jump(true)
					.lookAtTarget(false)
					.build();
		}

		if (!s.hasTarget) {
			// No target: if hungry and safe, eat.
			if (s.hasFood && (s.selfFoodLevel < 18 || s.selfHealth < 18.0f) && !s.isUsingItem) {
				return ActionPlan.builder(ActionPlan.Intent.EAT, "No target: top up food")
						.selectFood(true)
						.useItem(true)
						.build();
			}
			return ActionPlan.idle("No valid target");
		}

		// Emergency retreat: very low health and no safe way to trade.
		if (s.lowHealth && !s.hasTotem && !s.hasFood) {
			return ActionPlan.builder(ActionPlan.Intent.RETREAT, "Low health, no recovery: retreat")
					.moveBack(true)
					.sprint(true)
					.jump(false)
					.lookAtTarget(true)
					.selectShield(s.hasShield)
					.useItem(s.hasShield) // hold shield while backing off if available
					.build();
		}

		// Eat when needed and we have space/time.
		boolean shouldEat = s.hasFood && (s.selfHealth <= 12.0f || s.criticalFood);
		boolean canEatSafely = !s.targetInAttackRange || s.distanceToTarget > 5.5 || !s.hasLineOfSight;
		if (shouldEat && canEatSafely) {
			return ActionPlan.builder(ActionPlan.Intent.EAT, "Safe window: eat/heal")
					.selectFood(true)
					.useItem(true)
					.moveBack(s.targetInAttackRange)
					.lookAtTarget(true)
					.build();
		}

		// If low health but can't safely eat, retreat while shielding.
		if (s.lowHealth && !canEatSafely) {
			return ActionPlan.builder(ActionPlan.Intent.RETREAT, "Low health under pressure: retreat")
					.moveBack(true)
					.sprint(true)
					.lookAtTarget(true)
					.selectShield(s.hasShield)
					.useItem(s.hasShield)
					.build();
		}

		// Melee engagement.
		if (s.targetInAttackRange && s.hasLineOfSight) {
			// Attack when cooldown is ready.
			if (s.attackStrength >= ATTACK_READY_THRESHOLD && !s.isUsingItem) {
				return ActionPlan.builder(ActionPlan.Intent.MELEE_ATTACK, "In range & cooldown ready: attack")
						.selectMeleeWeapon(s.hasMeleeWeapon)
						.attack(true)
						.lookAtTarget(true)
						.moveForward(s.distanceToTarget > 2.2)
						.moveLeft(strafeLeft)
						.moveRight(!strafeLeft)
						.sprint(s.distanceToTarget > 2.8)
						.build();
			}

			// Cooldown not ready: strafe/reposition, keep aim, don't spam click.
			return ActionPlan.builder(ActionPlan.Intent.REPOSITION, "In range but cooldown recovering: strafe")
					.selectMeleeWeapon(s.hasMeleeWeapon)
					.lookAtTarget(true)
					.moveForward(s.distanceToTarget > 2.8)
					.moveBack(s.distanceToTarget < 1.8)
					.moveLeft(strafeLeft)
					.moveRight(!strafeLeft)
					.sprint(false)
					.build();
		}

		// Target visible but out of melee range: approach.
		if (s.hasLineOfSight) {
			// If using food, keep using it while closing only if very safe (handled above).
			return ActionPlan.builder(ActionPlan.Intent.APPROACH, "Target visible: approach")
					.selectMeleeWeapon(s.hasMeleeWeapon)
					.lookAtTarget(true)
					.moveForward(true)
					.sprint(true)
					.jump(false)
					.build();
		}

		// No line of sight but we have a target: move toward last known direction.
		return ActionPlan.builder(ActionPlan.Intent.APPROACH, "No line of sight: reposition toward target")
				.selectMeleeWeapon(s.hasMeleeWeapon)
				.lookAtTarget(true)
				.moveForward(true)
				.sprint(true)
				.build();
	}
}
