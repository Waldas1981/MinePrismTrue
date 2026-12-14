package com.mineprismtrue.client.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.mineprismtrue.client.bot.BotController;
import com.mineprismtrue.client.bot.BotStatus;
import com.mineprismtrue.client.config.MinePrismConfig;

/**
 * In-game control screen for MinePrism True.
 * Opened by the configurable keybind (default: [).
 */
public class MinePrismScreen extends Screen {
	private final BotController controller;
	private final Screen parent;

	private Button startStopButton;
	private Button pauseResumeButton;
	private Button modeButton;
	private Button playersButton;
	private Button mobsButton;
	private Button autoEatButton;
	private Button autoWeaponButton;
	private Button shieldButton;
	private Button aimButton;
	private Button hudButton;
	private Button safeModeButton;

	public MinePrismScreen(BotController controller, Screen parent) {
		super(Component.translatable("screen.mineprismtrue.title"));
		this.controller = controller;
		this.parent = parent;
	}

	@Override
	protected void init() {
		MinePrismConfig cfg = controller.config();
		int centerX = this.width / 2;
		int leftX = centerX - 155;
		int rightX = centerX + 5;
		int y = 40;
		int w = 150;
		int h = 20;
		int gap = 24;

		// Row 1: start/stop and pause/resume
		startStopButton = this.addRenderableWidget(Button.builder(startStopLabel(), b -> {
			if (controller.status().isRunning()) {
				controller.stop();
			} else {
				controller.start();
			}
			refreshLabels();
		}).pos(leftX, y).size(w, h).build());

		pauseResumeButton = this.addRenderableWidget(Button.builder(pauseResumeLabel(), b -> {
			BotStatus s = controller.status();
			if (!s.isRunning()) return;
			if (s.isPaused()) controller.resume();
			else controller.pause();
			refreshLabels();
		}).pos(rightX, y).size(w, h).build());
		y += gap;

		// Row 2: mode + HUD
		modeButton = this.addRenderableWidget(Button.builder(modeLabel(cfg), b -> {
			cfg.mode = cfg.mode.next();
			cfg.save();
			refreshLabels();
		}).pos(leftX, y).size(w, h).build());

		hudButton = this.addRenderableWidget(Button.builder(toggleLabel("screen.mineprismtrue.hud_overlay", cfg.hudOverlayEnabled), b -> {
			cfg.hudOverlayEnabled = !cfg.hudOverlayEnabled;
			cfg.save();
			refreshLabels();
		}).pos(rightX, y).size(w, h).build());
		y += gap;

		// Row 3: targets
		playersButton = this.addRenderableWidget(Button.builder(toggleLabel("screen.mineprismtrue.target_players", cfg.targetPlayers), b -> {
			cfg.targetPlayers = !cfg.targetPlayers;
			if (!cfg.targetPlayers && !cfg.targetMobs) cfg.targetMobs = true; // keep at least one
			cfg.save();
			refreshLabels();
		}).pos(leftX, y).size(w, h).build());

		mobsButton = this.addRenderableWidget(Button.builder(toggleLabel("screen.mineprismtrue.target_mobs", cfg.targetMobs), b -> {
			cfg.targetMobs = !cfg.targetMobs;
			if (!cfg.targetPlayers && !cfg.targetMobs) cfg.targetPlayers = true;
			cfg.save();
			refreshLabels();
		}).pos(rightX, y).size(w, h).build());
		y += gap;

		// Row 4: combat
		autoWeaponButton = this.addRenderableWidget(Button.builder(toggleLabel("screen.mineprismtrue.auto_weapon", cfg.autoWeapon), b -> {
			cfg.autoWeapon = !cfg.autoWeapon;
			cfg.save();
			refreshLabels();
		}).pos(leftX, y).size(w, h).build());

		autoEatButton = this.addRenderableWidget(Button.builder(toggleLabel("screen.mineprismtrue.auto_eat", cfg.autoEat), b -> {
			cfg.autoEat = !cfg.autoEat;
			cfg.save();
			refreshLabels();
		}).pos(rightX, y).size(w, h).build());
		y += gap;

		// Row 5: shield / aim
		shieldButton = this.addRenderableWidget(Button.builder(toggleLabel("screen.mineprismtrue.auto_shield", cfg.autoShield), b -> {
			cfg.autoShield = !cfg.autoShield;
			cfg.save();
			refreshLabels();
		}).pos(leftX, y).size(w, h).build());

		aimButton = this.addRenderableWidget(Button.builder(toggleLabel("screen.mineprismtrue.humanized_aim", cfg.humanizedAim), b -> {
			cfg.humanizedAim = !cfg.humanizedAim;
			cfg.save();
			refreshLabels();
		}).pos(rightX, y).size(w, h).build());
		y += gap;

		// Row 6: safe mode + close
		safeModeButton = this.addRenderableWidget(Button.builder(toggleLabel("screen.mineprismtrue.safe_mode", cfg.safeMode), b -> {
			cfg.safeMode = !cfg.safeMode;
			cfg.save();
			refreshLabels();
		}).pos(leftX, y).size(w, h).build());

		this.addRenderableWidget(Button.builder(Component.translatable("screen.mineprismtrue.close"), b -> onClose())
				.pos(rightX, y).size(w, h).build());
	}

	private void refreshLabels() {
		MinePrismConfig cfg = controller.config();
		if (startStopButton != null) startStopButton.setMessage(startStopLabel());
		if (pauseResumeButton != null) pauseResumeButton.setMessage(pauseResumeLabel());
		if (modeButton != null) modeButton.setMessage(modeLabel(cfg));
		if (playersButton != null) playersButton.setMessage(toggleLabel("screen.mineprismtrue.target_players", cfg.targetPlayers));
		if (mobsButton != null) mobsButton.setMessage(toggleLabel("screen.mineprismtrue.target_mobs", cfg.targetMobs));
		if (autoEatButton != null) autoEatButton.setMessage(toggleLabel("screen.mineprismtrue.auto_eat", cfg.autoEat));
		if (autoWeaponButton != null) autoWeaponButton.setMessage(toggleLabel("screen.mineprismtrue.auto_weapon", cfg.autoWeapon));
		if (shieldButton != null) shieldButton.setMessage(toggleLabel("screen.mineprismtrue.auto_shield", cfg.autoShield));
		if (aimButton != null) aimButton.setMessage(toggleLabel("screen.mineprismtrue.humanized_aim", cfg.humanizedAim));
		if (hudButton != null) hudButton.setMessage(toggleLabel("screen.mineprismtrue.hud_overlay", cfg.hudOverlayEnabled));
		if (safeModeButton != null) safeModeButton.setMessage(toggleLabel("screen.mineprismtrue.safe_mode", cfg.safeMode));
	}

	private Component startStopLabel() {
		return controller.status().isRunning()
				? Component.translatable("screen.mineprismtrue.stop")
				: Component.translatable("screen.mineprismtrue.start");
	}

	private Component pauseResumeLabel() {
		BotStatus s = controller.status();
		if (s.isRunning() && s.isPaused()) {
			return Component.translatable("screen.mineprismtrue.resume");
		}
		return Component.translatable("screen.mineprismtrue.pause");
	}

	private Component modeLabel(MinePrismConfig cfg) {
		return Component.translatable("screen.mineprismtrue.mode", cfg.mode.displayName());
	}

	private Component toggleLabel(String key, boolean value) {
		return Component.translatable(key, value
				? Component.translatable("screen.mineprismtrue.on")
				: Component.translatable("screen.mineprismtrue.off"));
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		this.extractBackground(graphics, mouseX, mouseY, delta);
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		int centerX = this.width / 2;
		graphics.centeredText(this.font, this.title, centerX, 12, 0xFFFFFF);

		BotStatus s = controller.status();
		MinePrismConfig cfg = controller.config();

		int infoY = 40 + (24 * 6) + 28;
		graphics.centeredText(this.font, Component.translatable("screen.mineprismtrue.status", s.summaryLine()), centerX, infoY, 0xCCCCCC);
		graphics.centeredText(this.font, Component.translatable("screen.mineprismtrue.target", s.getTargetName()), centerX, infoY + 12, 0xCCCCCC);
		graphics.centeredText(this.font, Component.translatable("screen.mineprismtrue.plan", s.getPlan()), centerX, infoY + 24, 0xCCCCCC);

		String reason = s.getLastReason();
		if (reason != null && !reason.isBlank()) {
			graphics.centeredText(this.font, Component.literal("Reason: " + reason), centerX, infoY + 36, 0xAAAAAA);
		}

		String err = s.getLastError();
		if (err != null && !err.isBlank()) {
			graphics.centeredText(this.font, Component.literal("Error: " + trim(err, 72)), centerX, infoY + 48, 0xFF8888);
		}

		graphics.centeredText(this.font,
				Component.literal("Keys: [" + " / " + "] (configurable)  |  Safe mode " + (cfg.safeMode ? "ON" : "OFF")),
				centerX, this.height - 20, 0x888888);
	}

	private static String trim(String s, int max) {
		if (s == null) return "";
		if (s.length() <= max) return s;
		return s.substring(0, max - 3) + "...";
	}

	@Override
	public void onClose() {
		controller.config().save();
		Minecraft mc = this.minecraft;
		if (mc != null) {
			mc.gui.setScreen(parent);
		}
	}

	@Override
	public boolean isPauseScreen() {
		// Don't pause singleplayer when opening config.
		return false;
	}
}
