package slimeknights.tconstruct.plugin;

import net.minecraft.resources.ResourceLocation;

/** IDs of resources from other mods we wish to reference, mostly in datagen. Used when an ID is used in multiple places. */
public interface ModIds {
  /** Mod ID for The One Probe, for the probe modifier. */
  String THE_ONE_PROBE = "theoneprobe";
  /** ID for the light data component from the headlight mod. */
  ResourceLocation HEADLIGHT_COMPONENT = ResourceLocation.fromNamespaceAndPath("headlight", "level");
}
