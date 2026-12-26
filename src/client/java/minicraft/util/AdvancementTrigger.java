package minicraft.util;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.jetbrains.annotations.NotNull;
import org.json.JSONException;
import org.json.JSONObject;


public abstract class AdvancementTrigger {
	
		// Used for threaded trigger handling.
		static final Set<ElementCriterion> pendingCompletedCriteria = ConcurrentHashMap.newKeySet();

		public static void tick() {
			for (Iterator<ElementCriterion> it = pendingCompletedCriteria.iterator(); it.hasNext(); ) {
				ElementCriterion criterion = it.next();
				criterion.markAsCompleted(false, null);
				it.remove(); // Action done.
			}
		}

		private static final ExecutorService executorService = Executors.newCachedThreadPool();

		protected final AdvancementTriggerConditionHandler conditions;

		protected AdvancementTrigger(AdvancementTriggerConditionHandler conditions) {
			this.conditions = conditions;
		}

		private static final HashMap<String, AdvancementTrigger> triggers = new HashMap<>();

		static {
			triggers.put("impossible", ImpossibleTrigger.INSTANCE);
			triggers.put("inventory_changed", InventoryChangedTrigger.INSTANCE);
			triggers.put("placed_tile", PlacedTileTrigger.INSTANCE);
			//noinspection StaticInitializerReferencesSubClass
			triggers.put("item_used_on_tile", ItemUsedOnTileTrigger.INSTANCE);
		}

		@NotNull
		public static AdvancementTrigger getTrigger(String key) {
			return triggers.getOrDefault(key, ImpossibleTrigger.INSTANCE);
		}

		protected final HashSet<ElementCriterion> registeredCriteria = new HashSet<>();

		public void register(ElementCriterion criterion) {
			registeredCriteria.add(criterion);
		}

		/**
		 * This should be called by another thread if method {@link #singleThreadNeeded()} is not
		 * implemented to return true. If false, this should use {@link #pendingCompletedCriteria}
		 * to mark completed criteria instead of calling it directly as this method should be called
		 * by the global game tick updater to ensure the synchronization.
		 */
		protected abstract void trigger0(AdvancementTriggerConditionHandler.AdvancementTriggerConditions conditions);

		/**
		 * @return {@code true} if this trigger implementation requires single thread as the global game tick updater.
		 */
		protected boolean singleThreadNeeded() {
			return true;
		}

		/**
		 * Triggering and checking passes by another thread.
		 */
		public void trigger(AdvancementTriggerConditionHandler.AdvancementTriggerConditions conditions) {
			if (!singleThreadNeeded()) executorService.submit(() -> trigger0(conditions));
			else trigger0(conditions);
		}

		@SuppressWarnings("unused")
		@NotNull
		public AdvancementTrigger.AdvancementTriggerConditionHandler getConditions() {
			return conditions;
		}

		public abstract static class AdvancementTriggerConditionHandler {
			protected AdvancementTriggerConditionHandler() {
			}

			@NotNull
			public abstract AdvancementCriterionConditions createCriterionConditions(JSONObject json) throws JSONException;

			/**
			 * A condition carrier for the corresponding trigger.
			 */
			public abstract static class AdvancementTriggerConditions {
			}

			public abstract static class AdvancementCriterionConditions {
				protected AdvancementCriterionConditions() {
				}
				
			}
		}

}
