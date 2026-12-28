package slimeknights.tconstruct.tools.data;

import net.minecraft.resources.ResourceLocation;

import static net.minecraft.resources.ResourceLocation.withDefaultNamespace;

/** IDs of common vanilla mining tiers. See {@link net.minecraft.world.item.Tiers} for tags used in datagen. */
public interface TierIds {
  /** Wood tier, can mine anything without a tool set */
  ResourceLocation WOOD = withDefaultNamespace("wood");
  /** Gold tier, same as wood outside modded blocks */
  ResourceLocation GOLD = withDefaultNamespace("gold");
  /** Stone tier, mines basic ores */
  ResourceLocation STONE = withDefaultNamespace("stone");
  /** Iron tier, mines all ores */
  ResourceLocation IRON = withDefaultNamespace("iron");
  /** Diamond tier, mines obsidian */
  ResourceLocation DIAMOND = withDefaultNamespace("diamond");
  /** Netherite tier, same as diamond outside modded blocks */
  ResourceLocation NETHERITE = withDefaultNamespace("netherite");
}
