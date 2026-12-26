package minicraft.util;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONObject;

import minicraft.item.Item;
import minicraft.item.StackableItem;
import minicraft.item.ToolItem;


public class ItemConditions {
	
		private final HashSet<String> items = new HashSet<>();
		private final @Nullable Rangeable<Integer> count;
		private final @Nullable Rangeable<Integer> durability;

		private ItemConditions(Set<String> items, @Nullable Rangeable<Integer> count, @Nullable Rangeable<Integer> durability) {
			this.items.addAll(items);
			this.count = count;
			this.durability = durability;
		}

		/**
		 * @param json The JSON object by the {@code item} key.
		 * @return {@code null} if the object is {@code null}.
		 */
		static ItemConditions getFromJson(JSONObject json) {
			if (json == null) return null;
			HashSet<String> items = new HashSet<>();
			Rangeable<Integer> count = null;
			Rangeable<Integer> durability = null;
			JSONArray itemItemsJson = json.optJSONArray("items");
			if (itemItemsJson != null) for (int j = 0; j < itemItemsJson.length(); j++) {
				items.add(itemItemsJson.getString(j));
			}

			if (json.has("count"))
				count = Rangeable.fromJson(json, "count", JSONObject::getInt);

			if (json.has("durability"))
				durability = Rangeable.fromJson(json, "durability", JSONObject::getInt);

			return new ItemConditions(items, count, durability);
		}

		@SuppressWarnings("BooleanMethodIsAlwaysInverted")
		boolean matches(Item item) {
			if (!Rangeable.isAbsent(count))
				if (!count.inRange(item instanceof StackableItem ? ((StackableItem) item).count : 1))
					return false;
			if (!Rangeable.isAbsent(durability) && item instanceof ToolItem)
				if (!durability.inRange(((ToolItem) item).dur))
					return false;
			return items.isEmpty() || items.stream().anyMatch(s -> s.equalsIgnoreCase(item.getName()));
		}
		
		
		List<String> getItems() {
			return new ArrayList<>(items);
		}
}

