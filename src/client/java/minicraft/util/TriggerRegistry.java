package minicraft.util;

import java.util.HashMap;

import org.jetbrains.annotations.NotNull;

public class TriggerRegistry {
	private static final HashMap<String, AdvancementTrigger> triggers = new HashMap<>();

	static {
		triggers.put("impossible", ImpossibleTrigger.INSTANCE);
		triggers.put("inventory_changed", InventoryChangedTrigger.INSTANCE);
		triggers.put("placed_tile", PlacedTileTrigger.INSTANCE);
		triggers.put("item_used_on_tile", ItemUsedOnTileTrigger.INSTANCE);
	}

	@NotNull
	public static AdvancementTrigger getTrigger(String key) {
		return triggers.getOrDefault(key, ImpossibleTrigger.INSTANCE);
	}
}