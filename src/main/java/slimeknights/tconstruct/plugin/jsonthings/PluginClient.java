package slimeknights.tconstruct.plugin.jsonthings;

import dev.gigaherz.jsonthings.things.client.ItemColorHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.client.armor.ArmorModelManager;
import slimeknights.tconstruct.library.client.item.ModifiableCrossbowClientExtension;
import slimeknights.tconstruct.library.client.item.ModifiableItemClientExtension;
import slimeknights.tconstruct.library.client.model.TinkerItemProperties;
import slimeknights.tconstruct.library.client.model.tools.ToolModel;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/** Handles anything that requires clientside class loading */
public class PluginClient {
  public static void init(IEventBus modEventBus) {
    ItemColorHandler.register(TConstruct.resourceString("tool"), block -> ToolModel.COLOR_HANDLER);
    modEventBus.addListener(PluginClient::clientSetup);
    modEventBus.addListener(PluginClient::registerExtensions);
  }

  /** Registers item properties */
  private static void clientSetup(FMLClientSetupEvent event) {
    event.enqueueWork(() -> {
      for (Item item : FlexItemTypes.TOOL_ITEMS) {
        TinkerItemProperties.registerToolProperties(item);
      }
      for (Item item : FlexItemTypes.CROSSBOW_ITEMS) {
        TinkerItemProperties.registerCrossbowProperties(item);
      }
      for (Item item : FlexItemTypes.ARMOR_ITEMS) {
        TinkerItemProperties.registerBrokenProperty(item);
      }
    });
  }

  /** Registers extensions for a list of items */
  private static void registerList(RegisterClientExtensionsEvent event, IClientItemExtensions extensions, List<Item> items) {
    if (!items.isEmpty()) {
      event.registerItem(extensions, items.toArray(Item[]::new));
    }
  }

  /** Registers all extensions */
  private static void registerExtensions(RegisterClientExtensionsEvent event) {
    registerList(event, ModifiableItemClientExtension.INSTANCE, FlexItemTypes.TOOL_ITEMS);
    registerList(event, ModifiableCrossbowClientExtension.INSTANCE, FlexItemTypes.CROSSBOW_ITEMS);
    for (Map.Entry<ResourceLocation, Collection<Item>> entry : FlexItemTypes.MUTLILAYER_ARMOR.asMap().entrySet()) {
      event.registerItem(new ArmorModelManager.ArmorModelDispatcher(entry.getKey()), entry.getValue().toArray(Item[]::new));
    }
  }
}
