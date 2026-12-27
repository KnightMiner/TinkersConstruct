package slimeknights.tconstruct.library;

import net.minecraft.world.item.ItemDisplayContext;

import java.util.Locale;

/** Holds instances of custom {@link ItemDisplayContext} from enum extensions. */
public interface TinkerItemDisplays {
  /** Used by the melter and smeltery for display of items its melting */
  ItemDisplayContext MELTER = get("melter");
  /** Used by the part builder, crafting station, tinkers station, and tinker anvil */
  ItemDisplayContext TABLE = get("table");
  /** Used by the casting table for item rendering */
  ItemDisplayContext CASTING_TABLE = get("casting_table");
  /** Used by the casting basin for item rendering */
  ItemDisplayContext CASTING_BASIN = get("casting_basin");
  /** Used by the fluid cannon for display of the item in front */
  ItemDisplayContext FLUID_CANNON = get("fluid_cannon");
  /** Used by throwing to allow adjusting the tool position */
  ItemDisplayContext THROWN = get("thrown");

  /** Gets a transform type from the registered enum extensions */
  private static ItemDisplayContext get(String name) {
    return ItemDisplayContext.valueOf("TCONSTRUCT_" + name.toUpperCase(Locale.ROOT));
  }
}
