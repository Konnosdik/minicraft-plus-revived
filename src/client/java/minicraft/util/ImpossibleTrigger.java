package minicraft.util;

import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

public class ImpossibleTrigger extends AdvancementTrigger{
		public static final ImpossibleTrigger INSTANCE = new ImpossibleTrigger();

		protected ImpossibleTrigger() {
			super(new ImpossibleTriggerConditionHandler());
		}

		@Override
		public void register(ElementCriterion criterion) {
		} // No action.

		@Override
		protected void trigger0(AdvancementTriggerConditionHandler.AdvancementTriggerConditions conditions) {
		} // No action.

		public static class ImpossibleTriggerConditionHandler extends AdvancementTriggerConditionHandler {

			@Override
			public @NotNull AdvancementTrigger.AdvancementTriggerConditionHandler.AdvancementCriterionConditions createCriterionConditions(JSONObject json) {
				return new AdvancementCriterionConditions() {
				}; // Empty.
			}
		}
}
