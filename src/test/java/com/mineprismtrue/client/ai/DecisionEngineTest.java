package com.mineprismtrue.client.ai;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class DecisionEngineTest {
	private final DecisionEngine engine = new DecisionEngine();

	@Test
	void retreatsWhenInLava() {
		CombatSnapshot s = baseBuilder()
				.inLava(true)
				.build();
		ActionPlan plan = engine.decide(s, true);
		assertEquals(ActionPlan.Intent.RETREAT, plan.intent());
		assertTrue(plan.moveForward());
		assertTrue(plan.jump());
	}

	@Test
	void idlesWhenNoTarget() {
		CombatSnapshot s = baseBuilder()
				.hasTarget(false)
				.build();
		ActionPlan plan = engine.decide(s, false);
		assertEquals(ActionPlan.Intent.IDLE, plan.intent());
		assertFalse(plan.attack());
	}

	@Test
	void attacksWhenInRangeAndCooldownReady() {
		CombatSnapshot s = baseBuilder()
				.hasTarget(true)
				.distanceToTarget(2.5)
				.targetInAttackRange(true)
				.hasLineOfSight(true)
				.attackStrength(1.0f)
				.build();
		ActionPlan plan = engine.decide(s, true);
		assertEquals(ActionPlan.Intent.MELEE_ATTACK, plan.intent());
		assertTrue(plan.attack());
		assertTrue(plan.lookAtTarget());
		assertTrue(plan.selectMeleeWeapon());
	}

	@Test
	void repositionsWhenInRangeButCooldownNotReady() {
		CombatSnapshot s = baseBuilder()
				.hasTarget(true)
				.distanceToTarget(2.5)
				.targetInAttackRange(true)
				.hasLineOfSight(true)
				.attackStrength(0.2f)
				.build();
		ActionPlan plan = engine.decide(s, false);
		assertEquals(ActionPlan.Intent.REPOSITION, plan.intent());
		assertFalse(plan.attack());
	}

	@Test
	void approachesWhenTargetFar() {
		CombatSnapshot s = baseBuilder()
				.hasTarget(true)
				.distanceToTarget(8.0)
				.targetInAttackRange(false)
				.hasLineOfSight(true)
				.attackStrength(1.0f)
				.build();
		ActionPlan plan = engine.decide(s, true);
		assertEquals(ActionPlan.Intent.APPROACH, plan.intent());
		assertTrue(plan.moveForward());
	}

	@Test
	void eatsWhenSafeAndLowHealth() {
		CombatSnapshot s = baseBuilder()
				.hasTarget(true)
				.distanceToTarget(7.0)
				.targetInAttackRange(false)
				.hasLineOfSight(true)
				.hasFood(true)
				.selfHealth(8.0f)
				.lowHealth(false)
				.build();
		ActionPlan plan = engine.decide(s, false);
		assertEquals(ActionPlan.Intent.EAT, plan.intent());
		assertTrue(plan.selectFood());
		assertTrue(plan.useItem());
	}

	@Test
	void retreatsWhenLowHealthNoFood() {
		CombatSnapshot s = baseBuilder()
				.hasTarget(true)
				.distanceToTarget(3.0)
				.targetInAttackRange(true)
				.hasLineOfSight(true)
				.lowHealth(true)
				.hasFood(false)
				.hasTotem(false)
				.hasShield(true)
				.build();
		ActionPlan plan = engine.decide(s, true);
		assertEquals(ActionPlan.Intent.RETREAT, plan.intent());
		assertTrue(plan.moveBack());
	}

	private static SnapshotBuilder baseBuilder() {
		return new SnapshotBuilder();
	}

	/**
	 * Small test builder to keep tests readable.
	 */
	private static final class SnapshotBuilder {
		boolean hasTarget = false;
		double distanceToTarget = 0.0;
		boolean targetInAttackRange = false;
		boolean hasLineOfSight = false;
		boolean targetIsPlayer = true;
		float selfHealth = 20.0f;
		int selfFoodLevel = 20;
		float attackStrength = 1.0f;
		boolean onGround = true;
		boolean inWater = false;
		boolean inLava = false;
		boolean isUsingItem = false;
		boolean hasMeleeWeapon = true;
		boolean hasRangedWeapon = false;
		boolean hasFood = true;
		boolean hasShield = true;
		boolean hasTotem = false;
		boolean hasCobweb = false;
		boolean hasWaterBucket = false;
		boolean hasBlocks = true;
		boolean shieldReady = true;
		boolean lowHealth = false;
		boolean criticalFood = false;

		SnapshotBuilder hasTarget(boolean v) { this.hasTarget = v; return this; }
		SnapshotBuilder distanceToTarget(double v) { this.distanceToTarget = v; return this; }
		SnapshotBuilder targetInAttackRange(boolean v) { this.targetInAttackRange = v; return this; }
		SnapshotBuilder hasLineOfSight(boolean v) { this.hasLineOfSight = v; return this; }
		SnapshotBuilder selfHealth(float v) { this.selfHealth = v; return this; }
		SnapshotBuilder selfFoodLevel(int v) { this.selfFoodLevel = v; return this; }
		SnapshotBuilder attackStrength(float v) { this.attackStrength = v; return this; }
		SnapshotBuilder onGround(boolean v) { this.onGround = v; return this; }
		SnapshotBuilder inLava(boolean v) { this.inLava = v; return this; }
		SnapshotBuilder isUsingItem(boolean v) { this.isUsingItem = v; return this; }
		SnapshotBuilder hasMeleeWeapon(boolean v) { this.hasMeleeWeapon = v; return this; }
		SnapshotBuilder hasRangedWeapon(boolean v) { this.hasRangedWeapon = v; return this; }
		SnapshotBuilder hasFood(boolean v) { this.hasFood = v; return this; }
		SnapshotBuilder hasShield(boolean v) { this.hasShield = v; return this; }
		SnapshotBuilder hasTotem(boolean v) { this.hasTotem = v; return this; }
		SnapshotBuilder hasCobweb(boolean v) { this.hasCobweb = v; return this; }
		SnapshotBuilder hasWaterBucket(boolean v) { this.hasWaterBucket = v; return this; }
		SnapshotBuilder hasBlocks(boolean v) { this.hasBlocks = v; return this; }
		SnapshotBuilder shieldReady(boolean v) { this.shieldReady = v; return this; }
		SnapshotBuilder lowHealth(boolean v) { this.lowHealth = v; return this; }
		SnapshotBuilder criticalFood(boolean v) { this.criticalFood = v; return this; }

		CombatSnapshot build() {
			return new CombatSnapshot(
					hasTarget, distanceToTarget, targetInAttackRange, hasLineOfSight, targetIsPlayer,
					selfHealth, selfFoodLevel, attackStrength, onGround, inWater, inLava, isUsingItem,
					hasMeleeWeapon, hasRangedWeapon, hasFood, hasShield, hasTotem, hasCobweb, hasWaterBucket, hasBlocks,
					shieldReady, lowHealth, criticalFood
			);
		}
	}
}
