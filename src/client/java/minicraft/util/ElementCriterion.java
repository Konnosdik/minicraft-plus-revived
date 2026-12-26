package minicraft.util;

import java.time.LocalDateTime;

import org.jetbrains.annotations.Nullable;
import org.json.JSONObject;

public class ElementCriterion {
	
		protected final AdvancementTrigger trigger;
		protected final AdvancementTrigger.AdvancementTriggerConditionHandler.AdvancementCriterionConditions conditions;
		protected AdvancementElement element = null;
		// #completionTime field here is used for statistics and debugging.
		protected @Nullable LocalDateTime completionTime = null; // null if not completed.

		public ElementCriterion(String trigger, JSONObject conditions) {
			this.trigger = AdvancementTrigger.getTrigger(trigger);
			this.conditions = this.trigger.conditions.createCriterionConditions(conditions);
		}

		protected void registerCriterion() {
			if (completionTime == null)
				this.trigger.register(this);
		}

		public boolean isCompleted() {
			return completionTime != null;
		}

		@SuppressWarnings("unused")
		public @Nullable LocalDateTime getCompletionTime() {
			return completionTime;
		}

		/**
		 * Marking the criterion as completed if it has not already been completed.
		 * @param inLoad If this is {@code false}, triggers the status updater.
		 * @param completionTime The completion time. Using the current datetime if this is {@code null}.
		 */
		public void markAsCompleted(boolean inLoad, @Nullable LocalDateTime completionTime) {
			if (this.completionTime == null) {
				trigger.registeredCriteria.remove(this);
				this.completionTime = completionTime == null ? LocalDateTime.now() : completionTime;
				if (!inLoad && element != null)
					element.update();
			}
		}

		public void reset() {
			completionTime = null;
		}
}


