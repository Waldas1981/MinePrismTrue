package com.mineprismtrue.client.bot;

/**
 * High-level combat mode. AUTO picks a conservative behavior based on
 * available items (melee by default, ranged/crystal hooks only when explicit).
 */
public enum BotMode {
	AUTO("Auto"),
	MELEE_ONLY("Melee Only"),
	MELEE_RANGED("Melee + Ranged");

	private final String displayName;

	BotMode(String displayName) {
		this.displayName = displayName;
	}

	public String displayName() {
		return displayName;
	}

	public BotMode next() {
		BotMode[] values = values();
		return values[(ordinal() + 1) % values.length];
	}
}
