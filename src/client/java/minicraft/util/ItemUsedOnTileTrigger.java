package minicraft.util;

import java.util.HashSet;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONException;
import org.json.JSONObject;

import minicraft.item.Item;
import minicraft.level.tile.Tile;


public class ItemUsedOnTileTrigger extends AdvancementTrigger{
	
		public static final ItemUsedOnTileTrigger INSTANCE = new ItemUsedOnTileTrigger();

		protected ItemUsedOnTileTrigger() {
			super(new ItemUsedOnTileTriggerConditionHandler());
		}

		@Override
		protected void trigger0(AdvancementTriggerConditionHandler.AdvancementTriggerConditions conditions) {
			if (conditions instanceof ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileTriggerConditions) {
				Item item = ((ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileTriggerConditions) conditions).item;
				Tile tile = ((ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileTriggerConditions) conditions).tile;
				int data = ((ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileTriggerConditions) conditions).data;
				int x = ((ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileTriggerConditions) conditions).x;
				int y = ((ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileTriggerConditions) conditions).y;
				int level = ((ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileTriggerConditions) conditions).level;
				for (ElementCriterion criterion : new HashSet<>(registeredCriteria)) {
					if (criterion.conditions instanceof ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileCriterionConditions) {
						ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileCriterionConditions criterionConditions =
							(ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileCriterionConditions) criterion.conditions;
						if (criterionConditions.location != null && !criterionConditions.location.matches(tile, data, x, y, level))
							continue;
						if (criterionConditions.item != null && !criterionConditions.item.matches(item))
							continue;
						criterion.markAsCompleted(false, null); // All conditions passed.
					}
				}
			}
		}

		public static class ItemUsedOnTileTriggerConditionHandler extends AdvancementTriggerConditionHandler {
			@Override
			public @NotNull AdvancementCriterionConditions createCriterionConditions(JSONObject json) throws JSONException {
				LocationConditions location =
				LocationConditions.getFromJson(json.optJSONObject("location"));
				ItemConditions item =
				ItemConditions.getFromJson(json.optJSONObject("item"));
				return new ItemUsedOnTileTriggerConditionHandler.ItemUsedOnTileCriterionConditions(location, item);
			}

			public static class ItemUsedOnTileTriggerConditions extends AdvancementTriggerConditions {
				private final Item item;
				private final Tile tile;
				private final int data;
				private final int x;
				private final int y;
				private final int level;

				public ItemUsedOnTileTriggerConditions(Item item, Tile tile, int data, int x, int y, int level) {
					this.item = item;
					this.tile = tile;
					this.data = data;
					this.x = x;
					this.y = y;
					this.level = level;
				}
			}

			public static class ItemUsedOnTileCriterionConditions extends AdvancementCriterionConditions {
				private final @Nullable LocationConditions location;
				private final @Nullable ItemConditions item;

				private ItemUsedOnTileCriterionConditions(@Nullable LocationConditions location, @Nullable ItemConditions item) {
					this.location = location;
					this.item = item;
				}
			}
		}
}

