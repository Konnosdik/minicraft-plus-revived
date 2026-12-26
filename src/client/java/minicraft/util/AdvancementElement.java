package minicraft.util;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

import minicraft.core.World;
import minicraft.entity.furniture.Chest;
import minicraft.item.Item;
import minicraft.item.Recipe;
import minicraft.screen.CraftingDisplay;

/**
 * World-wide.
 */
public class AdvancementElement {

	public final String key;
	public final String description;

	protected final HashMap<String, ElementCriterion> criteria = new HashMap<>();
	protected final @Nullable ElementRewards rewards;
	protected final HashSet<HashSet<String>> requirements = new HashSet<>();
	protected final HashMap<String, ElementCriterion> unlockingCriteria = new HashMap<>();
	protected final HashSet<HashSet<String>> unlockingRequirements = new HashSet<>();
	protected boolean completed = false;
	protected boolean unlocked = false;

	
	
	public AdvancementElement(String key, String description, Map<String, ElementCriterion> criteria,
	                          @Nullable ElementRewards rewards, @NotNull Set<HashSet<String>> requirements,
	                          @NotNull Map<String, ElementCriterion> unlockingCriteria,
	                          @NotNull Set<HashSet<String>> unlockingRequirements) {
		this.key = key;
		this.description = description;
		this.criteria.putAll(criteria);
		this.criteria.forEach((k, criterion) -> criterion.element = this);
		this.rewards = rewards;
		this.requirements.addAll(requirements);
		this.unlockingCriteria.putAll(unlockingCriteria);
		this.unlockingCriteria.forEach((k, criterion) -> criterion.element = this);
		this.unlockingRequirements.addAll(unlockingRequirements);
	}
	
	
	public static class ElementRewards {
		private final ArrayList<Item> items;
		private final ArrayList<Recipe> recipes;

		public ElementRewards(ArrayList<Item> items, ArrayList<Recipe> recipes) {
			this.items = items;
			this.recipes = recipes;
		}

		public ArrayList<Item> getItems() {
			return new ArrayList<>(items);
		}

		public ArrayList<Recipe> getRecipe() {
			return new ArrayList<>(recipes);
		}
	}	

	@SuppressWarnings("unused")
	
	public @Nullable ElementRewards getRewards() {
		return rewards;
	}
	
	

	public void markAsCompleted(boolean inLoad) {
		if (!completed) {
			completed = true;
			if (!inLoad)
				update();
		}
	}

	protected boolean checkIsUnlocked() {
		if (unlocked) return true;
		return isUnlockable();
	}

	protected void registerUnlockingCriteria() {
		unlockingCriteria.values().forEach(criterion -> {
			if (criterion.completionTime == null)
				criterion.registerCriterion();
		});
	}

	protected void registerCriteria() {
		criteria.values().forEach(criterion -> {
			if (criterion.completionTime == null)
				criterion.registerCriterion();
		});
	}

	/**
	 * Warning: This method should be used carefully as this could impact
	 * the gaming experience deeply on the progress.
	 */
	public void deregisterCriteria() {
		criteria.values().forEach(criterion -> {
			criterion.trigger.registeredCriteria.remove(criterion);
		});
	}

	public boolean isCompleted() {
		return completed;
	}

	public boolean isUnlocked() {
		return unlocked;
	}

	/**
	 * Is unlocked but not completed.
	 */
	public boolean isDisplayableAtStatus() {
		return unlocked && !completed;
	}

	public int getNumCriteriaCompleted() {
		return (int) criteria.values().stream().filter(ElementCriterion::isCompleted).count();
	}

	public int getTotalNumCriteria() {
		return criteria.size();
	}

	public boolean shouldAllCriteriaBeCompleted() {
		return requirements.isEmpty();
	}

	protected boolean isUnlockable() {
		if (unlocked) return true;
		return unlockingRequirements.isEmpty() && unlockingCriteria.values().stream().allMatch(criterion -> criterion.completionTime != null) ||
			!unlockingRequirements.isEmpty() && unlockingRequirements.stream().allMatch(sublist -> sublist.stream().anyMatch(k -> {
				ElementCriterion criterion = criteria.get(k);
				return criterion != null && criterion.completionTime != null;
			}));
	}

	protected boolean checkIsCompleted() {
		return requirements.isEmpty() && criteria.values().stream().allMatch(criterion -> criterion.completionTime != null) ||
			!requirements.isEmpty() && requirements.stream().allMatch(sublist -> sublist.stream().anyMatch(k -> {
				ElementCriterion criterion = criteria.get(k);
				return criterion != null && criterion.completionTime != null;
			}));
	}

	/**
	 * Updating and refreshing by the data in this element.
	 */
	public void update() {
		registerUnlockingCriteria();

		if (!unlocked) {
			unlocked = checkIsUnlocked();
		}

		if (unlocked) registerCriteria();
		if (!completed && unlocked) {
			if (checkIsCompleted()) {
				markAsCompleted(true); // To not call #update() again.
				sendRewards();
			}
		}
	}

	protected void sendRewards() {
		if (rewards != null) {
			ArrayList<Item> items = rewards.getItems();
			if (items.size() > 0) {
				Chest chest = new Chest("Rewards");
				chest.x = World.player.x;
				chest.y = World.player.y;
				for (Item item : items) chest.getInventory().add(item);
				World.levels[World.currentLevel].add(chest);
			}

			ArrayList<Recipe> recipes = rewards.getRecipe();
			if (recipes.size() > 0) {
				recipes.forEach(CraftingDisplay::unlockRecipe);
			}
		}
	}

	public void reset() {
		reset(true);
	}

	protected void reset(boolean update) {
		completed = false;
		unlocked = false;
		criteria.values().forEach(ElementCriterion::reset);
		if (update) update();
	}

	/**
	 * Loading from a JSONObject of an element.
	 */
	public void load(JSONObject json) {
		reset(false);
		completed = json.optBoolean("done");
		unlocked = json.optBoolean("unlocked");
		JSONObject criteriaJson = json.optJSONObject("criteria");
		if (criteriaJson != null) {
			for (String k : criteriaJson.keySet()) {
				ElementCriterion criterion = criteria.get(k);
				if (criterion != null) {
					criterion.markAsCompleted(true, LocalDateTime.parse(criteriaJson.getString(k)));
				}
			}
		}

		JSONObject unlockingCriteriaJson = json.optJSONObject("unlockingCriteria");
		if (unlockingCriteriaJson != null) {
			for (String k : unlockingCriteriaJson.keySet()) {
				ElementCriterion criterion = unlockingCriteria.get(k);
				if (criterion != null) {
					criterion.markAsCompleted(true, LocalDateTime.parse(unlockingCriteriaJson.getString(k)));
				}
			}
		}

		update();
	}

	/**
	 * Saving and writing data to the root JSONObject
	 */
	public void save(JSONObject json) {
		JSONObject elementJson = new JSONObject();
		JSONObject criteriaJson = new JSONObject();
		criteria.forEach((k, criterion) -> {
			if (criterion.completionTime != null)
				criteriaJson.put(k, criterion.completionTime.toString());
		});
		if (!criteriaJson.isEmpty()) {
			elementJson.put("criteria", criteriaJson);
			elementJson.put("done", completed);
		}

		JSONObject unlockingCriteriaJson = new JSONObject();
		unlockingCriteria.forEach((k, criterion) -> {
			if (criterion.completionTime != null)
				unlockingCriteriaJson.put(k, criterion.completionTime.toString());
		});
		if (!unlockingCriteriaJson.isEmpty()) {
			elementJson.put("unlockingCriteria", unlockingCriteriaJson);
			elementJson.put("unlocked", unlocked);
		}

		if (!elementJson.isEmpty())
			json.put(key, elementJson);
	}

	
}
