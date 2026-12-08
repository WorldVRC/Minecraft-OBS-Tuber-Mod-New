package com.skinavatar.link;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public class SkinAvatarLinkClient implements ClientModInitializer {
	private static final Path DIR = Paths.get(System.getProperty("user.home"), ".skin-avatar-link");
	private static final Path FILE = DIR.resolve("state.json");
	private static final Path TMP = DIR.resolve("state.json.tmp");

	private String lastBody = "";
	private long lastWrite = 0L;

	@Override
	public void onInitializeClient() {
		try {
			Files.createDirectories(DIR);
		} catch (IOException ignored) {
		}
		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
	}

	private static String itemName(ItemStack stack) {
		if (stack == null || stack.isEmpty()) {
			return "";
		}
		return BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
	}

	private void tick(Minecraft client) {
		LocalPlayer player = client.player;
		boolean inGame = player != null && client.level != null;

		String helmet = "";
		String chest = "";
		String legs = "";
		String boots = "";
		String hand = "";
		String offhand = "";
		String foil = "000000";
		float hurt = 0f;

		if (inGame) {
			ItemStack[] stacks = new ItemStack[] {
					player.getItemBySlot(EquipmentSlot.HEAD),
					player.getItemBySlot(EquipmentSlot.CHEST),
					player.getItemBySlot(EquipmentSlot.LEGS),
					player.getItemBySlot(EquipmentSlot.FEET),
					player.getMainHandItem(),
					player.getOffhandItem()
			};
			helmet = itemName(stacks[0]);
			chest = itemName(stacks[1]);
			legs = itemName(stacks[2]);
			boots = itemName(stacks[3]);
			hand = itemName(stacks[4]);
			offhand = itemName(stacks[5]);
			StringBuilder bits = new StringBuilder();
			for (ItemStack stack : stacks) {
				bits.append(!stack.isEmpty() && stack.hasFoil() ? '1' : '0');
			}
			foil = bits.toString();
			if (player.hurtDuration > 0 && player.hurtTime > 0) {
				hurt = Math.min(1f, (float) player.hurtTime / (float) player.hurtDuration);
			}
		}

		String body = String.format(Locale.ROOT,
				"\"in_game\":%b,\"helmet\":\"%s\",\"chest\":\"%s\",\"legs\":\"%s\",\"boots\":\"%s\",\"hand\":\"%s\",\"offhand\":\"%s\",\"foil\":\"%s\",\"hurt\":%.2f",
				inGame, helmet, chest, legs, boots, hand, offhand, foil, hurt);

		long now = System.currentTimeMillis();
		if (body.equals(lastBody) && now - lastWrite < 1000L) {
			return;
		}
		lastBody = body;
		lastWrite = now;

		String json = "{\"v\":1,\"time\":" + now + "," + body + "}";
		try {
			Files.createDirectories(DIR);
			Files.write(TMP, json.getBytes(StandardCharsets.UTF_8));
			try {
				Files.move(TMP, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(TMP, FILE, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException ignored) {
		}
	}
}
