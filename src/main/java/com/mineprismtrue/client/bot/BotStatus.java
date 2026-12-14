package com.mineprismtrue.client.bot;

/**
 * Mutable runtime status exposed to the HUD and control screen.
 * Updated on the client tick thread only.
 */
public final class BotStatus {
	private boolean running;
	private boolean paused;
	private String targetName = "None";
	private String plan = "Idle";
	private String lastReason = "";
	private String lastError = "";
	private int ticksRunning;
	private int attacksAttempted;
	private int attacksHitConfirmed; // only when we can confirm (best-effort)
	private int foodsEaten;

	public synchronized void resetCounters() {
		ticksRunning = 0;
		attacksAttempted = 0;
		attacksHitConfirmed = 0;
		foodsEaten = 0;
	}

	public synchronized boolean isRunning() {
		return running;
	}

	public synchronized void setRunning(boolean running) {
		this.running = running;
	}

	public synchronized boolean isPaused() {
		return paused;
	}

	public synchronized void setPaused(boolean paused) {
		this.paused = paused;
	}

	public synchronized String getTargetName() {
		return targetName;
	}

	public synchronized void setTargetName(String targetName) {
		this.targetName = targetName == null ? "None" : targetName;
	}

	public synchronized String getPlan() {
		return plan;
	}

	public synchronized void setPlan(String plan) {
		this.plan = plan == null ? "Idle" : plan;
	}

	public synchronized String getLastReason() {
		return lastReason;
	}

	public synchronized void setLastReason(String lastReason) {
		this.lastReason = lastReason == null ? "" : lastReason;
	}

	public synchronized String getLastError() {
		return lastError;
	}

	public synchronized void setLastError(String lastError) {
		this.lastError = lastError == null ? "" : lastError;
	}

	public synchronized int getTicksRunning() {
		return ticksRunning;
	}

	public synchronized void tick() {
		ticksRunning++;
	}

	public synchronized int getAttacksAttempted() {
		return attacksAttempted;
	}

	public synchronized void recordAttackAttempt() {
		attacksAttempted++;
	}

	public synchronized int getAttacksHitConfirmed() {
		return attacksHitConfirmed;
	}

	public synchronized void recordConfirmedHit() {
		attacksHitConfirmed++;
	}

	public synchronized int getFoodsEaten() {
		return foodsEaten;
	}

	public synchronized void recordFoodEaten() {
		foodsEaten++;
	}

	public synchronized String summaryLine() {
		if (!running) return "Stopped";
		if (paused) return "Paused";
		return "Running";
	}
}
