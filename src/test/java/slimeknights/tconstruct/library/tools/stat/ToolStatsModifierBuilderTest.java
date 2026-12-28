package slimeknights.tconstruct.library.tools.stat;

import org.junit.jupiter.api.Test;
import slimeknights.tconstruct.library.tools.component.StatValues;
import slimeknights.tconstruct.library.tools.tier.HarvestTier;
import slimeknights.tconstruct.library.tools.tier.HarvestTiers;
import slimeknights.tconstruct.test.BaseMcTest;
import slimeknights.tconstruct.tools.data.TierIds;

import static org.assertj.core.api.Assertions.assertThat;

class ToolStatsModifierBuilderTest extends BaseMcTest {
  @Test
  void empty() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    assertThat(builder.build()).isEqualTo(StatValues.EMPTY);
  }


  /* Tier tool stats */

  @Test
  void tierToolStat_defaultStat() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.ATTACK_DAMAGE.add(builder, 1);
    StatValues nbt = builder.build();
    assertThat(nbt.get(ToolStats.HARVEST_TIER)).isEqualTo(ToolStats.HARVEST_TIER.getDefaultValue());
  }

  @Test
  void tierToolStat_set() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.HARVEST_TIER.update(builder, HarvestTiers.single(TierIds.DIAMOND));
    StatValues nbt = builder.build();
    assertThat(nbt.get(ToolStats.HARVEST_TIER)).isEqualTo(HarvestTiers.single(TierIds.DIAMOND));
  }

  @Test
  void tierToolStat_largest() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.HARVEST_TIER.add(builder, HarvestTier.create(TierIds.IRON));
    ToolStats.HARVEST_TIER.add(builder, HarvestTier.create(TierIds.DIAMOND));
    StatValues nbt = builder.build();
    // TODO: without tags, this is just going to use first so this test is way less useful
    assertThat(nbt.get(ToolStats.HARVEST_TIER)).isEqualTo(HarvestTiers.single(TierIds.DIAMOND));

    builder = ModifierStatsBuilder.builder();
    ToolStats.HARVEST_TIER.add(builder, HarvestTier.create(TierIds.NETHERITE));
    ToolStats.HARVEST_TIER.add(builder, HarvestTier.create(TierIds.DIAMOND));
    nbt = builder.build();
    assertThat(nbt.get(ToolStats.HARVEST_TIER)).isEqualTo(HarvestTiers.single(TierIds.NETHERITE));
  }


  /* Float stat value */

  @Test
  void floatToolStat_defaultStat() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.ATTACK_DAMAGE.add(builder, 1);
    StatValues nbt = builder.build();
    assertThat(nbt.get(ToolStats.DURABILITY)).isEqualTo(ToolStats.DURABILITY.getDefaultValue());
  }

  @Test
  void floatToolStat_add() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.DURABILITY.add(builder, 10);
    StatValues nbt = builder.build();
    assertThat(nbt.getInt(ToolStats.DURABILITY)).isEqualTo(11);
  }

  @Test
  void floatToolStat_addMultiple() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.DURABILITY.add(builder, 10);
    ToolStats.DURABILITY.add(builder, 15);
    StatValues nbt = builder.build();
    assertThat(nbt.getInt(ToolStats.DURABILITY)).isEqualTo(26);
  }

  @Test
  void floatToolStat_multiply() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.DURABILITY.multiply(builder, 2f);
    StatValues nbt = builder.build();
    assertThat(nbt.getInt(ToolStats.DURABILITY)).isEqualTo(2);
  }

  @Test
  void floatToolStat_multiplyMultiple() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.DURABILITY.multiply(builder, 2f);
    ToolStats.DURABILITY.multiply(builder, 1.5f);
    StatValues nbt = builder.build();
    assertThat(nbt.getInt(ToolStats.DURABILITY)).isEqualTo(3);
  }

  @Test
  void durability_order() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.DURABILITY.add(builder, 10);
    ToolStats.DURABILITY.multiply(builder, 2f);
    StatValues nbt = builder.build();
    assertThat(nbt.getInt(ToolStats.DURABILITY)).isEqualTo(22);

    builder = ModifierStatsBuilder.builder();
    ToolStats.DURABILITY.multiply(builder, 2f);
    ToolStats.DURABILITY.add(builder, 10);
    nbt = builder.build();
    assertThat(nbt.getInt(ToolStats.DURABILITY)).isEqualTo(22);
  }

  @Test
  void floatToolStat_min() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.DURABILITY.add(builder, Short.MIN_VALUE);
    StatValues nbt = builder.build();
    assertThat(nbt.get(ToolStats.DURABILITY)).isEqualTo(ToolStats.DURABILITY.getMinValue());
  }

  @Test
  void floatToolStat_max() {
    ModifierStatsBuilder builder = ModifierStatsBuilder.builder();
    ToolStats.ATTACK_DAMAGE.add(builder, 4096);
    StatValues nbt = builder.build();
    assertThat(nbt.get(ToolStats.ATTACK_DAMAGE)).isEqualTo(ToolStats.ATTACK_DAMAGE.getMaxValue());
  }
}
