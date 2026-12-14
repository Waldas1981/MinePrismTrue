package com.mineprismtrue.client.input;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

import com.mineprismtrue.MinePrismTrue;

/**
 * Centralized input application/release for the bot.
 * <p>
 * All methods must be called on the client thread. This class never injects
 * native OS input; it uses Minecraft's key mappings and client interaction
 * methods so it respects the game's own input model.
 */
public final class InputController {
	private boolean active;

	public void setActive(boolean active) {
		this.active = active;
		if (!active) {
			releaseAll();
		}
	}

	public boolean isActive() {
		return active;
	}

	public void releaseAll() {
		Minecraft mc = Minecraft.getInstance();
		Options options = mc.options;
		if (options == null) return;

		setDown(options.keyUp, false);
		setDown(options.keyDown, false);
		setDown(options.keyLeft, false);
		setDown(options.keyRight, false);
		setDown(options.keyJump, false);
		setDown(options.keyShift, false);
		setDown(options.keySprint, false);
		setDown(options.keyUse, false);
		// We do not force keyAttack down/up as a "held" state; attacks are issued explicitly.
		setDown(options.keyAttack, false);
	}

	public void applyMovement(boolean forward, boolean back, boolean left, boolean right, boolean jump, boolean sneak, boolean sprint) {
		Minecraft mc = Minecraft.getInstance();
		Options options = mc.options;
		if (options == null) return;

		// Avoid conflicting forward/back states causing undefined behavior.
		if (forward && back) {
			forward = false;
			back = false;
		}
		if (left && right) {
			left = false;
			right = false;
		}

		setDown(options.keyUp, forward);
		setDown(options.keyDown, back);
		setDown(options.keyLeft, left);
		setDown(options.keyRight, right);
		setDown(options.keyJump, jump);
		setDown(options.keyShift, sneak);
		setDown(options.keySprint, sprint && forward);
	}

	public void setUseItemHeld(boolean held) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options == null) return;
		setDown(mc.options.keyUse, held);
	}

	/**
	 * Performs one attack through the normal game-mode path.
	 * Returns true if an attack was actually issued.
	 */
	public boolean attackTarget(Player player, Entity target) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.gameMode == null || player == null || target == null) return false;
		if (!target.isAttackable()) return false;
		if (target.isRemoved() || !target.isAlive()) return false;

		try {
			// gameMode.attack sends the attack packet / applies client-side attack logic.
			mc.gameMode.attack(player, target);
			// Ensure a swing animation is shown client-side.
			player.swing(InteractionHand.MAIN_HAND);
			return true;
		} catch (Exception e) {
			MinePrismTrue.LOGGER.debug("[MinePrism] Attack failed: {}", e.toString());
			return false;
		}
	}

	/**
	 * Starts using the currently selected hand item (food/shield/etc.) via the
	 * vanilla key-use pathway. We hold keyUse; Minecraft handles the rest.
	 */
	public void holdUse(boolean hold) {
		setUseItemHeld(hold);
	}

	private static void setDown(KeyMapping key, boolean down) {
		if (key == null) return;
		key.setDown(down);
	}
}
