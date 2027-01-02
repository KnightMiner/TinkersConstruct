package slimeknights.tconstruct.library.tools.layout;

import com.google.common.annotations.VisibleForTesting;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import lombok.RequiredArgsConstructor;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import slimeknights.mantle.data.loadable.Loadable;
import slimeknights.mantle.data.loadable.Streamable;
import slimeknights.mantle.data.loadable.common.ItemStackLoadable;
import slimeknights.mantle.data.loadable.mapping.DispatchLoadable;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.mantle.util.typed.TypedMap;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;

import javax.annotation.Nullable;

/** Data holder for a button icon, currently supports item stack icons and pattern icons */
public abstract class LayoutIcon {
  private static final RecordLoadable<ItemStackIcon> ITEM_LOADABLE = RecordLoadable.create(ItemStackLoadable.REQUIRED_ITEM_DATA.requiredField("item", i -> i.stack), ItemStackIcon::new);
  private static final RecordLoadable<PatternIcon> PATTERN_LOADABLE = RecordLoadable.create(Pattern.LOADABLE.requiredField("pattern", i -> i.pattern), PatternIcon::new);
  public static final Loadable<LayoutIcon> LOADABLE = DispatchLoadable.<LayoutIcon>builder().direct(PATTERN_LOADABLE, "pattern").direct(ITEM_LOADABLE, "item").network(new Streamable<>() {
    @Override
    public LayoutIcon decode(RegistryFriendlyByteBuf buffer, TypedMap context) {
      Type type = buffer.readEnum(Type.class);
      return switch (type) {
        case EMPTY -> EMPTY;
        case ITEM -> ITEM_LOADABLE.decode(buffer, context);
        case PATTERN -> PATTERN_LOADABLE.decode(buffer, context);
      };
    }

    @Override
    public void encode(RegistryFriendlyByteBuf buffer, LayoutIcon icon, TypedMap context) {
      icon.write(buffer);
    }
  }).build(LayoutIcon::toJson);

  /** enum of icon types for serialization */
  private enum Type {
    EMPTY,
    ITEM,
    PATTERN
  }

  /** Empty icon, used primarily as a fallback */
  public static final LayoutIcon EMPTY = new LayoutIcon() {
    @Nullable
    @Override
    public <T> T getValue(Class<T> clazz) {
      return null;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeEnum(Type.EMPTY);
    }

    @Override
    public JsonObject toJson(TypedMap context) {
      return new JsonObject();
    }
  };

  /** Creates a stack icon */
  public static LayoutIcon ofItem(ItemStack stack) {
    return new ItemStackIcon(stack);
  }

  /** Creates an icon from a pattern */
  public static LayoutIcon ofPattern(Pattern pattern) {
    return new PatternIcon(pattern);
  }

  /** Gets the value of this icon, done this way to separate the drawing logic out */
  @Nullable
  public abstract <T> T getValue(Class<T> clazz);

  /** Reads the button icon from the buffer */
  public static LayoutIcon read(RegistryFriendlyByteBuf buffer) {
    Type type = buffer.readEnum(Type.class);
    return switch (type) {
      case EMPTY -> EMPTY;
      case ITEM -> new ItemStackIcon(ItemStack.STREAM_CODEC.decode(buffer));
      case PATTERN -> {
        Pattern pattern = Pattern.create(buffer.readResourceLocation());
        yield new PatternIcon(pattern);
      }
    };
  }

  /** Writes this to the packet buffer */
  public abstract void write(RegistryFriendlyByteBuf buffer);

  /** Writes this object to json */
  public abstract JsonElement toJson(TypedMap context);

  /** Icon drawing an item stack */
  @RequiredArgsConstructor @VisibleForTesting
  protected static class ItemStackIcon extends LayoutIcon {
    private final ItemStack stack;

    @SuppressWarnings("unchecked")
    @Nullable
    @Override
    public <T> T getValue(Class<T> clazz) {
      if (clazz == ItemStack.class) {
        return (T) stack;
      }
      return null;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeEnum(Type.ITEM);
      ItemStack.STREAM_CODEC.encode(buffer, stack);
    }

    @Override
    public JsonElement toJson(TypedMap context) {
      return ITEM_LOADABLE.serialize(this, context);
    }
  }

  /** Icon drawing a static patttern sprite */
  @RequiredArgsConstructor @VisibleForTesting
  protected static class PatternIcon extends LayoutIcon {
    private final Pattern pattern;

    @SuppressWarnings("unchecked")
    @Nullable
    @Override
    public <T> T getValue(Class<T> clazz) {
      if (clazz == Pattern.class) {
        return (T) pattern;
      }
      return null;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buffer) {
      buffer.writeEnum(Type.PATTERN);
      buffer.writeResourceLocation(pattern.id());
    }

    @Override
    public JsonElement toJson(TypedMap context) {
      return PATTERN_LOADABLE.serialize(this, context);
    }
  }
}
