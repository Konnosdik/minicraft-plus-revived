package minicraft.util;

import java.util.HashSet;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONException;
import org.json.JSONObject;

import minicraft.item.Item;
import minicraft.level.tile.Tile;

public class PlacedTileTrigger extends AdvancementTrigger{

		public static final PlacedTileTrigger INSTANCE = new PlacedTileTrigger();

		protected PlacedTileTrigger() {
			super(new PlacedTileTriggerConditionHandler());
		}

		@Override
		protected void trigger0(AdvancementTriggerConditionHandler.AdvancementTriggerConditions conditions) {
			if (conditions instanceof PlacedTileTriggerConditionHandler.PlacedTileTriggerConditions) {
				Item item = ((PlacedTileTriggerConditionHandler.PlacedTileTriggerConditions) conditions).item;
				Tile tile = ((PlacedTileTriggerConditionHandler.PlacedTileTriggerConditions) conditions).tile;
				int data = ((PlacedTileTriggerConditionHandler.PlacedTileTriggerConditions) conditions).data;
				int x = ((PlacedTileTriggerConditionHandler.PlacedTileTriggerConditions) conditions).x;
				int y = ((PlacedTileTriggerConditionHandler.PlacedTileTriggerConditions) conditions).y;
				int level = ((PlacedTileTriggerConditionHandler.PlacedTileTriggerConditions) conditions).level;
				for (ElementCriterion criterion : new HashSet<>(registeredCriteria)) {
					if (criterion.conditions instanceof PlacedTileTriggerConditionHandler.PlacedTileCriterionConditions) {
						PlacedTileTriggerConditionHandler.PlacedTileCriterionConditions criterionConditions =
							(PlacedTileTriggerConditionHandler.PlacedTileCriterionConditions) criterion.conditions;
						if (criterionConditions.tile != null && !criterionConditions.tile.equalsIgnoreCase(tile.name))
							continue;
						if (criterionConditions.item != null && !criterionConditions.item.matches(item))
							continue;
						if (criterionConditions.location != null && !criterionConditions.location.matches(tile, data, x, y, level))
							continue;
						if (criterionConditions.data != null && !criterionConditions.data.equals(data))
							continue;
						criterion.markAsCompleted(false, null); // All conditions passed.
					}
				}
			}
		}

		public static class PlacedTileTriggerConditionHandler extends AdvancementTriggerConditionHandler {
			@Override
			public @NotNull AdvancementCriterionConditions createCriterionConditions(JSONObject json) throws JSONException {
				String tile = json.optString("tile", null);
				ItemConditions item =
				ItemConditions.getFromJson(json.optJSONObject("item"));
				LocationConditions location =
				LocationConditions.getFromJson(json.optJSONObject("location"));
				Integer data = null;
				try {
					data = json.getInt("data");
				} catch (JSONException ignored) {
				}
				return new PlacedTileCriterionConditions(tile, item, location, data);
			}

			public static class PlacedTileTriggerConditions extends AdvancementTriggerConditions {
				private final Item item;
				private final Tile tile;
				private final int data;
				private final int x;
				private final int y;
				private final int level;

				public PlacedTileTriggerConditions(Item item, Tile tile, int data, int x, int y, int level) {
					this.item = item;
					this.tile = tile;
					this.data = data;
					this.x = x;
					this.y = y;
					this.level = level;
				}
			}

			public static class PlacedTileCriterionConditions extends AdvancementCriterionConditions {
				private final @Nullable String tile;
				private final @Nullable ItemConditions item;
				private final @Nullable LocationConditions location;
				private final @Nullable Integer data;

				private PlacedTileCriterionConditions(@Nullable String tile, @Nullable ItemConditions item,
				                                      @Nullable LocationConditions location, @Nullable Integer data) {
					this.tile = tile;
					this.item = item;
					this.location = location;
					this.data = data;
				}
			}
		}
	
}
