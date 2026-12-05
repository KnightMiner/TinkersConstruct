package slimeknights.tconstruct.library.modifiers.modules.build;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.chat.Component;
import slimeknights.mantle.data.loadable.Loadables;
import slimeknights.mantle.data.loadable.record.RecordLoadable;
import slimeknights.tconstruct.library.modifiers.ModifierHolder;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ModifierRemovalHook;
import slimeknights.tconstruct.library.modifiers.modules.ModifierModule;
import slimeknights.tconstruct.library.module.HookProvider;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.stack.ToolStackView;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Module that removes a data component when the given modifier is removed.
 * Designed to be used alongside {@link slimeknights.tconstruct.library.recipe.modifiers.adding.variant.SwappableDataComponent} for recipes adding persistent data.
 */
public record RemoveComponentModule(DataComponentType<?> component) implements ModifierModule, ModifierRemovalHook {
  private static final List<ModuleHook<?>> DEFAULT_HOOKS = HookProvider.<RemoveComponentModule>defaultHooks(ModifierHooks.REMOVE);
  public static final RecordLoadable<RemoveComponentModule> LOADER = RecordLoadable.create(Loadables.DATA_COMPONENT_TYPE.requiredField("component", RemoveComponentModule::component), RemoveComponentModule::new);

  @Override
  public RecordLoadable<RemoveComponentModule> getLoader() {
    return LOADER;
  }

  @Override
  public List<ModuleHook<?>> getDefaultHooks() {
    return DEFAULT_HOOKS;
  }

  @Nullable
  @Override
  public Component onRemoved(ToolStackView tool, ModifierHolder modifier) {
    tool.remove(component);
    return null;
  }
}
