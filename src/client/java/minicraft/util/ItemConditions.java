package minicraft.util;

import java.util.HashSet;
import java.util.Set;

import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import minicraft.item.Item;
import minicraft.item.StackableItem;
import minicraft.item.ToolItem;


public class ItemConditions {
	
		final HashSet<String> items = new HashSet<>();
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

			if (json.has("count")) try {
				int val = json.getInt("count");
				count = new Rangeable<>(val, val);
			} catch (JSONException e) { // Not an integer.
				JSONObject val = json.getJSONObject("count");
				count = new Rangeable<>(val.has("min") ? val.getInt("min") : null,
					val.has("max") ? val.getInt("max") : null);
			}

			if (json.has("durability")) try {
				int val = json.getInt("durability");
				durability = new Rangeable<>(val, val);
			} catch (JSONException e) { // Not an integer.
				JSONObject val = json.getJSONObject("durability");
				durability = new Rangeable<>(val.has("min") ? val.getInt("min") : null,
					val.has("max") ? val.getInt("max") : null);
			}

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
}

