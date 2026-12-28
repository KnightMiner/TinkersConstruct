package slimeknights.tconstruct.library.tools.tier;

import com.mojang.serialization.Codec;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import slimeknights.mantle.util.RegistryHelper;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.resource.ResourceId;
import slimeknights.tconstruct.library.tools.stat.IToolStat;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.utils.Util;

/** Tool stat for storing mining tiers */
@SuppressWarnings("ClassCanBeRecord")
@Getter @RequiredArgsConstructor
public class HarvestTierStat implements IToolStat<HarvestTiers> {
  /** Name of this tool stat */
  private final ResourceId<IToolStat<?>> id;

  @Override
  public Codec<HarvestTiers> codec() {
    return HarvestTiers.CODEC;
  }

  @Override
  public StreamCodec<? super FriendlyByteBuf, HarvestTiers> streamCodec() {
    return HarvestTiers.STREAM_CODEC;
  }

  @Override
  public boolean supports(Item item) {
    return RegistryHelper.contains(TinkerTags.Items.HARVEST, item);
  }

  @Override
  public HarvestTiers getDefaultValue() {
    return HarvestTiers.EMPTY;
  }

  @Override
  public Object makeBuilder() {
    return HarvestTiers.builder();
  }

  @Override
  public HarvestTiers build(ModifierStatsBuilder parent, Object builder) {
    return ((HarvestTiers.Builder) builder).build();
  }

  /**
   * Adds the given tiers to the builder, simplifying to remove redundant tiers.
   * @param builder  Builder instance
   * @param value    Tiers to add
   */
  @Override
  public void update(ModifierStatsBuilder builder, HarvestTiers value) {
    builder.<HarvestTiers.Builder>updateStat(this, b -> b.addAll(value));
  }


  /**
   * Adds the given tier to the builder, simplifying to remove redundant tiers.
   * @param builder  Builder instance
   * @param value    Tier to add
   */
  public void add(ModifierStatsBuilder builder, HarvestTier value) {
    builder.<HarvestTiers.Builder>updateStat(this, b -> b.add(value));
  }

  private Component formatValue(Component name) {
    return Component.translatable(Util.makeTranslationKey("tool_stat", getId().id())).append(name);
  }

  @Override
  public Component formatValue(HarvestTiers tiers) {
    return formatValue(tiers.getDisplayName());
  }

  /** Formats the value using this tool stat */
  public Component formatValue(HarvestTier tier) {
    return formatValue(tier.getDisplayName());
  }

  @Override
  public String toString() {
    return "ToolTierStat{" + id + '}';
  }
}
