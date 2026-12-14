package com.mineprismtrue.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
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
	private boolean welcomeSent;
	private boolean tickErrorSent;

	public static MinePrismTrueClient getInstance() {
		return instance;
	}

	public static BotController getController() {
		return instance == null ? null : instance.controller;
	}

	@Override
	public void onInitializeClient() {
		instance = this;
		try {
			this.config = MinePrismConfig.load();
		} catch (Throwable t) {
			MinePrismTrue.LOGGER.error("[MinePrism] Failed to load config, using defaults", t);
			this.config = new MinePrismConfig();
		}

		this.controller = new BotController(config);

		try {
			registerKeyMappings();
		} catch (Throwable t) {
			MinePrismTrue.LOGGER.error("[MinePrism] Failed to register key mappings", t);
		}

		try {
			registerTickHandler();
		} catch (Throwable t) {
			MinePrismTrue.LOGGER.error("[MinePrism] Failed to register tick handler", t);
		}

		try {
			HudOverlay.register(controller);
		} catch (Throwable t) {
			// Non-fatal: HUD overlay failure should not crash the game.
			MinePrismTrue.LOGGER.error("[MinePrism] Failed to register HUD overlay (non-fatal)", t);
		}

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
		try {
			if (controller == null) return;

			if (!welcomeSent && client.player != null) {
				welcomeSent = true;
				client.player.sendSystemMessage(Component.literal("[MinePrism] Loaded. Press [ to open menu, ] for emergency stop. (Controls -> Key Binds -> MinePrism True)"));
			}

			// Handle keybinds even if bot isn't running.
			if (openMenuKey != null) {
				while (openMenuKey.consumeClick()) {
					if (client.gui != null && client.gui.screen() instanceof MinePrismScreen) {
						client.gui.screen().onClose();
					} else if (client.gui != null) {
						client.gui.setScreen(new MinePrismScreen(controller, client.gui.screen()));
					}
				}
			}

			if (toggleBotKey != null) {
				while (toggleBotKey.consumeClick()) {
					controller.toggle();
				}
			}

			if (emergencyStopKey != null) {
				while (emergencyStopKey.consumeClick()) {
					if (controller.status().isRunning()) {
						controller.emergencyStop();
					}
				}
			}

			controller.tick(client);
		} catch (Throwable t) {
			// Never crash the game because of the bot tick.
			MinePrismTrue.LOGGER.error("[MinePrism] Unhandled error in client tick (inputs released)", t);
			try {
				if (controller != null) {
					controller.emergencyStop();
				}
			} catch (Throwable ignored) {
				// Last resort: do nothing.
			}
			if (!tickErrorSent && client != null && client.player != null) {
				tickErrorSent = true;
				client.player.sendSystemMessage(Component.literal("[MinePrism] Error: " + t.getClass().getSimpleName() + ": " + String.valueOf(t.getMessage())));
			}
		}
	}
}
