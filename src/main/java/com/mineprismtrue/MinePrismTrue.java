package com.mineprismtrue;

import net.minecraft.resources.Identifier;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MinePrismTrue {
	public static final String MOD_ID = "mineprismtrue";
	public static final String MOD_NAME = "MinePrism True";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private MinePrismTrue() {
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
