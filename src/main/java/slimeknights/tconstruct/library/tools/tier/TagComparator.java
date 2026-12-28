package slimeknights.tconstruct.library.tools.tier;

import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import org.jetbrains.annotations.ApiStatus.Internal;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/** Cache of comparisons between tags. Used to  */
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public class TagComparator<T> {
  private static final Map<ResourceKey<? extends Registry<?>>, TagComparator<?>> COMPARATORS = new ConcurrentHashMap<>();

  /** Gets or creates the comparator for the given registry. */
  @SuppressWarnings("unchecked")
  public static <T> TagComparator<T> create(Registry<T> registry) {
    return (TagComparator<T>) COMPARATORS.computeIfAbsent(registry.key(), id -> new TagComparator<>(registry));
  }

  /** Comparator for block tags. Used for harvest tiers. */
  public static final TagComparator<Block> BLOCKS = create(BuiltInRegistries.BLOCK);

  /** Registry to fetch tag values. */
  private final Registry<T> registry;
  /** Cache of computed relationships. Stores both sides of the tag pair. */
  private final Map<TagPair<T>,SetRelationship> cache = new HashMap<>();

  /** Clears the cache of all comparators when tags update. */
  @Internal
  public static void init() {
    NeoForge.EVENT_BUS.addListener(TagsUpdatedEvent.class, event -> {
      COMPARATORS.values().forEach(comparator -> comparator.cache.clear());
    });
  }

  /** Gets a tag from the registry */
  private static <T> HolderSet<T> getTag(Registry<T> registry, TagKey<T> tagKey) {
    HolderSet<T> tag = registry.getTag(tagKey).orElse(null);
    return tag == null ? HolderSet.empty() : tag;
  }

  /**
   * Compares two tags to determine the relationship
   * @param larger   Tag with more values
   * @param smaller  Tag with fewer values, either a subset or incomparable
   * @return {@code ifSubset} if smaller is a subset, otherwise {@link SetRelationship#DISJOINT};
   * @param <T>  Tag type
   */
  private static <T> boolean isSubset(HolderSet<T> smaller, HolderSet<T> larger) {
    // we know the larger set cannot be a subset of the smaller, but it could be a superset
    // determine if the smaller has any unique elements
    Set<T> set = larger.stream().map(Holder::value).collect(Collectors.toSet());
    // search for each smaller entry
    for (Holder<T> holder : smaller) {
      if (!set.contains(holder.value())) {
        // a unique element in the smaller means neither tag contains the other
        return false;
      }
    }
    return true;
  }

  /** Determines the relationship between the two tags, in the form of {@code tag1} is {@code relationship} to {@code tag2}. */
  private static <T> SetRelationship computeRelationship(Registry<T> registry, TagKey<T> tagKey1, TagKey<T> tagKey2) {
    HolderSet<T> tag1 = getTag(registry, tagKey1);
    HolderSet<T> tag2 = getTag(registry, tagKey2);
    // empty tags are subsets of the other if they have elements
    int size1 = tag1.size();
    int size2 = tag2.size();
    if (size1 == 0) {
      return size2 == 0 ? SetRelationship.EQUAL : SetRelationship.SUBSET;
    }
    if (size2 == 0) {
      return SetRelationship.SUPERSET;
    }

    // if the same size, either equal or incomparable
    if (size1 == size2) {
      // since they are the same size, if tag1 is a subset, its equal
      return isSubset(tag1, tag2) ? SetRelationship.EQUAL : SetRelationship.DISJOINT;
    }

    // both tags have elements, so goal is to determine if the smaller tag is inside the larger one
    if (size1 < size2) {
      // tag1 is smaller, so if its inside tag2, it's a subset
      return isSubset(tag1, tag2) ? SetRelationship.SUBSET : SetRelationship.DISJOINT;
    }
    // tag2 is smaller, so if its inside tag1, tag1 is a superset
    return isSubset(tag2, tag1) ? SetRelationship.SUPERSET : SetRelationship.DISJOINT;
  }

  /** Gets the relationship between the two tags, in the form of {@code tag1} is {@code relationship} to {@code tag2}. */
  public SetRelationship getRelationship(TagKey<T> tagKey1, TagKey<T> tagKey2) {
    TagPair<T> pair = new TagPair<>(tagKey1, tagKey2);
    SetRelationship relationship = cache.get(pair);
    if (relationship == null) {
      synchronized (cache) {
        relationship = computeRelationship(registry, tagKey1, tagKey2);
        cache.put(pair, relationship);
        // cache the opposite pair to save computation later
        cache.put(pair.invert(), relationship.inverse());
      }
    }
    return relationship;
  }

  /** Represents a relationship between two tags. */
  public enum SetRelationship {
    /** Both tags share all the same elements. */
    EQUAL,
    /** All elements in the tag are contained in the other tag. */
    SUBSET,
    /** All elements in the other tag are contained in the tag. */
    SUPERSET,
    /** Both tags have elements not present in the other tag. */
    DISJOINT;

    /** Gets the opposite relationship */
    public SetRelationship inverse() {
      return switch (this) {
        case SUBSET -> SUPERSET;
        case SUPERSET -> SUBSET;
        default -> this;
      };
    }
  }

  /** Key object for the tag comparator. */
  private record TagPair<T>(TagKey<T> first, TagKey<T> second) {
    public TagPair {
      if (first.registry() != second.registry()) {
        throw new IllegalArgumentException("Tag pairs must be constructed with matching registry keys");
      }
    }

    /** Creates a copy of the pair in the opposite order */
    public TagPair<T> invert() {
      return new TagPair<>(second, first);
    }

    @Override
    public boolean equals(Object obj) {
      return obj instanceof TagPair<?> other && this.first.equals(other.first) && this.second.location().equals(other.second.location());
    }

    @Override
    public int hashCode() {
      return this.first.hashCode() * 31 + this.second.location().hashCode();
    }

    @Override
    public String toString() {
      return "TagPair[" + first.registry().location() + " / " + first.location() + ", " + second.location() + "]";
    }
  }
}
