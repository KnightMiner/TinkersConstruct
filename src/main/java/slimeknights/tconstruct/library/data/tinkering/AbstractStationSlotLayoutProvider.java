package slimeknights.tconstruct.library.data.tinkering;

import com.google.gson.JsonObject;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.PackOutput;
import net.minecraft.data.PackOutput.Target;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.conditions.ICondition;
import slimeknights.mantle.data.GenericRegistryDataProvider;
import slimeknights.mantle.util.JsonHelper;
import slimeknights.mantle.util.typed.TypedMap;
import slimeknights.tconstruct.library.recipe.partbuilder.Pattern;
import slimeknights.tconstruct.library.tools.item.IModifiableDisplay;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayout;
import slimeknights.tconstruct.library.tools.layout.StationSlotLayoutLoader;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** Base data generator to generate station slot layouts */
public abstract class AbstractStationSlotLayoutProvider extends GenericRegistryDataProvider {
  // TODO 1.21: rework these to have a bit more space between numbers
  /** Sort index for weapons */
  protected static final int SORT_WEAPON = 3;
  /** Sort index for harvest */
  protected static final int SORT_HARVEST = 6;
  /** Sort index for ammo */
  protected static final int SORT_AMMO = 7;
  /** Sort index for ranged */
  protected static final int SORT_RANGED = 8;
  /** Index for large tools, add to either weapon or harvest */
  protected static final int SORT_LARGE = 6;
  /** Index for armor */
  protected static final int SORT_ARMOR = 15;

  private final Map<ResourceLocation,SerializeLayout> allLayouts = new HashMap<>();

  public AbstractStationSlotLayoutProvider(PackOutput packOutput, CompletableFuture<HolderLookup.Provider> registries) {
    super(packOutput, Target.DATA_PACK, StationSlotLayoutLoader.FOLDER, registries);
  }

  /**
   * Function to add all relevant layouts
   */
  protected abstract void addLayouts(HolderLookup.Provider registries);

  /** Defines the given ID as a general layout */
  protected StationSlotLayout.Builder define(ResourceLocation id) {
    return allLayouts.computeIfAbsent(id, i -> new SerializeLayout()).builder;
  }

  /** Defines the given ID as a general layout with conditions. */
  protected StationSlotLayout.Builder define(ResourceLocation id, ICondition... conditions) {
    SerializeLayout layout = allLayouts.computeIfAbsent(id, i -> new SerializeLayout());
    Collections.addAll(layout.conditions, conditions);
    return layout.builder;
  }

  /** Defines the given ID as a item layout */
  protected StationSlotLayout.Builder define(ItemLike item) {
    return define(BuiltInRegistries.ITEM.getKey(item.asItem()));
  }

  /** Defines the given ID as a general layout */
  protected StationSlotLayout.Builder definePattern(Pattern id) {
    return define(id.id()).icon(id);
  }

  /** Defines the given ID as a tool layout, sets icon and name */
  protected StationSlotLayout.Builder defineModifiable(IModifiableDisplay item) {
    return define(BuiltInRegistries.ITEM.getKey(item.asItem()))
      .translationKey(item.asItem().getDescriptionId())
      .icon(item.getRenderTool());
  }

  /** Defines the given ID as a tool layout, sets icon and name */
  protected StationSlotLayout.Builder defineModifiable(Supplier<? extends IModifiableDisplay> item) {
    return defineModifiable(item.get());
  }

  @Override
  public CompletableFuture<?> run(CachedOutput cache, HolderLookup.Provider registries) {
    addLayouts(registries);
    return allOf(allLayouts.entrySet().stream().map(entry -> {
      ResourceLocation id = entry.getKey();
      return saveJson(cache, id, entry.getValue().serialize(StationSlotLayoutLoader.createContext(registries, id).build()));
    }));
  }

  /** Stores the pair of conditions and builder. */
  private record SerializeLayout(StationSlotLayout.Builder builder, List<ICondition> conditions) {
    public SerializeLayout() {
      this(StationSlotLayout.builder(), new ArrayList<>());
    }

    /** Serializes the given builder to JSON */
    public JsonObject serialize(TypedMap context) {
      JsonObject json = new JsonObject();
      StationSlotLayout.LOADER.serializeInto(builder.build(), json, context);
      JsonHelper.serializeConditions(json, conditions);
      return json;
    }
  }
}
