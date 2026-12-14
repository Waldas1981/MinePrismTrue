package com.mineprismtrue.client.ai;

/**
 * Immutable-ish snapshot of the information the decision engine needs.
 * <p>
 * All values are from the local client's observation at one tick. Hidden or
 * server-only information (opponent inventory, exact health on some servers,
 * etc.) must not be guessed here; callers should pass conservative defaults.
 */
public final class CombatSnapshot {
	public final boolean hasTarget;
	public final double distanceToTarget;
	public final boolean targetInAttackRange;
	public final boolean hasLineOfSight;
	public final boolean targetIsPlayer;

	public final float selfHealth;
	public final int selfFoodLevel;
	public final float attackStrength; // 0..1
	public final boolean onGround;
	public final boolean inWater;
	public final boolean inLava;
	public final boolean isUsingItem;

	public final boolean hasMeleeWeapon;
	public final boolean hasRangedWeapon;
	public final boolean hasFood;
	public final boolean hasShield;
	public final boolean hasTotem;
	public final boolean hasCobweb;
	public final boolean hasWaterBucket;
	public final boolean hasBlocks;

	public final boolean shieldReady;
	public final boolean lowHealth;
	public final boolean criticalFood;

	public CombatSnapshot(
			boolean hasTarget,
			double distanceToTarget,
			boolean targetInAttackRange,
			boolean hasLineOfSight,
			boolean targetIsPlayer,
			float selfHealth,
			int selfFoodLevel,
			float attackStrength,
			boolean onGround,
			boolean inWater,
			boolean inLava,
			boolean isUsingItem,
			boolean hasMeleeWeapon,
			boolean hasRangedWeapon,
			boolean hasFood,
			boolean hasShield,
			boolean hasTotem,
			boolean hasCobweb,
			boolean hasWaterBucket,
			boolean hasBlocks,
			boolean shieldReady,
			boolean lowHealth,
			boolean criticalFood
	) {
		this.hasTarget = hasTarget;
		this.distanceToTarget = distanceToTarget;
		this.targetInAttackRange = targetInAttackRange;
		this.hasLineOfSight = hasLineOfSight;
		this.targetIsPlayer = targetIsPlayer;
		this.selfHealth = selfHealth;
		this.selfFoodLevel = selfFoodLevel;
		this.attackStrength = attackStrength;
		this.onGround = onGround;
		this.inWater = inWater;
		this.inLava = inLava;
		this.isUsingItem = isUsingItem;
		this.hasMeleeWeapon = hasMeleeWeapon;
		this.hasRangedWeapon = hasRangedWeapon;
		this.hasFood = hasFood;
		this.hasShield = hasShield;
		this.hasTotem = hasTotem;
		this.hasCobweb = hasCobweb;
		this.hasWaterBucket = hasWaterBucket;
		this.hasBlocks = hasBlocks;
		this.shieldReady = shieldReady;
		this.lowHealth = lowHealth;
		this.criticalFood = criticalFood;
	}
}
