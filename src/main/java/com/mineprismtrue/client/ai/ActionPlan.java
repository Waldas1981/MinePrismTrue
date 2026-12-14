package com.mineprismtrue.client.ai;

/**
 * The decision engine's chosen intent for one tick.
 * The executor translates this into real key/input calls.
 */
public final class ActionPlan {
	public enum Intent {
		IDLE,
		APPROACH,
		MELEE_ATTACK,
		RETREAT,
		EAT,
		USE_SHIELD,
		REPOSITION
	}

	private final Intent intent;
	private final String reason;
	private final boolean moveForward;
	private final boolean moveBack;
	private final boolean moveLeft;
	private final boolean moveRight;
	private final boolean sprint;
	private final boolean jump;
	private final boolean sneak;
	private final boolean attack;
	private final boolean useItem;
	private final boolean selectMeleeWeapon;
	private final boolean selectFood;
	private final boolean selectShield;
	private final boolean lookAtTarget;

	private ActionPlan(Builder b) {
		this.intent = b.intent;
		this.reason = b.reason;
		this.moveForward = b.moveForward;
		this.moveBack = b.moveBack;
		this.moveLeft = b.moveLeft;
		this.moveRight = b.moveRight;
		this.sprint = b.sprint;
		this.jump = b.jump;
		this.sneak = b.sneak;
		this.attack = b.attack;
		this.useItem = b.useItem;
		this.selectMeleeWeapon = b.selectMeleeWeapon;
		this.selectFood = b.selectFood;
		this.selectShield = b.selectShield;
		this.lookAtTarget = b.lookAtTarget;
	}

	public Intent intent() { return intent; }
	public String reason() { return reason; }
	public boolean moveForward() { return moveForward; }
	public boolean moveBack() { return moveBack; }
	public boolean moveLeft() { return moveLeft; }
	public boolean moveRight() { return moveRight; }
	public boolean sprint() { return sprint; }
	public boolean jump() { return jump; }
	public boolean sneak() { return sneak; }
	public boolean attack() { return attack; }
	public boolean useItem() { return useItem; }
	public boolean selectMeleeWeapon() { return selectMeleeWeapon; }
	public boolean selectFood() { return selectFood; }
	public boolean selectShield() { return selectShield; }
	public boolean lookAtTarget() { return lookAtTarget; }

	public static Builder builder(Intent intent, String reason) {
		return new Builder(intent, reason);
	}

	public static ActionPlan idle(String reason) {
		return builder(Intent.IDLE, reason).build();
	}

	public static final class Builder {
		private final Intent intent;
		private final String reason;
		private boolean moveForward;
		private boolean moveBack;
		private boolean moveLeft;
		private boolean moveRight;
		private boolean sprint;
		private boolean jump;
		private boolean sneak;
		private boolean attack;
		private boolean useItem;
		private boolean selectMeleeWeapon;
		private boolean selectFood;
		private boolean selectShield;
		private boolean lookAtTarget;

		private Builder(Intent intent, String reason) {
			this.intent = intent;
			this.reason = reason == null ? "" : reason;
		}

		public Builder moveForward(boolean v) { this.moveForward = v; return this; }
		public Builder moveBack(boolean v) { this.moveBack = v; return this; }
		public Builder moveLeft(boolean v) { this.moveLeft = v; return this; }
		public Builder moveRight(boolean v) { this.moveRight = v; return this; }
		public Builder sprint(boolean v) { this.sprint = v; return this; }
		public Builder jump(boolean v) { this.jump = v; return this; }
		public Builder sneak(boolean v) { this.sneak = v; return this; }
		public Builder attack(boolean v) { this.attack = v; return this; }
		public Builder useItem(boolean v) { this.useItem = v; return this; }
		public Builder selectMeleeWeapon(boolean v) { this.selectMeleeWeapon = v; return this; }
		public Builder selectFood(boolean v) { this.selectFood = v; return this; }
		public Builder selectShield(boolean v) { this.selectShield = v; return this; }
		public Builder lookAtTarget(boolean v) { this.lookAtTarget = v; return this; }

		public ActionPlan build() {
			return new ActionPlan(this);
		}
	}
}
