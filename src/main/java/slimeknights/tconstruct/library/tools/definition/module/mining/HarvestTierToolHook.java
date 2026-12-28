package slimeknights.tconstruct.library.tools.definition.module.mining;

import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.stack.ToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.library.tools.tier.HarvestTiers;

import java.util.Collection;

/** Hook to adjust the harvest tier in a tool */
public interface HarvestTierToolHook {
  /** Updates the tier based on this logic */
  HarvestTiers modifyTier(ToolStackView tool, HarvestTiers tiers);

  /** Gets the tier for the given tool */
  static HarvestTiers getTier(ToolStackView tool) {
    return tool.getHook(ToolHooks.HARVEST_TIER).modifyTier(tool, tool.getStats().get(ToolStats.HARVEST_TIER));
  }

  /** Merger that runs all hooks, composing the result */
  record ComposeMerger(Collection<HarvestTierToolHook> hooks) implements HarvestTierToolHook {
    @Override
    public HarvestTiers modifyTier(ToolStackView tool, HarvestTiers tiers) {
      for (HarvestTierToolHook hook : hooks) {
        tiers = hook.modifyTier(tool, tiers);
      }
      return tiers;
    }
  }
}
