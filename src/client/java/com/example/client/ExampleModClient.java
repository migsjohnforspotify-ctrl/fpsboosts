package com.example.client;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.minecraft.network.chat.Component;

public class ExampleModClient implements ClientModInitializer {
	private static int run(FabricClientCommandSource src, String name, BooleanSupplier flip) {
		boolean on = flip.getAsBoolean();
		src.sendFeedback(Component.literal(name + ": " + (on ? "ON" : "OFF")));
		return 1;
	}

	@Override
	public void onInitializeClient() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(ClientCommandManager.literal("tpahud")
				.executes(ctx -> run(ctx.getSource(), "TPA HUD", () -> ModState.tpaHud = !ModState.tpaHud)));

			dispatcher.register(ClientCommandManager.literal("fps")
				.executes(ctx -> run(ctx.getSource(), "FPS boost", () -> ModState.fps = !ModState.fps))
				.then(ClientCommandManager.literal("armorstands")
					.executes(ctx -> run(ctx.getSource(), "Armor stands", () -> ModState.armorStands = !ModState.armorStands)))
				.then(ClientCommandManager.literal("windcharges")
					.executes(ctx -> run(ctx.getSource(), "Wind charges", () -> ModState.windCharges = !ModState.windCharges)))
				.then(ClientCommandManager.literal("tntminecarts")
					.executes(ctx -> run(ctx.getSource(), "TNT minecarts", () -> ModState.tntMinecarts = !ModState.tntMinecarts)))
				.then(ClientCommandManager.literal("items")
					.executes(ctx -> run(ctx.getSource(), "Merge items", () -> ModState.items = !ModState.items))));
		});

		ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
			if (overlay || !ModState.tpaHud) return;
			String s = message.getString().toLowerCase(Locale.ROOT);
			boolean ended = s.contains("accepted") || s.contains("denied") || s.contains("declined")
				|| s.contains("expired") || s.contains("cancel") || s.contains("timed out");
			if (ended) {
				ModState.tpaPending = false;
			} else if (s.contains("tpaccept")
				|| (s.contains("request") && (s.contains("tpa") || s.contains("teleport")))) {
				ModState.tpaPending = true;
				ModState.tpaSince = System.currentTimeMillis();
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			FpsBoost.newTick();
			if (ModState.tpaHud && ModState.tpaPending) {
				long age = System.currentTimeMillis() - ModState.tpaSince;
				if (age > 60000) {
					ModState.tpaPending = false;
					return;
				}
				if (mc.player != null && mc.player.tickCount % 20 == 0) {
					mc.gui.setOverlayMessage(Component.literal("Pending TPA request (" + (60 - age / 1000) + "s)"), false);
				}
			}
		});
	}
}
