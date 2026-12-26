package minicraft.util;

import java.util.HashSet;
import java.util.Set;

import org.jetbrains.annotations.Nullable;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import minicraft.level.tile.Tile;
public class LocationConditions {

		private final HashSet<String> tiles = new HashSet<>();
		private final @Nullable Integer level;
		private final @Nullable Integer data;
		private final @Nullable Rangeable<Double> x;
		private final @Nullable Rangeable<Double> y;

		private LocationConditions(Set<String> tiles, @Nullable Integer level, @Nullable Integer data,
		                           @Nullable Rangeable<Double> x, @Nullable Rangeable<Double> y) {
			this.tiles.addAll(tiles);
			this.level = level;
			this.data = data;
			this.x = x;
			this.y = y;
		}

		static LocationConditions getFromJson(JSONObject json) {
			if (json == null) return null;
			HashSet<String> tiles = new HashSet<>();
			Integer level = null;
			Integer data = null;
			Rangeable<Double> x = null;
			Rangeable<Double> y = null;
			JSONObject tileJson = json.optJSONObject("tile");
			if (tileJson != null) {
				JSONArray tilesJson = tileJson.optJSONArray("tiles");
				if (tilesJson != null) for (int j = 0; j < tilesJson.length(); j++) {
					tiles.add(tilesJson.getString(j));
				}

				try {
					data = tileJson.getInt("data");
				} catch (JSONException ignored) {
				}
			}

			try {
				level = json.getInt("level");
			} catch (JSONException ignored) {
			}

			JSONObject positionJson = json.optJSONObject("position");
			if (json.has("x")) try {
				double val = positionJson.getDouble("x");
				x = new Rangeable<>(val, val);
			} catch (JSONException e) { // Not an integer.
				JSONObject val = positionJson.getJSONObject("x");
				x = new Rangeable<>(val.has("min") ? val.getDouble("min") : null,
					val.has("max") ? val.getDouble("max") : null);
			}

			if (json.has("y")) try {
				double val = positionJson.getDouble("y");
				y = new Rangeable<>(val, val);
			} catch (JSONException e) { // Not an integer.
				JSONObject val = positionJson.getJSONObject("y");
				y = new Rangeable<>(val.has("min") ? val.getDouble("min") : null,
					val.has("max") ? val.getDouble("max") : null);
			}

			return new LocationConditions(tiles, level, data, x, y);
		}

		@SuppressWarnings("BooleanMethodIsAlwaysInverted")
		boolean matches(Tile tile, int data, int x, int y, int level) {
			if (this.level != null && !this.level.equals(level))
				return false;
			if (this.data != null && !this.data.equals(data))
				return false;
			if (!Rangeable.isAbsent(this.x))
				if (!this.x.inRange((double) x))
					return false;
			if (!Rangeable.isAbsent(this.y))
				if (!this.y.inRange((double) y))
					return false;
			return tiles.isEmpty() || tiles.stream().anyMatch(s -> s.equalsIgnoreCase(tile.name));
		}
	
}
