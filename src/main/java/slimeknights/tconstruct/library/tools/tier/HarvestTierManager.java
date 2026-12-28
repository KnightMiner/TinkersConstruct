package slimeknights.tconstruct.library.tools.tier;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import org.jetbrains.annotations.ApiStatus.Internal;
import slimeknights.mantle.data.listener.ISafeManagerReloadListener;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.primitive.ResourceLocationLoadable;
import slimeknights.mantle.network.PacketHelper;
import slimeknights.mantle.util.JsonHelper;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Manager tracking the tag for each harvest tier. */
public class HarvestTierManager implements ResourceManagerReloadListener {
  /** Map of name to tag for all harvest tiers. */
  public static final ResourceLocation FILE = TConstruct.getResource("tinkering/harvest_tiers.json");

  /** Singleton loader instance for datapacks. */
  public static final HarvestTierManager INSTANCE = new HarvestTierManager();
  /** Listener to clear name cache so we get new colors */
  public static final ISafeManagerReloadListener RESOURCE_RELOAD_LISTENER = manager -> clearDisplayCache();

  /** Registers relevant listeners */
  @Internal
  public static void init() {
    NeoForge.EVENT_BUS.addListener(AddReloadListenerEvent.class, e -> e.addListener(INSTANCE));
    NeoForge.EVENT_BUS.addListener(OnDatapackSyncEvent.class, e -> PacketHelper.syncPackets(e, new UpdateHarvestTiersPacket(INSTANCE.tierIncorrectForDrops)));
  }

  /** Clears the datapack cache for all tiers. */
  private void clearDataCache() {
    HOLDERS.values().forEach(HarvestTier::clearDataCache);
    allTiers = null;
  }

  /** Clears the display for all tiers. */
  private static void clearDisplayCache() {
    HOLDERS.values().forEach(HarvestTier::clearDisplayCache);
    HarvestTier.EMPTY.clearDisplayCache();
  }

  /** Map of holder cache, stored as data components */
  private static final Map<ResourceLocation, HarvestTier> HOLDERS = new ConcurrentHashMap<>();
  /** Map of tier name to the incorrect for drops tag */
  private Map<ResourceLocation, TagKey<Block>> tierIncorrectForDrops = Map.of();
  /** Cache of harvest tiers for all registered tiers */
  private List<HarvestTier> allTiers;

  @Override
  public void onResourceManagerReload(ResourceManager resourceManager) {
    long time = System.nanoTime();

    Map<ResourceLocation, TagKey<Block>> tierIncorrectForDrops = new HashMap<>();
    for (Resource resource : resourceManager.getResourceStack(FILE)) {
      JsonObject json = JsonHelper.getJson(resource, FILE);
      if (json != null) {
        for (Map.Entry<String, JsonElement> entry : json.entrySet()) {
          String key = entry.getKey();
          try {
            ResourceLocation id = ResourceLocationLoadable.DEFAULT.parseString(key, "key");
            if (id.equals(HarvestTier.EMPTY.id())) {
              throw new JsonSyntaxException("Cannot modify the empty harvest tier " + id);
            }
            TagKey<Block> tag = Loadables.BLOCK_TAG.convert(entry.getValue(), id.toString());
            tierIncorrectForDrops.put(id, tag);
          } catch (RuntimeException e) {
            TConstruct.LOG.info("Invalid harvest tier tag at {} in {}", key, resource.sourcePackId(), e);
          }
        }
      }
    }
    // save final map
    this.tierIncorrectForDrops = Map.copyOf(tierIncorrectForDrops);
    clearDataCache();
    TConstruct.LOG.info("Loaded {} harvest tier tags in {} ms", tierIncorrectForDrops, (System.nanoTime() - time) / 1000000f);
  }

  /** Called from {@link UpdateHarvestTiersPacket} to update the tiers map. */
  void updateFromServer(Map<ResourceLocation, TagKey<Block>> tiers) {
    this.tierIncorrectForDrops = tiers;
    clearDataCache();
  }

  /** Gets a tier for the given ID */
  static HarvestTier getTier(ResourceLocation id) {
    if (HarvestTier.EMPTY.id().equals(id)) {
      return HarvestTier.EMPTY;
    }
    return HOLDERS.computeIfAbsent(id, HarvestTier::new);
  }

  /** Gets the incorrect for drops tag for the given ID. */
  @Nullable
  public TagKey<Block> getIncorrectForDrops(ResourceLocation id) {
    return tierIncorrectForDrops.get(id);
  }

  /** Gets all the tier IDs */
  public Collection<ResourceLocation> getAllTierIds() {
    return tierIncorrectForDrops.keySet();
  }

  /** Gets all tiers as {@link HarvestTier} */
  public Collection<HarvestTier> getAllTiers() {
    if (allTiers == null) {
      allTiers = getAllTierIds().stream().map(HarvestTier::create).toList();
    }
    return allTiers;
  }
}
