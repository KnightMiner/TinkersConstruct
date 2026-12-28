package slimeknights.tconstruct.library.json.predicate.tool;

import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.tools.stack.ToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.tools.tier.HarvestTier;

/** Checks if the tool's harvest tier stat contains the given harvest tier */
public record ToolHarvestTierPredicate(HarvestTier tier) implements ToolStackPredicate {
  public static final RecordLoadable<ToolHarvestTierPredicate> LOADER = RecordLoadable.create(HarvestTier.LOADABLE.requiredField("tier", ToolHarvestTierPredicate::tier), ToolHarvestTierPredicate::new);

  @Override
  public boolean matches(ToolStackView tool) {
    return tool.getStats().get(ToolStats.HARVEST_TIER).tiers().contains(tier);
  }

  @Override
  public RecordLoadable<ToolHarvestTierPredicate> getLoader() {
    return LOADER;
  }
}
