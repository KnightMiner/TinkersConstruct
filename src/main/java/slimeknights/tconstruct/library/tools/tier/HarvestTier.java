package slimeknights.tconstruct.library.tools.tier;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.experimental.Accessors;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import slimeknights.mantle.client.ResourceColorManager;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.primitive.ResourceLocationLoadable;
import slimeknights.mantle.registration.object.IdAwareObject;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.tools.tier.TagComparator.SetRelationship;
import slimeknights.tconstruct.library.utils.Util;

import javax.annotation.Nullable;
import java.util.function.Function;

/** Handles checking harvestability of blocks based on harvest tier tags. */
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
public class HarvestTier implements IdAwareObject {
  /** Loadable instance for JSON serializing */
  public static final Loadable<HarvestTier> LOADABLE;
  /** Codec instance for general serializing */
  public static final Codec<HarvestTier> CODEC;
  /** Loadable instance for JSON serializing */
  public static final StreamCodec<ByteBuf, HarvestTier> STREAM_CODEC;
  static {
    Function<ResourceLocation, HarvestTier> factory = HarvestTier::create;
    Function<HarvestTier,ResourceLocation> id = HarvestTier::id;
    LOADABLE = ResourceLocationLoadable.DEFAULT.map(factory, id);
    CODEC = ResourceLocation.CODEC.xmap(factory, id);
    STREAM_CODEC = ResourceLocation.STREAM_CODEC.map(factory, id);
  }

  /** Empty harvest tier instance that can mine no blocks. */
  public static final HarvestTier EMPTY = new HarvestTier();

  /** Unique ID for this harvest tier */
  @Getter @Accessors(fluent = true)
  private final ResourceLocation id;
  /** Colored display name for this tier. */
  private Component displayName;
  private boolean fetched = false;
  @Nullable
  private TagKey<Block> incorrectForDrops;

  private HarvestTier() {
    this.id = TConstruct.getResource("empty");
    this.fetched = true;
  }

  /** Gets or creates a harvest tier for the given ID. */
  public static HarvestTier create(ResourceLocation id) {
    return HarvestTierManager.getTier(id);
  }

  /** Called on resource reload to clear the cached tag */
  void clearDataCache() {
    fetched = false;
    incorrectForDrops = null;
  }

  /** Gets the incorrect for drops tag */
  @Nullable
  public TagKey<Block> getIncorrectForDrops() {
    if (!fetched) {
      fetched = true;
      incorrectForDrops = HarvestTierManager.INSTANCE.getIncorrectForDrops(id);
    }
    return incorrectForDrops;
  }

  /** Checks if this tier is correct for breaking the given block. */
  @SuppressWarnings("deprecation")  // no idea why
  public boolean isCorrect(Block block) {
    TagKey<Block> incorrectForDrops = getIncorrectForDrops();
    return incorrectForDrops != null && !block.builtInRegistryHolder().is(incorrectForDrops);
  }

  /** Checks if this tier is correct for breaking the given block state. */
  public boolean isCorrect(BlockState block) {
    return isCorrect(block.getBlock());
  }

  /** Gets the relationship between two harvest tiers in the form of {@code this} is {@code relationship} to {@code other}. */
  public SetRelationship getRelationship(HarvestTier other) {
    TagKey<Block> thisIncorrect = this.getIncorrectForDrops();
    TagKey<Block> otherIncorrect = other.getIncorrectForDrops();
    // treat missing as a subset of present
    if (thisIncorrect == null) {
      return otherIncorrect == null ? SetRelationship.EQUAL : SetRelationship.SUBSET;
    }
    if (otherIncorrect == null) {
      return SetRelationship.SUPERSET;
    }
    // since we are comparing incorrect tags, we want the opposite relationship, hence the backwards argument
    // that is, if our tag is a subset of the other tag, then our tier is a superset of the other tier
    // for example, incorrect for diamond is a subset of incorrect for iron, so diamond is a superset of iron
    return TagComparator.BLOCKS.getRelationship(otherIncorrect, thisIncorrect);
  }


  /* Display */

  /** Called on resource pack reload to clear the cached display name */
  void clearDisplayCache() {
    displayName = null;
  }

  /** Gets the display name for this tier. */
  public Component getDisplayName() {
    if (displayName == null) {
      String key = Util.makeTranslationKey("harvest_tier", id);
      TextColor color = ResourceColorManager.getTextColor(key);
      return TConstruct.makeTranslation("stat", key).setStyle(Style.EMPTY.withColor(color));
    }
    return displayName;
  }

  @Override
  public boolean equals(Object other) {
    if (this == other) return true;
    return other instanceof HarvestTier holder && this.id.equals(holder.id);
  }

  @Override
  public int hashCode() {
    return id.hashCode();
  }

  @Override
  public String toString() {
    return "HarvestTier{" + id + '}';
  }
}
