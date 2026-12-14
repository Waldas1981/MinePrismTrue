package com.mineprismtrue.client.inventory;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Inventory scanning and hotbar selection.
 * <p>
 * Uses the client's actual inventory state. All operations are best-effort and
 * must be validated by the caller (slot may change, server may reject, etc.).
 *
 * <p>Item identification is intentionally conservative and based on concrete
 * vanilla item IDs/components/tags where possible to stay stable across mappings.
 */
public final class InventoryManager {
	private InventoryManager() {
	}

	public static int findBestMeleeHotbarSlot(LocalPlayer player) {
		Inventory inv = player.getInventory();
		int bestSlot = -1;
		double bestScore = Double.NEGATIVE_INFINITY;

		for (int i = 0; i < 9; i++) {
			ItemStack stack = inv.getItem(i);
			double score = meleeScore(stack);
			if (score > bestScore) {
				bestScore = score;
				bestSlot = i;
			}
		}
		return bestSlot;
	}

	public static int findFoodHotbarSlot(LocalPlayer player) {
		Inventory inv = player.getInventory();
		// Prefer golden apples, then other foods.
		int best = -1;
		int bestScore = Integer.MIN_VALUE;
		for (int i = 0; i < 9; i++) {
			ItemStack stack = inv.getItem(i);
			int score = foodScore(stack);
			if (score > bestScore) {
				bestScore = score;
				best = i;
			}
		}
		return best;
	}

	public static int findShieldHotbarSlot(LocalPlayer player) {
		Inventory inv = player.getInventory();
		for (int i = 0; i < 9; i++) {
			ItemStack stack = inv.getItem(i);
			if (isShield(stack)) return i;
		}
		return -1;
	}

	public static boolean hasShield(LocalPlayer player) {
		return isShield(player.getOffhandItem()) || findShieldHotbarSlot(player) != -1;
	}

	public static boolean isHoldingShield(LocalPlayer player) {
		return isShield(player.getMainHandItem()) || isShield(player.getOffhandItem());
	}

	public static boolean hasTotem(LocalPlayer player) {
		if (player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) return true;
		Inventory inv = player.getInventory();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) return true;
		}
		return false;
	}

	public static boolean hasUsableFood(LocalPlayer player) {
		return findFoodHotbarSlot(player) != -1;
	}

	public static boolean hasRangedWeapon(LocalPlayer player) {
		return findRangedHotbarSlot(player) != -1;
	}

	public static int findRangedHotbarSlot(LocalPlayer player) {
		Inventory inv = player.getInventory();
		for (int i = 0; i < 9; i++) {
			ItemStack stack = inv.getItem(i);
			if (isRanged(stack)) return i;
		}
		return -1;
	}

	public static boolean hasCobweb(LocalPlayer player) {
		return hasItemInHotbar(player, Items.COBWEB);
	}

	public static boolean hasWaterBucket(LocalPlayer player) {
		return hasItemInHotbar(player, Items.WATER_BUCKET);
	}

	public static boolean hasBlocks(LocalPlayer player) {
		Inventory inv = player.getInventory();
		for (int i = 0; i < 9; i++) {
			ItemStack stack = inv.getItem(i);
			if (stack.isEmpty()) continue;
			// Conservative: any block item counts as placeable cover material.
			if (stack.getItem() instanceof net.minecraft.world.item.BlockItem) {
				return true;
			}
		}
		return false;
	}

	public static boolean hasEnderPearl(LocalPlayer player) {
		return hasItemInHotbar(player, Items.ENDER_PEARL);
	}

	public static void selectHotbarSlot(LocalPlayer player, int slot) {
		if (slot < 0 || slot > 8) return;
		player.getInventory().setSelectedSlot(slot);
	}

	public static int getSelectedSlot(LocalPlayer player) {
		return player.getInventory().getSelectedSlot();
	}

	public static ItemStack getSelectedStack(LocalPlayer player) {
		return player.getMainHandItem();
	}

	private static boolean hasItemInHotbar(LocalPlayer player, Item item) {
		Inventory inv = player.getInventory();
		for (int i = 0; i < 9; i++) {
			if (inv.getItem(i).is(item)) return true;
		}
		return false;
	}

	public static boolean isShield(ItemStack stack) {
		return !stack.isEmpty() && stack.is(Items.SHIELD);
	}

	private static boolean isRanged(ItemStack stack) {
		if (stack.isEmpty()) return false;
		return stack.is(Items.BOW) || stack.is(Items.CROSSBOW) || stack.is(Items.TRIDENT);
	}

	private static double meleeScore(ItemStack stack) {
		if (stack.isEmpty()) return -1000.0;

		// Prefer swords for the baseline (cooldown-aware 1.9+ combat).
		double sword = swordScore(stack);
		if (sword > 0) return 1000.0 + sword;

		// Mace is powerful but situational; only prefer if no sword.
		if (stack.is(Items.MACE)) return 950.0;

		double axe = axeScore(stack);
		if (axe > 0) return 900.0 + axe;

		// Trident can work in melee in a pinch.
		if (stack.is(Items.TRIDENT)) return 700.0;

		// Tag-based fallback for modded/unknown tools.
		if (stack.is(ItemTags.SWORDS)) return 1015.0;
		if (stack.is(ItemTags.AXES)) return 915.0;
		if (stack.is(ItemTags.PICKAXES)) return 120.0;
		if (stack.is(ItemTags.SHOVELS)) return 110.0;
		if (stack.is(ItemTags.HOES)) return 90.0;

		return 0.0;
	}

	private static double swordScore(ItemStack stack) {
		if (stack.is(Items.NETHERITE_SWORD)) return 60;
		if (stack.is(Items.DIAMOND_SWORD)) return 50;
		if (stack.is(Items.IRON_SWORD)) return 40;
		if (stack.is(Items.STONE_SWORD)) return 30;
		if (stack.is(Items.GOLDEN_SWORD)) return 20;
		if (stack.is(Items.WOODEN_SWORD)) return 10;
		// Known modded/variant swords without hardcoding copper name to avoid
		// compile breakage if the constant is absent in a target build.
		if (stack.is(ItemTags.SWORDS)) return 25;
		return 0;
	}

	private static double axeScore(ItemStack stack) {
		if (stack.is(Items.NETHERITE_AXE)) return 60;
		if (stack.is(Items.DIAMOND_AXE)) return 50;
		if (stack.is(Items.IRON_AXE)) return 40;
		if (stack.is(Items.STONE_AXE)) return 30;
		if (stack.is(Items.GOLDEN_AXE)) return 20;
		if (stack.is(Items.WOODEN_AXE)) return 10;
		if (stack.is(ItemTags.AXES)) return 25;
		return 0;
	}

	private static int foodScore(ItemStack stack) {
		if (stack.isEmpty()) return Integer.MIN_VALUE;
		// Food component check (1.20.5+ style).
		boolean hasFoodComponent = stack.get(DataComponents.FOOD) != null;
		if (!hasFoodComponent) return Integer.MIN_VALUE;

		// Prefer strong combat foods.
		if (stack.is(Items.ENCHANTED_GOLDEN_APPLE)) return 1000;
		if (stack.is(Items.GOLDEN_APPLE)) return 900;
		if (stack.is(Items.COOKED_BEEF)) return 700;
		if (stack.is(Items.COOKED_PORKCHOP)) return 690;
		if (stack.is(Items.GOLDEN_CARROT)) return 680;
		if (stack.is(Items.COOKED_MUTTON)) return 650;
		if (stack.is(Items.COOKED_SALMON)) return 640;
		if (stack.is(Items.COOKED_CHICKEN)) return 630;
		if (stack.is(Items.COOKED_COD)) return 620;
		if (stack.is(Items.BREAD)) return 500;
		if (stack.is(Items.BAKED_POTATO)) return 490;
		if (stack.is(Items.MUSHROOM_STEW)) return 480;
		// Avoid obviously risky foods by default.
		if (stack.is(Items.CHORUS_FRUIT)) return 10;
		if (stack.is(Items.SPIDER_EYE)) return 1;
		if (stack.is(Items.POISONOUS_POTATO)) return 1;
		if (stack.is(Items.ROTTEN_FLESH)) return 5;
		if (stack.is(Items.PUFFERFISH)) return 1;

		return 100; // any other food
	}
}
