package slimeknights.tconstruct.library.tools.definition.module.mining;

import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.definition.module.ToolHooks;
import slimeknights.tconstruct.library.tools.definition.module.ToolModule;
import slimeknights.tconstruct.library.tools.stack.ToolStackView;
import slimeknights.tconstruct.library.tools.tier.HarvestTiers;

import java.util.List;

/**
 * Module that forces the mining tier to the passed value.
 */
public record FixedTierModule(HarvestTiers tiers) implements HarvestTierToolHook, ToolModule {
  public static final RecordLoadable<FixedTierModule> LOADER = RecordLoadable.create(HarvestTiers.LOADABLE.requiredField("tier", FixedTierModule::tiers), FixedTierModule::new);
  private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<FixedTierModule>defaultHooks(ToolHooks.HARVEST_TIER);

  @Override
  public RecordLoadable<FixedTierModule> getLoader() {
    return LOADER;
  }

  @Override
  public List<ModuleHook<?>> getDefaultHooks() {
    return DEFAULT_HOOKS;
  }

  @Override
  public HarvestTiers modifyTier(ToolStackView tool, HarvestTiers tiers) {
    // ignore the stat in favor of the fixed tier
    // done since there really isn't a good way to say "at most this" anymore
    return this.tiers;
  }
}
