package slimeknights.tconstruct.plugin;

import net.minecraft.resources.ResourceLocation;

/** IDs of resources from other mods we wish to reference, mostly in datagen. Used when an ID is used in multiple places. */
public interface ModIds {
  /** Mod ID for The One Probe, for the probe modifier. */
  String THE_ONE_PROBE = "theoneprobe";
  /** Mod ID for Twilight Forest, for material and tool compatability. */
  String TWILIGHT_FOREST = "twilightforest";
  /** Mod ID for Ceramics, for melting and casting compatability. */
  String CERAMICS = "ceramics";
  /** Mod ID for Tool's Complement, for tool melting. */
  String TOOLS_COMPLEMENT = "ceramics";
  /** Mod ID for Create, used for some casting recipes */
  String CREATE = "create";
  /** ID for the light data component from the headlight mod. */
  ResourceLocation HEADLIGHT_COMPONENT = ResourceLocation.fromNamespaceAndPath("headlight", "level");
}
