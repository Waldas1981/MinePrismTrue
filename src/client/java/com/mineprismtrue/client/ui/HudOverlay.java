package com.mineprismtrue.client.ui;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import com.mineprismtrue.MinePrismTrue;
import com.mineprismtrue.client.bot.BotController;
import com.mineprismtrue.client.bot.BotStatus;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

/**
 * Small always-visible status overlay (when enabled).
 */
public final class HudOverlay {
	private static final Identifier ID = MinePrismTrue.id("hud");

	private HudOverlay() {
	}

	public static void register(BotController controller) {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, ID,
				(graphics, deltaTracker) -> render(graphics, deltaTracker, controller));
	}

	private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, BotController controller) {
		if (!controller.config().hudOverlayEnabled) return;

		BotStatus status = controller.status();
		Minecraft mc = Minecraft.getInstance();
		if (mc.gui.hud.isHidden()) return;
		// Show overlay when running/paused, or when there's a recent error; hide when fully idle.
		if (!status.isRunning() && (status.getLastError() == null || status.getLastError().isBlank())) {
			return;
		}

		int x = 4;
		int y = 4;
		int color = status.isRunning() ? 0xFF7CFC9A : 0xFFFFCC66;
		if (status.isRunning() && status.isPaused()) color = 0xFFFFD966;
		if (!status.getLastError().isBlank()) color = 0xFFFF8888;

		String line1 = "MinePrism: " + status.summaryLine() + " [" + controller.config().mode.displayName() + "]";
		String line2 = "Target: " + status.getTargetName();
		String line3 = "Plan: " + status.getPlan();

		graphics.text(mc.font, Component.literal(line1), x, y, color);
		graphics.text(mc.font, Component.literal(line2), x, y + 10, 0xFFE6E6E6);
		graphics.text(mc.font, Component.literal(line3), x, y + 20, 0xFFE6E6E6);

		String reason = status.getLastReason();
		if (reason != null && !reason.isBlank()) {
			graphics.text(mc.font, Component.literal("Why: " + trim(reason, 64)), x, y + 30, 0xFFB8B8B8);
		}
	}

	private static String trim(String s, int max) {
		if (s == null) return "";
		if (s.length() <= max) return s;
		return s.substring(0, max - 3) + "...";
	}
}
