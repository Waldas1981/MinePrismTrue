package com.mineprismtrue.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

import com.mineprismtrue.MinePrismTrue;
import com.mineprismtrue.client.bot.BotController;
import com.mineprismtrue.client.config.MinePrismConfig;
import com.mineprismtrue.client.ui.HudOverlay;
import com.mineprismtrue.client.ui.MinePrismScreen;

public final class MinePrismTrueClient implements ClientModInitializer {
	private static MinePrismTrueClient instance;

	private MinePrismConfig config;
	private BotController controller;

	private KeyMapping openMenuKey;
	private KeyMapping toggleBotKey;
	private KeyMapping emergencyStopKey;

	public static MinePrismTrueClient getInstance() {
		return instance;
	}

	public static BotController getController() {
		return instance == null ? null : instance.controller;
	}

	@Override
	public void onInitializeClient() {
		instance = this;
		this.config = MinePrismConfig.load();
		this.controller = new BotController(config);

		registerKeyMappings();
		registerTickHandler();
		HudOverlay.register(controller);

		MinePrismTrue.LOGGER.info("[MinePrism] Initialized. Open menu key defaults to '['. Emergency stop defaults to ']'.");
	}

	private void registerKeyMappings() {
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MinePrismTrue.MOD_ID, "general"));

		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.mineprismtrue.open_menu",
				InputConstants.Type.KEYBOARD,
				91, // GLFW_KEY_LEFT_BRACKET '['
				category
		));

		toggleBotKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.mineprismtrue.toggle_bot",
				InputConstants.Type.KEYBOARD,
				InputConstants.UNKNOWN.getValue(),
				category
		));

		emergencyStopKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.mineprismtrue.emergency_stop",
				InputConstants.Type.KEYBOARD,
				93, // GLFW_KEY_RIGHT_BRACKET ']'
				category
		));
	}

	private void registerTickHandler() {
		ClientTickEvents.END_CLIENT_TICK.register(this::onEndTick);
	}

	private void onEndTick(Minecraft client) {
		// Handle keybinds even if bot isn't running.
		while (openMenuKey.consumeClick()) {
			if (client.gui.screen() instanceof MinePrismScreen) {
				client.gui.screen().onClose();
			} else {
				client.gui.setScreen(new MinePrismScreen(controller, client.gui.screen()));
			}
		}

		while (toggleBotKey.consumeClick()) {
			controller.toggle();
		}

		while (emergencyStopKey.consumeClick()) {
			if (controller.status().isRunning()) {
				controller.emergencyStop();
			}
		}

		controller.tick(client);
	}
}
