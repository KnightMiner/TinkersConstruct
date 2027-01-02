package slimeknights.tconstruct.library.tools.layout;

import com.google.common.collect.ImmutableList;
import lombok.AccessLevel;
import lombok.Setter;
import lombok.experimental.Accessors;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.ApiStatus.Internal;
import org.jetbrains.annotations.VisibleForTesting;
import slimeknights.mantle.data.loadable.field.ContextKey;
import slimeknights.mantle.data.loadable.field.LegacyField;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.primitive.StringLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.registration.object.IdAwareObject;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;

import javax.annotation.Nullable;
import java.util.List;

import static java.util.Objects.requireNonNullElse;

/**
 * A full layout for the tinker station.
 */
public record StationSlotLayout(ResourceLocation id, String translationKey, Component displayName, Component description, LayoutIcon icon, @Nullable Integer sortIndex, LayoutSlot toolSlot, List<LayoutSlot> inputSlots) implements IdAwareObject {
  public static final StationSlotLayout EMPTY = new StationSlotLayout(TConstruct.getResource("empty"), "", Component.empty(), Component.empty(), LayoutIcon.EMPTY, null, LayoutSlot.EMPTY, List.of());
  public static final RecordLoadable<StationSlotLayout> LOADER = RecordLoadable.create(
    ContextKey.ID.requiredField(),
    StringLoadable.NON_EMPTY.requiredField("translation_key", StationSlotLayout::translationKey),
    LayoutIcon.LOADABLE.defaultField("icon", LayoutIcon.EMPTY, false, StationSlotLayout::icon),
    new LegacyField<>(IntLoadable.FROM_ZERO.nullableField("sort_index", StationSlotLayout::sortIndex), "sortIndex"),
    LayoutSlot.LOADABLE.defaultField("tool_slot", LayoutSlot.EMPTY, false, StationSlotLayout::toolSlot),
    LayoutSlot.LOADABLE.list(1).requiredField("input_slots", StationSlotLayout::inputSlots),
    StationSlotLayout::new);

  /** @apiNote use {@link #builder()} */
  @Internal
  public StationSlotLayout {}

  /** Main constructor */
  private StationSlotLayout(ResourceLocation name, String translationKey, LayoutIcon icon, @Nullable Integer sortIndex, LayoutSlot toolSlot, List<LayoutSlot> inputSlots) {
    this(name, translationKey, Component.translatable(translationKey), Component.translatable(translationKey + ".description"), icon, sortIndex, toolSlot, inputSlots);
  }

  /** Creates a new builder instance */
  public static Builder builder() {
    return new Builder();
  }

  /** If true, this layout is the primary layout for a station */
  public boolean isMain() {
    return sortIndex == null;
  }

  /** Gets the sort index for the given layout */
  public int getSortIndex() {
    return requireNonNullElse(sortIndex, 255);
  }

  /** Gets the icon for this layout */
  public LayoutIcon getIcon() {
    return requireNonNullElse(icon, LayoutIcon.EMPTY);
  }

  /* Slots */

  /** Gets the slot for the given index, includes the tool slot */
  public LayoutSlot getSlot(int index) {
    if (index == 0) {
      return toolSlot;
    }
    if (index < 0 || index > inputSlots.size()) {
      return LayoutSlot.EMPTY;
    }
    return inputSlots.get(index - 1);
  }


  @Accessors(fluent = true)
  public static class Builder {
    private static final Pattern PICKAXE = Pattern.create(TConstruct.MOD_ID, "pickaxe");

    /** Name is not serialized so we just use a dummy name outside of testing. */
    @VisibleForTesting
    @Setter(AccessLevel.PROTECTED)
    private ResourceLocation name = EMPTY.id;
    @Setter
    private String translationKey = "";
    private LayoutIcon icon = LayoutIcon.EMPTY;
    @Nullable
    private Integer sortIndex = null;
    private LayoutSlot toolSlot = LayoutSlot.EMPTY;
    private final ImmutableList.Builder<LayoutSlot> inputSlots = ImmutableList.builder();

    private Builder() {}

    /** Sets the sort index of this layout, unused for non-main layouts */
    public Builder sortIndex(int index) {
      sortIndex = index;
      return this;
    }

    /* Icons */

    /** Sets the given item as both the name and icon */
    public Builder item(ItemStack stack) {
      icon(stack);
      translationKey = stack.getDescriptionId();
      return this;
    }

    /** Sets the icon of this layout to a stack */
    public Builder icon(ItemStack stack) {
      icon = LayoutIcon.ofItem(stack);
      return this;
    }

    /** Sets the icon of this layout to a pattern */
    public Builder icon(Pattern pattern) {
      icon = LayoutIcon.ofPattern(pattern);
      return this;
    }


    /* Slots */

    /** Sets the tool slot properties */
    public Builder toolSlot(Pattern icon, String name, int x, int y, Ingredient filter) {
      toolSlot = new LayoutSlot(icon, name, x, y, filter);
      return this;
    }

    /** Sets the tool slot properties */
    public Builder toolSlot(int x, int y, Ingredient filter) {
      return toolSlot(PICKAXE, "", x, y, filter);
    }

    /** Sets the tool slot properties */
    public Builder toolSlot(int x, int y) {
      return toolSlot(x, y, Ingredient.EMPTY);
    }

    /** Adds an input slot with the given properties */
    public Builder addInputSlot(@Nullable Pattern icon, String name, int x, int y, Ingredient filter) {
      inputSlots.add(new LayoutSlot(icon, name, x, y, filter));
      return this;
    }

    /** Adds an input slot with the given properties */
    public Builder addInputSlot(@Nullable Pattern icon, String name, int x, int y) {
      return addInputSlot(icon, name, x, y, Ingredient.EMPTY);
    }

    /** Adds an input slot with the given properties */
    public Builder addInputSlot(@Nullable Pattern icon, int x, int y) {
      return addInputSlot(icon, "", x, y);
    }

    /** Adds an input as the given item */
    public Builder addInputItem(Pattern icon, ItemLike item, int x, int y) {
      return addInputSlot(icon, item.asItem().getDescriptionId(), x, y, Ingredient.of(item));
    }

    /** Adds an input as the given item */
    public Builder addInputItem(ItemLike item, int x, int y) {
      return addInputItem(Pattern.fromItem(item), item, x, y);
    }

    /** Adds an input slot with the given properties */
    public Builder addInputPattern(Pattern icon, int x, int y, Ingredient ingredient) {
      return addInputSlot(icon, icon.getTranslationKey(), x, y, ingredient);
    }

    /** Builds a station slot layout */
    public StationSlotLayout build() {
      return new StationSlotLayout(name, translationKey, icon, sortIndex, toolSlot, inputSlots.build());
    }
  }
}
