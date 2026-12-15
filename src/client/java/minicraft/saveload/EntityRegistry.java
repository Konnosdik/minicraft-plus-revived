package minicraft.saveload;

import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import minicraft.entity.Direction;
import minicraft.entity.Entity;
import minicraft.entity.furniture.Bed;
import minicraft.entity.furniture.Chest;
import minicraft.entity.furniture.Crafter;
import minicraft.entity.furniture.DeathChest;
import minicraft.entity.furniture.DungeonChest;
import minicraft.entity.furniture.KnightStatue;
import minicraft.entity.furniture.Lantern;
import minicraft.entity.furniture.Spawner;
import minicraft.entity.furniture.Tnt;
import minicraft.entity.mob.AirWizard;
import minicraft.entity.mob.Cow;
import minicraft.entity.mob.Creeper;
import minicraft.entity.mob.EnemyMob;
import minicraft.entity.mob.Knight;
import minicraft.entity.mob.MobAi;
import minicraft.entity.mob.ObsidianKnight;
import minicraft.entity.mob.Pig;
import minicraft.entity.mob.Sheep;
import minicraft.entity.mob.Skeleton;
import minicraft.entity.mob.Slime;
import minicraft.entity.mob.Snake;
import minicraft.entity.mob.Zombie;
import minicraft.entity.vehicle.Boat;
import minicraft.item.DyeItem;
import minicraft.util.Logging;

/*
  Maps the entity name written in a save file to the code that creates a new instance of it. 
  It replaces the old switch in Load.getEntity.
  The extra list given to every factory holds only the entity specific data of the saved line:
  everything between the x,y coordinates and the trailing level index, in the order written by
  Entity.writeExtra (for mobs: health first, then the level for enemy mobs).
  The factories only create the object filling in its fields is done afterwards (readExtra).
 */
public final class EntityRegistry {
	private static final Map<String, Function<List<String>, Entity>> FACTORIES = new HashMap<>();

	static {
		FACTORIES.put("Player", extra -> null);
		FACTORIES.put("RemotePlayer", extra -> null);

		// Passive mobs
		FACTORIES.put("Cow", extra -> new Cow());
		FACTORIES.put("Sheep", extra -> new Sheep());
		FACTORIES.put("Pig", extra -> new Pig());

		// Enemy mobs
		FACTORIES.put("Zombie", extra -> new Zombie(1));
		FACTORIES.put("Slime", extra -> new Slime(1));
		FACTORIES.put("Creeper", extra -> new Creeper(1));
		FACTORIES.put("Skeleton", extra -> new Skeleton(1));
		FACTORIES.put("Knight", extra -> new Knight(1));
		FACTORIES.put("Snake", extra -> new Snake(1));
		// extra = [health, level]
		FACTORIES.put("AirWizard", extra -> Integer.parseInt(extra.get(1)) > 1 ? null : new AirWizard());
		FACTORIES.put("ObsidianKnight", extra -> new ObsidianKnight(0));

		// Furniture
		FACTORIES.put("Workbench", extra -> new Crafter(Crafter.Type.Workbench));
		FACTORIES.put("Anvil", extra -> new Crafter(Crafter.Type.Anvil));
		FACTORIES.put("Enchanter", extra -> new Crafter(Crafter.Type.Enchanter));
		FACTORIES.put("Loom", extra -> new Crafter(Crafter.Type.Loom));
		FACTORIES.put("Furnace", extra -> new Crafter(Crafter.Type.Furnace));
		FACTORIES.put("Oven", extra -> new Crafter(Crafter.Type.Oven));
		FACTORIES.put("DyeVat", extra -> new Crafter(Crafter.Type.DyeVat));
		FACTORIES.put("Chest", extra -> new Chest());
		FACTORIES.put("DeathChest", extra -> new DeathChest());
		FACTORIES.put("DungeonChest", extra -> new DungeonChest(null));
		FACTORIES.put("Bed", extra -> new Bed()); // Coloured beds are handled in create().
		FACTORIES.put("Tnt", extra -> new Tnt());
		
		// extra = [lantern type ordinal]; saves from old versions have no type, so it is a normal lantern.
		FACTORIES.put("Lantern", extra -> extra.isEmpty()
			? new Lantern(Lantern.Type.NORM)
			: new Lantern(Lantern.Type.values()[Integer.parseInt(extra.get(0))]));
		
		// extra = [boss health]
		FACTORIES.put("KnightStatue", extra -> new KnightStatue(Integer.parseInt(extra.get(0))));
		
		// extra = [mob name, mob level]
		FACTORIES.put("Spawner", extra -> {
			Entity mob = extra.size() >= 2 ? createMob(extra.get(0), Integer.parseInt(extra.get(1))) : null;
			return new Spawner(mob instanceof MobAi ? (MobAi) mob : new Zombie(1));
		});

		// extra = [direction]
		FACTORIES.put("Boat", extra -> new Boat(Direction.getDirection(Integer.parseInt(extra.get(0)))));
	}

	private EntityRegistry() {}

	/*
	  Creates the entity saved under the given name.
	  name: The entity name as written in the save file.
	  extra: The entity-specific data of the saved line (see the class description).
	  return: The new entity, or null if the entity is not loaded from here or is unknown.
	 */
	static Entity create(String name, List<String> extra) {
		if (name.endsWith(" Bed")) { // A bed with its color in the name, e.g. "Red Bed".
			String colorName = name.substring(0, name.length() - 4).toUpperCase().replace(' ', '_');
			try {
				return new Bed(DyeItem.DyeColor.valueOf(colorName));
			} catch (IllegalArgumentException e) {
				Logging.SAVELOAD.error("Invalid bed variant: `{}`, skipping.", name);
				return null;
			}
		}

		Function<List<String>, Entity> factory = FACTORIES.get(name);
		if (factory == null) {
			Logging.SAVELOAD.error("LOAD ERROR: Unknown or outdated entity requested: " + name);
			return null;
		}
		return factory.apply(extra);
	}

	// Creates the mob that a spawner spawns, with the level saved for that spawner.
	private static Entity createMob(String name, int lvl) {
		Entity mob = create(name.substring(name.lastIndexOf('.') + 1), Arrays.asList("0", String.valueOf(lvl)));
		if (mob instanceof EnemyMob) {
			((EnemyMob) mob).lvl = lvl == 0 ? 1 : lvl;
		}
		return mob;
	}
}
