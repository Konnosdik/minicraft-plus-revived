package minicraft.util;

import java.util.function.BiFunction;

import org.jetbrains.annotations.Nullable;
import org.json.JSONException;
import org.json.JSONObject;


public class Rangeable<T extends Number & Comparable<T>> {
		public final @Nullable T min;
		public final @Nullable T max;

		public Rangeable(@Nullable T min, @Nullable T max) {
			this.min = min;
			this.max = max;
		}

		@SuppressWarnings("BooleanMethodIsAlwaysInverted")
		public static boolean isAbsent(@Nullable Rangeable<?> rangeable) {
			if (rangeable == null) return true;
			return rangeable.min == null && rangeable.max == null;
		}

		@SuppressWarnings("BooleanMethodIsAlwaysInverted")
		boolean inRange(T value) {
			if (min == null && max == null) return true; // The range is not ranged.
			if (min == null) return max.compareTo(value) >= 0;
			if (max == null) return min.compareTo(value) <= 0;
			return max.compareTo(value) >= 0 && min.compareTo(value) <= 0;
		}

		@Override
		public String toString() {
			return isAbsent(this) ? "<unspecified range>" :
				min == null ? "max: " + max :
					max == null ? "min: " + min :
						String.format("min: %s;max: %s", min, max);
		}
		
		
		static <N extends Number & Comparable<N>> Rangeable<N> fromJson(JSONObject json, String key, BiFunction<JSONObject, String, N> getter) {
			try {
				N val = getter.apply(json, key);
				return new Rangeable<>(val, val);
			} catch (JSONException e) { // Not a single number.
				
				JSONObject range = json.getJSONObject(key);
				return new Rangeable<>(range.has("min") ? getter.apply(range, "min") : null,
				range.has("max") ? getter.apply(range, "max") : null);
			}
		}
		
}

