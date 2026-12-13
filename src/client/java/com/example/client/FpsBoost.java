package com.example.client;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

public class FpsBoost {
	private record Key(long pos, Object kind) {}

	private static final Map<Key, Integer> owners = new HashMap<>();

	public static void newTick() {
		owners.clear();
	}

	public static boolean shouldHide(Entity e) {
		if (!ModState.fps) return false;

		Object kind;
		if (e instanceof ItemEntity item) {
			if (!ModState.items) return false;
			kind = item.getItem().getItem();
		} else {
			String id = BuiltInRegistries.ENTITY_TYPE.getKey(e.getType()).getPath();
			boolean match = switch (id) {
				case "armor_stand" -> ModState.armorStands;
				case "wind_charge", "breeze_wind_charge" -> ModState.windCharges;
				case "tnt_minecart" -> ModState.tntMinecarts;
				default -> false;
			};
			if (!match) return false;
			kind = e.getType();
		}

		Key key = new Key(e.blockPosition().asLong(), kind);
		Integer owner = owners.putIfAbsent(key, e.getId());
		return owner != null && owner != e.getId();
	}
}
