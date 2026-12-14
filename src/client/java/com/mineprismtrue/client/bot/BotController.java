package com.mineprismtrue.client.bot;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;

import com.mineprismtrue.MinePrismTrue;
import com.mineprismtrue.client.ai.ActionPlan;
import com.mineprismtrue.client.ai.CombatSnapshot;
import com.mineprismtrue.client.ai.DecisionEngine;
import com.mineprismtrue.client.ai.OpponentModel;
import com.mineprismtrue.client.combat.AimHelper;
import com.mineprismtrue.client.combat.CombatUtil;
import com.mineprismtrue.client.combat.TargetSelector;
import com.mineprismtrue.client.config.MinePrismConfig;
import com.mineprismtrue.client.input.InputController;
import com.mineprismtrue.client.inventory.InventoryManager;
import com.mineprismtrue.client.ui.MinePrismScreen;

/**
 * Main runtime controller for MinePrism True.
 * <p>
 * Runs on the client tick thread. It observes the real client state, asks the
 * decision engine for an action, and applies that action through Minecraft's
 * input/game-mode APIs. It never bypasses server authority.
 */
public final class BotController {
	private final MinePrismConfig config;
	private final BotStatus status = new BotStatus();
	private final InputController input = new InputController();
	private final DecisionEngine decisionEngine = new DecisionEngine();
	private final OpponentModel opponentModel = new OpponentModel();

	private LivingEntity currentTarget;
	private long tickCounter;
	private int strafeFlipTicks;
	private boolean strafeLeft;
	private double lastTargetX;
	private double lastTargetZ;
	private boolean hadTargetLastTick;

	public BotController(MinePrismConfig config) {
		this.config = config;
	}

	public MinePrismConfig config() {
		return config;
	}

	public BotStatus status() {
		return status;
	}

	public LivingEntity currentTarget() {
		return currentTarget;
	}

	public OpponentModel opponentModel() {
		return opponentModel;
	}

	public void start() {
		status.setRunning(true);
		status.setPaused(false);
		status.resetCounters();
		status.setLastError("");
		status.setPlan("Starting");
		status.setLastReason("User started bot");
		opponentModel.reset();
		input.setActive(true);
		sendLocalMessage(Component.translatable("message.mineprismtrue.started"));
		MinePrismTrue.LOGGER.info("[MinePrism] Bot started (mode={}, safeMode={})", config.mode, config.safeMode);
	}

	public void stop() {
		stopInternal("User stopped bot", true);
	}

	public void emergencyStop() {
		stopInternal("Emergency stop", true);
		sendLocalMessage(Component.translatable("message.mineprismtrue.emergency_stop"));
	}

	public void pause() {
		if (!status.isRunning() || status.isPaused()) return;
		status.setPaused(true);
		status.setPlan("Paused");
		status.setLastReason("User paused bot");
		input.releaseAll();
		sendLocalMessage(Component.translatable("message.mineprismtrue.paused"));
	}

	public void resume() {
		if (!status.isRunning() || !status.isPaused()) return;
		status.setPaused(false);
		status.setLastReason("User resumed bot");
		sendLocalMessage(Component.translatable("message.mineprismtrue.resumed"));
	}

	public void toggle() {
		if (!status.isRunning()) {
			start();
		} else {
			stop();
		}
	}

	private void stopInternal(String reason, boolean notify) {
		boolean wasRunning = status.isRunning();
		status.setRunning(false);
		status.setPaused(false);
		status.setPlan("Idle");
		status.setLastReason(reason);
		currentTarget = null;
		hadTargetLastTick = false;
		input.releaseAll();
		input.setActive(false);
		if (wasRunning && notify) {
			sendLocalMessage(Component.translatable("message.mineprismtrue.stopped"));
		}
		if (wasRunning) {
			MinePrismTrue.LOGGER.info("[MinePrism] Bot stopped: {}", reason);
		}
	}

	/**
	 * Called every client tick (END_CLIENT_TICK).
	 */
	public void tick(Minecraft mc) {
		tickCounter++;

		if (!status.isRunning()) {
			return;
		}

		LocalPlayer player = mc.player;
		ClientLevel level = mc.level;

		// Safety: missing world/player.
		if (player == null || level == null) {
			input.releaseAll();
			status.setPlan("Idle");
			status.setTargetName("None");
			status.setLastReason("No player/world");
			return;
		}

		// Safety: dead or removed.
		if (!player.isAlive() || player.isRemoved()) {
			input.releaseAll();
			if (config.stopOnDeath) {
				stopInternal("Player died or was removed", false);
			} else {
				status.setPaused(true);
				status.setPlan("Paused (dead)");
			}
			return;
		}

		// Safety: GUI open. Pause actions while user is in menus.
		if (config.pauseOnGui && isBlockingScreen(mc)) {
			input.releaseAll();
			status.setPlan("Paused (GUI open)");
			status.setLastReason("Paused because a GUI is open");
			return;
		}

		if (status.isPaused()) {
			input.releaseAll();
			return;
		}

		status.tick();

		try {
			runCombatTick(mc, player, level);
		} catch (Exception e) {
			// Never leave inputs stuck on.
			input.releaseAll();
			status.setLastError(e.getClass().getSimpleName() + ": " + e.getMessage());
			MinePrismTrue.LOGGER.error("[MinePrism] Tick error (inputs released): {}", e.toString());
			if (config.debugLogging) {
				e.printStackTrace();
			}
			// In safe mode, stop on repeated failures would be better; for now we keep running but safe.
			status.setPlan("Error recovery");
		}
	}

	private void runCombatTick(Minecraft mc, LocalPlayer player, ClientLevel level) {
		// Refresh / validate target.
		currentTarget = validateOrSelectTarget(mc, currentTarget);
		if (currentTarget == null) {
			status.setTargetName("None");
		} else {
			status.setTargetName(CombatUtil.targetDisplayName(currentTarget));
		}

		// Update opponent model from observed motion.
		updateOpponentModel(player);

		// Build observation snapshot.
		CombatSnapshot snapshot = buildSnapshot(player, currentTarget);

		// Strafe direction: flip periodically and also react a bit to opponent.
		updateStrafeDecision();

		// Decide.
		ActionPlan plan = decisionEngine.decide(snapshot, strafeLeft);
		status.setPlan(plan.intent().name());
		status.setLastReason(plan.reason());

		// Execute.
		executePlan(mc, player, currentTarget, plan, snapshot);
	}

	private LivingEntity validateOrSelectTarget(Minecraft mc, LivingEntity existing) {
		LocalPlayer self = mc.player;
		if (self == null) return null;

		if (existing != null) {
			if (CombatUtil.isAliveTarget(existing)
					&& existing.level() == self.level()
					&& CombatUtil.distanceToBoundingBox(self, existing) <= config.targetRange + 2.0) {
				// Keep current target unless LOS required and completely lost for too long.
				if (!config.requireLineOfSight || self.hasLineOfSight(existing) || CombatUtil.distanceToBoundingBox(self, existing) < 6.0) {
					return existing;
				}
			}
		}

		return TargetSelector.selectTarget(mc, config);
	}

	private void updateOpponentModel(LocalPlayer player) {
		if (currentTarget == null) {
			if (hadTargetLastTick) {
				opponentModel.reset();
			}
			hadTargetLastTick = false;
			return;
		}

		double dx = currentTarget.getX() - lastTargetX;
		double dz = currentTarget.getZ() - lastTargetZ;
		double toUsX = player.getX() - currentTarget.getX();
		double toUsZ = player.getZ() - currentTarget.getZ();
		double len = Math.sqrt(toUsX * toUsX + toUsZ * toUsZ);
		if (len > 0.0001) {
			toUsX /= len;
			toUsZ /= len;
		}
		double dist = CombatUtil.distanceToBoundingBox(player, currentTarget);

		if (hadTargetLastTick) {
			opponentModel.update(dx, dz, dist, toUsX, toUsZ, tickCounter);
		}

		lastTargetX = currentTarget.getX();
		lastTargetZ = currentTarget.getZ();
		hadTargetLastTick = true;
	}

	private void updateStrafeDecision() {
		strafeFlipTicks--;
		if (strafeFlipTicks <= 0) {
			strafeLeft = !strafeLeft;
			// 10-25 ticks feels human-ish and avoids a perfect metronome.
			strafeFlipTicks = 10 + (int) (Math.random() * 16);
		}

		// If opponent strongly prefers one side, occasionally mirror to be less predictable.
		// (Simple heuristic, not a claim of optimal adaptation.)
		if (opponentModel.getSamples() > 20 && (tickCounter % 40 == 0)) {
			String pref = opponentModel.preferredStrafe();
			if ("left".equals(pref)) {
				strafeLeft = false;
			} else if ("right".equals(pref)) {
				strafeLeft = true;
			}
		}
	}

	private CombatSnapshot buildSnapshot(LocalPlayer player, LivingEntity target) {
		boolean hasTarget = target != null;
		double distance = hasTarget ? CombatUtil.distanceToBoundingBox(player, target) : Double.POSITIVE_INFINITY;
		boolean inRange = hasTarget && distance <= (config.attackReach + config.meleeRangeBuffer);
		boolean los = hasTarget && player.hasLineOfSight(target);

		float health = player.getHealth();
		int food = player.getFoodData().getFoodLevel();
		float attackStrength = player.getAttackStrengthScale(0.0f);

		boolean hasMelee = InventoryManager.findBestMeleeHotbarSlot(player) != -1;
		boolean hasRanged = InventoryManager.hasRangedWeapon(player);
		boolean hasFood = InventoryManager.hasUsableFood(player);
		boolean hasShield = InventoryManager.hasShield(player);
		boolean hasTotem = InventoryManager.hasTotem(player);
		boolean hasCobweb = InventoryManager.hasCobweb(player);
		boolean hasBucket = InventoryManager.hasWaterBucket(player);
		boolean hasBlocks = InventoryManager.hasBlocks(player);

		boolean lowHealth = health <= (float) config.retreatHealthThreshold;
		boolean criticalFood = food <= (int) config.eatFoodLevelThreshold;

		return new CombatSnapshot(
				hasTarget,
				distance,
				inRange,
				los,
				hasTarget && target instanceof net.minecraft.world.entity.player.Player,
				health,
				food,
				attackStrength,
				player.onGround(),
				player.isInWater(),
				player.isInLava(),
				player.isUsingItem(),
				hasMelee,
				hasRanged,
				hasFood,
				hasShield,
				hasTotem,
				hasCobweb,
				hasBucket,
				hasBlocks,
				hasShield,
				lowHealth,
				criticalFood
		);
	}

	private void executePlan(Minecraft mc, LocalPlayer player, LivingEntity target, ActionPlan plan, CombatSnapshot snapshot) {
		// Always release use-key by default; re-enable only when plan requests.
		boolean wantUse = plan.useItem();

		// Select items.
		if (plan.selectFood()) {
			int foodSlot = InventoryManager.findFoodHotbarSlot(player);
			if (foodSlot >= 0) {
				InventoryManager.selectHotbarSlot(player, foodSlot);
			} else {
				wantUse = false;
			}
		} else if (plan.selectShield() && config.autoShield) {
			// Prefer offhand shield (no slot switch). If only hotbar shield, select it.
			if (!InventoryManager.isShield(player.getOffhandItem())) {
				int shieldSlot = InventoryManager.findShieldHotbarSlot(player);
				if (shieldSlot >= 0) {
					InventoryManager.selectHotbarSlot(player, shieldSlot);
				}
			}
			// Using shield is only meaningful if actually holding one.
			wantUse = wantUse && InventoryManager.isHoldingShield(player);
		} else if (plan.selectMeleeWeapon() && config.autoWeapon) {
			int weaponSlot = InventoryManager.findBestMeleeHotbarSlot(player);
			if (weaponSlot >= 0) {
				InventoryManager.selectHotbarSlot(player, weaponSlot);
			}
		}

		// Look at target.
		if (plan.lookAtTarget() && target != null) {
			float maxStep = (float) config.aimMaxDegreesPerTick;
			double lerp = config.aimLerp;
			AimHelper.lookAtEntity(player, target, lerp, maxStep, config.humanizedAim);
		}

		// Movement.
		input.applyMovement(
				plan.moveForward(),
				plan.moveBack(),
				plan.moveLeft(),
				plan.moveRight(),
				plan.jump(),
				plan.sneak(),
				plan.sprint() && config.autoSprint
		);

		// Use item (food/shield/block).
		input.setUseItemHeld(wantUse);
		if (wantUse && plan.selectFood() && player.isUsingItem()) {
			// Count eating attempts once per use-start is tricky; we approximate.
			// We don't increment here to avoid over-counting.
		}

		// Attack.
		if (plan.attack() && target != null) {
			// Don't attack while eating/blocking.
			if (!player.isUsingItem()) {
				// Only attack if we can plausibly hit (range check).
				if (CombatUtil.isInMeleeRange(player, target, config.attackReach + config.meleeRangeBuffer)) {
					// Respect attack cooldown: avoid spam-clicking in 1.9+.
					if (player.getAttackStrengthScale(0.0f) >= DecisionEngine.ATTACK_MIN_THRESHOLD) {
						boolean didAttack = input.attackTarget(player, target);
						if (didAttack) {
							status.recordAttackAttempt();
						}
					}
				}
			}
		}
	}

	private boolean isBlockingScreen(Minecraft mc) {
		if (mc.gui == null) return false;
		var screen = mc.gui.screen();
		if (screen == null) return false;
		// Our own screen is a GUI too - pause while it's open so user can click.
		// Chat screen is also blocking.
		if (screen instanceof MinePrismScreen) return true;
		if (screen instanceof ChatScreen) return true;
		// Any other screen blocks bot actions.
		return true;
	}

	private static void sendLocalMessage(Component message) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null) {
			mc.player.sendSystemMessage(message);
		}
	}
}
