package minicraft.util;

import org.jetbrains.annotations.Nullable;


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
}

