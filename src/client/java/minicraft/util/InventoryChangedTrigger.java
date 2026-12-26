package minicraft.util;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import minicraft.item.Inventory;
import minicraft.item.Item;
import minicraft.item.StackableItem;



public class InventoryChangedTrigger extends AdvancementTrigger{

		public static final InventoryChangedTrigger INSTANCE = new InventoryChangedTrigger();

		protected InventoryChangedTrigger() {
			super(new InventoryChangedTriggerConditionHandler());
		}

		@Override
		protected boolean singleThreadNeeded() {
			return false;
		}

		@Override
		protected void trigger0(AdvancementTriggerConditionHandler.AdvancementTriggerConditions conditions) {
			if (conditions instanceof InventoryChangedTriggerConditionHandler.InventoryChangedTriggerConditions) {
				ArrayList<Item> items = ((InventoryChangedTriggerConditionHandler.InventoryChangedTriggerConditions) conditions).items;
				int maxSlots = ((InventoryChangedTriggerConditionHandler.InventoryChangedTriggerConditions) conditions).maxSlots;
				for (ElementCriterion criterion : new HashSet<>(registeredCriteria)) {
					if (criterion.conditions instanceof InventoryChangedTriggerConditionHandler.InventoryChangedCriterionConditions) {
						InventoryChangedTriggerConditionHandler.InventoryChangedCriterionConditions criterionConditions =
							(InventoryChangedTriggerConditionHandler.InventoryChangedCriterionConditions) criterion.conditions;
						if (!Rangeable.isAbsent(criterionConditions.slotsEmpty))
							if (!criterionConditions.slotsEmpty.inRange(maxSlots - items.size()))
								continue;
						if (!Rangeable.isAbsent(criterionConditions.slotsFull))
							if (!criterionConditions.slotsFull.inRange((int) items.stream().filter(i ->
								!(i instanceof StackableItem) || ((StackableItem) i).count >= ((StackableItem) i).maxCount).count()))
								continue;
						if (!Rangeable.isAbsent(criterionConditions.slotsOccupied))
							if (!criterionConditions.slotsOccupied.inRange(items.size()))
								continue;
						if (!criterionConditions.items.isEmpty() && !isConditionalMatched(items, criterionConditions.items)) {
							continue;
						}
						pendingCompletedCriteria.add(criterion); // All conditions passed.
					}
				}
			}
		}

		/**
		 * Modified from {@link #test(List, List)}.
		 */
		private static boolean isConditionalMatched(ArrayList<Item> items,
		                                            HashSet<ItemConditions> itemConditions) {
			Set<HashMap<ItemConditions, String>> combinations = new HashSet<>();
			List<List<String>> combinationsOutput = new ArrayList<>();
			List<ItemConditions> conditionsList = new ArrayList<>();
			List<List<String>> itemStringCombinations = new ArrayList<>();
			itemConditions.forEach(c -> {
				if (!c.items.isEmpty()) {
					conditionsList.add(c);
					itemStringCombinations.add(new ArrayList<>(c.items));
				}
			});
			if (!conditionsList.isEmpty()) getCombinations(combinationsOutput, itemStringCombinations);
			for (List<String> c : combinationsOutput) {
				HashMap<ItemConditions, String> cOut = new HashMap<>();
				for (int i = 0; i < conditionsList.size(); i++) {
					cOut.put(conditionsList.get(i), c.get(i));
				}
				combinations.add(cOut);
			}

			if (combinations.isEmpty()) {
				return allMatch(items, new HashSet<>(itemConditions), new HashMap<>());
			} else {
				for (HashMap<ItemConditions, String> c : combinations) {
					if (allMatch(items, new HashSet<>(itemConditions), c))
						return true;
				}
				return false;
			}
		}

		/**
		 * Used by {@link #allMatch(Collection, Collection, HashMap)} for conditional check for each element.
		 */
		private static boolean isMatched(Item item,ItemConditions itemConditions,
		                                 @Nullable String selectedItem) {
			if (!itemConditions.matches(item))
				return false;
			return selectedItem == null || item.getName().equalsIgnoreCase(selectedItem);
		}

		/**
		 * Modified from {@link #containsAll(List, List)}.
		 */
		private static boolean allMatch(Collection<Item> source, Collection<ItemConditions> target,
		                                HashMap<ItemConditions, String> selectedItems) {
			for (Item e : source) {
				target.removeIf(conditions1 -> isMatched(e, conditions1, selectedItems.get(conditions1)));
				if (target.isEmpty()) {
					return true;
				}
			}

			return target.size() == 0;
		}

		/**
		 * Original archive of array elements matching.
		 */
		@SuppressWarnings("unused") // Keeping for future reference.
		private static <T> boolean test(List<T> list, List<List<T>> matcher) {
			List<List<T>> combinations = new ArrayList<>();
			getCombinations(combinations, matcher);
			for (List<T> matcher1 : combinations) {
				if (containsAll(list, matcher1))
					return true;
			}
			return false;
		}

		/**
		 * Original archive of array elements matching.
		 */
		private static <T> boolean containsAll(List<T> source, List<T> target) {
			for (T e : source) {
				target.remove(e);
				if (target.isEmpty()) {
					return true;
				}
			}

			return target.size() == 0;
		}

		private static <T> void getCombinations(List<List<T>> output, List<List<T>> matcher) {
			List<List<Integer>> indices = new ArrayList<>();
			List<Integer> elementSizes = new ArrayList<>();
			matcher.forEach(m -> elementSizes.add(m.size()));
			helper(indices, elementSizes, null, 0);
			for (List<Integer> ints : indices) {
				List<T> matcher1 = new ArrayList<>();
				for (int i = 0; i < ints.size(); i++) {
					matcher1.add(matcher.get(i).get(ints.get(i)));
				}
				output.add(matcher1);
			}
		}

		private static void helper(List<List<Integer>> output, List<Integer> elementSizes, @Nullable ArrayList<Integer> buffer, int index) {
			for (int i = 0; i < elementSizes.get(index); i++) {
				if (buffer == null) buffer = new ArrayList<>(Arrays.asList(new Integer[elementSizes.size()]));
				buffer.set(index, i);
				if (index < elementSizes.size() - 1) {
					helper(output, elementSizes, buffer, index + 1);
				} else {
					output.add(new ArrayList<>(buffer));
				}
			}
		}

		public static class InventoryChangedTriggerConditionHandler extends AdvancementTriggerConditionHandler {
			@Override
			public @NotNull AdvancementCriterionConditions createCriterionConditions(JSONObject json) throws JSONException {
				HashSet<ItemConditions> items = new HashSet<>();
				Rangeable<Integer> slotsEmpty = null;
				Rangeable<Integer> slotsFull = null;
			    Rangeable<Integer> slotsOccupied = null;
				JSONArray itemsJson = json.optJSONArray("items");
				if (itemsJson != null) {
					for (int i = 0; i < itemsJson.length(); i++) {
						items.add(ItemConditions.getFromJson(itemsJson.getJSONObject(i)));
					}
				}

				JSONObject slotsJson = json.optJSONObject("slots");
				if (slotsJson != null) {
					if (slotsJson.has("empty")) try {
						int val = slotsJson.getInt("empty");
						slotsEmpty = new Rangeable<>(val, val);
					} catch (JSONException e) { // Not an integer.
						JSONObject val = slotsJson.getJSONObject("empty");
						slotsEmpty = new Rangeable<>(val.has("min") ? val.getInt("min") : null,
							val.has("max") ? val.getInt("max") : null);
					}

					if (slotsJson.has("full")) try {
						int val = slotsJson.getInt("full");
						slotsFull = new Rangeable<>(val, val);
					} catch (JSONException e) { // Not an integer.
						JSONObject val = slotsJson.getJSONObject("full");
						slotsFull = new Rangeable<>(val.has("min") ? val.getInt("min") : null,
							val.has("max") ? val.getInt("max") : null);
					}

					if (slotsJson.has("occupied")) try {
						int val = slotsJson.getInt("occupied");
						slotsOccupied = new Rangeable<>(val, val);
					} catch (JSONException e) { // Not an integer.
						JSONObject val = slotsJson.getJSONObject("occupied");
						slotsOccupied = new Rangeable<>(val.has("min") ? val.getInt("min") : null,
							val.has("max") ? val.getInt("max") : null);
					}
				}

				return new InventoryChangedCriterionConditions(items, slotsEmpty, slotsFull, slotsOccupied);
			}

			public static class InventoryChangedTriggerConditions extends AdvancementTriggerConditions {
				private final ArrayList<Item> items = new ArrayList<>();
				private final int maxSlots;

				public InventoryChangedTriggerConditions(Inventory inventory) {
					items.addAll(inventory.getItems());
					maxSlots = inventory.getMaxSlots();
				}
			}

			public static class InventoryChangedCriterionConditions extends AdvancementCriterionConditions {
				private final HashSet<ItemConditions> items = new HashSet<>();
				private final @Nullable Rangeable<Integer> slotsEmpty;
				private final @Nullable Rangeable<Integer> slotsFull;
				private final @Nullable Rangeable<Integer> slotsOccupied;

				private InventoryChangedCriterionConditions(Set<ItemConditions> items, @Nullable Rangeable<Integer> slotsEmpty,
				                                            @Nullable Rangeable<Integer> slotsFull, @Nullable Rangeable<Integer> slotsOccupied) {
					this.items.addAll(items);
					this.slotsEmpty = slotsEmpty;
					this.slotsFull = slotsFull;
					this.slotsOccupied = slotsOccupied;
				}
			}
		}
}


