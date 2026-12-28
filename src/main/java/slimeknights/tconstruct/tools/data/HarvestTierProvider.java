package slimeknights.tconstruct.tools.data;

import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Tiers;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.tconstruct.library.data.tinkering.AbstractHarvestTierProvider;

/** Registers all vanilla mining tiers */
@Internal
public class HarvestTierProvider extends AbstractHarvestTierProvider {
  public HarvestTierProvider(PackOutput packOutput) {
    super(packOutput);
  }

  @Override
  protected void addTiers() {
    add(TierIds.WOOD,      Tiers.WOOD);
    add(TierIds.GOLD,      Tiers.GOLD);
    add(TierIds.STONE,     Tiers.STONE);
    add(TierIds.IRON,      Tiers.IRON);
    add(TierIds.DIAMOND,   Tiers.DIAMOND);
    add(TierIds.NETHERITE, Tiers.NETHERITE);
  }

  @Override
  public String getName() {
    return "Tinkers' Construct Harvest Tier Provider";
  }
}
