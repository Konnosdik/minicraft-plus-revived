package minicraft.util;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;

import org.json.JSONArray;
import org.json.JSONObject;

import minicraft.item.Item;
import minicraft.item.Items;
import minicraft.item.Recipe;
import minicraft.saveload.Load;
import minicraft.util.AdvancementElement.ElementRewards;

public class AdvancementLoader {
	
	private static final HashSet<AdvancementElement> recipeUnlockingElements;

	static {
		try {
			recipeUnlockingElements = loadAdvancementFile("/resources/recipes.json", false);
		} catch (IOException e) {
			throw new RuntimeException(e);
		}
	}

	public static HashSet<AdvancementElement> loadAdvancementFile(String filename, boolean displayable) throws IOException {
		HashSet<AdvancementElement> elements = new HashSet<>();
		JSONObject json = new JSONObject(String.join("", Load.loadFile(filename)));
		for (String key : json.keySet()) {
			loadAdvancementElement(elements, key, json.getJSONObject(key), displayable);
		}

		return elements;
	}

	public static void loadAdvancementElement(Collection<AdvancementElement> elements, String criterionName, JSONObject json, boolean displayable) {
		HashMap<String, ElementCriterion> criteria = new HashMap<>();
		JSONObject criteriaJson = json.getJSONObject("criteria");
		if (criteriaJson.isEmpty()) throw new IndexOutOfBoundsException("criteria is empty.");
		for (String key : criteriaJson.keySet()) {
			JSONObject criterion = criteriaJson.getJSONObject(key);
			criteria.put(key, new ElementCriterion(criterion.getString("trigger"), criterion.getJSONObject("conditions")));
		}

		HashSet<HashSet<String>> requirements = new HashSet<>();
		JSONArray requirementsJson = json.optJSONArray("requirements");
		if (requirementsJson != null) {
			for (int i = 0; i < requirementsJson.length(); i++) {
				HashSet<String> req = new HashSet<>();
				JSONArray reqJson = requirementsJson.getJSONArray(i);
				for (int j = 0; j < reqJson.length(); j++) {
					req.add(reqJson.getString(j));
				}
				requirements.add(req);
			}
		}

		HashMap<String, ElementCriterion> unlockingCriteria = new HashMap<>();
		JSONObject unlockingCriteriaJson = json.optJSONObject("unlocking_criteria");
		if (unlockingCriteriaJson != null) {
			for (String key : unlockingCriteriaJson.keySet()) {
				JSONObject criterion = unlockingCriteriaJson.getJSONObject(key);
				unlockingCriteria.put(key, new ElementCriterion(criterion.getString("trigger"), criterion.getJSONObject("conditions")));
			}
		}

		HashSet<HashSet<String>> unlockingRequirements = new HashSet<>();
		JSONArray unlockingRequirementsJson = json.optJSONArray("unlocking_requirements");
		if (unlockingRequirementsJson != null) {
			for (int i = 0; i < unlockingRequirementsJson.length(); i++) {
				HashSet<String> req = new HashSet<>();
				JSONArray reqJson = unlockingRequirementsJson.getJSONArray(i);
				for (int j = 0; j < reqJson.length(); j++) {
					req.add(reqJson.getString(j));
				}
				unlockingRequirements.add(req);
			}
		}

		ElementRewards rewards = loadRewards(json.optJSONObject("rewards"));
		elements.add(new AdvancementElement(criterionName,
			displayable ? json.getString("description") : null, criteria,
			rewards, requirements, unlockingCriteria, unlockingRequirements));
	}

	public static ElementRewards loadRewards(JSONObject json) {
		ArrayList<Item> items = new ArrayList<>();
		ArrayList<Recipe> recipes = new ArrayList<>();
		if (json != null) {
			JSONArray itemsJson = json.optJSONArray("items");
			if (itemsJson != null) {
				for (int i = 0; i < itemsJson.length(); i++) {
					items.add(Items.get(itemsJson.getString(i)));
				}
			}

			JSONObject recipesJson = json.optJSONObject("recipes");
			if (recipesJson != null) {
				for (String product : recipesJson.keySet()) {
					JSONArray costsJson = recipesJson.getJSONArray(product);
					String[] costs = new String[costsJson.length()];
					for (int j = 0; j < costsJson.length(); j++) {
						costs[j] = costsJson.getString(j);
					}

					recipes.add(new Recipe(product, costs));
				}
			}
		}

		return new ElementRewards(items, recipes);
	}

	public static void resetRecipeUnlockingElements() {
		recipeUnlockingElements.forEach(AdvancementElement::reset);
	}

	public static void loadRecipeUnlockingElements(JSONObject json) {
		resetRecipeUnlockingElements();
		for (String k : json.keySet()) {
			recipeUnlockingElements.stream().filter(e -> e.key.equals(k))
				.findFirst().ifPresent(element -> element.load(json.getJSONObject(k)));
		}
	}

	/**
	 * Saving and writing all data into the given JSONObject.
	 */
	public static void saveRecipeUnlockingElements(JSONObject json) {
		recipeUnlockingElements.forEach(element -> element.save(json));
	}

}
