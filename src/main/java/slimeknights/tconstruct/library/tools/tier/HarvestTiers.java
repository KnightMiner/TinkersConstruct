package slimeknights.tconstruct.library.tools.tier;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.data.codec.MantleCodecs;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.array.ArrayLoadable;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.tier.TagComparator.SetRelationship;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.function.Function;

/** Contains a list of harvest tiers for the sake of {@link HarvestTierStat} */
public record HarvestTiers(List<HarvestTier> tiers) {
  /** Translation key for the tool name format string */
  private static final Component SEPARATOR = TConstruct.makeTranslation("tool_stat", "mining_tier.separator");
  /** Empty tier instance that matches nothing. */
  public static final HarvestTiers EMPTY = new HarvestTiers(List.of());

  /** Codec instance for general serializing */
  public static final Loadable<HarvestTiers> LOADABLE;
  /** Codec instance for general serializing */
  public static final Codec<HarvestTiers> CODEC;
  /** Stream codec instance for network */
  public static final StreamCodec<ByteBuf, HarvestTiers> STREAM_CODEC;
  static {
    Function<List<HarvestTier>, HarvestTiers> factory = HarvestTiers::create;
    Function<HarvestTiers,List<HarvestTier>> tiers = HarvestTiers::tiers;
    LOADABLE = HarvestTier.LOADABLE.list(ArrayLoadable.COMPACT_OR_EMPTY).map(factory, tiers);
    CODEC = MantleCodecs.compactList(HarvestTier.CODEC).xmap(factory, tiers);
    STREAM_CODEC = HarvestTier.STREAM_CODEC.apply(ByteBufCodecs.list()).map(factory, tiers);
  }

  /** @apiNote use {@link #single(HarvestTier)} or {@link #builder()} */
  @Internal
  public HarvestTiers {}

  /** Creates a new instance from the given tiers. Precondition is they are validated to not be redundant. */
  public static HarvestTiers create(List<HarvestTier> tiers) {
    return tiers.isEmpty() || tiers.size() == 1 && tiers.getFirst() == HarvestTier.EMPTY ? EMPTY : new HarvestTiers(List.copyOf(tiers));
  }

  /** Creates a new instance from the given tier. */
  public static HarvestTiers single(HarvestTier tier) {
    return new HarvestTiers(List.of(tier));
  }

  /** Creates a new instance from the given tier. */
  public static HarvestTiers single(ResourceLocation id) {
    return single(HarvestTier.create(id));
  }

  /** Checks if any contained tier is correct for breaking the given block. */
  public boolean isCorrect(Block block) {
    for (HarvestTier tier : tiers) {
      if (tier.isCorrect(block)) {
        return true;
      }
    }
    return false;
  }

  /** Checks if any contained tier is correct for breaking the given block state. */
  public boolean isCorrect(BlockState block) {
    return isCorrect(block.getBlock());
  }

  /** Gets the combined display name for all contained harvest tiers */
  public Component getDisplayName() {
    // nothing? display as empty
    if (tiers.isEmpty()) {
      return HarvestTier.EMPTY.getDisplayName();
    }
    // just 1 tier? display its name
    if (tiers.size() == 1) {
      return tiers.getFirst().getDisplayName();
    }
    // join tiers together using /
    MutableComponent builder = Component.literal("");
    Iterator<HarvestTier> iter = tiers.iterator();
    builder.append(iter.next().getDisplayName());
    while (iter.hasNext()) {
      builder.append(SEPARATOR).append(iter.next().getDisplayName());
    }
    return builder;
  }


  /* Builder */

  /** Creates a new builder */
  public static Builder builder() {
    return new Builder();
  }

  /** Builder that automatically combines redundant tiers */
  public static class Builder {
    private final List<HarvestTier> tiers = new ArrayList<>();

    private Builder() {}

    /** Adds the new tier to the list */
    public Builder add(HarvestTier tier) {
      Iterator<HarvestTier> iterator = tiers.iterator();
      while (iterator.hasNext()) {
        HarvestTier next = iterator.next();
        SetRelationship relationship = tier.getRelationship(next);
        // if the new tier is a subset or exactly matches the current, its redundant so skip adding
        // we do first come, first served for equal
        if (relationship == SetRelationship.SUBSET || relationship == SetRelationship.EQUAL) {
          return this;
        }
        // if the new tier entirely contains the previous tier, the previous is redundant so drop it
        if (relationship == SetRelationship.SUPERSET) {
          iterator.remove();
          // while being a superset of an element guarantees we are not a subset or equal to any other element
          // (for A,B in list, if we are a superset of A and a subset of B, then A is a subset of B, so shouldn't be in the list)
          // its possible we are a superset of another element though. That is, tier >= a union b when a and b are disjoint, so may have more to remove
        }
      }
      // if we found nothing that was a subset or equal to us, then add the new tier
      tiers.add(tier);
      return this;
    }

    /** Adds all tiers from the passed harvest tier to this builder */
    public Builder addAll(HarvestTiers tiers) {
      for (HarvestTier tier : tiers.tiers) {
        add(tier);
      }
      return this;
    }

    /** Builds the final tiers list. */
    public HarvestTiers build() {
      return create(tiers);
    }
  }
}
