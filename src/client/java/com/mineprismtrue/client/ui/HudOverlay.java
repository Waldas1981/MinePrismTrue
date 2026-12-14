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
	private static boolean renderErrorLogged = false;

	private HudOverlay() {
	}

	public static void register(BotController controller) {
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, ID,
				(graphics, deltaTracker) -> render(graphics, deltaTracker, controller));
	}

	private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, BotController controller) {
		try {
			if (controller == null || controller.config() == null) return;
			if (!controller.config().hudOverlayEnabled) return;

			BotStatus status = controller.status();
			if (status == null) return;

			Minecraft mc = Minecraft.getInstance();
			if (mc == null || mc.gui == null || mc.gui.hud == null) return;
			if (mc.options != null && mc.gui.hud.isHidden()) return;

			int x = 4;
			int y = 4;

			// When idle, show a small hint so the user knows the mod is loaded.
			boolean idle = !status.isRunning() && (status.getLastError() == null || status.getLastError().isBlank());
			if (idle) {
				graphics.text(mc.font, Component.literal("MinePrism ready ([ or /mineprism = menu)"), x, y, 0xFFB8E6FF);
				return;
			}

			int color = status.isRunning() ? 0xFF7CFC9A : 0xFFFFCC66;
			if (status.isRunning() && status.isPaused()) color = 0xFFFFD966;
			if (status.getLastError() != null && !status.getLastError().isBlank()) color = 0xFFFF8888;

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
		} catch (Throwable t) {
			// Never crash the render loop. Log once to aid debugging.
			if (!renderErrorLogged) {
				renderErrorLogged = true;
				MinePrismTrue.LOGGER.error("[MinePrism] HUD render error (overlay disabled until restart)", t);
			}
		}
	}

	private static String trim(String s, int max) {
		if (s == null) return "";
		if (s.length() <= max) return s;
		return s.substring(0, max - 3) + "...";
	}
}
