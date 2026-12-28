package slimeknights.tconstruct.library.json.predicate;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.data.predicate.block.BlockPredicate;
import slimeknights.tconstruct.library.tools.tier.HarvestTier;

/** Block predicate matching anything mineable by the given tier */
public record HarvestTierPredicate(HarvestTier tier) implements BlockPredicate {
  public static final RecordLoadable<HarvestTierPredicate> LOADER = RecordLoadable.create(HarvestTier.LOADABLE.requiredField("tier", HarvestTierPredicate::tier), HarvestTierPredicate::new);

  public HarvestTierPredicate(ResourceLocation id) {
    this(HarvestTier.create(id));
  }

  @Override
  public boolean matches(BlockState state) {
    return tier.isCorrect(state);
  }

  @Override
  public RecordLoadable<HarvestTierPredicate> getLoader() {
    return LOADER;
  }
}
