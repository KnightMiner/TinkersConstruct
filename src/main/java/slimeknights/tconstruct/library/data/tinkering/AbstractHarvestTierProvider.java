package slimeknights.tconstruct.library.data.tinkering;

import com.google.gson.JsonObject;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Tier;
import net.minecraft.world.level.block.Block;
import slimeknights.mantle.data.GenericDataProvider;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.tier.HarvestTier;
import slimeknights.tconstruct.library.tools.tier.HarvestTierManager;

import java.util.concurrent.CompletableFuture;

/** Data generator for adding invalid tags to {@link HarvestTierManager} */
public abstract class AbstractHarvestTierProvider extends GenericDataProvider {
  /** Compiled JSON to save, no need to do anything fancier, it already does merging for us */
  private final JsonObject tierMap = new JsonObject();

  public AbstractHarvestTierProvider(PackOutput packOutput) {
    super(packOutput, PackOutput.Target.DATA_PACK, "tinkering");
  }

  /** Add any mappings */
  protected abstract void addTiers();

  @Override
  public CompletableFuture<?> run(CachedOutput pCache) {
    tierMap.entrySet().clear();
    addTiers();
    return saveJson(pCache, TConstruct.getResource("harvest_tiers"), tierMap);
  }

  /** Adds the given incorrect block for drops tag at the given tier ID. */
  protected void add(ResourceLocation id, TagKey<Block> incorrectBlockForDrops) {
    if (id.equals(HarvestTier.EMPTY.id())) {
      throw new IllegalArgumentException("Cannot modify the empty harvest tier");
    }
    String key = id.toString();
    if (tierMap.has(key)) {
      throw new IllegalArgumentException("Duplicate harvest tier " + key);
    }
    tierMap.addProperty(key, incorrectBlockForDrops.location().toString());
  }

  /** Adds the given incorrect block for drops tag from the passed tier at the given tier ID. */
  protected void add(ResourceLocation id, Tier tier) {
    add(id, tier.getIncorrectBlocksForDrops());
  }
}
