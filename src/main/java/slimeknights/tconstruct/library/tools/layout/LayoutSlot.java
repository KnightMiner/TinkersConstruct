package slimeknights.tconstruct.library.tools.layout;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import org.jetbrains.annotations.ApiStatus;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.primitive.IntLoadable;
import slimeknights.mantle.data.loadable.primitive.StringLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;

import javax.annotation.Nullable;

/** A single slot in a slot layout */
public record LayoutSlot(@Nullable Pattern icon, String translationKey, Component displayName, int x, int y, Ingredient filter) {
  public static final LayoutSlot EMPTY = new LayoutSlot(null, "", -1, -1, Ingredient.EMPTY);
  public static final RecordLoadable<LayoutSlot> LOADABLE = RecordLoadable.create(
    Pattern.LOADABLE.nullableField("icon", LayoutSlot::icon),
    StringLoadable.DEFAULT.defaultField("translation_key", "", false, LayoutSlot::translationKey),
    IntLoadable.FROM_ZERO.requiredField("x", LayoutSlot::x),
    IntLoadable.FROM_ZERO.requiredField("y", LayoutSlot::y),
    Loadables.ITEM_INGREDIENT.defaultField("filter", Ingredient.EMPTY, false, LayoutSlot::filter),
    LayoutSlot::new);

  /** @apiNote use {@link #LayoutSlot(Pattern, String, int, int, Ingredient)} or {@link StationSlotLayout#builder()} */
  @ApiStatus.Internal
  public LayoutSlot {}

  public LayoutSlot(@Nullable Pattern icon, String translationKey, int x, int y, Ingredient filter) {
    this(icon, translationKey, translationKey.isEmpty() ? Component.empty() : Component.translatable(translationKey), x, y, filter);
  }

  /** Checks if this slot has a name */
  public boolean hasName() {
    return !translationKey.isEmpty();
  }

  /** If true, this slot is not meant to be shown on the screen. TODO: when different from empty? */
  public boolean isHidden() {
    return x == -1 && y == -1;
  }

  /** Checks if the given stack is valid for this slot */
  public boolean isValid(ItemStack stack) {
    return !stack.isEmpty() && (filter == Ingredient.EMPTY || filter.test(stack));
  }
}
