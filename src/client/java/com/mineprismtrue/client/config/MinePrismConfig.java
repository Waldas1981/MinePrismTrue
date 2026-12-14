package com.mineprismtrue.client.config;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import com.mineprismtrue.MinePrismTrue;
import com.mineprismtrue.client.bot.BotMode;

/**
 * Persisted client-side configuration for MinePrism True.
 * <p>
 * This is intentionally small and explicit: every option here is something the
 * bot actually reads. Values are clamped on load so a corrupted/hand-edited
 * config cannot produce unsafe or nonsensical runtime behavior.
 */
public final class MinePrismConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final String FILE_NAME = "mineprismtrue.json";

	// General
	public boolean enabledOnStartup = false;
	public BotMode mode = BotMode.AUTO;
	public boolean hudOverlayEnabled = true;
	public boolean safeMode = true; // conservative defaults, extra safety checks

	// Targeting
	public boolean targetPlayers = true;
	public boolean targetMobs = false;
	public double targetRange = 16.0; // blocks, for target acquisition
	public boolean requireLineOfSight = true;
	public boolean onlyAttackWhenCrosshairCanHit = false;

	// Combat
	public boolean autoWeapon = true;
	public boolean autoShield = true;
	public boolean autoEat = true;
	public boolean autoSprint = true;
	public boolean humanizedAim = true;
	public boolean jumpCrits = false; // off by default: risky & version-sensitive
	public double aimLerp = 0.35; // 0..1, higher = snappier
	public double aimMaxDegreesPerTick = 18.0;
	public double attackReach = 3.1; // conservative; server may differ
	public double meleeRangeBuffer = 0.25;

	// Survival / escape
	public double retreatHealthThreshold = 6.0; // hearts*2 = health points
	public double eatHealthThreshold = 12.0;
	public double eatFoodLevelThreshold = 14.0;
	public boolean stopOnDeath = true;
	public boolean pauseOnGui = true;

	// Optional / experimental (conservative)
	public boolean allowCobwebTactics = false;
	public boolean allowWaterBucket = false;
	public boolean allowCrystalPvp = false; // off by default: dangerous & situational

	// Debug
	public boolean debugLogging = false;

	public static MinePrismConfig load() {
		Path path = configPath();
		MinePrismConfig cfg;
		if (Files.exists(path)) {
			try (Reader reader = Files.newBufferedReader(path)) {
				cfg = GSON.fromJson(reader, MinePrismConfig.class);
				if (cfg == null) {
					cfg = new MinePrismConfig();
				}
			} catch (Exception e) {
				MinePrismTrue.LOGGER.error("[MinePrism] Failed to load config, using defaults: {}", e.toString());
				cfg = new MinePrismConfig();
			}
		} else {
			cfg = new MinePrismConfig();
		}
		cfg.clamp();
		cfg.save();
		return cfg;
	}

	public void save() {
		clamp();
		Path path = configPath();
		try {
			Files.createDirectories(path.getParent());
			try (Writer writer = Files.newBufferedWriter(path)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException e) {
			MinePrismTrue.LOGGER.error("[MinePrism] Failed to save config: {}", e.toString());
		}
	}

	public static Path configPath() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	public void clamp() {
		if (mode == null) mode = BotMode.AUTO;
		targetRange = clampDouble(targetRange, 3.0, 64.0);
		aimLerp = clampDouble(aimLerp, 0.05, 1.0);
		aimMaxDegreesPerTick = clampDouble(aimMaxDegreesPerTick, 1.0, 90.0);
		attackReach = clampDouble(attackReach, 2.0, 6.0);
		meleeRangeBuffer = clampDouble(meleeRangeBuffer, 0.0, 2.0);
		retreatHealthThreshold = clampDouble(retreatHealthThreshold, 1.0, 20.0);
		eatHealthThreshold = clampDouble(eatHealthThreshold, 1.0, 20.0);
		eatFoodLevelThreshold = clampDouble(eatFoodLevelThreshold, 0.0, 20.0);
	}

	private static double clampDouble(double v, double min, double max) {
		if (Double.isNaN(v) || Double.isInfinite(v)) return min;
		return Math.max(min, Math.min(max, v));
	}
}
